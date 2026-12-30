package com.ruoyi.pos.model;

import io.swagger.annotations.ApiModelProperty;
import lombok.Data;

@Data
public class PrintConfigModel {
    /** 打印速度 */
    private Integer printSpeed;

    /** 打印黑度 */
    private Integer printDarkness;

    /** 打印机分辨率 */
    private Integer printDpi;

    /** 标签高度 */
    private Float labelHeight;

    /** 标签宽度 */
    private Float labelWidth;

    /** 标签间隙 */
    private Float gapHeight;

    /** 名称X坐标 */
    private Float nameX;

    /** 名称Y坐标 */
    private Float nameY;

    /** 编码X坐标 */
    private Float codeX;

    /** 编码Y坐标 */
    private Float codeY;

    /** 标签文字字号 */
    private Float nameFontSize;

    /** 标签文字是否支持多行 */
    private Boolean nameIsMultiLine;

    /** 标签支持多行最大长度 */
    private Integer nameMaxLength;

    /** 条码横向缩放系数 */
    private Integer codeScale;

    /** RFID锁定密码 */
    private String rfidLockPwd;
}
