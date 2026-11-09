package itch.lopez.notificaciones.service;

import java.util.List;
import itch.lopez.notificaciones.dto.*;

public interface TipoNotificacionService {
    TipoNotificacionDto createTipoNotificacion(TipoNotificacionRequestDto request);
    List<TipoNotificacionDto> getAllTipoNotificacion(Integer estatus);
    TipoNotificacionDto getTipoNotificacionById(Long id);
    TipoNotificacionDto updateTipoNotificacion(Long id, TipoNotificacionRequestDto request);
    void deleteTipoNotificacion(Long id);
}
