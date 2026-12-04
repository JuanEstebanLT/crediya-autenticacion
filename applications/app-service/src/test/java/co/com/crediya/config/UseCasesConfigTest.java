package co.com.crediya.config;

import co.com.crediya.model.user.gateways.UserRepository;
import co.com.crediya.usecase.user.UserUseCase;
import org.junit.jupiter.api.Test;
import org.springframework.context.annotation.AnnotationConfigApplicationContext;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

import static org.junit.jupiter.api.Assertions.assertNotNull;

class UseCasesConfigTest {
    @Test
    void discoversUserUseCaseAndInjectsItsGateway() {
        try (var context = new AnnotationConfigApplicationContext(UseCasesConfig.class, TestConfig.class)) {
            assertNotNull(context.getBean(UserUseCase.class));
        }
    }

    @Configuration
    static class TestConfig {
        @Bean
        UserRepository userRepository() {
            return user -> user;
        }
    }
}
