package com.fathir.kasir;

import java.security.MessageDigest;
import java.security.SecureRandom;

/** Hash kata sandi: SHA-256 + salt acak. Format tersimpan "salt:hash" (hex). */
public class PasswordUtil {
    public static String hash(String password) {
        byte[] salt = new byte[16];
        new SecureRandom().nextBytes(salt);
        return hex(salt) + ":" + digest(hex(salt), password);
    }

    public static boolean verify(String password, String stored) {
        String[] p = stored.split(":");
        return p.length == 2 && digest(p[0], password).equals(p[1]);
    }

    private static String digest(String salt, String password) {
        try {
            MessageDigest md = MessageDigest.getInstance("SHA-256");
            return hex(md.digest((salt + password).getBytes("UTF-8")));
        } catch (Exception e) { throw new RuntimeException(e); }
    }

    private static String hex(byte[] b) {
        StringBuilder sb = new StringBuilder();
        for (byte x : b) sb.append(String.format("%02x", x));
        return sb.toString();
    }
}
