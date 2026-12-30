package com.ruoyi.shop.utils;

import com.ruoyi.common.utils.sign.Base64;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import java.io.UnsupportedEncodingException;
import java.security.MessageDigest;
import java.security.NoSuchAlgorithmException;

public class WarehouseDigest {
	private static final Logger logger = LoggerFactory.getLogger(WarehouseDigest.class);

	public static String pushDigest(String str, String secretKey) throws NoSuchAlgorithmException, UnsupportedEncodingException {
		String data = str + secretKey;
		
		return getMD5Str(data);
	}
	
	public static String callBackDigest(String str, String secretKey) throws NoSuchAlgorithmException, UnsupportedEncodingException {
		String data = str + secretKey;
		
		return getMD5Str(data);
	}
	
	public static String getMD5Str(String strData) throws NoSuchAlgorithmException, UnsupportedEncodingException{
        MessageDigest messageDigest = MessageDigest.getInstance("MD5");
        String encdeStr;
        
        byte[] hash = messageDigest.digest(strData.getBytes("UTF-8"));
        encdeStr = Base64.encode(hash);
        
        logger.info(">>" + encdeStr);
        
        return encdeStr;
	}
	
	public static void main(String[] args) {
		String str = "{\"orders\": [{\"orderNo\": '20210524173323474',\"states\": 'Picked',\"statesMsg\": '已捡货'},{\"orderNo\": '20210524175617888',\"states\": 'loading',\"statesMsg\": '已发运'}]}__REDACTED_SECRET__";
		
		try {
			System.out.println("--->" + getMD5Str(str));
		} catch (NoSuchAlgorithmException | UnsupportedEncodingException e) {
			e.printStackTrace();
		}
	}

}
