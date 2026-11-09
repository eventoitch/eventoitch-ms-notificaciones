# Validación

- Compilación y empaquetado con Java 21 y Spring Boot 4.1.2.
- Seis pruebas automatizadas: cuatro flujos HTTP, un contexto de aplicación y un flujo de correo sin configuración.
- Probados: catálogos dinámicos con Lombok; duplicados; edición; baja y reactivación; registro y envío SISTEMA; consultas por usuario, tipo, lectura, envío y estatus; mensajes y validación; preservación del ID y de fecha/lectura al reactivar; bloqueo de reenvío y de edición de contenido enviado.
- Envío SMTP real de JavaMailSender contra un servidor local de prueba: aceptación y contenido recibido, rechazo SMTP con 502 sin fecha de envío, reintento y bloqueo del envío repetido.
- Sin configuración SMTP: 503 y fechaEnvio=null. La aplicación y los avisos SISTEMA funcionan sin SMTP.
- Pruebas usan H2 en modo MySQL; no se conectaron a tu MySQL ni se mandaron correos a cuentas reales. La entrega requiere tu prueba final con MySQL en Postman y configuración del proveedor si usarás EMAIL externo.
- La colección contiene 34 peticiones y separa el envío de correo externo en una carpeta manual.
