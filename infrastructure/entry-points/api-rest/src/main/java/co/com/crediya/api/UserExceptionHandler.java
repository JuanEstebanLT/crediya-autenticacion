package co.com.crediya.api;

import co.com.crediya.model.user.DuplicateEmailException;
import co.com.crediya.model.user.InvalidUserException;
import lombok.extern.slf4j.Slf4j;
import org.springframework.http.HttpStatus;
import org.springframework.http.ProblemDetail;
import org.springframework.http.converter.HttpMessageNotReadableException;
import org.springframework.web.ErrorResponse;
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.bind.annotation.RestControllerAdvice;

@Slf4j
@RestControllerAdvice(assignableTypes = UserController.class)
public class UserExceptionHandler {
    @ExceptionHandler(InvalidUserException.class)
    ProblemDetail invalidUser(InvalidUserException exception) {
        log.info("Registro de solicitante rechazado por validación");
        return ProblemDetail.forStatusAndDetail(HttpStatus.BAD_REQUEST, exception.getMessage());
    }

    @ExceptionHandler(HttpMessageNotReadableException.class)
    ProblemDetail invalidBody() {
        log.info("Registro de solicitante rechazado por cuerpo inválido");
        return ProblemDetail.forStatusAndDetail(HttpStatus.BAD_REQUEST, "El cuerpo JSON o el formato de un campo es inválido");
    }

    @ExceptionHandler(DuplicateEmailException.class)
    ProblemDetail duplicateEmail(DuplicateEmailException exception) {
        log.info("Registro de solicitante rechazado por correo duplicado");
        return ProblemDetail.forStatusAndDetail(HttpStatus.CONFLICT, exception.getMessage());
    }

    @ExceptionHandler(Exception.class)
    ProblemDetail unexpected(Exception exception) {
        if (exception instanceof ErrorResponse errorResponse && errorResponse.getStatusCode().is4xxClientError()) {
            return ProblemDetail.forStatusAndDetail(errorResponse.getStatusCode(), "La solicitud no pudo ser procesada");
        }
        log.error("Falló el registro de solicitante tipo={}", exception.getClass().getSimpleName());
        return ProblemDetail.forStatusAndDetail(HttpStatus.INTERNAL_SERVER_ERROR, "No fue posible registrar el solicitante");
    }
}
