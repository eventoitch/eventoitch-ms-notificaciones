package itch.lopez.notificaciones.mapper;

import itch.lopez.notificaciones.dto.*;
import itch.lopez.notificaciones.entity.*;

public class TipoNotificacionMapper {
    private TipoNotificacionMapper() {}
    public static TipoNotificacionDto mapToTipoNotificacionDto(TipoNotificacion t) {
        return new TipoNotificacionDto(t.getId(), t.getNombre(), t.getDescripcion(), t.getRequiereCorreo(), t.getEstatus());
    }
    public static TipoNotificacion mapToTipoNotificacion(TipoNotificacionRequestDto request) {
        TipoNotificacion entidad = new TipoNotificacion();
        actualizar(entidad, request);
        return entidad;
    }
    public static void actualizar(TipoNotificacion t, TipoNotificacionRequestDto r) {
        t.setNombre(r.getNombre().trim());
        t.setDescripcion(r.getDescripcion() == null ? "" : r.getDescripcion().trim());
        t.setRequiereCorreo(r.getRequiereCorreo());
    }
}
