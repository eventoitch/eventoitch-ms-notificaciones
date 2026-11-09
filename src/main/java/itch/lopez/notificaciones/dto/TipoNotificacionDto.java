package itch.lopez.notificaciones.dto;

import lombok.*;
import jakarta.validation.constraints.*;

@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
public class TipoNotificacionDto {
    private Long id;
    private String nombre;
    private String descripcion;
    private Boolean requiereCorreo;
    private Integer estatus;
}
