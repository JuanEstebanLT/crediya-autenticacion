package co.com.crediya;

import co.com.crediya.model.user.DuplicateEmailException;
import co.com.crediya.model.user.User;
import co.com.crediya.usecase.user.UserUseCase;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.springframework.boot.test.system.CapturedOutput;
import org.springframework.boot.test.system.OutputCaptureExtension;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.http.MediaType;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.test.web.servlet.client.RestTestClient;
import org.springframework.transaction.PlatformTransactionManager;
import org.springframework.transaction.support.TransactionTemplate;
import org.springframework.web.context.WebApplicationContext;

import java.math.BigDecimal;
import java.util.UUID;
import java.util.concurrent.CountDownLatch;
import java.util.concurrent.Executors;
import java.util.concurrent.TimeUnit;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;

@SpringBootTest(properties = "logging.level.co.com.crediya.api=INFO")
@ExtendWith(OutputCaptureExtension.class)
class UserRegistrationIntegrationTest {
    @Autowired
    private WebApplicationContext context;

    @Autowired
    private JdbcTemplate jdbc;

    @Autowired
    private UserUseCase useCase;

    @Autowired
    private PlatformTransactionManager transactionManager;

    private RestTestClient client;

    @BeforeEach
    void setUp() {
        client = RestTestClient.bindToApplicationContext(context).build();
    }

    @Test
    void createsUserInDatabaseAndRejectsDuplicateEmail(CapturedOutput output) {
        String email = UUID.randomUUID() + "@example.com";
        String body = """
                {"nombres":"Ana","apellidos":"Pérez","fecha_nacimiento":"1990-05-20",
                 "direccion":"Calle 1","telefono":"+573001234567","correo_electronico":"%s","salario_base":1500000.1234567890123456789}
                """;

        post(body.formatted(email)).expectStatus().isCreated()
                .expectBody().jsonPath("$.id_usuario").isNumber()
                .jsonPath("$.fecha_nacimiento").isEqualTo("1990-05-20")
                .jsonPath("$.correo_electronico").isEqualTo(email);

        BigDecimal storedSalary = jdbc.queryForObject(
                "SELECT salario_base FROM usuario WHERE email = ?", BigDecimal.class, email);
        assertEquals(0, new BigDecimal("1500000.1234567890123456789").compareTo(storedSalary), "Salario guardado: " + storedSalary);

        assertEquals("Calle 1", jdbc.queryForObject(
                "SELECT direccion FROM usuario WHERE email = ?", String.class, email));

        post(body.formatted(email.toUpperCase(java.util.Locale.ROOT))).expectStatus().isEqualTo(409)
                .expectBody().jsonPath("$.detail").isEqualTo("El correo electrónico ya está registrado");
        assertEquals(1, countByEmail(email));
        assertTrue(output.getAll().contains("Registro de solicitante rechazado por correo duplicado"));
        for (String sensitiveValue : new String[]{email, "+573001234567", "1500000.1234567890123456789"}) {
            assertFalse(output.getAll().contains(sensitiveValue), "Los logs incluyeron datos de la solicitud");
        }
    }

    @Test
    void validatesInputAndHandlesMalformedJson() {
        post("{}").expectStatus().isBadRequest()
                .expectBody().jsonPath("$.detail").isEqualTo("El campo nombres es obligatorio");
        post("{").expectStatus().isBadRequest();
        post("""
                {"nombres":"Ana","apellidos":"Pérez","correo_electronico":"ana@example.com","salario_base":"12"}
                """).expectStatus().isBadRequest();
        post("""
                {"nombres":"Ana","apellidos":"Pérez","correo_electronico":"ana@example.com",
                 "fecha_nacimiento":"2020-99-99","salario_base":12}
                """).expectStatus().isBadRequest();
    }

    @Test
    void rollsBackRegistrationWhenSurroundingTransactionRollsBack() {
        String email = UUID.randomUUID() + "@example.com";
        new TransactionTemplate(transactionManager).executeWithoutResult(transaction -> {
            useCase.register(User.builder().nombres("Ana").apellidos("Pérez")
                    .correoElectronico(email).salarioBase(BigDecimal.ZERO).build());
            assertEquals(1, countByEmail(email));
            transaction.setRollbackOnly();
        });
        assertEquals(0, countByEmail(email));
    }

    @Test
    void concurrentRegistrationsPersistOnlyOneRow() throws Exception {
        String email = UUID.randomUUID() + "@example.com";
        User user = User.builder().nombres("Ana").apellidos("Pérez")
                .correoElectronico(email).salarioBase(BigDecimal.ZERO).build();
        var ready = new CountDownLatch(2);
        var start = new CountDownLatch(1);
        var workers = Executors.newFixedThreadPool(2);
        try {
            var first = workers.submit(() -> registerConcurrently(user, ready, start));
            var second = workers.submit(() -> registerConcurrently(user, ready, start));
            assertTrue(ready.await(5, TimeUnit.SECONDS));
            start.countDown();
            assertTrue(first.get(15, TimeUnit.SECONDS) != second.get(15, TimeUnit.SECONDS),
                    "Solo una de las dos transacciones debe confirmar");
            assertEquals(1, countByEmail(email));
        } finally {
            workers.shutdownNow();
        }
    }

    private boolean registerConcurrently(User user, CountDownLatch ready, CountDownLatch start)
            throws InterruptedException {
        ready.countDown();
        if (!start.await(5, TimeUnit.SECONDS)) {
            throw new IllegalStateException("No inició la prueba concurrente");
        }
        try {
            useCase.register(user);
            return true;
        } catch (DuplicateEmailException expected) {
            return false;
        }
    }

    private RestTestClient.ResponseSpec post(String body) {
        return client.post().uri("/api/v1/usuarios")
                .contentType(MediaType.APPLICATION_JSON)
                .body(body).exchange();
    }

    private int countByEmail(String email) {
        return jdbc.queryForObject("SELECT COUNT(*) FROM usuario WHERE email = ?", Integer.class, email);
    }
}
