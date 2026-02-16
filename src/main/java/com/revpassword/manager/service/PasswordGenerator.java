package com.revpassword.manager.service;

import java.util.Random;

import org.apache.logging.log4j.LogManager;
import org.apache.logging.log4j.Logger;

public class PasswordGenerator {
	
	private static final Logger logger = LogManager.getLogger(PasswordGenerator.class);


    public static String generate(int length, boolean letters, boolean numbers, boolean special) {
    	
    	logger.info("Generating random password....");
        String chars = "";
        if (letters) chars += "abcdefghijklmnopqrstuvwxyzABCDEFGHIJKLMNOPQRSTUVWXYZ";
        if (numbers) chars += "0123456789";
        if (special) chars += "!@#$%^&*()-_=+[]{};:,.<>?";

        if (chars.length() == 0) return "";

        Random r = new Random();
        StringBuilder sb = new StringBuilder();

        for (int i = 0; i < length; i++) {
            sb.append(chars.charAt(r.nextInt(chars.length())));
        }
        return sb.toString();
    }
}

