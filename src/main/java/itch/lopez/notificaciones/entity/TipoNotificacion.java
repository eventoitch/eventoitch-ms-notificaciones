package itch.lopez.notificaciones.entity;

import jakarta.persistence.*;
import lombok.*;

@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Entity
@Table(name = "tipos_notificacion")
public class TipoNotificacion {
    @Id 
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;
    
    @Column(name = "nombre", nullable = false, unique = true, length = 100)
    private String nombre;
    
    @Column(name = "descripcion", length = 255)
    private String descripcion;
    
    @Column(name = "requiere_correo", nullable = false, columnDefinition = "boolean default false")
    private Boolean requiereCorreo = false;
    
    @Column(name = "estatus", nullable = false)
    private Integer estatus = 1;
}
