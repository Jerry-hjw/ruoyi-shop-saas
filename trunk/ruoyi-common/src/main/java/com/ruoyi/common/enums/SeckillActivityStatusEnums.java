package com.ruoyi.common.enums;

public enum SeckillActivityStatusEnums {

    // 已关闭
    NOT_START("0", "未開始"),
    IN_PROGRESS("1", "已開始"),
    STOP("2", "已暫停"),
    THE_END("3", "已結束"),
    OFF_SHELF("4","下架");

    private String code;

    private String name;

    SeckillActivityStatusEnums(String code, String name) {
        this.code = code;
        this.name = name;
    }

    public static SeckillActivityStatusEnums convert(String code) {
        for (SeckillActivityStatusEnums seckillActivityEnums : values()) {
            if (seckillActivityEnums.code.equals(code)) {
                return seckillActivityEnums;
            }
        }
        return THE_END;
    }

    public String getCode() {
        return code;
    }

    public void setCode(String code) {
        this.code = code;
    }

    public String getName() {
        return name;
    }

    public void setName(String name) {
        this.name = name;
    }
}
