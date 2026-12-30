package com.ruoyi.shop.utils;

import java.text.ParsePosition;
import java.text.SimpleDateFormat;
import java.util.Date;

/**
 * 日期工具类
 *
 * @author brandon.zhang
 *
 */
public class DateUtil {

	/**
	 * 当前时间
	 *
	 * @return "yyyy-MM-dd HH:mm:ss"
	 */
	public static String currentDate() {
		SimpleDateFormat sdf = new SimpleDateFormat("yyyy-MM-dd HH:mm:ss");
		Date dt = new Date();

		return sdf.format(dt);
	}

	/**
	 * 日期转化为字符串
	 *
	 * @param date
	 * @return "yyyy-MM-dd HH:mm:ss"
	 */
	public static String formatDate(Date date) {
		SimpleDateFormat sdf = new SimpleDateFormat("yyyy-MM-dd HH:mm:ss");
		return sdf.format(date);
	}

	/**
	 * 日期转化为字符串
	 *
	 * @param date
	 * @return "yyyyMMddHHmmss"
	 */
	public static String getStringDate(Date date) {
		String strDate = formatDate(date);

		return strDate.replaceAll("[[\\s-:punct:]]","");
	}

	/**
	 * 判断一个字符串是否可以转成日期类型
	 *
	 * @param value
	 * @return
	 */
	public static boolean isDate(String value) {
        SimpleDateFormat sdf;
        ParsePosition pos = new ParsePosition(0);

        try {
            sdf = new SimpleDateFormat("yyyy-MM-dd HH:mm:ss");
            sdf.setLenient(false);
            Date date = sdf.parse(value, pos);

            if (date == null) {
                return false;
            } else {
                if (pos.getIndex() > sdf.format(date).length()) {
                	return false;
                }

                return true;
            }
        } catch (Exception e) {
            e.printStackTrace();

            return false;
        }
    }

	public static void main(String[] args) {
		Date dt = new Date();

		System.out.println("--->" + getStringDate(dt));
	}
}
