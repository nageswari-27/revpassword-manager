package com.revpassword.manager.util;

import javax.crypto.Cipher;
import javax.crypto.spec.SecretKeySpec;

import org.apache.logging.log4j.LogManager;
import org.apache.logging.log4j.Logger;

import java.security.MessageDigest;
import java.util.Base64;

public class SecurityUtil {
	private static final Logger logger = LogManager.getLogger(SecurityUtil.class);

    // Simple hash (SHA-256) - for demo (better use BCrypt in real apps)
    public static String sha256(String input) {
        try {
            MessageDigest md = MessageDigest.getInstance("SHA-256");
            byte[] hash = md.digest(input.getBytes("UTF-8"));
            StringBuilder sb = new StringBuilder();
            for (byte b : hash) sb.append(String.format("%02x", b));
            return sb.toString();
        } catch (Exception e) {
            return null;
        }
    }

    // AES key (16 bytes) - derived from master password hash (simple demo)
    public static String encryptAES(String plainText, String key16) {
        try {
            SecretKeySpec key = new SecretKeySpec(key16.getBytes(), "AES");
            Cipher cipher = Cipher.getInstance("AES");
            cipher.init(Cipher.ENCRYPT_MODE, key);
            byte[] encrypted = cipher.doFinal(plainText.getBytes());
            return Base64.getEncoder().encodeToString(encrypted);
        } catch (Exception e) {
        	logger.error("Error occured while encrypt, {}", e.getMessage());
            return null;
        }
    }

    public static String decryptAES(String cipherText, String key16) {
        try {
            SecretKeySpec key = new SecretKeySpec(key16.getBytes(), "AES");
            Cipher cipher = Cipher.getInstance("AES");
            cipher.init(Cipher.DECRYPT_MODE, key);
            byte[] decoded = Base64.getDecoder().decode(cipherText);
            return new String(cipher.doFinal(decoded));
        } catch (Exception e) {
        	logger.error("Error occured while decrypt, {}", e.getMessage());
            return null;
        }
    }

    public static String getKey16(String masterHash) {
        return masterHash.substring(0, 16); // first 16 chars as AES key
    }

    public static String strength(String pass) {
        int score = 0;
        if (pass.length() >= 8) score++;
        if (pass.length() >= 12) score++;
        if (pass.matches(".*[A-Z].*")) score++;
        if (pass.matches(".*[a-z].*")) score++;
        if (pass.matches(".*[0-9].*")) score++;
        if (pass.matches(".*[^a-zA-Z0-9].*")) score++;

        if (score <= 2) return "WEAK";
        if (score <= 4) return "MEDIUM";
        return "STRONG";
    }
}
