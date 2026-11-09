package itch.lopez.notificaciones;
import static org.junit.jupiter.api.Assertions.*;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.test.context.*;
import org.springframework.web.server.ResponseStatusException;
import itch.lopez.notificaciones.service.*;
import itch.lopez.notificaciones.dto.*;
@SpringBootTest
@ActiveProfiles("test")
@TestPropertySource(properties="spring.datasource.url=jdbc:h2:mem:sinconfig;MODE=MySQL;DB_CLOSE_DELAY=-1")
class CorreoSinConfigTests {
 @Autowired TipoNotificacionService tipos;
 @Autowired NotificacionService notificaciones;
 @Test void smtpAusenteNoSeMarcaComoEnviado() {
  var t=tipos.createTipoNotificacion(new TipoNotificacionRequestDto("EMAIL", "Correo", true));
  var n=notificaciones.createNotificacion(new NotificacionRequestDto(1L,"Aviso","Mensaje",t.getId(),"alumno@example.test"));
  var ex=assertThrows(ResponseStatusException.class,()->notificaciones.enviarNotificacion(n.getId()));
  assertEquals(503,ex.getStatusCode().value());
  assertNull(notificaciones.getNotificacionById(n.getId()).getFechaEnvio());
 }
}
