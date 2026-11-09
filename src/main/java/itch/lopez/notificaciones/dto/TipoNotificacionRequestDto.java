package itch.lopez.notificaciones.dto;

import lombok.*;
import jakarta.validation.constraints.*;

@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
public class TipoNotificacionRequestDto {
    @NotBlank(message="Este campo es obligatorio") @Size(max=100, message="No debe exceder 100 caracteres") private String nombre;
    @Size(max=255, message="No debe exceder 255 caracteres") private String descripcion;
    @NotNull(message="Este campo es obligatorio") private Boolean requiereCorreo;
}
