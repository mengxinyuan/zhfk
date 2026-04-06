package com.zhfk;

import org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder;

public class UpdatePassword {
    public static void main(String[] args) {
        BCryptPasswordEncoder encoder = new BCryptPasswordEncoder();
        String password = "admin123";
        String encoded = encoder.encode(password);
        
        System.out.println("UPDATE p_user SET password = '" + encoded + "' WHERE id = 1;");
        System.out.println("UPDATE p_user SET password = '" + encoded + "' WHERE id = 2;");
        System.out.println("UPDATE p_user SET password = '" + encoded + "' WHERE id = 3;");
        System.out.println("UPDATE p_user SET password = '" + encoded + "' WHERE id = 4;");
        System.out.println("UPDATE p_user SET password = '" + encoded + "' WHERE id = 5;");
    }
}
