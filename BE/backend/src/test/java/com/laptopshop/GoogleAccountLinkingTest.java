package com.laptopshop;

import com.laptopshop.entity.Role;
import com.laptopshop.entity.User;
import com.laptopshop.mapper.UserMapper;
import com.laptopshop.repository.BranchRepository;
import com.laptopshop.repository.UserRepository;
import com.laptopshop.service.EmailService;
import com.laptopshop.service.UserService;
import org.junit.jupiter.api.Test;
import org.springframework.context.annotation.AnnotationConfigApplicationContext;
import org.springframework.core.env.MapPropertySource;
import org.springframework.security.crypto.password.PasswordEncoder;

import java.util.Map;
import java.util.Optional;

import static org.assertj.core.api.Assertions.assertThat;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.when;

/**
 * Không xác thực email thì ai cũng đăng ký được bằng email người khác. Khi chủ email thật đăng nhập
 * Google lần đầu, mật khẩu do người đăng ký đặt phải bị huỷ.
 */
class GoogleAccountLinkingTest {

    private static final String EMAIL = "chu-email@example.com";

    @Test
    void firstGoogleLoginRemovesUnprovenPasswordOfCustomer() {
        User user = linkGoogle(account(Role.CUSTOMER, null), false);

        assertThat(user.getPassword()).isNull();
        assertThat(user.getRefreshToken()).isNull();
        assertThat(user.getProvider()).isEqualTo("GOOGLE");
    }

    @Test
    void passwordIsKeptWhenEmailVerificationIsRequired() {
        User user = linkGoogle(account(Role.CUSTOMER, null), true);

        assertThat(user.getPassword()).isEqualTo("hash");
        assertThat(user.getProvider()).isEqualTo("GOOGLE");
    }

    @Test
    void staffPasswordsAreKept() {
        // Tài khoản admin/manager do hệ thống tạo, không phải tự đăng ký
        assertThat(linkGoogle(account(Role.ADMIN, null), false).getPassword()).isEqualTo("hash");
        assertThat(linkGoogle(account(Role.MANAGER, null), false).getPassword()).isEqualTo("hash");
    }

    @Test
    void alreadyLinkedAccountIsLeftAlone() {
        // Người dùng Google đã liên kết có thể tự đặt lại mật khẩu sau đó
        User user = linkGoogle(account(Role.CUSTOMER, "GOOGLE"), false);

        assertThat(user.getPassword()).isEqualTo("hash");
        assertThat(user.getRefreshToken()).isEqualTo("refresh");
    }

    private static User account(Role role, String provider) {
        return User.builder().username("u").email(EMAIL).password("hash").refreshToken("refresh")
                .role(role).provider(provider).build();
    }

    private static User linkGoogle(User existing, boolean requireVerification) {
        UserRepository users = mock(UserRepository.class);
        when(users.findByEmail(EMAIL)).thenReturn(Optional.of(existing));
        try (var context = new AnnotationConfigApplicationContext()) {
            context.getEnvironment().getPropertySources().addFirst(new MapPropertySource("test",
                    Map.of("app.auth.require-email-verification", String.valueOf(requireVerification))));
            context.registerBean(UserRepository.class, () -> users);
            context.registerBean(BranchRepository.class, () -> mock(BranchRepository.class));
            context.registerBean(UserMapper.class, () -> mock(UserMapper.class));
            context.registerBean(PasswordEncoder.class, () -> mock(PasswordEncoder.class));
            context.registerBean(EmailService.class, () -> mock(EmailService.class));
            context.register(UserService.class);
            context.refresh();
            return context.getBean(UserService.class).getOrCreateUserFromGoogle(EMAIL, "Chủ email");
        }
    }
}
