package co.com.crediya.jpa;

import co.com.crediya.model.user.User;
import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.Table;
import lombok.AccessLevel;
import lombok.NoArgsConstructor;

import java.math.BigDecimal;
import java.time.LocalDate;

@Entity
@Table(name = "usuario")
@NoArgsConstructor(access = AccessLevel.PROTECTED)
public class UserEntity {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    @Column(name = "id_usuario")
    private Long id;

    @Column(name = "nombre", nullable = false, length = 100)
    private String nombres;

    @Column(name = "apellido", nullable = false, length = 100)
    private String apellidos;

    @Column(name = "fecha_nacimiento")
    private LocalDate fechaNacimiento;

    @Column(length = 255)
    private String direccion;

    @Column(length = 30)
    private String telefono;

    @Column(name = "email", nullable = false, length = 254)
    private String correoElectronico;

    @Column(name = "salario_base", nullable = false, columnDefinition = "numeric")
    private BigDecimal salarioBase;

    UserEntity(User user) {
        nombres = user.getNombres();
        apellidos = user.getApellidos();
        fechaNacimiento = user.getFechaNacimiento();
        direccion = user.getDireccion();
        telefono = user.getTelefono();
        correoElectronico = user.getCorreoElectronico();
        salarioBase = user.getSalarioBase();
    }

    User toDomain() {
        return User.builder()
                .id(id)
                .nombres(nombres)
                .apellidos(apellidos)
                .fechaNacimiento(fechaNacimiento)
                .direccion(direccion)
                .telefono(telefono)
                .correoElectronico(correoElectronico)
                .salarioBase(salarioBase)
                .build();
    }
}
