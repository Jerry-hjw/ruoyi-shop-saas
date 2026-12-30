package com.ruoyi.model.exception;

import java.util.regex.Matcher;
import java.util.regex.Pattern;

/**
 * API响应码枚举
 * @author Ben.
 *
 */
public enum ApiErrorCode {
    CODE_00("00", "處理成功"),
    CODE_01("01", "{0}"),
    CODE_02("02", "【{0}】參數不正確，錯誤描述【{1}】"),
    CODE_03("03", "账户信息不对应"),
    CODE_401("401", "token授權已過期"),
    CODE_402("402", "验签失败"),
    CODE_403("403", "獲取信息失敗,請重新登錄"),
    CODE_500("500", "系统處理發生错误");

    private String code;
    private String message;

    private ApiErrorCode(String code, String message) {
        this.code = code;
        this.message = message;
    }

    public static ApiErrorCode convert(String code) {
        for (ApiErrorCode s : values()) {
            if (s.getCode().equals(code)) {
                return s;
            }
        }
        return null;
    }

    public String getCode() {
        return code;
    }

    public void setCode(String code) {
        this.code = code;
    }

    public String getMessage() {
        return message;
    }

    public void setMessage(String message) {
        this.message = message;
    }

    /**
     * 获取枚举名称的code
     */
    public String getEnumNameCode() {
        String errorCodeEnumName = this.name();
        Pattern regex = Pattern.compile("(.+)_(.+_.+)");
        Matcher matcher = regex.matcher(errorCodeEnumName);
        if (matcher.matches()) {
            return matcher.group(2);
        } else {
            return this.getCode();
        }
    }

}
