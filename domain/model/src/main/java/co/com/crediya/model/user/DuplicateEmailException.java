package co.com.crediya.model.user;

public class DuplicateEmailException extends RuntimeException {
    public DuplicateEmailException(Throwable cause) {
        super("El correo electrónico ya está registrado", cause);
    }
}
