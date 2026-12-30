package com.ruoyi.pay.sdk.umf.util;

import jcifs.util.Base64;

import javax.crypto.BadPaddingException;
import javax.crypto.Cipher;
import javax.crypto.IllegalBlockSizeException;
import javax.crypto.NoSuchPaddingException;
import java.nio.charset.StandardCharsets;
import java.security.*;
import java.security.cert.X509Certificate;
import java.security.spec.InvalidKeySpecException;
import java.security.spec.X509EncodedKeySpec;

/**
 * 密钥加密工具类
 *
 * @author yuelong.liang
 */
public class CipherUtils {

	private CipherUtils() {
	}

	/**
	 * 使用指定的密钥与填充迷失加密数据
	 *
	 * @param originalData 原始数据
	 * @param key          aes 密钥
	 * @param algorithm    填充算法, 如 AES/ECB/PKCS7Padding, AES/CBC/ZeroPadding 等
	 * @return 加密后的字节数组
	 */
	public static byte[] encryptBC(byte[] originalData, Key key, String algorithm) {
		try {
			Cipher cipher = Cipher.getInstance(algorithm, "BC");
			cipher.init(Cipher.ENCRYPT_MODE, key);
			return cipher.doFinal(originalData);
		} catch (NoSuchAlgorithmException | NoSuchProviderException | NoSuchPaddingException
				| BadPaddingException | IllegalBlockSizeException | InvalidKeyException e) {
			throw new RuntimeException(e);
		}
	}

	/**
	 * 使用指定的密钥与填充模式加密数据
	 *
	 * @param plainText 明文
	 * @param key       密钥
	 * @param algorithm 填充算法
	 * @return 加密后的字节数组
	 */
	public static byte[] encryptBC(String plainText, Key key, String algorithm) {
		return encryptBC(plainText.getBytes(StandardCharsets.UTF_8), key, algorithm);
	}

	/**
	 * 使用指定的密钥与填充模式加密数据
	 * 返回 base64
	 *
	 * @param plainText 明文
	 * @param key       密钥
	 * @param algorithm 填充算法
	 * @return 经过加密并 base64 编码后的字符串
	 */
	public static String encryptBCToBase64(String plainText, Key key, String algorithm) {
		return Base64.encode(encryptBC(plainText, key, algorithm));
	}

	/**
	 * 使用指定 key 与填充算法解密数据
	 *
	 * @param encryptData 加密的数据
	 * @param key         key
	 * @param algorithm   填充算法
	 * @return 解密后的字节数组
	 */
	public static byte[] decryptBC(byte[] encryptData, Key key, String algorithm) {
		try {
			Cipher cipher = Cipher.getInstance(algorithm, "BC");
			cipher.init(Cipher.DECRYPT_MODE, key);
			return cipher.doFinal(encryptData);
		} catch (NoSuchAlgorithmException | NoSuchPaddingException | NoSuchProviderException
				| BadPaddingException | IllegalBlockSizeException | InvalidKeyException e) {
			throw new RuntimeException(e);
		}
	}

	/**
	 * 使用指定的密钥与填充算法解密数据
	 *
	 * @param plainText 明文
	 * @param key       密钥
	 * @param algorithm 填充算法
	 * @return 解密后的字节数据
	 */
	public static byte[] decryptBC(String plainText, Key key, String algorithm) {
		return decryptBC(plainText.getBytes(StandardCharsets.UTF_8), key, algorithm);
	}

	/**
	 * 使用指定的 model 加密
	 *
	 * @param plainData 明文字节数组
	 * @param key       key
	 * @param model     RSA, AES 等
	 * @return 加密后的字节数组
	 */
	public static byte[] encrypt(byte[] plainData, Key key, String model) {
		try {
			Cipher cipher = Cipher.getInstance(model);
			cipher.init(Cipher.ENCRYPT_MODE, key);
			return cipher.doFinal(plainData);
		} catch (NoSuchAlgorithmException | NoSuchPaddingException | BadPaddingException | IllegalBlockSizeException | InvalidKeyException e) {
			throw new RuntimeException(e);
		}
	}

	/**
	 * 使用指定的 model 解密
	 *
	 * @param cipherData 加密的字节数组
	 * @param key        key
	 * @param model      RSA, AES 等
	 * @return 解密后的字节数组
	 */
	public static byte[] decrypt(byte[] cipherData, Key key, String model) {
		try {
			Cipher cipher = Cipher.getInstance(model);
			cipher.init(Cipher.DECRYPT_MODE, key);
			return cipher.doFinal(cipherData);
		} catch (NoSuchAlgorithmException | NoSuchPaddingException | InvalidKeyException | IllegalBlockSizeException | BadPaddingException e) {
			throw new RuntimeException(e);
		}
	}

