package com.ruoyi.pay.sdk.umf.util;

import jcifs.util.Base64;

import java.nio.charset.StandardCharsets;
import java.security.*;
import java.security.cert.X509Certificate;

/**
 * 签名工具类
 * 使用指定的 PrivateKey 对字符串进行加密
 * 或者使用指定的 证书(X509Certificate) 与签名对数据进行验证
 *
 * @author yuelong.liang
 */
public class SignUtils {

	private SignUtils() {
	}

	public static String sign(PrivateKey privateKey, String data) {
		try {
			Signature e = Signature.getInstance("SHA256withRSA");
			e.initSign(privateKey);
			e.update(data.getBytes(HttpUtils.CHARSET));
			byte[] sign = e.sign();
			return Base64.encode(sign);
		} catch (NoSuchAlgorithmException | SignatureException | InvalidKeyException e) {
			throw new RuntimeException(e);
		}
	}

	public static boolean verify(X509Certificate certificate, String sign, String data) {
		if (sign == null) {
			return false;
		}
		try {
			Signature e = Signature.getInstance("SHA256withRSA");
			e.initVerify(certificate);
			e.update(data.getBytes(HttpUtils.CHARSET));
			return e.verify(Base64.decode(sign));
		} catch (NoSuchAlgorithmException | InvalidKeyException e) {
			throw new RuntimeException(e);
		} catch (SignatureException e) {
			e.printStackTrace();
			return false;
		}
	}

	/**
	 * 使用公钥验签
	 *
	 * @param key        PublicKey
	 * @param base64Sign 经过 base64 编码的签名字符串
	 * @param data       验签的数据
	 * @return 是否成功
	 */
	public static boolean verify(PublicKey key, String base64Sign, String data) {
		if (base64Sign == null) {
			return false;
		}
		if (data == null) {
			return false;
		}
		try {
			Signature e = Signature.getInstance("SHA256withRSA");
			e.initVerify(key);
			e.update(data.getBytes(StandardCharsets.UTF_8));
			return e.verify(Base64.decode(base64Sign));
		} catch (NoSuchAlgorithmException | InvalidKeyException e) {
			throw new RuntimeException(e);
		} catch (SignatureException e) {
			e.printStackTrace();
			return false;
		}
	}

}
