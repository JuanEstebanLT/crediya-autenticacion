package co.com.crediya.jpa;

import co.com.crediya.model.user.DuplicateEmailException;
import co.com.crediya.model.user.User;
import org.hibernate.exception.ConstraintViolationException;
import org.junit.jupiter.api.Test;
import org.springframework.dao.DataIntegrityViolationException;

import java.math.BigDecimal;
import java.sql.SQLException;
import java.time.LocalDate;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertSame;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.doThrow;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.when;

class JPARepositoryAdapterTest {
    private final JPARepository repository = mock(JPARepository.class);
    private final JPARepositoryAdapter adapter = new JPARepositoryAdapter(repository);

    @Test
    void returnsAllPersistedFieldsFromTheRepository() {
        User input = User.builder().nombres("Ana").apellidos("Pérez").direccion("Calle ficticia")
                .telefono("+573001234567").fechaNacimiento(LocalDate.of(1990, 5, 20))
                .correoElectronico("ana@example.test").salarioBase(BigDecimal.TEN).build();
        when(repository.saveAndFlush(any())).thenAnswer(call -> {
            UserEntity entity = call.getArgument(0);
            return entity;
        });

        User result = adapter.save(input);
        assertEquals(input.getNombres(), result.getNombres());
        assertEquals(input.getApellidos(), result.getApellidos());
        assertEquals(input.getDireccion(), result.getDireccion());
        assertEquals(input.getTelefono(), result.getTelefono());
        assertEquals(input.getFechaNacimiento(), result.getFechaNacimiento());
        assertEquals(input.getCorreoElectronico(), result.getCorreoElectronico());
        assertEquals(input.getSalarioBase(), result.getSalarioBase());
    }

    @Test
    void translatesOnlyDuplicateEmailViolations() {
        for (String name : new String[]{"uk_usuarios_correo", "PUBLIC.UK_USUARIOS_CORREO INDEX PUBLIC.UK_USUARIOS_CORREO_INDEX_2"}) {
            DataIntegrityViolationException original = violation("23505", name);
            doThrow(original).when(repository).saveAndFlush(any());
            assertSame(original, assertThrows(DuplicateEmailException.class, () -> adapter.save(User.builder().build())).getCause());
        }

        for (DataIntegrityViolationException original : new DataIntegrityViolationException[]{
                violation("23514", "uk_usuarios_correo"), violation("23505", null),
                violation("23505", "usuario_pkey"), new DataIntegrityViolationException("fallo sin causa")}) {
            doThrow(original).when(repository).saveAndFlush(any());
            assertSame(original, assertThrows(DataIntegrityViolationException.class, () -> adapter.save(User.builder().build())));
        }
    }

    private DataIntegrityViolationException violation(String sqlState, String constraint) {
        return new DataIntegrityViolationException("integridad",
                new ConstraintViolationException("restricción", new SQLException("fallo", sqlState), constraint));
    }
}
