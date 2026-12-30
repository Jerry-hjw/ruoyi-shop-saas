package com.ruoyi.shop.utils;

import java.util.UUID;

public class GUIDUtil {

	/**
	 * 产生GUID
	 * 
	 * @return
	 */
	public static final String generateGUID() { 
		UUID uuid = UUID.randomUUID();
		
	    return uuid.toString().toUpperCase();
	}
	
	public static void main(String[] args) {
		System.out.println(generateGUID());
	}

}
