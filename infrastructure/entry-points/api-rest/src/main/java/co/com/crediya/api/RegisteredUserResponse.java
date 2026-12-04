package co.com.crediya.api;

import co.com.crediya.model.user.User;
import com.fasterxml.jackson.annotation.JsonProperty;

import java.math.BigDecimal;
import java.time.LocalDate;

record RegisteredUserResponse(
        @JsonProperty("id_usuario") Long idUsuario,
        String nombres,
        String apellidos,
        @JsonProperty("fecha_nacimiento") LocalDate fechaNacimiento,
        String direccion,
        String telefono,
        @JsonProperty("correo_electronico") String correoElectronico,
        @JsonProperty("salario_base") BigDecimal salarioBase
) {
    static RegisteredUserResponse from(User user) {
        return new RegisteredUserResponse(user.getId(), user.getNombres(), user.getApellidos(),
                user.getFechaNacimiento(), user.getDireccion(), user.getTelefono(),
                user.getCorreoElectronico(), user.getSalarioBase());
    }
}
