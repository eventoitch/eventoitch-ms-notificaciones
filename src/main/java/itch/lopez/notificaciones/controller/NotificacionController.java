package itch.lopez.notificaciones.controller;

import java.util.*;
import jakarta.validation.Valid;
import lombok.AllArgsConstructor;
import org.springframework.http.*;
import org.springframework.security.access.AccessDeniedException;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.security.oauth2.jwt.Jwt;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.bind.MethodArgumentNotValidException;
import org.springframework.web.method.annotation.MethodArgumentTypeMismatchException;
import org.springframework.http.converter.HttpMessageNotReadableException;
import org.springframework.dao.DataIntegrityViolationException;
import org.springframework.web.server.ResponseStatusException;
import itch.lopez.notificaciones.dto.*;
import itch.lopez.notificaciones.service.*;

@RestController
@RequestMapping("/api/notificaciones")
@AllArgsConstructor
public class NotificacionController {
    private NotificacionService notificacionService;
    @PostMapping
    public ResponseEntity<?> createNotificacion(@Valid @RequestBody NotificacionRequestDto r) {
        return ResponseEntity.status(201).body(notificacionService.createNotificacion(r));
    }
    @GetMapping
    public ResponseEntity<?> buscarNotificaciones(
            @RequestParam(value="idUsuario", required=false) Long usuario,
            @RequestParam(value="idTipo", required=false) Long tipo,
            @RequestParam(value="leido", required=false) Boolean leido,
            @RequestParam(value="enviada", required=false) Boolean enviada,
            @RequestParam(value="estatus", defaultValue="1") Integer estatus,
            @AuthenticationPrincipal Jwt jwt) {
        exigirPropietarioOPersonal(usuario, jwt);
        return lista(notificacionService.buscarNotificaciones(usuario, tipo, leido, enviada, estatus));
    }
    @GetMapping("/usuario/{idUsuario}")
    public ResponseEntity<?> porUsuario(@PathVariable("idUsuario") Long usuario, @AuthenticationPrincipal Jwt jwt) {
        exigirPropietarioOPersonal(usuario, jwt);
        // La bandeja solo contiene notificaciones enviadas/publicadas.
        return lista(notificacionService.buscarNotificaciones(usuario, null, null, true, 1));
    }
    @GetMapping("/usuario/{idUsuario}/no-leidas")
    public ResponseEntity<?> noLeidas(@PathVariable("idUsuario") Long usuario, @AuthenticationPrincipal Jwt jwt) {
        exigirPropietarioOPersonal(usuario, jwt);
        return lista(notificacionService.buscarNotificaciones(usuario, null, false, true, 1));
    }
    @GetMapping("/estatus/{estatus}")
    public ResponseEntity<?> porEstatus(@PathVariable("estatus") Integer estatus) {
        return lista(notificacionService.buscarNotificaciones(null, null, null, null, estatus));
    }
    @GetMapping("/{id}")
    public ResponseEntity<?> getNotificacionById(@PathVariable("id") Long id, @AuthenticationPrincipal Jwt jwt) {
        NotificacionDto notificacion = notificacionService.getNotificacionById(id);
        exigirPropietarioOPersonal(notificacion.getIdUsuario(), jwt);
        return ResponseEntity.ok(notificacion);
    }
    @PutMapping("/{id}")
    public ResponseEntity<?> updateNotificacion(@PathVariable("id") Long id, @Valid @RequestBody NotificacionRequestDto r) {
        return ResponseEntity.ok(notificacionService.updateNotificacion(id, r));
    }
    @PostMapping("/{id}/enviar")
    public ResponseEntity<?> enviarNotificacion(@PathVariable("id") Long id) { return ResponseEntity.ok(notificacionService.enviarNotificacion(id)); }
    @PatchMapping("/{id}/leido")
    public ResponseEntity<?> lectura(@PathVariable("id") Long id, @Valid @RequestBody LecturaRequestDto r,
            @AuthenticationPrincipal Jwt jwt) {
        exigirPropietarioOPersonal(notificacionService.getNotificacionById(id).getIdUsuario(), jwt);
        return ResponseEntity.ok(notificacionService.cambiarLecturaNotificacion(id, r.getLeido()));
    }
    @PatchMapping("/{id}/reactivar")
    public ResponseEntity<?> reactivarNotificacion(@PathVariable("id") Long id) { return ResponseEntity.ok(notificacionService.reactivarNotificacion(id)); }
    @DeleteMapping("/{id}")
    public ResponseEntity<?> deleteNotificacion(@PathVariable("id") Long id) {
        notificacionService.deleteNotificacion(id); return ResponseEntity.ok(Map.of("mensaje", "Notificación eliminada correctamente"));
    }
    /** Quien no es ORGANIZADOR ni ADMINISTRADOR solo accede a sus propias notificaciones (403). */
    private void exigirPropietarioOPersonal(Long idUsuario, Jwt jwt) {
        String rol = jwt.getClaimAsString("rol");
        if ("ORGANIZADOR".equals(rol) || "ADMINISTRADOR".equals(rol)) return;
        Number propio = jwt.getClaim("usuarioId");
        if (propio == null || idUsuario == null || idUsuario != propio.longValue())
            throw new AccessDeniedException("La notificación es de otro usuario");
    }
    private ResponseEntity<?> lista(List<NotificacionDto> lista) {
        return ResponseEntity.ok(lista.isEmpty() ? Map.of("mensaje", "No hay notificaciones con los filtros indicados") : lista);
    }

    @ExceptionHandler(ResponseStatusException.class)
    public ResponseEntity<?> manejarError(ResponseStatusException ex) {
        return ResponseEntity.status(ex.getStatusCode()).body(Map.of("mensaje",
                ex.getReason() == null ? "No se pudo completar la solicitud" : ex.getReason()));
    }
    @ExceptionHandler(MethodArgumentNotValidException.class)
    public ResponseEntity<?> validar(MethodArgumentNotValidException ex) {
        Map<String, String> errores = new LinkedHashMap<>();
        ex.getBindingResult().getFieldErrors().forEach(e -> errores.putIfAbsent(e.getField(), e.getDefaultMessage()));
        return ResponseEntity.badRequest().body(Map.of("mensaje", "Revisa los datos enviados", "errores", errores));
    }
    @ExceptionHandler({MethodArgumentTypeMismatchException.class, HttpMessageNotReadableException.class})
    public ResponseEntity<?> formato(Exception ex) {
        return ResponseEntity.badRequest().body(Map.of("mensaje", "Revisa el JSON y los parámetros enviados"));
    }
    @ExceptionHandler(DataIntegrityViolationException.class)
    public ResponseEntity<?> conflicto(DataIntegrityViolationException ex) {
        return ResponseEntity.status(409).body(Map.of("mensaje", "Los datos entran en conflicto con un registro existente"));
    }
}
