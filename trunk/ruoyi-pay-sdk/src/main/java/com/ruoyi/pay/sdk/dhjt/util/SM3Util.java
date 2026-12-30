package com.ruoyi.pay.sdk.dhjt.util;

import java.io.UnsupportedEncodingException;
import java.security.MessageDigest;
import java.security.NoSuchAlgorithmException;
import java.security.NoSuchProviderException;
import java.security.Security;

import org.bouncycastle.jce.provider.BouncyCastleProvider;
import org.bouncycastle.util.encoders.Hex;

/**
 * SM3 工具
 * 
 * 
 */
public class SM3Util {
	static {
		Security.addProvider(new BouncyCastleProvider());
	}

	private SM3Util() {
	}

	/**
	 * SM3 摘要结果
	 * 
	 * @param input
	 * @return
	 * @throws NoSuchProviderException
	 * @throws NoSuchAlgorithmException
	 */
	public static final String sm3(String input)
			{
		MessageDigest digest = null;
		try {
			digest = MessageDigest.getInstance("SM3", "BC");
		} catch (Exception e) {
			e.printStackTrace();
		}
		byte[] result=null;
		try {
			result = digest.digest(input.getBytes("utf-8"));
		} catch (UnsupportedEncodingException e) {
			e.printStackTrace();
		}
		return Hex.toHexString(result);
	}

	/**
	 * 利用java原生的类实现SHA256加密
	 * 
	 * @param input
	 *            加密后的报文
	 * @return
	 */
	public static final String SHA256(String input) {
		MessageDigest messageDigest;
		String encodestr = "";
		try {
			messageDigest = MessageDigest.getInstance("SHA-256");
			messageDigest.update(input.getBytes("utf-8"));
			encodestr = byte2Hex(messageDigest.digest());
		} catch (Exception e) {
			//e.printStackTrace();
		}
		return encodestr;
	}

	/**
	 * 将byte转为16进制
	 * 
	 * @param bytes
	 * @return
	 */
	private static String byte2Hex(byte[] bytes) {
		StringBuffer stringBuffer = new StringBuffer();
		String temp = null;
		for (int i = 0; i < bytes.length; i++) {
			temp = Integer.toHexString(bytes[i] & 0xFF);
			if (temp.length() == 1) {
				// 1得到一位的进行补0操作
				stringBuffer.append("0");
			}
			stringBuffer.append(temp);
		}
		return stringBuffer.toString();
	}

	/**
	 * @return
	 * @throws UnsupportedEncodingException 
	 * @throws NoSuchProviderException 
	 * @throws NoSuchAlgorithmException 
	 */
	public static String localMac(String input,String signType) throws Exception{
		if("SHA256".equals(signType)){
			return SHA256(input);
		}else{
			return sm3(input);
		}
	}
	
	public static void main(String[] args) {
		System.out.println(sm3("billDate=2021-11-05&billNo=4217202111051656020425957501&expireTime=2021-11-05 17:56:02&instMid=QRPAYDEFAULT&mid=8981200737221BM&msgId=4217&msgType=bills.getQRCode&notifyUrl=http://kuaibagongcheng.vipgz1.idcfengye.com/rest/pay/notify&requestTimestamp=2021-11-05 16:56:02&tid=01596460&totalAmount=1&version=20191031&walletOption=SINGLEetxD5XDAD3JK7ndQCa8etcjKEkcQ7Wph"));
	}
}
