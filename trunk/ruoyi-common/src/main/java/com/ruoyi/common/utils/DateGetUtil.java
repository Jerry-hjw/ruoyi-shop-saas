package com.ruoyi.common.utils;

import org.apache.commons.lang3.time.DateFormatUtils;

import java.util.Calendar;
import java.util.Date;

/**
 * 日期获取工具
 * 多线程安全
 *
 * @author yuelong.liang
 */
public class DateGetUtil {

    /**
     * 复用 Calendar 对象
     */
    private static final Calendar C = Calendar.getInstance();

    /**
     * 获取当前年 - yyyy
     *
     * @return 当前年份
     */
    public static String getYear() {
        return getYear(System.currentTimeMillis());
    }

    /**
     * 获取指定日期年
     *
     * @param date java.util.Date 对象
     * @return 指定日期年份
     */
    public static String getYear(Date date) {
        return getYear(date.getTime());
    }

    /**
     * 获取指定日期年
     *
     * @param millis 指定日期毫秒数
     * @return 指定日期年份
     */
    public static String getYear(long millis) {
        return Integer.toString(get(millis, Calendar.YEAR));
    }

    /**
     * 获取当月 - MM
     *
     * @return 当前月份
     */
    public static String getMonth() {
        return getMonth(System.currentTimeMillis());
    }

    /**
     * 获取指定日期月份 - MM
     *
     * @param date 指定日期的 java.util.Date 对象
     * @return 指定日期月份
     */
    public static String getMonth(Date date) {
        return getMonth(date.getTime());
    }

    /**
     * 获取指定日期月份 - MM
     *
     * @param millis 指定日期的毫秒数
     * @return 指定日期月份
     */
    public static String getMonth(long millis) {
        return Integer.toString(get(millis, Calendar.MONTH) + 1);
    }

    /**
     * 获取当日 - dd
     *
     * @return 当日
     */
    public static String getDayOfMonth() {
        return getDayOfMonth(System.currentTimeMillis());
    }

    /**
     * 获取指定日 - dd
     *
     * @param date 指定日期的 java.util.Date 对象
     * @return 指定日
     */
    public static String getDayOfMonth(Date date) {
        return getDayOfMonth(date.getTime());
    }

    /**
     * 获取指定日 - dd
     *
     * @param millis 指定日期的毫秒数
     * @return 指定日
     */
    public static String getDayOfMonth(long millis) {
        return Integer.toString(get(millis, Calendar.DAY_OF_MONTH));
    }

    /**
     * 获取当前年月 - yyyy-MM
     *
     * @return 当前年月
     */
    public static String getYearMonth() {
        return getYearMonth(System.currentTimeMillis());
    }

    /**
     * 获取指定时间年月 - yyyy-MM
     *
     * @param date 指定日期的 java.util.Date 对象
     * @return 当前年月
     */
    public static String getYearMonth(Date date) {
        return getYear(date.getTime());
    }

    /**
     * 获取指定时间年月 - yyyy-MM
     *
     * @param millis 指定日期的毫秒数
     * @return 指定时间年月
     */
    public static String getYearMonth(long millis) {
        return timeToString(get(millis, Calendar.YEAR, Calendar.MONTH));
    }

    /**
     * 获取当前月日 - MM-dd
     *
     * @return 当前月日
     */
    public static String getMonthDay() {
        return getMonthDay(System.currentTimeMillis());
    }

    /**
     * 获取指定日期月日 - MM-dd
     *
     * @param date 指定日期的 java.util.Date 对象
     * @return 指定时间月日
     */
    public static String getMonthDay(Date date) {
        return getMonthDay(date.getTime());
    }

    /**
     * 获取指定日期月日 - MM-dd
     *
     * @return 指定时间月日
     */
    public static String getMonthDay(long currentTimeMillis) {
        return timeToString(get(currentTimeMillis, Calendar.MONTH, Calendar.DAY_OF_MONTH));
    }

    /**
     * 获取当前年日 - yyyy-dd
     *
     * @return 当前年日
     */
    public static String getYearDay() {
        return getYearDay(System.currentTimeMillis());
    }

    /**
     * 获取指定年日 - yyyy-dd
     *
     * @return 指定时间年日
     */
    public static String getYearDay(Date date) {
        return getYearDay(date.getTime());
    }

    /**
     * 获取指定年日 - yyyy-dd
     *
     * @return 指定时间年日
     */
    public static String getYearDay(long millis) {
        return timeToString(get(millis, Calendar.YEAR, Calendar.DAY_OF_MONTH));
    }

    /**
     * 获取当前年月日 - yyyy-MM-dd
     *
     * @return 当前年月日
     */
    public static String getYearMonthDay() {
        return getYearMonthDay(System.currentTimeMillis());
    }

    /**
     * 获取指定日期年月日
     *
     * @param date 指定日期的 java.util.Date 对象
     * @return 指定时间年月日
     */
    public static String getYearMonthDay(Date date) {
        return getYearMonthDay(date.getTime());
    }

    /**
     * 获取指定日期年月日
     *
     * @param millis 指定日期的毫秒数
     * @return 指定时间年月日
     */
    public static String getYearMonthDay(long millis) {
        return timeToString(get(millis, Calendar.YEAR, Calendar.MONDAY, Calendar.DAY_OF_MONTH));
    }

    /**
     * 获取当前时间
     *
     * @return 当前时间字符串
     */
    public static String getTime() {
        return getTime(System.currentTimeMillis());
    }

    /**
     * 获取指定日期格式时间 - yyyy-MM-dd HH:mm:ss
     */
    public static String getTime(Date date) {
        return getTime(date.getTime());
    }

