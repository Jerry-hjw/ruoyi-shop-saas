package com.ruoyi.kuaidi100.enums;

/**
 * 发货单状态枚举
 */
public enum StateEnums {

    ON_WAY(0,"在途"),
    COLLECT(1,"揽收"),
    DIFFICULT(2,"疑难"),
    SIGN_FOR(3, "签收"),
    WITHDRAW(4, "退签"),
    DISPATCH(5, "派件"),
    RETURN(6, "退回"),
    SWITCH(7, "转投"),
    PENDING_CUSTOMS_CLEARANCE(10, "待清关"),
    DURING_CUSTOMS_CLEARANCE(11, "清关中"),
    CLEARED(12, "已清关"),
    CUSTOMS_CLEARANCE_EXCEPTION(13, "清关异常"),
    REFUSAL(14, "拒签")
    ;

    private Integer code;

    private String name;

    StateEnums(Integer code, String name) {
        this.code = code;
        this.name = name;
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
