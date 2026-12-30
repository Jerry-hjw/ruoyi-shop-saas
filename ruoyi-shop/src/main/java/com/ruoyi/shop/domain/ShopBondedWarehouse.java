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

/**
 * 商品保税仓管理对象 shop_bonded_warehouse
 *
 * @author ruoyi
 * @date 2021-04-16
 */
@Data
@ToString
@EqualsAndHashCode
@NoArgsConstructor
@Accessors(chain = true)
@TableName("shop_bonded_warehouse")
@KeySequence(value = "seq_shop_bonded_warehouse")
public class ShopBondedWarehouse extends ShopSuperWarehouse implements Serializable {

    private static final long serialVersionUID = 1L;

    /**
     * 仓库代码
     */
    @Excel(name = "仓库代码")
    private String warehouseCode;

    /**
     * 账册编号
     */
    @Excel(name = "账册编号")
    private String booksNo;

    /**
     * 海关生成货号
     */
    @Excel(name = "海关生成货号")
    private String customsNo;

    /**
     * 备案结果
     */
    @Excel(name = "备案结果")
    private Integer recordResult;

    /**
     * 备案结果信息
     */
    @Excel(name = "备案结果信息")
    private String recordResultMessage;

    /**
     * 申报结果
     */
    @Excel(name = "申报结果")
    private Integer declareResult;

    /**
     * 申报结果信息
     */
    @Excel(name = "申报结果信息")
    private String declareResultMessage;

    /**
     * 原产国代码
     */
    @Excel(name = "原产国代码")
    private String countryCode;

    /**
     * 贸易国代码
     */
    @Excel(name = "贸易国代码")
    private String tradeCountryCode;

}
