package com.rescue.util;

import java.text.SimpleDateFormat;
import java.util.Date;

/**
 * 日期时间工具类
 * 提供全局统一的时间格式化处理方法
 *
 * @author rescue
 */
public class DateUtil {

    /** 默认日期时间格式 */
    public static final String DEFAULT_PATTERN = "yyyy-MM-dd HH:mm:ss";
    /** 日期格式（不含时间） */
    public static final String DATE_PATTERN = "yyyy-MM-dd";
    /** 年月格式 */
    public static final String MONTH_PATTERN = "yyyy-MM";

    /**
     * 将Date格式化为字符串（使用默认格式）
     *
     * @param date 日期对象
     * @return 格式化后的日期字符串
     */
    public static String format(Date date) {
        return format(date, DEFAULT_PATTERN);
    }

    /**
     * 将Date格式化为字符串（指定格式）
     *
     * @param date    日期对象
     * @param pattern 格式模式
     * @return 格式化后的日期字符串
     */
    public static String format(Date date, String pattern) {
        if (date == null) {
            return "";
        }
        SimpleDateFormat sdf = new SimpleDateFormat(pattern);
        return sdf.format(date);
    }

    /**
     * 将字符串解析为Date（使用默认格式）
     *
     * @param dateStr 日期字符串
     * @return Date对象
     */
    public static Date parse(String dateStr) {
        return parse(dateStr, DEFAULT_PATTERN);
    }

    /**
     * 将字符串解析为Date（指定格式）
     *
     * @param dateStr 日期字符串
     * @param pattern 格式模式
     * @return Date对象
     */
    public static Date parse(String dateStr, String pattern) {
        try {
            SimpleDateFormat sdf = new SimpleDateFormat(pattern);
            return sdf.parse(dateStr);
        } catch (Exception e) {
            return null;
        }
    }

    /**
     * 获取当前时间的格式化字符串
     *
     * @return 格式化后的当前时间
     */
    public static String now() {
        return format(new Date());
    }
}
