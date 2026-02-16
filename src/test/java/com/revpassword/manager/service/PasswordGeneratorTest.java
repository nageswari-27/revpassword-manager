package com.revpassword.manager.service;

import static org.junit.jupiter.api.Assertions.*;

import org.junit.jupiter.api.Test;

import com.revpassword.manager.service.PasswordGenerator;

public class PasswordGeneratorTest {

    @Test
    public void testGenerateLettersOnly() {
        String pwd = PasswordGenerator.generate(10, true, false, false);
        assertEquals(10, pwd.length(), "Password length should be 10");
        assertTrue(pwd.matches("[a-zA-Z]+"), "Password should contain only letters");
    }

    @Test
    public void testGenerateNumbersOnly() {
        String pwd = PasswordGenerator.generate(8, false, true, false);
        assertEquals(8, pwd.length(), "Password length should be 8");
        assertTrue(pwd.matches("[0-9]+"), "Password should contain only numbers");
    }

    @Test
    public void testGenerateSpecialOnly() {
        String pwd = PasswordGenerator.generate(6, false, false, true);
        assertEquals(6, pwd.length(), "Password length should be 6");
        assertTrue(pwd.matches("[!@#$%^&*()\\-_=+\\[\\]{};:,.<>?]+"), "Password should contain only special characters");
    }

    @Test
    public void testGenerateLettersAndNumbers() {
        String pwd = PasswordGenerator.generate(12, true, true, false);
        assertEquals(12, pwd.length(), "Password length should be 12");
        assertTrue(pwd.matches("[a-zA-Z0-9]+"), "Password should contain only letters and numbers");
    }

    @Test
    public void testGenerateLettersNumbersSpecial() {
        String pwd = PasswordGenerator.generate(15, true, true, true);
        assertEquals(15, pwd.length(), "Password length should be 15");
        // Just check that at least one character from each category exists
        assertTrue(pwd.matches(".*[a-zA-Z].*"), "Password should contain letters");
        assertTrue(pwd.matches(".*[0-9].*"), "Password should contain numbers");
        assertTrue(pwd.matches(".*[!@#$%^&*()\\-_=+\\[\\]{};:,.<>?].*"), "Password should contain special characters");
    }

    @Test
    public void testGenerateNoFlags() {
        String pwd = PasswordGenerator.generate(10, false, false, false);
        assertEquals("", pwd, "Password should be empty if no character types are selected");
    }

    @Test
    public void testGenerateZeroLength() {
        String pwd = PasswordGenerator.generate(0, true, true, true);
        assertEquals(0, pwd.length(), "Password should have length 0 if requested length is 0");
    }
}
