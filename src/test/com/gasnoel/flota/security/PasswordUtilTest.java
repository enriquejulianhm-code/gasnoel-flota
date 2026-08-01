package com.gasnoel.flota.security;

import org.junit.jupiter.api.Test;
import static org.junit.jupiter.api.Assertions.*;

/**
 * Pruebas unitarias de PasswordUtil (hash de contrasenas con bcrypt).
 * Valida el requerimiento de seguridad AUTH: las contrasenas se guardan
 * y comparan como hash, nunca en texto plano.
 */
class PasswordUtilTest {

    @Test
    void elHashEsDistintoDelTextoPlano() {
        String plano = "Admin#2026";
        String hash = PasswordUtil.hash(plano);

        assertNotNull(hash);
        assertNotEquals(plano, hash, "El hash no debe ser igual a la contrasena en claro");
        assertTrue(hash.startsWith("$2"), "Un hash bcrypt inicia con $2");
    }

    @Test
    void matchesAceptaLaContrasenaCorrecta() {
        String plano = "Mando#2026";
        String hash = PasswordUtil.hash(plano);

        assertTrue(PasswordUtil.matches(plano, hash),
                "La contrasena correcta debe coincidir con su hash");
    }

    @Test
    void matchesRechazaLaContrasenaIncorrecta() {
        String hash = PasswordUtil.hash("Alto#2026");

        assertFalse(PasswordUtil.matches("otraClave", hash),
                "Una contrasena incorrecta no debe coincidir");
    }

    @Test
    void matchesRechazaHashNuloOInvalido() {
        assertFalse(PasswordUtil.matches("cualquiera", null));
        assertFalse(PasswordUtil.matches("cualquiera", "hash-invalido"));
    }
}
