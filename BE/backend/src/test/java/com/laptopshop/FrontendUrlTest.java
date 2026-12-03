package com.laptopshop;

import com.laptopshop.controller.PaymentController;
import com.laptopshop.entity.Order;
import com.laptopshop.entity.PaymentMethod;
import com.laptopshop.repository.OrderRepository;
import com.laptopshop.repository.PaymentRepository;
import com.laptopshop.service.EmailService;
import com.laptopshop.service.PaymentService;
import com.sun.net.httpserver.HttpServer;
import jakarta.mail.Session;
import jakarta.mail.internet.MimeMessage;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.mockito.ArgumentCaptor;
import org.springframework.context.annotation.AnnotationConfigApplicationContext;
import org.springframework.core.env.MapPropertySource;
import org.springframework.core.io.support.ResourcePropertySource;
import org.springframework.core.env.StandardEnvironment;
import org.springframework.mail.javamail.JavaMailSender;
import org.springframework.mock.web.MockHttpServletRequest;

import java.io.IOException;
import java.net.InetSocketAddress;
import java.net.URLDecoder;
import java.nio.charset.StandardCharsets;
import java.util.Map;
import java.util.Optional;
import java.util.Properties;

import static org.assertj.core.api.Assertions.assertThat;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

/** Mọi link trỏ về frontend phải lấy từ app.frontend.url, không viết cứng localhost. */
class FrontendUrlTest {

    private static final String FRONTEND = "https://shop.example.com";

    private HttpServer gateway;
    private String gatewayRequestBody;

    @BeforeEach
    void startFakeGateway() throws IOException {
        gateway = HttpServer.create(new InetSocketAddress("127.0.0.1", 0), 0);
        gateway.createContext("/", exchange -> {
            gatewayRequestBody = new String(exchange.getRequestBody().readAllBytes(), StandardCharsets.UTF_8);
            byte[] response = "{\"payUrl\":\"ok\",\"order_url\":\"ok\"}".getBytes(StandardCharsets.UTF_8);
            exchange.getResponseHeaders().add("Content-Type", "application/json");
            exchange.sendResponseHeaders(200, response.length);
            exchange.getResponseBody().write(response);
            exchange.close();
        });
        gateway.start();
    }

    @AfterEach
    void stopFakeGateway() {
        gateway.stop(0);
    }

    @Test
    void resetPasswordEmailLinksToConfiguredFrontend() throws Exception {
        String body = sentEmailBody(FRONTEND, service -> service.sendResetPasswordEmail("a@example.com", "A", "tok1"));

        assertThat(body).contains("href=\"" + FRONTEND + "/reset-password?token=tok1\"");
    }

    @Test
    void verificationEmailLinksToConfiguredFrontend() throws Exception {
        String body = sentEmailBody(FRONTEND, service -> service.sendVerificationEmail("a@example.com", "A", "tok2"));

        assertThat(body).contains("href=\"" + FRONTEND + "/verify-email?token=tok2\"");
    }

    @Test
    void usesFirstOriginWithoutTrailingSlashWhenSeveralAreConfigured() throws Exception {
        // FRONTEND_URL cũng là danh sách origin cho CORS, ngăn cách bằng dấu phẩy
        String body = sentEmailBody(FRONTEND + "/ , http://localhost:3000",
                service -> service.sendVerificationEmail("a@example.com", "A", "tok3"));

        assertThat(body).contains("href=\"" + FRONTEND + "/verify-email?token=tok3\"");
    }

    @Test
    void paymentCallbacksRedirectToConfiguredFrontend() throws Exception {
        try (var context = context(FRONTEND)) {
            context.registerBean(PaymentService.class, () -> mock(PaymentService.class));
            context.register(PaymentController.class);
            context.refresh();
            PaymentController controller = context.getBean(PaymentController.class);

            assertThat(controller.vnpayCallback(Map.of("vnp_ResponseCode", "00", "vnp_TxnRef", "7_123"))
                    .getHeaders().getFirst("Location"))
                    .isEqualTo(FRONTEND + "/payment/result?status=00&orderId=7");
            assertThat(controller.stripeSuccess(7L, "sess").getHeaders().getFirst("Location"))
                    .isEqualTo(FRONTEND + "/payment/result?status=SUCCESS&orderId=7");
            assertThat(controller.stripeCancel(7L).getHeaders().getFirst("Location"))
                    .isEqualTo(FRONTEND + "/payment/result?status=CANCELLED&orderId=7");
        }
    }

    @Test
    void momoRedirectUrlUsesConfiguredFrontend() throws Exception {
        createPaymentUrl(PaymentMethod.MOMO);

        assertThat(gatewayRequestBody).contains("\"redirectUrl\":\"" + FRONTEND + "/payment/result\"");
    }

    @Test
    void zaloPayRedirectUrlUsesConfiguredFrontend() throws Exception {
        createPaymentUrl(PaymentMethod.ZALOPAY);

        assertThat(URLDecoder.decode(gatewayRequestBody, StandardCharsets.UTF_8))
                .contains("{\"redirecturl\":\"" + FRONTEND + "/payment/result\"}");
    }

    @Test
    void frontendUrlPropertyComesFromFrontendUrlVariable() throws IOException {
        var environment = new StandardEnvironment();
        environment.getPropertySources().addFirst(new MapPropertySource("test", Map.of("FRONTEND_URL", FRONTEND)));
        environment.getPropertySources().addLast(new ResourcePropertySource("classpath:application.properties"));

        assertThat(environment.getProperty("app.frontend.url")).isEqualTo(FRONTEND);
    }

    private static AnnotationConfigApplicationContext context(String frontendUrl, Map<String, Object>... extra) {
        var context = new AnnotationConfigApplicationContext();
        var properties = new java.util.HashMap<String, Object>();
        properties.put("app.frontend.url", frontendUrl);
        for (var map : extra) properties.putAll(map);
        context.getEnvironment().getPropertySources().addFirst(new MapPropertySource("test", properties));
        return context;
    }

    private interface EmailAction {
        void run(EmailService service);
    }

    private static String sentEmailBody(String frontendUrl, EmailAction action) throws Exception {
        JavaMailSender mailSender = mock(JavaMailSender.class);
        when(mailSender.createMimeMessage()).thenReturn(new MimeMessage(Session.getInstance(new Properties())));
        try (var context = context(frontendUrl)) {
            context.registerBean(JavaMailSender.class, () -> mailSender);
            context.register(EmailService.class);
            context.refresh();
            action.run(context.getBean(EmailService.class));
        }
        var sent = ArgumentCaptor.forClass(MimeMessage.class);
        verify(mailSender).send(sent.capture());
        return (String) sent.getValue().getContent();
    }

    private void createPaymentUrl(PaymentMethod method) throws Exception {
        String gatewayUrl = "http://127.0.0.1:" + gateway.getAddress().getPort() + "/";
        OrderRepository orders = mock(OrderRepository.class);
        when(orders.findById(7L)).thenReturn(Optional.of(Order.builder().id(7L).totalPrice(1000.0).build()));
        try (var context = context(FRONTEND, Map.of("momo.url", gatewayUrl, "zalopay.url", gatewayUrl))) {
            context.registerBean(OrderRepository.class, () -> orders);
            context.registerBean(PaymentRepository.class, () -> mock(PaymentRepository.class));
            context.registerBean(EmailService.class, () -> mock(EmailService.class));
            context.register(PaymentService.class);
            context.refresh();
            context.getBean(PaymentService.class).createPaymentUrl(7L, method, new MockHttpServletRequest());
        }
    }
}
