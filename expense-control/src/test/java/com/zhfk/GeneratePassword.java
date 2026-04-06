package com.zhfk;

import org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder;

public class GeneratePassword {
    public static void main(String[] args) {
        BCryptPasswordEncoder encoder = new BCryptPasswordEncoder();
        String password = "admin123";
        
        // 生成新的密文
        String encoded = encoder.encode(password);
        System.out.println("新生成的密文: " + encoded);
        System.out.println("密文长度: " + encoded.length());
        
        // 验证
        boolean matches = encoder.matches(password, encoded);
        System.out.println("验证结果: " + matches);
        
        // 输出SQL
        System.out.println("\n执行以下SQL更新密码:");
        System.out.println("UPDATE p_user SET password = '" + encoded + "' WHERE username = 'admin';");
    }
}
