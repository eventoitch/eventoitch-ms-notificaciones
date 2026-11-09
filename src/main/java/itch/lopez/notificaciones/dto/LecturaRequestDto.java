package itch.lopez.notificaciones.dto;

import lombok.*;
import jakarta.validation.constraints.*;

@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
public class LecturaRequestDto {
    @NotNull(message="Este campo es obligatorio") private Boolean leido;
}
