package itch.lopez.notificaciones;

import java.nio.charset.StandardCharsets;
import java.time.Instant;
import java.util.Date;

import com.nimbusds.jose.*;
import com.nimbusds.jose.crypto.MACSigner;
import com.nimbusds.jwt.*;

/** Access tokens de prueba, firmados con el secreto de application-test.properties. */
final class Tokens {
    static String bearer(String rol, long usuarioId) {
        try {
            var jwt = new SignedJWT(new JWSHeader(JWSAlgorithm.HS256), new JWTClaimsSet.Builder()
                    .claim("tipo", "ACCESS").claim("rol", rol).claim("usuarioId", usuarioId)
                    .expirationTime(Date.from(Instant.now().plusSeconds(300))).build());
            jwt.sign(new MACSigner("secreto-de-pruebas-con-al-menos-treinta-y-dos-caracteres"
                    .getBytes(StandardCharsets.UTF_8)));
            return "Bearer " + jwt.serialize();
        } catch (JOSEException e) {
            throw new IllegalStateException(e);
        }
    }
}
