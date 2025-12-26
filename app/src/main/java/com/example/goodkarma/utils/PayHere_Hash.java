package com.example.goodkarma.utils;
import java.security.MessageDigest;
import java.security.NoSuchAlgorithmException;

public class PayHere_Hash {
    public static String generateMD5(String input) {
        try {
            MessageDigest md = MessageDigest.getInstance("MD5");
            byte[] digest = md.digest(input.getBytes());

            // Convert byte array to hex string
            StringBuilder hexString = new StringBuilder();
            for (byte b : digest) {
                String hex = Integer.toHexString(0xff & b);
                if (hex.length() == 1) {
                    hexString.append('0');
                }
                hexString.append(hex);
            }

            return hexString.toString().toUpperCase();


        } catch (NoSuchAlgorithmException e) {
            throw new RuntimeException(e);
        }
    }
}
