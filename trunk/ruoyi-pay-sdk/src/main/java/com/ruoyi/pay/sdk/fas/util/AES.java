package com.ruoyi.pay.sdk.fas.util;

import org.apache.commons.codec.binary.Base64;

import javax.crypto.Cipher;
import javax.crypto.spec.IvParameterSpec;
import javax.crypto.spec.SecretKeySpec;
import java.security.Security;


public final class AES {
    // AES config
    public final static Integer AES_SIZE_128 = 128;
    public final static String ALGORITHM_AES = "AES";
    public static final String CIPHER_ALGORITHM_CBC = "AES/CBC/PKCS5Padding";
    public static final String BC_PROVIDER = "BC";
    public static final String DEFAULT_ROOT_IV = "0000000000000000";
    public static final String DEFAULT_CHARSET = "UTF-8";

        static {
            Security.addProvider(new org.bouncycastle.jce.provider.BouncyCastleProvider());
        }

    private final byte[] passwordBytes;
    private final Integer keySize;

    public AES(byte[] passwordBytes) {
        this(passwordBytes, AES_SIZE_128);
    }

    public AES(byte[] passwordBytes, Integer keySize) {
        this.passwordBytes = passwordBytes;
        this.keySize = keySize;
    }

    protected Cipher getEncryptCipher() throws CryptoAESException {
        return getCipher(Cipher.ENCRYPT_MODE);
    }

    protected Cipher getDecryptCipher() throws CryptoAESException {
        return getCipher(Cipher.DECRYPT_MODE);
    }

    // cipher 不是线程安全的，如果需要性能上的考虑，
    // 使用cache的方案来实现，暂时应该不需要
    protected Cipher getCipher(Integer mode) throws CryptoAESException {
        try {
            SecretKeySpec key = new SecretKeySpec(passwordBytes, ALGORITHM_AES);
            Cipher cipher = Cipher.getInstance(CIPHER_ALGORITHM_CBC, BC_PROVIDER);// 创建密码器
            cipher.init(mode, key, new IvParameterSpec(DEFAULT_ROOT_IV.getBytes()));// 初始化
            return cipher;
        } catch (Exception e) {
            throw new CryptoAESException("Failed to get the cipher with passwordBytes " + "[" + passwordBytes
                    + "] key size + [" + keySize + "] mode [" + mode + "]", e);
        }
    }

    /**
     * 加密
     * @param content 需要加密的内容
     * @return
     */
    public String encrypt(String content) throws CryptoAESException {
        try {
            if(content != null) {
                byte[] byteContent = content.getBytes(DEFAULT_CHARSET);
                return Base64.encodeBase64String(encrypt(byteContent));
            } else {
                return null;
            }
        } catch (Exception e) {
            throw new CryptoAESException("failed to encryptInputStream the content [" + content + "]", e);
        }
    }

    /**
     * 解密
     * @param content
     * @return
     * @throws CryptoAESException
     */
    public String decrypt(String content) throws CryptoAESException {
        try {
            if(content != null) {
                byte[] byteContent = content.getBytes(DEFAULT_CHARSET);
                return new String(decrypt(Base64.decodeBase64(byteContent)));
            } else {
                return null;
            }
        } catch (Exception e) {
            throw new CryptoAESException("failed to decryptOutputStream the content [" + content + "]", e);
        }
    }

    public byte[] encrypt(byte[] content) throws CryptoAESException {
        try {
            return getEncryptCipher().doFinal(content);
        } catch (Exception e) {
            throw new CryptoAESException("failed to encryptInputStream the content [" + content + "]", e);
        }
    }

    public byte[] decrypt(byte[] content) throws CryptoAESException {
        try {
            return getDecryptCipher().doFinal(content);
        } catch (Exception e) {
            throw new CryptoAESException("failed to Decrypt the content [" + content + "]", e);
        }
    }
}
