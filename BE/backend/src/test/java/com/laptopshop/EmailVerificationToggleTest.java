package com.laptopshop;

import com.laptopshop.controller.auth.AuthController;
import com.laptopshop.dto.RegisterRequest;
import com.laptopshop.entity.User;
import com.laptopshop.repository.UserRepository;
import com.laptopshop.security.GoogleAuthService;
import com.laptopshop.security.JwtTokenProvider;
import com.laptopshop.service.EmailService;
import com.laptopshop.service.UserService;
import org.junit.jupiter.api.Test;
import org.mockito.ArgumentCaptor;
import org.springframework.context.annotation.AnnotationConfigApplicationContext;
import org.springframework.core.env.MapPropertySource;
import org.springframework.core.env.StandardEnvironment;
import org.springframework.core.io.support.ResourcePropertySource;
import org.springframework.http.ResponseEntity;
import org.springframework.security.authentication.AuthenticationManager;
import org.springframework.security.crypto.password.PasswordEncoder;

import java.io.IOException;
import java.util.Map;

import static org.assertj.core.api.Assertions.assertThat;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.verifyNoInteractions;

/** Xác thực email bật theo mặc định; chỉ bỏ qua khi tắt cờ rõ ràng (hosting chặn SMTP). */
class EmailVerificationToggleTest {

    private final UserRepository users = mock(UserRepository.class);
    private final EmailService emails = mock(EmailService.class);

    @Test
    void newAccountMustVerifyEmailByDefault() {
        ResponseEntity<String> response = register(Map.of());

        User saved = savedUser();
        assertThat(saved.isEnabled()).isFalse();
        assertThat(saved.getVerificationToken()).isNotBlank();
        verify(emails).sendVerificationEmail("a@example.com", "A", saved.getVerificationToken());
        assertThat(response.getBody()).contains("kiểm tra email");
    }

    @Test
    void newAccountIsUsableImmediatelyWhenVerificationIsOff() {
        ResponseEntity<String> response = register(Map.of("app.auth.require-email-verification", "false"));

        User saved = savedUser();
        assertThat(saved.isEnabled()).isTrue();
        assertThat(saved.getVerificationToken()).isNull();
        verifyNoInteractions(emails);
        assertThat(response.getBody()).contains("đăng nhập ngay");
    }

    @Test
    void applicationPropertiesRequireVerificationUnlessVariableTurnsItOff() throws IOException {
        var environment = new StandardEnvironment();
        environment.getPropertySources().addFirst(
                new MapPropertySource("test", Map.of("REQUIRE_EMAIL_VERIFICATION", "false")));
        environment.getPropertySources().addLast(new ResourcePropertySource("classpath:application.properties"));
        assertThat(environment.getProperty("app.auth.require-email-verification")).isEqualTo("false");

        var defaults = new StandardEnvironment();
        defaults.getPropertySources().addLast(new ResourcePropertySource("classpath:application.properties"));
        assertThat(defaults.getProperty("app.auth.require-email-verification"))
                .isEqualTo(System.getenv().getOrDefault("REQUIRE_EMAIL_VERIFICATION", "true"));
    }

    private ResponseEntity<String> register(Map<String, Object> properties) {
        var request = new RegisterRequest();
        request.setUsername("demo");
        request.setEmail("a@example.com");
        request.setFullName("A");
        request.setPassword("secret123");
        request.setConfirmPassword("secret123");

        try (var context = new AnnotationConfigApplicationContext()) {
            context.getEnvironment().getPropertySources().addFirst(new MapPropertySource("test", properties));
            // JwtTokenProvider giả vẫn bị Spring tiêm field, nên cần giá trị kiểu số
            context.getEnvironment().getPropertySources().addLast(new MapPropertySource("jwt",
                    Map.of("app.jwt.expiration", "1", "app.jwt.refreshExpiration", "1")));
            context.registerBean(AuthenticationManager.class, () -> mock(AuthenticationManager.class));
            context.registerBean(UserRepository.class, () -> users);
            context.registerBean(PasswordEncoder.class, () -> mock(PasswordEncoder.class));
            context.registerBean(JwtTokenProvider.class, () -> mock(JwtTokenProvider.class));
            context.registerBean(UserService.class, () -> mock(UserService.class));
            context.registerBean(GoogleAuthService.class, () -> mock(GoogleAuthService.class));
            context.registerBean(EmailService.class, () -> emails);
            context.register(AuthController.class);
            context.refresh();
            return context.getBean(AuthController.class).register(request);
        }
    }

    private User savedUser() {
        var captor = ArgumentCaptor.forClass(User.class);
        verify(users).save(captor.capture());
        return captor.getValue();
    }
}