    /**
     * 获取指定日期格式时间 - yyyy-MM-dd HH:mm:ss
     */
    private static String getTime(long millis) {
        return timeToString(get(millis, Calendar.YEAR, Calendar.MONTH, Calendar.DAY_OF_MONTH, Calendar.HOUR_OF_DAY,
                Calendar.MINUTE, Calendar.SECOND));
    }

    /**
     * 给 c 设置时间，然后获取指定日期字段值
     * 如：获取当前时间的月份
     * <p>
     * get(new Date().getTime(), Calendar.DAY_OF_MONTH)
     * <p>
     * 如果当前为 5 号，则返回 5
     *
     * @param millis 当前日期毫秒数
     * @param field  获取的日期字段，如 Calendar.DATE_OF_MONTH
     * @return 获取的日期字段值
     */
    public static int get(long millis, int field) {
        synchronized ( C ) {
            C.setTimeInMillis(millis);
            return C.get(field);
        }
    }

    /**
     * 获取指定时间的指定日期字段值
     * 如：获取年月日
     * <p>
     * get(new Date().getTime(), Calendar.YEAR, Calendar.MONTH, Calendar.DAY_OF_MONTH)
     * <p>
     * 如果当前时间为 2019 年 4 月 12 号
     * 则返回数组：[2019, 4, 12]
     * 根据Calendar 月份 -1 的尿性，获取到月份时会自行 + 1
     *
     * @param millis 当前日期毫秒数
     * @param fields 获取的日期字段值，可以多个
     * @return 获取的日期字段值数组
     */
    public static int[] get(long millis, int... fields) {
        int[] values = new int[fields.length];
        synchronized ( C ) {
            C.setTimeInMillis(millis);
            for (int i = 0; i < fields.length; i++) {
                if (fields[i] == Calendar.MONTH) {
                    values[i] = C.get(fields[i]) + 1;
                } else {
                    values[i] = C.get(fields[i]);
                }
            }
        }
        return values;
    }

    /**
     * 将 int 数组转换成 String
     * 使用 SpringBuilder 进行字符串拼接，并且个位进行补零，分隔符为 -
     * 如：
     * timeToString(new int[]{2019, 12, 15})
     * 返回：2019-12-15
     *
     * @param array int 数组
     * @return 拼接后的字符串
     */
    public static String timeToString(int... array) {
        return timeToString('-', array);
    }

    /**
     * 将 int 数组转换成 String
     * 使用 SpringBuilder 进行字符串拼接,并且个位进行补零
     * 如：有 int 数组：[2019,4,12]
     *
     *  timeToString('-', {2019, 4, 12})
     *
     * 返回：2019-04-12
     *
     * @param separator 字符串拼接分隔符
     * @param array int 数组
     * @return 拼接后的字符串
     */

    /**
     * 常量 10, 阿里规范魔法值不能直接出现在代码中
     */
    private static final int TEN = 10;

    public static String timeToString(char separator, int... array) {
        StringBuilder str = new StringBuilder(array.length * 2 + array.length + 2);
        for (int i = 0; i < array.length - 1; i++) {
            if (array[i] < TEN) {
                str.append('0');
            }
            str.append(array[i]).append(separator);
        }
        if (array[array.length - 1] < TEN) {
            str.append('0');
        }
        return str.append(array[array.length - 1]).toString();
    }

    /**
     * 获取今日的 Date
     * 重置时分秒
     *
     * @return Date
     */
    public static Date getDateYearMonthDay() {
        return getDateYearMonthDay(System.currentTimeMillis());
    }

    /**
     * 将指定日期的时分秒重置后返回
     * 不修改传入的 date 对象
     *
     * @param date date
     * @return Date
     */
    public static Date getDateYearMonthDay(Date date) {
        return getDateYearMonthDay(date.getTime());
    }

    /**
     * 获取重置时分秒后的日期
     *
     * @return Date
     */
    public static Date getDateYearMonthDay(long millis) {
        synchronized ( C ) {
            C.setTimeInMillis(millis);
            C.set(Calendar.HOUR_OF_DAY, 0);
            C.set(Calendar.MINUTE, 0);
            C.set(Calendar.SECOND, 0);
            C.set(Calendar.MILLISECOND, 0);
            return C.getTime();
        }
    }

    /**
     * 获取当天零点零分零秒
     */
    public static Date getTodayZero(){
        Calendar calendar = Calendar.getInstance();
        calendar.setTime(new Date());
        calendar.set(Calendar.HOUR_OF_DAY, 0);
        calendar.set(Calendar.MINUTE, 0);
        calendar.set(Calendar.SECOND, 0);
        calendar.set(Calendar.MILLISECOND,0);
        Date zero = calendar.getTime();
        return zero;
    }

    /**
     * 获取当月的1号零点零分零秒
     */
    public static Date getMonthZero(){
        Calendar calendar = Calendar.getInstance();
        calendar.setTime(new Date());
        calendar.set(Calendar.DATE, 1);
        calendar.set(Calendar.HOUR_OF_DAY, 0);
        calendar.set(Calendar.MINUTE, 0);
        calendar.set(Calendar.SECOND, 0);
        calendar.set(Calendar.MILLISECOND,0);
        Date zero = calendar.getTime();
        return zero;
    }

    //判断当月有多少天

    public static int getMonthDays() {
        Date date = new Date();
        int year = Integer.parseInt(DateFormatUtils.format(date,"yyyy"));
        int month = Integer.parseInt(DateFormatUtils.format(date,"MM"));
        if (month == 2) {

            if ((year % 4 == 0 && year % 100 != 0) || (year % 400 == 0)) {

                return 29;

            } else {

                return 28;

            }

        } else if (month == 4 || month == 6 || month == 9 || month == 11) {

            return 30;

        } else {

            return 31;

        }

    }


}

