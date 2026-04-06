package com.zhfk.utils;

import javax.crypto.Cipher;
import javax.crypto.spec.SecretKeySpec;
import java.util.Base64;
import java.util.Arrays;

public class CryptoUtils {

    // 加密密钥（与前端保持一致，实际项目中应该从配置文件读取）
    private static final String SECRET_KEY = "zhfk_secret_key_2026";

    /**
     * 获取AES密钥（确保16字节长度）
     */
    private static byte[] getKeyBytes() {
        byte[] keyBytes = SECRET_KEY.getBytes();
        // AES-128需要16字节密钥
        return Arrays.copyOf(keyBytes, 16);
    }

    /**
     * AES解密
     */
    public static String decrypt(String encryptedData) throws Exception {
        byte[] encryptedBytes = Base64.getDecoder().decode(encryptedData);

        // 生成密钥
        SecretKeySpec secretKey = new SecretKeySpec(getKeyBytes(), "AES");

        // 解密
        Cipher cipher = Cipher.getInstance("AES/ECB/PKCS5Padding");
        cipher.init(Cipher.DECRYPT_MODE, secretKey);
        byte[] decryptedBytes = cipher.doFinal(encryptedBytes);

        return new String(decryptedBytes);
    }

    /**
     * AES加密（用于测试）
     */
    public static String encrypt(String data) throws Exception {
        // 生成密钥
        SecretKeySpec secretKey = new SecretKeySpec(getKeyBytes(), "AES");

        // 加密
        Cipher cipher = Cipher.getInstance("AES/ECB/PKCS5Padding");
        cipher.init(Cipher.ENCRYPT_MODE, secretKey);
        byte[] encryptedBytes = cipher.doFinal(data.getBytes());

        return Base64.getEncoder().encodeToString(encryptedBytes);
    }
}
