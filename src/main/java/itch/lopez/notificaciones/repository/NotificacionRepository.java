package itch.lopez.notificaciones.repository;

import java.util.*;
import org.springframework.data.jpa.repository.*;
import org.springframework.data.repository.query.Param;
import jakarta.persistence.LockModeType;
import itch.lopez.notificaciones.entity.Notificacion;

public interface NotificacionRepository extends JpaRepository<Notificacion, Long> {
    @EntityGraph(attributePaths = "tipo")
    Optional<Notificacion> findByIdAndEstatus(Long id, Integer estatus);
    boolean existsByTipo_IdAndEstatus(Long idTipo, Integer estatus);
    boolean existsByTipo_IdAndFechaEnvioIsNotNull(Long idTipo);
    @Lock(LockModeType.PESSIMISTIC_WRITE)
    @Query("select n from Notificacion n join fetch n.tipo where n.id=:id and n.estatus=1")
    Optional<Notificacion> bloquear(@Param("id") Long id);
    @Query("""
        select n from Notificacion n join fetch n.tipo
        where n.estatus=:estatus
        and (:usuario is null or n.idUsuario=:usuario)
        and (:tipo is null or n.tipo.id=:tipo)
        and (:leido is null or n.leido=:leido)
        and (:enviada is null or (:enviada=true and n.fechaEnvio is not null)
             or (:enviada=false and n.fechaEnvio is null))
        order by n.id desc
        """)
    List<Notificacion> buscar(@Param("usuario") Long usuario, @Param("tipo") Long tipo,
            @Param("leido") Boolean leido, @Param("enviada") Boolean enviada,
            @Param("estatus") Integer estatus);
}
