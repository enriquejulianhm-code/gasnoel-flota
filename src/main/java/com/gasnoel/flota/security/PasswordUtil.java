package com.gasnoel.flota.security;

import org.mindrot.jbcrypt.BCrypt;

/** Hash y verificacion de contrasenas con bcrypt costo 12 (requerimiento AUTH / no funcional). */
public final class PasswordUtil {

    private static final int COST = 12;

    private PasswordUtil() { }

    public static String hash(String plain) {
        return BCrypt.hashpw(plain, BCrypt.gensalt(COST));
    }

    public static boolean matches(String plain, String hash) {
        if (hash == null || !hash.startsWith("$2")) return false;
        return BCrypt.checkpw(plain, hash);
    }
}
