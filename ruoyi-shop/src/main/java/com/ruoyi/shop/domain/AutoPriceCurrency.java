package com.ruoyi.shop.domain;

import com.baomidou.mybatisplus.annotation.KeySequence;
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
 * 自动调价货币表对象 auto_price_currency
 *
 * @author ruoyi
 * @date 2023-09-21
 */
@Data
@ToString
@EqualsAndHashCode
@NoArgsConstructor
@Accessors(chain = true)
@TableName("auto_price_currency")
@KeySequence(value = "seq_auto_price_currency")
public class AutoPriceCurrency implements Serializable {

private static final long serialVersionUID=1L;


    /** 货币代码id */
    private Long id;

    /** 货币代码 */
    @Excel(name = "货币代码")
    private String currencyCode;

    /** 货币中文名称 */
    @Excel(name = "货币中文名称")
    private String currencyName;

    /** 货币英文名称 */
    @Excel(name = "货币英文名称")
    private String currencyNameEn;

    /** 创建时间 */
    private Date createTime;

    /** 更新时间 */
    private Date updateTime;

    /** 货币状态（0正常 1停用） */
    @Excel(name = "货币状态" , readConverterExp = "0=正常,1=停用")
    private String status;

    /** 排序 */
    @Excel(name = "排序")
    private Long sort;
}
