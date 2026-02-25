package com.gdgp.metric.util;

import org.apache.commons.codec.binary.Base64;
import org.apache.commons.codec.digest.DigestUtils;

import javax.crypto.Cipher;
import javax.crypto.spec.IvParameterSpec;
import javax.crypto.spec.SecretKeySpec;
import java.nio.charset.StandardCharsets;

/**
 * AES-256-CBC 加密工具类
 * 用于数据源密码加密存储
 */
public class AesEncryptUtil {

    private static final String ALGORITHM = "AES/CBC/PKCS5Padding";
    private static final String KEY_ALGORITHM = "AES";

    /**
     * 加密
     * @param content 明文
     * @param key 密钥（32字节，256位）
     * @param iv 初始向量（16字节）
     * @return 密文（Base64编码）
     */
    public static String encrypt(String content, String key, String iv) {
        try {
            SecretKeySpec keySpec = new SecretKeySpec(key.getBytes(StandardCharsets.UTF_8), KEY_ALGORITHM);
            IvParameterSpec ivSpec = new IvParameterSpec(iv.getBytes(StandardCharsets.UTF_8));

            Cipher cipher = Cipher.getInstance(ALGORITHM);
            cipher.init(Cipher.ENCRYPT_MODE, keySpec, ivSpec);

            byte[] encrypted = cipher.doFinal(content.getBytes(StandardCharsets.UTF_8));
            return Base64.encodeBase64String(encrypted);
        } catch (Exception e) {
            throw new RuntimeException("AES加密失败", e);
        }
    }

    /**
     * 解密
     * @param content 密文（Base64编码）
     * @param key 密钥（32字节，256位）
     * @param iv 初始向量（16字节）
     * @return 明文
     */
    public static String decrypt(String content, String key, String iv) {
        try {
            SecretKeySpec keySpec = new SecretKeySpec(key.getBytes(StandardCharsets.UTF_8), KEY_ALGORITHM);
            IvParameterSpec ivSpec = new IvParameterSpec(iv.getBytes(StandardCharsets.UTF_8));

            Cipher cipher = Cipher.getInstance(ALGORITHM);
            cipher.init(Cipher.DECRYPT_MODE, keySpec, ivSpec);

            byte[] decrypted = cipher.doFinal(Base64.decodeBase64(content));
            return new String(decrypted, StandardCharsets.UTF_8);
        } catch (Exception e) {
            throw new RuntimeException("AES解密失败", e);
        }
    }

    /**
     * 生成密钥哈希（用于配置）
     * @param input 输入字符串
     * @return SHA256哈希值（64位十六进制字符串，取前32字节作为密钥）
     */
    public static String generateKeyHash(String input) {
        return DigestUtils.sha256Hex(input);
    }

    /**
     * 生成初始向量哈希（用于配置）
     * @param input 输入字符串
     * @return MD5哈希值（32位十六进制字符串，取前16字节作为IV）
     */
    public static String generateIvHash(String input) {
        return DigestUtils.md5Hex(input);
    }
}
