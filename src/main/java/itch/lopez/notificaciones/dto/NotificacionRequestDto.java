package itch.lopez.notificaciones.dto;

import lombok.*;
import jakarta.validation.constraints.*;

@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
public class NotificacionRequestDto {
    @NotNull(message="Este campo es obligatorio") @Positive(message="El identificador debe ser mayor que cero") private Long idUsuario;
    @NotBlank(message="Este campo es obligatorio") @Size(max=150, message="No debe exceder 150 caracteres") private String titulo;
    @NotBlank(message="Este campo es obligatorio") @Size(max=10000, message="No debe exceder 10000 caracteres") private String mensaje;
    @NotNull(message="Este campo es obligatorio") @Positive(message="El identificador debe ser mayor que cero") private Long idTipo;
    @Email(message="El correo electrónico no es válido") @Size(max=254, message="No debe exceder 254 caracteres") private String correoDestino;
}
