package itch.lopez.notificaciones.service.impl;

import java.time.LocalDateTime;
import java.util.List;
import lombok.RequiredArgsConstructor;
import org.springframework.beans.factory.ObjectProvider;
import org.springframework.core.env.Environment;
import org.springframework.mail.*;
import org.springframework.mail.javamail.JavaMailSender;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.server.ResponseStatusException;
import static org.springframework.http.HttpStatus.*;
import itch.lopez.notificaciones.dto.*;
import itch.lopez.notificaciones.entity.*;
import itch.lopez.notificaciones.mapper.NotificacionMapper;
import itch.lopez.notificaciones.repository.*;
import itch.lopez.notificaciones.service.NotificacionService;

@Service
@RequiredArgsConstructor
@Transactional
public class NotificacionServiceImpl implements NotificacionService {
    private final NotificacionRepository notificacionRepository;
    private final TipoNotificacionRepository tipoNotificacionRepository;
    private final ObjectProvider<JavaMailSender> correo;
    private final Environment environment;
    private Notificacion activo(Long id) {
        return notificacionRepository.findByIdAndEstatus(id, 1).orElseThrow(() ->
                new ResponseStatusException(NOT_FOUND, "Notificación no encontrada o inactiva"));
    }
    private TipoNotificacion tipoActivo(Long id) {
        return tipoNotificacionRepository.findByIdAndEstatus(id, 1).orElseThrow(() ->
                new ResponseStatusException(NOT_FOUND, "Tipo de notificación no encontrado o inactivo"));
    }
    private void validarCorreo(NotificacionRequestDto r, TipoNotificacion t) {
        if (t.getRequiereCorreo() && (r.getCorreoDestino() == null || r.getCorreoDestino().isBlank()))
            throw new ResponseStatusException(BAD_REQUEST, "Este tipo requiere correoDestino");
    }
    @Override
    public NotificacionDto createNotificacion(NotificacionRequestDto r) {
        TipoNotificacion t = tipoActivo(r.getIdTipo()); validarCorreo(r, t);
        Notificacion n = NotificacionMapper.mapToNotificacion(r, t);
        return NotificacionMapper.mapToNotificacionDto(notificacionRepository.save(n));
    }
    @Transactional(readOnly = true)
    @Override
    public List<NotificacionDto> buscarNotificaciones(Long usuario, Long tipo, Boolean leido, Boolean enviada, Integer estatus) {
        if (estatus == null || (estatus != 0 && estatus != 1))
            throw new ResponseStatusException(BAD_REQUEST, "El estatus debe ser 0 o 1");
        if ((usuario != null && usuario <= 0) || (tipo != null && tipo <= 0))
            throw new ResponseStatusException(BAD_REQUEST, "Los identificadores deben ser positivos");
        return notificacionRepository.buscar(usuario, tipo, leido, enviada, estatus).stream()
                .map(NotificacionMapper::mapToNotificacionDto).toList();
    }
    @Transactional(readOnly = true)
    @Override
    public NotificacionDto getNotificacionById(Long id) { return NotificacionMapper.mapToNotificacionDto(activo(id)); }
    @Override
    public NotificacionDto updateNotificacion(Long id, NotificacionRequestDto r) {
        Notificacion n = activo(id);
        if (n.getFechaEnvio() != null)
            throw new ResponseStatusException(CONFLICT, "Una notificación enviada conserva su contenido; crea una nueva para otro aviso");
        TipoNotificacion t = tipoActivo(r.getIdTipo()); validarCorreo(r, t);
        NotificacionMapper.actualizar(n, r, t);
        return NotificacionMapper.mapToNotificacionDto(notificacionRepository.save(n));
    }
    @Override
    public NotificacionDto enviarNotificacion(Long id) {
        Notificacion n = notificacionRepository.bloquear(id).orElseThrow(() ->
                new ResponseStatusException(NOT_FOUND, "Notificación no encontrada o inactiva"));
        if (n.getFechaEnvio() != null)
            throw new ResponseStatusException(CONFLICT, "La notificación ya fue enviada");
        if (n.getTipo().getEstatus() != 1)
            throw new ResponseStatusException(CONFLICT, "El tipo está inactivo");
        if (n.getTipo().getRequiereCorreo()) {
            if (n.getCorreoDestino() == null || n.getCorreoDestino().isBlank())
                throw new ResponseStatusException(BAD_REQUEST, "Este tipo requiere correoDestino");
            JavaMailSender sender = correo.getIfAvailable();
            String remitente = environment.getProperty("notificaciones.correo.remitente", "");
            if (sender == null || remitente.isBlank())
                throw new ResponseStatusException(SERVICE_UNAVAILABLE, "Configura SMTP y el remitente antes de enviar correos");
            SimpleMailMessage mensaje = new SimpleMailMessage();
            mensaje.setFrom(remitente); mensaje.setTo(n.getCorreoDestino());
            mensaje.setSubject(n.getTitulo()); mensaje.setText(n.getMensaje());
            try { sender.send(mensaje); }
            catch (MailException ex) {
                throw new ResponseStatusException(BAD_GATEWAY, "No se pudo enviar el correo; revisa la configuración SMTP e inténtalo de nuevo");
            }
        }
        // SISTEMA: publicar en la bandeja consultable del usuario. EMAIL: SMTP aceptó el mensaje.
        n.setFechaEnvio(LocalDateTime.now());
        return NotificacionMapper.mapToNotificacionDto(notificacionRepository.saveAndFlush(n));
    }
    @Override
    public NotificacionDto cambiarLecturaNotificacion(Long id, Boolean leido) {
        Notificacion n = activo(id);
        if (n.getFechaEnvio() == null)
            throw new ResponseStatusException(CONFLICT, "Primero debes enviar la notificación");
        n.setLeido(leido);
        return NotificacionMapper.mapToNotificacionDto(notificacionRepository.save(n));
    }
    @Override
    public void deleteNotificacion(Long id) { Notificacion n = activo(id); n.setEstatus(0); notificacionRepository.save(n); }
    @Override
    public NotificacionDto reactivarNotificacion(Long id) {
        Notificacion n = notificacionRepository.findByIdAndEstatus(id, 0).orElseThrow(() ->
                new ResponseStatusException(NOT_FOUND, "No existe una notificación inactiva con ese ID"));
        tipoActivo(n.getTipo().getId()); n.setEstatus(1);
        return NotificacionMapper.mapToNotificacionDto(notificacionRepository.save(n));
    }
}
