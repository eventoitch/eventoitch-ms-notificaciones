package itch.lopez.notificaciones.service.impl;

import java.util.List;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.server.ResponseStatusException;
import static org.springframework.http.HttpStatus.*;
import itch.lopez.notificaciones.dto.*;
import itch.lopez.notificaciones.entity.*;
import itch.lopez.notificaciones.mapper.TipoNotificacionMapper;
import itch.lopez.notificaciones.repository.*;
import itch.lopez.notificaciones.service.TipoNotificacionService;

@Service
@RequiredArgsConstructor
@Transactional
public class TipoNotificacionServiceImpl implements TipoNotificacionService {
    private final TipoNotificacionRepository tipoNotificacionRepository;
    private final NotificacionRepository notificaciones;
    private TipoNotificacion activo(Long id) {
        return tipoNotificacionRepository.findByIdAndEstatus(id, 1).orElseThrow(() ->
                new ResponseStatusException(NOT_FOUND, "Tipo de notificación no encontrado o inactivo"));
    }
    @Override
    public TipoNotificacionDto createTipoNotificacion(TipoNotificacionRequestDto r) {
        TipoNotificacion t = tipoNotificacionRepository.findByNombreIgnoreCase(r.getNombre().trim()).orElse(null);
        if (t != null && t.getEstatus() == 1)
            throw new ResponseStatusException(CONFLICT, "Ya existe un tipo con ese nombre");
        if (t == null) t = new TipoNotificacion();
        validarCambioCanal(t, r);
        TipoNotificacionMapper.actualizar(t, r); t.setEstatus(1);
        return TipoNotificacionMapper.mapToTipoNotificacionDto(tipoNotificacionRepository.save(t));
    }
    @Transactional(readOnly = true)
    @Override
    public List<TipoNotificacionDto> getAllTipoNotificacion(Integer estatus) {
        if (estatus == null || (estatus != 0 && estatus != 1))
            throw new ResponseStatusException(BAD_REQUEST, "El estatus debe ser 0 o 1");
        return tipoNotificacionRepository.findByEstatusOrderByIdAsc(estatus).stream()
                .map(TipoNotificacionMapper::mapToTipoNotificacionDto).toList();
    }
    @Transactional(readOnly = true)
    @Override
    public TipoNotificacionDto getTipoNotificacionById(Long id) {
        return TipoNotificacionMapper.mapToTipoNotificacionDto(activo(id));
    }
    @Override
    public TipoNotificacionDto updateTipoNotificacion(Long id, TipoNotificacionRequestDto r) {
        TipoNotificacion t = activo(id);
        tipoNotificacionRepository.findByNombreIgnoreCase(r.getNombre().trim()).filter(x -> !x.getId().equals(id))
                .ifPresent(x -> { throw new ResponseStatusException(CONFLICT, "Ya existe un tipo con ese nombre"); });
        validarCambioCanal(t, r);
        TipoNotificacionMapper.actualizar(t, r);
        return TipoNotificacionMapper.mapToTipoNotificacionDto(tipoNotificacionRepository.save(t));
    }
    private void validarCambioCanal(TipoNotificacion t, TipoNotificacionRequestDto r) {
        if (t.getId() != null && !t.getRequiereCorreo().equals(r.getRequiereCorreo())
                && (notificaciones.existsByTipo_IdAndEstatus(t.getId(), 1)
                    || notificaciones.existsByTipo_IdAndFechaEnvioIsNotNull(t.getId())))
            throw new ResponseStatusException(CONFLICT, "No puedes cambiar el canal de un tipo con notificaciones activas o enviadas");
    }
    @Override
    public void deleteTipoNotificacion(Long id) {
        TipoNotificacion t = activo(id);
        if (notificaciones.existsByTipo_IdAndEstatus(id, 1))
            throw new ResponseStatusException(CONFLICT, "El tipo está asociado a notificaciones activas");
        t.setEstatus(0); tipoNotificacionRepository.save(t);
    }
}
