package co.com.crediya.usecase.user;

import co.com.crediya.model.user.InvalidUserException;
import co.com.crediya.model.user.User;
import org.junit.jupiter.api.Test;

import java.math.BigDecimal;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNull;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.fail;

class UserUseCaseTest {
    @Test
    void normalizesFieldsBeforeRegistering() {
        User result = new UserUseCase(user -> user).register(validUser()
                .id(5L).nombres(" Ana ").correoElectronico(" ANA@EXAMPLE.COM ").build());

        assertNull(result.getId());
        assertEquals("Ana", result.getNombres());
        assertEquals("ana@example.com", result.getCorreoElectronico());
    }

    @Test
    void rejectsInvalidValuesBeforePersisting() {
        UserUseCase useCase = new UserUseCase(user -> fail("No debe persistir datos inválidos"));

        assertThrows(InvalidUserException.class, () -> useCase.register(validUser().nombres(" ").build()));
        assertThrows(InvalidUserException.class, () -> useCase.register(validUser().apellidos(null).build()));
        assertThrows(InvalidUserException.class, () -> useCase.register(validUser().correoElectronico("a@").build()));
        assertThrows(InvalidUserException.class, () -> useCase.register(validUser().salarioBase(null).build()));
        assertThrows(InvalidUserException.class, () -> useCase.register(validUser().salarioBase(new BigDecimal("-0.01")).build()));
        assertThrows(InvalidUserException.class, () -> useCase.register(validUser().salarioBase(new BigDecimal("15000000.01")).build()));
    }

    @Test
    void acceptsSalaryBoundaries() {
        UserUseCase useCase = new UserUseCase(user -> user);
        assertEquals(BigDecimal.ZERO, useCase.register(validUser().salarioBase(BigDecimal.ZERO).build()).getSalarioBase());
        BigDecimal limit = new BigDecimal("15000000");
        assertEquals(limit, useCase.register(validUser().salarioBase(limit).build()).getSalarioBase());
    }

    @Test
    void rejectsNullEmptyAndWhitespaceInRequiredText() {
        UserUseCase useCase = new UserUseCase(user -> fail("No debe persistir datos inválidos"));
        for (String value : new String[]{null, "", "   "}) {
            assertThrows(InvalidUserException.class, () -> useCase.register(validUser().nombres(value).build()));
            assertThrows(InvalidUserException.class, () -> useCase.register(validUser().apellidos(value).build()));
            assertThrows(InvalidUserException.class, () -> useCase.register(validUser().correoElectronico(value).build()));
        }
    }

    @Test
    void checksOptionalFieldLengthsAndLocalPartLength() {
        UserUseCase useCase = new UserUseCase(user -> user);
        User result = useCase.register(validUser().direccion("  " + "a".repeat(255) + "  ")
                .telefono(" 123 ").build());
        assertEquals("a".repeat(255), result.getDireccion());
        assertEquals("123", result.getTelefono());
        assertThrows(InvalidUserException.class,
                () -> useCase.register(validUser().direccion("a".repeat(256)).build()));
        assertThrows(InvalidUserException.class,
                () -> useCase.register(validUser().correoElectronico("a".repeat(65) + "@example.test").build()));
    }

    private User.UserBuilder validUser() {
        return User.builder().nombres("Ana").apellidos("Pérez")
                .correoElectronico("ana@example.com").salarioBase(BigDecimal.TEN);
    }
}
