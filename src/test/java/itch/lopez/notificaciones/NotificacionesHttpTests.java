package itch.lopez.notificaciones;

import static org.junit.jupiter.api.Assertions.*;
import java.net.*;
import java.net.http.*;
import java.io.*;
import java.nio.charset.StandardCharsets;
import java.util.*;
import java.util.concurrent.*;
import java.util.regex.Pattern;
import org.junit.jupiter.api.*;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.*;
import org.springframework.context.annotation.*;
import org.springframework.core.env.Environment;
import org.springframework.mail.javamail.*;
import org.springframework.test.context.*;
import itch.lopez.notificaciones.repository.*;

@SpringBootTest(webEnvironment=SpringBootTest.WebEnvironment.RANDOM_PORT)
@ActiveProfiles("test")
@TestPropertySource(properties={
    "spring.datasource.url=jdbc:h2:mem:notificacioneshttp;MODE=MySQL;DB_CLOSE_DELAY=-1",
    "notificaciones.correo.remitente=avisos@example.test"})
@Import(NotificacionesHttpTests.CorreoConfig.class)
class NotificacionesHttpTests {
    @Autowired Environment environment;
    @Autowired NotificacionRepository notificaciones;
    @Autowired TipoNotificacionRepository tipos;
    @Autowired SmtpLocal smtp;
    private final HttpClient cliente=HttpClient.newHttpClient();
    @BeforeEach void limpiar() { notificaciones.deleteAll(); tipos.deleteAll(); smtp.rechazar=false; smtp.mensajes.clear(); }
    String autorizacion=Tokens.bearer("ADMINISTRADOR",1);
    HttpResponse<String> request(String metodo, String ruta, String body, int esperado) throws Exception {
        var builder=HttpRequest.newBuilder(URI.create("http://localhost:"
            +environment.getProperty("local.server.port")+ruta)).header("Content-Type","application/json");
        if(autorizacion!=null) builder.header("Authorization",autorizacion);
        var respuesta=cliente.send(builder.method(metodo,body==null?HttpRequest.BodyPublishers.noBody()
            :HttpRequest.BodyPublishers.ofString(body)).build(),HttpResponse.BodyHandlers.ofString());
        assertEquals(esperado,respuesta.statusCode(),respuesta.body()); return respuesta;
    }
    long id(HttpResponse<String> r) {
        var m=Pattern.compile("\"id\"\\s*:\\s*(\\d+)").matcher(r.body());
        assertTrue(m.find(),r.body()); return Long.parseLong(m.group(1));
    }
    long tipo(String nombre, boolean correo) throws Exception {
        return id(request("POST","/api/tipos-notificacion",
            "{\"nombre\":\""+nombre+"\",\"descripcion\":\"Prueba\",\"requiereCorreo\":"+correo+"}",201));
    }
    String datos(long tipo, long usuario, String correo) {
        return "{\"idUsuario\":"+usuario+",\"titulo\":\"Cambio de evento\",\"mensaje\":\"Nuevo horario\",\"idTipo\":"+tipo
            +(correo==null?"":",\"correoDestino\":\""+correo+"\"")+"}";
    }
    @Test void flujoSistemaLecturaFiltrosBajaYReactivacion() throws Exception {
        long tipo=tipo("Aviso interno creado por usuario",false);
        long n=id(request("POST","/api/notificaciones",datos(tipo,10,null),201));
        assertNull(notificaciones.findById(n).orElseThrow().getFechaEnvio());
        assertTrue(request("GET","/api/notificaciones/usuario/10",null,200).body().contains("No hay"));
        request("PATCH","/api/notificaciones/"+n+"/leido","{\"leido\":true}",409);
        request("PUT","/api/notificaciones/"+n,datos(tipo,10,null),200);
        request("POST","/api/notificaciones/"+n+"/enviar",null,200);
        assertNotNull(notificaciones.findById(n).orElseThrow().getFechaEnvio());
        assertEquals(n,id(request("GET","/api/notificaciones/usuario/10/no-leidas",null,200)));
        request("PATCH","/api/notificaciones/"+n+"/leido","{\"leido\":true}",200);
        assertTrue(request("GET","/api/notificaciones/usuario/10/no-leidas",null,200).body().contains("No hay"));
        assertTrue(request("GET","/api/notificaciones?idUsuario=99",null,200).body().contains("No hay"));
        assertEquals(n,id(request("GET","/api/notificaciones?idUsuario=10&idTipo="+tipo+"&leido=true&enviada=true",null,200)));
        request("PUT","/api/notificaciones/"+n,datos(tipo,10,null),409);
        request("POST","/api/notificaciones/"+n+"/enviar",null,409);
        request("DELETE","/api/tipos-notificacion/"+tipo,null,409);
        assertTrue(request("DELETE","/api/notificaciones/"+n,null,200).body().contains("Notificación eliminada correctamente"));
        request("GET","/api/notificaciones/"+n,null,404);
        assertEquals(n,id(request("GET","/api/notificaciones/estatus/0",null,200)));
        request("PATCH","/api/notificaciones/"+n+"/reactivar",null,200);
        assertTrue(notificaciones.findById(n).orElseThrow().getLeido());
    }
    @Test void catalogosDuplicadosEdicionBajaReactivacion() throws Exception {
        long t=tipo("SISTEMA",false);
        request("POST","/api/tipos-notificacion","{\"nombre\":\" sistema \",\"requiereCorreo\":false}",409);
        request("PUT","/api/tipos-notificacion/"+t,"{\"nombre\":\"Aviso interno\",\"requiereCorreo\":false}",200);
        request("DELETE","/api/tipos-notificacion/"+t,null,200);
        request("POST","/api/notificaciones",datos(t,10,null),404);
        assertEquals(t,id(request("GET","/api/tipos-notificacion?estatus=0",null,200)));
        assertEquals(t,tipo("Aviso interno",false));
        request("GET","/api/tipos-notificacion/"+t,null,200);
        request("GET","/api/tipos-notificacion/999999",null,404);
        long n=id(request("POST","/api/notificaciones",datos(t,10,null),201));
        request("PUT","/api/tipos-notificacion/"+t,"{\"nombre\":\"Aviso interno\",\"requiereCorreo\":true}",409);
        request("DELETE","/api/notificaciones/"+n,null,200);
    }
    @Test void correoRealContraSmtpLocalYFalloSinFechaDeEnvio() throws Exception {
        long t=tipo("Correo configurable",true);
        request("POST","/api/notificaciones",datos(t,10,null),400);
        request("POST","/api/notificaciones",datos(t,10,"no-es-correo"),400);
        long n=id(request("POST","/api/notificaciones",datos(t,10,"alumno@example.test"),201));
        request("POST","/api/notificaciones/"+n+"/enviar",null,200);
        String mensaje=smtp.mensajes.poll(3,TimeUnit.SECONDS);
        assertNotNull(mensaje); assertTrue(mensaje.contains("alumno@example.test"));
        assertTrue(mensaje.contains("Cambio de evento")); assertTrue(mensaje.contains("Nuevo horario"));
        long fallo=id(request("POST","/api/notificaciones",datos(t,10,"alumno@example.test"),201));
        smtp.rechazar=true;
        request("POST","/api/notificaciones/"+fallo+"/enviar",null,502);
        assertNull(notificaciones.findById(fallo).orElseThrow().getFechaEnvio());
        smtp.rechazar=false;
        request("POST","/api/notificaciones/"+fallo+"/enviar",null,200);
        request("POST","/api/notificaciones/"+fallo+"/enviar",null,409);
    }
    @Test void validacionesYErroresPersonalizados() throws Exception {
        request("POST","/api/tipos-notificacion","{}",400);
        request("POST","/api/notificaciones","{}",400);
        request("POST","/api/notificaciones","{",400);
        request("POST","/api/notificaciones",datos(999999,10,null),404);
        request("GET","/api/notificaciones/estatus/2",null,400);
        request("GET","/api/notificaciones?idUsuario=-1",null,400);
        request("GET","/api/notificaciones?idTipo=texto",null,400);
        request("GET","/api/notificaciones/999999",null,404);
        request("DELETE","/api/notificaciones/999999",null,404);
        long t=tipo("SISTEMA",false);
        long n=id(request("POST","/api/notificaciones",datos(t,10,null),201));
        request("PATCH","/api/notificaciones/"+n+"/leido","{}",400);
    }
    @Test void sinTokenEs401YCadaQuienSoloAccedeALoSuyo() throws Exception {
        long t=tipo("Permisos",false);
        autorizacion=Tokens.bearer("ORGANIZADOR",2);
        long n=id(request("POST","/api/notificaciones",datos(t,30,null),201));
        request("POST","/api/notificaciones/"+n+"/enviar",null,200);
        request("GET","/api/notificaciones/usuario/30",null,200);

        autorizacion=null;
        request("GET","/api/tipos-notificacion",null,401);
        request("GET","/api/notificaciones/usuario/30",null,401);
        request("POST","/api/notificaciones",datos(t,30,null),401);
        request("POST","/api/notificaciones/"+n+"/enviar",null,401);
        request("PATCH","/api/notificaciones/"+n+"/leido","{\"leido\":true}",401);

        autorizacion=Tokens.bearer("ESTUDIANTE",31);
        request("POST","/api/notificaciones",datos(t,31,null),403);
        request("POST","/api/notificaciones/"+n+"/enviar",null,403);
        request("PUT","/api/notificaciones/"+n,datos(t,31,null),403);
        request("DELETE","/api/notificaciones/"+n,null,403);
        request("PATCH","/api/notificaciones/"+n+"/reactivar",null,403);
        request("POST","/api/tipos-notificacion","{}",403);
        request("GET","/api/notificaciones",null,403);
        request("GET","/api/notificaciones?idUsuario=30",null,403);
        request("GET","/api/notificaciones/estatus/1",null,403);
        request("GET","/api/notificaciones/usuario/30",null,403);
        request("GET","/api/notificaciones/usuario/30/no-leidas",null,403);
        request("GET","/api/notificaciones/"+n,null,403);
        request("PATCH","/api/notificaciones/"+n+"/leido","{\"leido\":true}",403);

        autorizacion=Tokens.bearer("ESTUDIANTE",30);
        request("GET","/api/notificaciones?idUsuario=30",null,200);
        request("GET","/api/notificaciones/usuario/30/no-leidas",null,200);
        request("GET","/api/notificaciones/"+n,null,200);
        request("PATCH","/api/notificaciones/"+n+"/leido","{\"leido\":true}",200);
    }
    @TestConfiguration(proxyBeanMethods=false)
    static class CorreoConfig {
        @Bean(destroyMethod="close") SmtpLocal smtpLocal() throws IOException { return new SmtpLocal(); }
        @Bean JavaMailSender javaMailSender(SmtpLocal smtp) {
            JavaMailSenderImpl sender=new JavaMailSenderImpl(); sender.setHost("127.0.0.1");
            sender.setPort(smtp.server.getLocalPort()); sender.setDefaultEncoding("UTF-8");
            sender.getJavaMailProperties().put("mail.smtp.timeout","3000"); return sender;
        }
    }
    static class SmtpLocal implements AutoCloseable {
        final ServerSocket server=new ServerSocket(0,10,InetAddress.getLoopbackAddress());
        final BlockingQueue<String> mensajes=new LinkedBlockingQueue<>();
        volatile boolean rechazar;
        SmtpLocal() throws IOException {
            Thread worker=new Thread(() -> {
                while(!server.isClosed()) {
                    try(Socket socket=server.accept()) {
                        socket.setSoTimeout(5000);
                        var in=new BufferedReader(new InputStreamReader(socket.getInputStream(),StandardCharsets.UTF_8));
                        var out=new PrintWriter(socket.getOutputStream(),true,StandardCharsets.UTF_8);
                        out.print("220 localhost SMTP\r\n"); out.flush();
                        String line; boolean data=false; StringBuilder body=new StringBuilder();
                        while((line=in.readLine())!=null) {
                            if(data) {
                                if(line.equals(".")){mensajes.add(body.toString());data=false;out.print("250 accepted\r\n");}
                                else body.append(line).append('\n');
                            } else if(line.startsWith("DATA")){data=true;out.print("354 end with dot\r\n");}
                            else if(line.startsWith("QUIT")){out.print("221 bye\r\n");out.flush();break;}
                            else if(rechazar && line.startsWith("MAIL FROM"))out.print("550 rejected\r\n");
                            else out.print("250 localhost\r\n");
                            out.flush();
                        }
                    } catch(IOException ex) { if(!server.isClosed()) throw new UncheckedIOException(ex); }
                }
            },"smtp-local-pruebas");worker.setDaemon(true);worker.start();
        }
        public void close() throws IOException {server.close();}
    }
}
