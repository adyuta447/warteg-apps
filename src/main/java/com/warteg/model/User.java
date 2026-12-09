package com.warteg.model;

import java.nio.charset.StandardCharsets;
import java.security.MessageDigest;
import java.security.NoSuchAlgorithmException;
import java.security.SecureRandom;
import java.util.HexFormat;

/** Bagian: Rizky Awaliyah Marroh */
public class User {

    private int id;
    private final String name;
    private final String pinHash;

    public User(int id, String name, String pinHash) {
        this.id = id;
        this.name = name;
        this.pinHash = pinHash;
    }

    public static User withPin(String name, String pin) {
        byte[] saltBytes = new byte[16];
        new SecureRandom().nextBytes(saltBytes);
        String salt = HexFormat.of().formatHex(saltBytes);
        return new User(0, name, salt + ":" + hash(salt, pin));
    }

    public boolean checkPin(String pin) {
        String[] parts = pinHash.split(":");
        byte[] expected = parts[1].getBytes(StandardCharsets.UTF_8);
        byte[] actual = hash(parts[0], pin).getBytes(StandardCharsets.UTF_8);
        return MessageDigest.isEqual(expected, actual);
    }

    private static String hash(String salt, String pin) {
        try {
            MessageDigest digest = MessageDigest.getInstance("SHA-256");
            byte[] result = digest.digest((salt + pin).getBytes(StandardCharsets.UTF_8));
            return HexFormat.of().formatHex(result);
        } catch (NoSuchAlgorithmException e) {
            throw new IllegalStateException("SHA-256 tidak tersedia", e);
        }
    }

    public int getId() {
        return id;
    }

    public void setId(int id) {
        this.id = id;
    }

    public String getName() {
        return name;
    }

    public String getPinHash() {
        return pinHash;
    }
}
