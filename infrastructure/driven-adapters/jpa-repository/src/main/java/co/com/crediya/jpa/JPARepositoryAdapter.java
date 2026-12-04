package co.com.crediya.jpa;

import co.com.crediya.model.user.DuplicateEmailException;
import co.com.crediya.model.user.User;
import co.com.crediya.model.user.gateways.UserRepository;
import lombok.RequiredArgsConstructor;
import org.hibernate.exception.ConstraintViolationException;
import org.springframework.dao.DataIntegrityViolationException;
import org.springframework.stereotype.Repository;
import org.springframework.transaction.annotation.Transactional;

import java.util.Locale;

@Repository
@RequiredArgsConstructor
public class JPARepositoryAdapter implements UserRepository {
    private static final String EMAIL_CONSTRAINT = "UK_USUARIOS_CORREO";

    private final JPARepository repository;

    @Override
    @Transactional
    public User save(User user) {
        try {
            return repository.saveAndFlush(new UserEntity(user)).toDomain();
        } catch (DataIntegrityViolationException exception) {
            for (Throwable cause = exception; cause != null; cause = cause.getCause()) {
                if (cause instanceof ConstraintViolationException violation && isEmailConflict(violation)) {
                    throw new DuplicateEmailException(exception);
                }
            }
            throw exception;
        }
    }

    private boolean isEmailConflict(ConstraintViolationException violation) {
        String constraint = violation.getConstraintName();
        return "23505".equals(violation.getSQLState()) && constraint != null
                && (EMAIL_CONSTRAINT.equalsIgnoreCase(constraint)
                || constraint.toUpperCase(Locale.ROOT).startsWith("PUBLIC." + EMAIL_CONSTRAINT + " INDEX "));
    }
}
