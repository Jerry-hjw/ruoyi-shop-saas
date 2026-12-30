package com.ruoyi.shop.common.enums;

public enum CustomsEnum {
	MSG_20001(20001,"报文类型错误"),
    MSG_20002(20002,"报文数据为空"),
    MSG_20003(20003,"报文验签错误"),
    MSG_20004(20004,"订单不存在"),
    MSG_20005(20005, "快递公司不存在"),
	MSG_20006(20006, "订单状态不正确"),
	MSG_20007(20007, "发货单不存在"),
	MSG_20099(20099, "未知错误，请联系管理员");

    private Integer code;

    private String name;

    CustomsEnum(Integer code, String name) {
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
