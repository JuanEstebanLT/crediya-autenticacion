package co.com.crediya.api;

import co.com.crediya.model.user.DuplicateEmailException;
import co.com.crediya.model.user.InvalidUserException;
import co.com.crediya.model.user.User;
import co.com.crediya.usecase.user.UserUseCase;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.http.MediaType;
import org.springframework.test.web.servlet.client.RestTestClient;

import java.math.BigDecimal;
import java.time.LocalDate;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.verifyNoInteractions;
import static org.mockito.Mockito.when;

class UserControllerTest {
    private static final String REQUEST = """
            {"nombres":"Ana","apellidos":"Pérez","fecha_nacimiento":"1990-05-20",
             "direccion":"Calle ficticia 1","telefono":"+573001234567",
             "correo_electronico":"ana@example.test","salario_base":%s}
            """;

    private UserUseCase useCase;
    private RestTestClient client;

    @BeforeEach
    void setUp() {
        useCase = mock(UserUseCase.class);
        client = RestTestClient.bindToController(new UserController(useCase))
                .configureServer(server -> server.setControllerAdvice(new UserExceptionHandler())).build();
    }

    @Test
    void mapsRequestAndResponseWithoutLosingDecimalPrecision() {
        String salary = "1500000.1234567890123456789";
        when(useCase.register(any())).thenAnswer(call -> {
            User user = call.getArgument(0);
            assertEquals("Ana", user.getNombres());
            assertEquals("Pérez", user.getApellidos());
            assertEquals(LocalDate.of(1990, 5, 20), user.getFechaNacimiento());
            assertEquals("Calle ficticia 1", user.getDireccion());
            assertEquals("+573001234567", user.getTelefono());
            assertEquals("ana@example.test", user.getCorreoElectronico());
            assertEquals(new BigDecimal(salary), user.getSalarioBase());
            return user.toBuilder().id(17L).build();
        });
        post(REQUEST.formatted(salary)).expectStatus().isCreated().expectBody()
                .jsonPath("$.id_usuario").isEqualTo(17)
                .jsonPath("$.nombres").isEqualTo("Ana")
                .jsonPath("$.apellidos").isEqualTo("Pérez")
                .jsonPath("$.correo_electronico").isEqualTo("ana@example.test")
                .jsonPath("$.telefono").isEqualTo("+573001234567")
                .jsonPath("$.direccion").isEqualTo("Calle ficticia 1")
                .jsonPath("$.fecha_nacimiento").isEqualTo("1990-05-20");
    }

    @Test
    void malformedBodyAndStringSalaryNeverReachTheUseCase() {
        for (String body : new String[]{"{", REQUEST.formatted("\"0\"")}) {
            post(body).expectStatus().isBadRequest().expectBody()
                    .jsonPath("$.detail").isEqualTo("El cuerpo JSON o el formato de un campo es inválido");
        }
        verifyNoInteractions(useCase);
    }

    @Test
    void returnsSanitizedErrorsFromTheUseCase() {
        when(useCase.register(any()))
                .thenThrow(new InvalidUserException("El campo nombres es obligatorio"))
                .thenThrow(new DuplicateEmailException(new RuntimeException("dato privado")))
                .thenThrow(new IllegalStateException("dato privado"));
        post(REQUEST.formatted("0")).expectStatus().isBadRequest().expectBody()
                .jsonPath("$.detail").isEqualTo("El campo nombres es obligatorio");
        post(REQUEST.formatted("0")).expectStatus().isEqualTo(409).expectBody()
                .jsonPath("$.detail").isEqualTo("El correo electrónico ya está registrado");
        post(REQUEST.formatted("0")).expectStatus().is5xxServerError().expectBody()
                .jsonPath("$.status").isEqualTo(500)
                .jsonPath("$.detail").isEqualTo("No fue posible registrar el solicitante");
    }

    private RestTestClient.ResponseSpec post(String body) {
        return client.post().uri("/api/v1/usuarios").contentType(MediaType.APPLICATION_JSON).body(body).exchange();
    }
}
