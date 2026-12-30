package com.ruoyi.model.domain;

import com.baomidou.mybatisplus.annotation.KeySequence;
import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableName;
import com.ruoyi.common.annotation.Excel;
import lombok.Data;
import lombok.EqualsAndHashCode;
import lombok.NoArgsConstructor;
import lombok.ToString;
import lombok.experimental.Accessors;

import java.io.Serializable;
import java.math.BigDecimal;
import java.util.Date;

/**
 * 【打印机参数】对象 erp_print_setting
 *
 * @author ruoyi
 * @date 2021-12-13
 */
@Data
@ToString
@EqualsAndHashCode
@NoArgsConstructor
@Accessors(chain = true)
@TableName("erp_print_setting")
@KeySequence(value = "seq_erp_print_setting")
public class ErpPrintSetting implements Serializable {

    private static final long serialVersionUID = 1L;


    /**
     * 主键id
     */
    @TableId(value = "id")
    private Long id;

    /**
     * 标签类型
     */
    @Excel(name = "标签类型")
    private Integer printLabelType;

    /**
     * 打印速度
     */
    @Excel(name = "打印速度")
    private Integer printSpeed;

    /**
     * 打印黑度
     */
    @Excel(name = "打印黑度")
    private Integer printDarkNess;

    /**
     * 打印机分辨率
     */
    @Excel(name = "打印机分辨率")
    private Integer printDpi;

    /**
     * 标签高度
     */
    @Excel(name = "标签高度")
    private BigDecimal labelHeight;

    /**
     * 标签宽度
     */
    @Excel(name = "标签宽度")
    private BigDecimal labelWidth;

    /**
     * 标签间隙
     */
    @Excel(name = "标签间隙")
    private BigDecimal gapHeight;

    /**
     * 名称X轴坐标
     */
    @Excel(name = "名称X轴坐标")
    private BigDecimal nameX;

    /**
     * 名称Y轴坐标
     */
    @Excel(name = "名称Y轴坐标")
    private BigDecimal nameY;

    /**
     * 编码X轴坐标
     */
    @Excel(name = "编码X轴坐标")
    private BigDecimal codeX;

    /**
     * 编码Y轴坐标
     */
    @Excel(name = "编码Y轴坐标")
    private BigDecimal codeY;

    /**
     * 标签文字字号
     */
    @Excel(name = "标签文字字号")
    private BigDecimal nameFontSize;

    /**
     * 标签文字是否支持多行
     */
    @Excel(name = "标签文字是否支持多行")
    private String nameIsMultiLine;

    /**
     * 标签支持多行最大长度
     */
    @Excel(name = "标签支持多行最大长度")
    private Integer nameMaxLength;

    /**
     * 标签条码横向缩放系数
     */
    @Excel(name = "标签条码横向缩放系数")
    private Integer codeScale;

    /**
     * 标签锁定密码
     */
    @Excel(name = "标签锁定密码")
    private String rfidLockPwd;

    /**
     * 创建时间
     */
    private Date createTime;
}
