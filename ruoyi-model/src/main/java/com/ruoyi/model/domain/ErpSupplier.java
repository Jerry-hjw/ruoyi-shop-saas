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
 * 【供应商】对象 erp_supplier
 *
 * @author ruoyi
 * @date 2021-09-15
 */
@Data
@ToString
@EqualsAndHashCode
@NoArgsConstructor
@Accessors(chain = true)
@TableName("erp_supplier")
@KeySequence(value = "seq_erp_supplier")
public class ErpSupplier implements Serializable {

    private static final long serialVersionUID = 1L;


    /**
     * 主键id
     */
    @TableId(value = "id")
    private Long id;

    /**
     * 供应商编号
     */
    @Excel(name = "供应商编号")
    private String code;

    /**
     * 供应商名称
     */
    @Excel(name = "供应商名称")
    private String name;

    /**
     * 国家
     */
    @Excel(name = "国家")
    private String country;

    /**
     * 联系人
     */
    @Excel(name = "联系人")
    private String contact;

    /**
     * 联系地址
     */
    @Excel(name = "联系地址")
    private String contactAddress;

    /**
     * 手机
     */
    @Excel(name = "手机")
    private String mobile;

    /**
     * 座机
     */
    @Excel(name = "座机")
    private String phone;

    /**
     * email
     */
    @Excel(name = "email")
    private String email;

    /**
     * 开户银行
     */
    @Excel(name = "开户银行")
    private String depositBank;

    /**
     * 开户账号
     */
    @Excel(name = "开户账号")
    private String depositAccount;

    @Excel(name = "开户行地址")
    private String bankAddress;

    @Excel(name = "开户行Swift Code")
    private String bankSwiftCode;

    /**
     * 应付款币种
     */
    private String payableCurrency;

    /**
     * 应付款余额
     */
    private BigDecimal payableBalance;

    /**
     * 状态
     */
    @Excel(name = "状态", readConverterExp = "1=开启,0=禁用")
    private Integer status;

    /**
     * 创建时间
     */
    private Date createTime;

    /**
     * 更新时间
     */
    private Date updateTime;

    /**
     * 备注
     */
    @Excel(name = "备注")
    private String remark;

}
