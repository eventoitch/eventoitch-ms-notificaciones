package itch.lopez.notificaciones.service;

import java.util.List;
import itch.lopez.notificaciones.dto.*;

public interface NotificacionService {
    NotificacionDto createNotificacion(NotificacionRequestDto request);
    List<NotificacionDto> buscarNotificaciones(Long idUsuario, Long idTipo, Boolean leido, Boolean enviada, Integer estatus);
    NotificacionDto getNotificacionById(Long id);
    NotificacionDto updateNotificacion(Long id, NotificacionRequestDto request);
    NotificacionDto enviarNotificacion(Long id);
    NotificacionDto cambiarLecturaNotificacion(Long id, Boolean leido);
    NotificacionDto reactivarNotificacion(Long id);
    void deleteNotificacion(Long id);
}
