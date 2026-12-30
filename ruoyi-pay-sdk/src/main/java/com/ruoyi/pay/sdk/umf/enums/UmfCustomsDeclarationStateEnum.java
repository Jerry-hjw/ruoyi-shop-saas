package com.ruoyi.pay.sdk.umf.enums;

/**
 * 联动支付报关状态枚举类
 *
 * @author yuelong.liang
 */
public enum UmfCustomsDeclarationStateEnum {

    // 海关已接受 - 报关中
    ACCEPTED("ACCEPTED ", "海关已接受"),
    // 已提交到海关 - 报关中
    SUBMITTED("SUBMITTED ", "已提交到海关"),
    // 报关成功
    SUCCESS("SUCCESS", "报关成功"),
    // 报关失败
    FAIL("FAIL", "报关失败");

    UmfCustomsDeclarationStateEnum(String code, String name) {
        this.code = code;
        this.name = name;
    }

    private String code;

    private String name;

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

    /**
     * 判断该枚举是否为报关中
     *
     * @param stateEnum 该枚举
     * @return boolean
     */
    public static boolean inProgress(UmfCustomsDeclarationStateEnum stateEnum) {
        if (stateEnum == null) {
            return false;
        }
        return UmfCustomsDeclarationStateEnum.ACCEPTED.equals(stateEnum) || UmfCustomsDeclarationStateEnum.SUBMITTED.equals(stateEnum);
    }

    /**
     * 根据 code 判断状态是否为报关中
     *
     * @param code code
     * @return boolean
     */
    public static boolean inProgress(String code) {
        if (code == null) {
            return false;
        }
        UmfCustomsDeclarationStateEnum enums = UmfCustomsDeclarationStateEnum.valueOf(code);
        return UmfCustomsDeclarationStateEnum.ACCEPTED.equals(enums) || UmfCustomsDeclarationStateEnum.SUBMITTED.equals(enums);
    }
}
