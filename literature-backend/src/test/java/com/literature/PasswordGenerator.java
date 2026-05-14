package com.literature;

import org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder;

public class PasswordGenerator {
    public static void main(String[] args) {
        BCryptPasswordEncoder encoder = new BCryptPasswordEncoder();
        String password = "passwd";
        String hash = encoder.encode(password);
        System.out.println("BCrypt hash for '" + password + "':");
        System.out.println(hash);

        // 验证哈希是否正确
        boolean matches = encoder.matches(password, hash);
        System.out.println("Verification: " + matches);
    }
}
