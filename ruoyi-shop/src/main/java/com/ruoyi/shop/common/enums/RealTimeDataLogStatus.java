package com.ruoyi.shop.common.enums;

/**
 * 海关获取商品详情日志状态
 */
public enum RealTimeDataLogStatus {
    PARAM_GOT(0,"已接受收海关的请求参数"),
    DATA_SENT(1,"已推送数据到海关"),
    ;


    private Integer code;
    private String name;

    RealTimeDataLogStatus(Integer code, String name) {
        this.code = code;
        this.name = name;
    }

    public static RealTimeDataLogStatus convert(Integer code) {
        for (RealTimeDataLogStatus obj : values()) {
            if (obj.code.equals(code))
                return obj;
        }
        return PARAM_GOT;
    }

    public Integer getCode() {
        return code;
    }

    public void setCode(Integer code) {
        this.code = code;
    }

    public String getName() {
        return name;
    }

    public void setName(String name) {
        this.name = name;
    }
}
