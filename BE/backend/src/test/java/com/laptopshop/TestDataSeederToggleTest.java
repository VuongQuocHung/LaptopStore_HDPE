package com.laptopshop;

import com.laptopshop.config.TestDataSeeder;
import com.laptopshop.repository.*;
import org.junit.jupiter.api.Test;
import org.springframework.boot.test.context.runner.ApplicationContextRunner;
import org.springframework.core.env.StandardEnvironment;
import org.springframework.core.io.support.ResourcePropertySource;
import org.springframework.security.crypto.password.PasswordEncoder;

import java.io.IOException;

import static org.assertj.core.api.Assertions.assertThat;
import static org.mockito.Mockito.mock;

/** Dữ liệu test (có tài khoản mật khẩu yếu) chỉ được seed khi bật cờ rõ ràng. */
class TestDataSeederToggleTest {

    private final ApplicationContextRunner runner = new ApplicationContextRunner()
            .withBean(BranchRepository.class, () -> mock(BranchRepository.class))
            .withBean(UserRepository.class, () -> mock(UserRepository.class))
            .withBean(VoucherRepository.class, () -> mock(VoucherRepository.class))
            .withBean(OrderRepository.class, () -> mock(OrderRepository.class))
            .withBean(OrderItemRepository.class, () -> mock(OrderItemRepository.class))
            .withBean(ProductRepository.class, () -> mock(ProductRepository.class))
            .withBean(ProductVariantRepository.class, () -> mock(ProductVariantRepository.class))
            .withBean(ReviewRepository.class, () -> mock(ReviewRepository.class))
            .withBean(PasswordEncoder.class, () -> mock(PasswordEncoder.class))
            .withUserConfiguration(TestDataSeeder.class);

    @Test
    void seederIsAbsentByDefault() {
        runner.run(context -> assertThat(context).doesNotHaveBean(TestDataSeeder.class));
    }

    @Test
    void seederIsPresentWhenEnabled() {
        runner.withPropertyValues("app.seed.enabled=true")
                .run(context -> assertThat(context).hasSingleBean(TestDataSeeder.class));
    }

    @Test
    void applicationPropertiesDisableSeedingUnlessVariableIsSet() throws IOException {
        var environment = new StandardEnvironment();
        environment.getPropertySources().addLast(new ResourcePropertySource("classpath:application.properties"));

        assertThat(environment.getProperty("app.seed.enabled"))
                .isEqualTo(System.getenv().getOrDefault("APP_SEED_ENABLED", "false"));
    }
}