	public static String encrypt(String plain, X509Certificate cert) {
		if (plain == null) {
			return null;
		}
		try {
			byte[] keyBytes = cert.getPublicKey().getEncoded();
			X509EncodedKeySpec x509KeySpec = new X509EncodedKeySpec(keyBytes);
			KeyFactory keyFactory = KeyFactory.getInstance("RSA");
			PublicKey publicKey = keyFactory.generatePublic(x509KeySpec);
			Cipher cipher = Cipher.getInstance(keyFactory.getAlgorithm());
			cipher.init(Cipher.ENCRYPT_MODE, publicKey);
			byte[] plainBytes = plain.getBytes(StandardCharsets.UTF_8);
			byte[] secretBytes = cipher.doFinal(plainBytes);
			return Base64.encode(secretBytes);
		} catch (NoSuchAlgorithmException | InvalidKeyException | NoSuchPaddingException | BadPaddingException | InvalidKeySpecException | IllegalBlockSizeException e) {
			throw new RuntimeException(e);
		}
	}

	/**
	 * 使用 RSA 加密
	 *
	 * @param plainText 明文
	 * @param key       key
	 * @return 加密并经过 base64 编码的字符串
	 */
	public static String encryptByRsaToBase64(String plainText, Key key) {
		return Base64.encode(encryptByRsa(plainText, key));
	}

	public static String encryptByRsaToBase64(byte[] plainData, Key key) {
		return Base64.encode(encrypt(plainData, key, "RSA"));
	}

	/**
	 * 使用 RSA 加密
	 *
	 * @param plainText 明文
	 * @param key       key
	 * @return 加密后的字节数组
	 */
	public static byte[] encryptByRsa(String plainText, Key key) {
		if (plainText == null) {
			return null;
		}
		return encrypt(plainText.getBytes(StandardCharsets.UTF_8), key, "RSA");
	}

	/**
	 * 使用 RSA 解密
	 *
	 * @param cipherText 密文
	 * @param key        key
	 * @return 解密后的字节数组
	 */
	public static byte[] decryptByRsa(String cipherText, Key key) {
		return decrypt(cipherText.getBytes(StandardCharsets.UTF_8), key, "RSA");
	}

	/**
	 * 使用 RSA 解密
	 *
	 * @param base64CipherText 经过 base64 编码的密文
	 * @param key              key
	 * @return 解密后的字节数组
	 */
	public static byte[] decryptByRsaBase64(String base64CipherText, Key key) {
		return decrypt(Base64.decode(base64CipherText), key, "RSA");
	}

	/**
	 * 使用 AES 加密
	 * 加密后会使用 Base64 进行编码
	 *
	 * @param plainText 明文
	 * @param key       key
	 * @return 加密后
	 */
	public static String encryptByAesToBase64(String plainText, Key key) {
		return Base64.encode(encryptByAes(plainText, key));
	}

	/**
	 * 使用 AES 加密
	 *
	 * @param plainText 明文
	 * @param key       key
	 * @return 加密后的字节数组
	 */
	public static byte[] encryptByAes(String plainText, Key key) {
		if (plainText == null) {
			return null;
		}
		try {
			Cipher cipher = Cipher.getInstance("AES", "BC");
			cipher.init(Cipher.ENCRYPT_MODE, key);
			return cipher.doFinal(plainText.getBytes(StandardCharsets.UTF_8));
		} catch (NoSuchPaddingException | NoSuchAlgorithmException | InvalidKeyException | IllegalBlockSizeException
				| BadPaddingException | NoSuchProviderException e) {
			throw new RuntimeException(e);
		}
	}

	/**
	 * 使用私钥解密 base64 字符串
	 *
	 * @param base64Content base64 字符串
	 * @param privateKey    私钥
	 * @return byte[]
	 */
	public static byte[] decryptBase64(String base64Content, PrivateKey privateKey) {
		return decrypt(Base64.decode(base64Content), privateKey);
	}

	public static String decryptBase64ToString(String base64Content, PrivateKey privateKey) {
		return new String(decryptBase64(base64Content, privateKey));
	}

	public static byte[] decrypt(byte[] content, PrivateKey privateKey) {
		if (content == null) {
			return null;
		}
		try {
			Cipher cipher = Cipher.getInstance("RSA");
			cipher.init(Cipher.DECRYPT_MODE, privateKey);
			return cipher.doFinal(content);
		} catch (NoSuchAlgorithmException | NoSuchPaddingException | InvalidKeyException | BadPaddingException | IllegalBlockSizeException e) {
			throw new RuntimeException(e);
		}
	}

	public static String decryptToString(String encrypt, PrivateKey privateKey) {
		if (encrypt == null) {
			return null;
		}
		byte[] bytes = decrypt(encrypt.getBytes(), privateKey);
		if (bytes == null) {
			return null;
		}
		return new String(bytes);
	}

}
