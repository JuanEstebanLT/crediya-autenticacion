package co.com.crediya.api;

import co.com.crediya.model.user.User;
import co.com.crediya.usecase.user.UserUseCase;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.http.HttpStatus;
import org.springframework.http.MediaType;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.ResponseStatus;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequiredArgsConstructor
@Slf4j
public class UserController {
    private final UserUseCase useCase;

    @PostMapping(path = "/api/v1/usuarios", consumes = MediaType.APPLICATION_JSON_VALUE,
            produces = MediaType.APPLICATION_JSON_VALUE)
    @ResponseStatus(HttpStatus.CREATED)
    public RegisteredUserResponse register(@RequestBody RegisterUserRequest request) {
        log.debug("Inicio de registro de solicitante");
        User user = useCase.register(request.toDomain());
        log.info("Solicitante registrado idUsuario={}", user.getId());
        return RegisteredUserResponse.from(user);
    }
}
