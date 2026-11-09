package itch.lopez.notificaciones.repository;

import java.util.*;
import org.springframework.data.jpa.repository.JpaRepository;
import itch.lopez.notificaciones.entity.TipoNotificacion;

public interface TipoNotificacionRepository extends JpaRepository<TipoNotificacion, Long> {
    Optional<TipoNotificacion> findByIdAndEstatus(Long id, Integer estatus);
    Optional<TipoNotificacion> findByNombreIgnoreCase(String nombre);
    List<TipoNotificacion> findByEstatusOrderByIdAsc(Integer estatus);
}
