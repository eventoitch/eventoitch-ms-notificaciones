package itch.lopez.notificaciones.mapper;

import itch.lopez.notificaciones.dto.*;
import itch.lopez.notificaciones.entity.*;

public class NotificacionMapper {
    private NotificacionMapper() {}
    public static NotificacionDto mapToNotificacionDto(Notificacion n) {
        return new NotificacionDto(n.getId(), n.getIdUsuario(), n.getTitulo(), n.getMensaje(),
                n.getTipo().getId(), n.getTipo().getNombre(), n.getTipo().getRequiereCorreo(),
                n.getCorreoDestino(), n.getFechaEnvio(), n.getLeido(), n.getEstatus());
    }
    public static Notificacion mapToNotificacion(NotificacionRequestDto request, TipoNotificacion tipo) {
        Notificacion entidad = new Notificacion();
        actualizar(entidad, request, tipo);
        return entidad;
    }
    public static void actualizar(Notificacion n, NotificacionRequestDto r, TipoNotificacion t) {
        n.setIdUsuario(r.getIdUsuario()); n.setTitulo(r.getTitulo().trim());
        n.setMensaje(r.getMensaje().trim()); n.setTipo(t);
        n.setCorreoDestino(r.getCorreoDestino() == null || r.getCorreoDestino().isBlank()
                ? null : r.getCorreoDestino().trim());
    }
}
