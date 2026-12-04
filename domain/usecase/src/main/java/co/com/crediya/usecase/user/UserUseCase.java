package co.com.crediya.usecase.user;

import co.com.crediya.model.user.InvalidUserException;
import co.com.crediya.model.user.User;
import co.com.crediya.model.user.gateways.UserRepository;
import lombok.RequiredArgsConstructor;

import java.math.BigDecimal;
import java.util.Locale;
import java.util.regex.Pattern;

@RequiredArgsConstructor
public class UserUseCase {
    private static final BigDecimal MAX_SALARY = new BigDecimal("15000000");
    private static final Pattern EMAIL = Pattern.compile(
            "[a-z0-9!#$%&'*+/=?^_`{|}~-]+(?:\\.[a-z0-9!#$%&'*+/=?^_`{|}~-]+)*"
            + "@[a-z0-9](?:[a-z0-9-]*[a-z0-9])?(?:\\.[a-z0-9](?:[a-z0-9-]*[a-z0-9])?)+");

    private final UserRepository repository;

    public User register(User user) {
        String nombres = requiredText(user.getNombres(), "nombres", 100);
        String apellidos = requiredText(user.getApellidos(), "apellidos", 100);
        String correo = requiredText(user.getCorreoElectronico(), "correo_electronico", 254)
                .toLowerCase(Locale.ROOT);
        if (!EMAIL.matcher(correo).matches() || correo.indexOf('@') > 64) {
            throw new InvalidUserException("correo_electronico debe tener un formato de correo válido");
        }

        BigDecimal salario = user.getSalarioBase();
        if (salario == null || salario.signum() < 0 || salario.compareTo(MAX_SALARY) > 0) {
            throw new InvalidUserException("salario_base debe ser numérico y estar entre 0 y 15000000");
        }

        return repository.save(user.toBuilder()
                .id(null)
                .nombres(nombres)
                .apellidos(apellidos)
                .direccion(optionalText(user.getDireccion(), "direccion", 255))
                .telefono(optionalText(user.getTelefono(), "telefono", 30))
                .correoElectronico(correo)
                .build());
    }

    private static String requiredText(String value, String field, int maxLength) {
        String text = optionalText(value, field, maxLength);
        if (text == null || text.isEmpty()) {
            throw new InvalidUserException("El campo " + field + " es obligatorio");
        }
        return text;
    }

    private static String optionalText(String value, String field, int maxLength) {
        if (value == null) {
            return null;
        }
        String text = value.strip();
        if (text.length() > maxLength) {
            throw new InvalidUserException("El campo " + field + " excede " + maxLength + " caracteres");
        }
        return text;
    }
}
