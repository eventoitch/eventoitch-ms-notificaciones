package itch.lopez.notificaciones.controller;

import java.util.*;
import jakarta.validation.Valid;
import lombok.AllArgsConstructor;
import org.springframework.http.*;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.bind.MethodArgumentNotValidException;
import org.springframework.web.method.annotation.MethodArgumentTypeMismatchException;
import org.springframework.http.converter.HttpMessageNotReadableException;
import org.springframework.dao.DataIntegrityViolationException;
import org.springframework.web.server.ResponseStatusException;
import itch.lopez.notificaciones.dto.*;
import itch.lopez.notificaciones.service.*;

@RestController
@RequestMapping("/api/tipos-notificacion")
@AllArgsConstructor
public class TipoNotificacionController {
    private TipoNotificacionService tipoNotificacionService;
    @PostMapping
    public ResponseEntity<?> createTipoNotificacion(@Valid @RequestBody TipoNotificacionRequestDto r) {
        return ResponseEntity.status(201).body(tipoNotificacionService.createTipoNotificacion(r));
    }
    @GetMapping
    public ResponseEntity<?> getAllTipoNotificacion(@RequestParam(value="estatus", defaultValue="1") Integer estatus) {
        var lista = tipoNotificacionService.getAllTipoNotificacion(estatus);
        return ResponseEntity.ok(lista.isEmpty() ? Map.of("mensaje", "No hay tipos con el estatus solicitado") : lista);
    }
    @GetMapping("/{id}")
    public ResponseEntity<?> getTipoNotificacionById(@PathVariable("id") Long id) { return ResponseEntity.ok(tipoNotificacionService.getTipoNotificacionById(id)); }
    @PutMapping("/{id}")
    public ResponseEntity<?> updateTipoNotificacion(@PathVariable("id") Long id, @Valid @RequestBody TipoNotificacionRequestDto r) {
        return ResponseEntity.ok(tipoNotificacionService.updateTipoNotificacion(id, r));
    }
    @DeleteMapping("/{id}")
    public ResponseEntity<?> deleteTipoNotificacion(@PathVariable("id") Long id) {
        tipoNotificacionService.deleteTipoNotificacion(id); return ResponseEntity.ok(Map.of("mensaje", "Tipo de notificación eliminado correctamente"));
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
