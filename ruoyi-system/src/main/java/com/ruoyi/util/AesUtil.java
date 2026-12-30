package com.ruoyi.util;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import java.nio.charset.StandardCharsets;
import java.security.MessageDigest;
import org.springframework.context.annotation.PropertySource;

import javax.crypto.Cipher;
import javax.crypto.spec.IvParameterSpec;
import javax.crypto.spec.SecretKeySpec;
import java.util.Base64;

@PropertySource(value = {"classpath:application-${spring.profiles.active}.yml"})
public class AesUtil {
    private static final Logger logger = LoggerFactory.getLogger(AesUtil.class);
    private static final String IV = "ruoyiSecretIV123"; // 长度须为 16 位

    private static SecretKeySpec buildKey(String key) throws Exception {
        if (key == null) {
            throw new IllegalArgumentException("AES key must not be null");
        }
        byte[] keyBytes = key.getBytes(StandardCharsets.UTF_8);
        if (keyBytes.length == 16 || keyBytes.length == 24 || keyBytes.length == 32) {
            return new SecretKeySpec(keyBytes, "AES");
        }
        MessageDigest md = MessageDigest.getInstance("MD5");
        byte[] md5 = md.digest(keyBytes); // 16 bytes
        return new SecretKeySpec(md5, "AES");
    }

    public static String aesEncryptStr(String content, String key) throws Exception {
        if (content == null) {
            throw new IllegalArgumentException("content must not be null");
        }
        SecretKeySpec skey = buildKey(key);
        IvParameterSpec iv = new IvParameterSpec(IV.getBytes(StandardCharsets.UTF_8));
        Cipher cipher = Cipher.getInstance("AES/CBC/PKCS5Padding");
        try {
            cipher.init(Cipher.ENCRYPT_MODE, skey, iv);
        } catch (Exception e) {
            logger.error("Failed to init Cipher for AES encrypt. keyLength={} bytes, ivLength={}. Error: {}",
                    skey.getEncoded() == null ? 0 : skey.getEncoded().length,
                    iv.getIV() == null ? 0 : iv.getIV().length,
                    e.getMessage());
            throw e;
        }
        byte[] encrypted = cipher.doFinal(content.getBytes(StandardCharsets.UTF_8));
        return Base64.getEncoder().encodeToString(encrypted);
    }

    public static String aesDecodeStr(String content, String key) throws Exception {
        if (content == null) {
            throw new IllegalArgumentException("content must not be null");
        }
        byte[] decoded = Base64.getDecoder().decode(content);
        SecretKeySpec skey = buildKey(key);
        IvParameterSpec iv = new IvParameterSpec(IV.getBytes(StandardCharsets.UTF_8));
        Cipher cipher = Cipher.getInstance("AES/CBC/PKCS5Padding");
        try {
            cipher.init(Cipher.DECRYPT_MODE, skey, iv);
        } catch (Exception e) {
            logger.error("Failed to init Cipher for AES decrypt. keyLength={} bytes, ivLength={}. Error: {}",
                    skey.getEncoded() == null ? 0 : skey.getEncoded().length,
                    iv.getIV() == null ? 0 : iv.getIV().length,
                    e.getMessage());
            throw e;
        }
        byte[] original = cipher.doFinal(decoded);
        return new String(original, StandardCharsets.UTF_8);
    }
}

