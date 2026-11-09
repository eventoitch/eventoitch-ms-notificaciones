package itch.lopez.notificaciones.dto;

import lombok.*;
import jakarta.validation.constraints.*;

@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
public class NotificacionDto {
    private Long id;
    private Long idUsuario;
    private String titulo;
    private String mensaje;
    private Long idTipo;
    private String tipo;
    private Boolean requiereCorreo;
    private String correoDestino;
    private java.time.LocalDateTime fechaEnvio;
    private Boolean leido;
    private Integer estatus;
}
