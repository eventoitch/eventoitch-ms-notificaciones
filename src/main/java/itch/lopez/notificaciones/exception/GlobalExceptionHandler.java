package itch.lopez.notificaciones.exception;

import java.time.LocalDateTime;
import java.util.LinkedHashMap;
import java.util.Map;

import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.AccessDeniedException;
import org.springframework.security.core.AuthenticationException;
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.bind.annotation.RestControllerAdvice;

//solo los errores de seguridad; los demas los siguen manejando los controladores
@RestControllerAdvice
public class GlobalExceptionHandler {

	//formato de la respuesta de error
	private ResponseEntity<Map<String, Object>> construirRespuesta(HttpStatus status, String mensaje,
			Map<String, String> errores) {
		Map<String, Object> body = new LinkedHashMap<>();
		body.put("timestamp", LocalDateTime.now());
		body.put("status", status.value());
		body.put("error", status.getReasonPhrase());
		body.put("mensaje", mensaje);
		if (errores != null) {
			body.put("errores", errores);
		}
		return new ResponseEntity<>(body, status);
	}
	
	//no hay token, está vencido o es inválido
	@ExceptionHandler(AuthenticationException.class)
	public ResponseEntity<Map<String, Object>> manejarNoAutenticado(AuthenticationException ex) {
	    return construirRespuesta(HttpStatus.UNAUTHORIZED, "Se requiere un access token válido", null);
	}

	//token válido pero sin el rol necesario
	@ExceptionHandler(AccessDeniedException.class)
	public ResponseEntity<Map<String, Object>> manejarAccesoDenegado(AccessDeniedException ex) {
	    return construirRespuesta(HttpStatus.FORBIDDEN, "No tiene permisos para realizar esta operación", null);
	}
}
