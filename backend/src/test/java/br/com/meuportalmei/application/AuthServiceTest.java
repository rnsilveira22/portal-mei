package br.com.meuportalmei.application;

import br.com.meuportalmei.api.auth.dto.LoginRequest;
import br.com.meuportalmei.api.auth.dto.RegisterRequest;
import br.com.meuportalmei.shared.exception.ApiException;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.test.context.ActiveProfiles;
import org.springframework.transaction.annotation.Transactional;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;

@SpringBootTest
@ActiveProfiles("test")
@Transactional
class AuthServiceTest {

    @Autowired
    private AuthService authService;

    @Test
    void register_createsAccountAndReturnsToken() {
        var response = authService.register(new RegisterRequest("Ana MEI", "ana@example.com", "senha12345"));

        assertThat(response.accessToken()).isNotBlank();
        assertThat(response.tokenType()).isEqualTo("Bearer");
        assertThat(response.userId()).isNotNull();
        assertThat(response.meiId()).isNotNull();
    }

    @Test
    void register_duplicateEmail_throwsConflict() {
        authService.register(new RegisterRequest("Ana", "dup@example.com", "senha12345"));

        assertThatThrownBy(() ->
                authService.register(new RegisterRequest("Outra", "dup@example.com", "senha12345"))
        )
                .isInstanceOf(ApiException.class)
                .hasMessageContaining("E-mail já cadastrado");
    }

    @Test
    void login_validCredentials_returnsToken() {
        authService.register(new RegisterRequest("Carlos", "carlos@example.com", "senha12345"));

        var response = authService.login(new LoginRequest("carlos@example.com", "senha12345"));

        assertThat(response.accessToken()).isNotBlank();
        assertThat(response.meiId()).isNotNull();
    }

    @Test
    void login_invalidPassword_throwsUnauthorized() {
        authService.register(new RegisterRequest("Carlos", "carlos2@example.com", "senha12345"));

        assertThatThrownBy(() ->
                authService.login(new LoginRequest("carlos2@example.com", "errada"))
        )
                .isInstanceOf(ApiException.class)
                .extracting("status").asString().contains("UNAUTHORIZED");
    }
}
