package com.ruoyi.shop.domain;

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
import java.util.Date;

/**
 * 快递公司对象 shop_express_company
 * 
 * @author ruoyi
 * @date 2021-03-30
 */
@Data
@ToString
@EqualsAndHashCode
@NoArgsConstructor
@Accessors(chain = true)
@TableName("shop_express_company")
@KeySequence(value = "seq_shop_express_company")
public class ShopExpressCompany implements Serializable {

private static final long serialVersionUID=1L;


    /** 快递公司id */
    @TableId(value = "id")
    private Long id;

    /** 创建时间 */
    private Date createTime;

    /** 公司标志 */
    @Excel(name = "公司标志")
    private String companyMark;

    /** 公司名称 */
    @Excel(name = "公司名称")
    private String companyName;

    /** 公司状态 */
    @Excel(name = "公司状态")
    private Long companyStatus;

    /** 排序 */
    @Excel(name = "排序")
    private Long companySequence;

    /** 公司类型 */
    @Excel(name = "公司类型")
    private String companyType;
    
    /** 公司类型 */
    @Excel(name = "公司简称")
    private String companyShortName;
}
