package com.laptopshop;

import com.laptopshop.controller.auth.AuthController;
import com.laptopshop.exception.GlobalExceptionHandler;
import com.laptopshop.repository.UserRepository;
import com.laptopshop.security.GoogleAuthService;
import com.laptopshop.security.JwtTokenProvider;
import com.laptopshop.service.EmailService;
import com.laptopshop.service.UserService;
import org.junit.jupiter.api.Test;
import org.springframework.http.MediaType;
import org.springframework.security.authentication.AuthenticationManager;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.test.web.servlet.setup.MockMvcBuilders;

import static org.mockito.Mockito.mock;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

/** Dữ liệu sai định dạng phải trả 400 kèm câu tiếng Việt, không phải 500 kèm lỗi kỹ thuật. */
class RegisterValidationTest {

    private final MockMvc mvc = MockMvcBuilders
            .standaloneSetup(new AuthController(mock(AuthenticationManager.class), mock(UserRepository.class),
                    mock(PasswordEncoder.class), mock(JwtTokenProvider.class), mock(UserService.class),
                    mock(GoogleAuthService.class), mock(EmailService.class)))
            .setControllerAdvice(new GlobalExceptionHandler())
            .build();

    @Test
    void shortUsernameIsExplained() throws Exception {
        register("ab", "a@example.com", "secret123", "username", "Tên đăng nhập phải từ 3 đến 20 ký tự");
    }

    @Test
    void malformedEmailIsExplained() throws Exception {
        register("demo", "khong-phai-email", "secret123", "email", "Email không đúng định dạng");
    }

    @Test
    void shortPasswordIsExplained() throws Exception {
        register("demo", "a@example.com", "123", "password", "Mật khẩu phải từ 6 đến 40 ký tự");
    }

    private void register(String username, String email, String password, String field, String message)
            throws Exception {
        String body = """
                {"username":"%s","email":"%s","password":"%s","confirmPassword":"%s"}"""
                .formatted(username, email, password, password);
        mvc.perform(post("/api/v1/auth/register").contentType(MediaType.APPLICATION_JSON).content(body))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.fieldErrors." + field).value(message));
    }
}
