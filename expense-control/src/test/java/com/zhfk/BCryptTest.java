package com.zhfk;

import org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder;

public class BCryptTest {
    public static void main(String[] args) {
        BCryptPasswordEncoder encoder = new BCryptPasswordEncoder();
        
        // 生成admin123的密文
        String password = "admin123";
        String encoded = encoder.encode(password);
        
        System.out.println("原始密码: " + password);
        System.out.println("生成密文: " + encoded);
        System.out.println("密文长度: " + encoded.length());
        
        // 验证匹配
        boolean matches = encoder.matches(password, encoded);
        System.out.println("验证结果: " + matches);
        
        // 测试数据库中的密文
        String dbPassword = "$2a$10$N.zmdr9k7uOCQb376NoUnuTJ8iAt6Z5EHsM8lE9lBOsl7iAt6Z5EH";
        System.out.println("\n数据库密文: " + dbPassword);
        System.out.println("数据库密文长度: " + dbPassword.length());
        
        try {
            boolean dbMatches = encoder.matches(password, dbPassword);
            System.out.println("数据库密文验证: " + dbMatches);
        } catch (Exception e) {
            System.out.println("数据库密文验证失败: " + e.getMessage());
        }
    }
}
