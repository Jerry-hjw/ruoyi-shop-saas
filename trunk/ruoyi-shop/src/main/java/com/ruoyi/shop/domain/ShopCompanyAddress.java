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

/**
 * 公司收发货地址对象 shop_company_address
 * 
 * @author ruoyi
 * @date 2021-03-10
 */
@Data
@ToString
@EqualsAndHashCode
@NoArgsConstructor
@Accessors(chain = true)
@TableName("shop_company_address")
@KeySequence(value = "seq_shop_company_address")
public class ShopCompanyAddress implements Serializable {

private static final long serialVersionUID=1L;


    /** $column.columnComment */
    @TableId(value = "id")
    private Long id;

    /** 地址名称 */
    @Excel(name = "地址名称")
    private String addressName;

    /** 默认发货地址：0->否；1->是 */
    @Excel(name = "默认发货地址：0->否；1->是")
    private Integer sendStatus;

    /** 是否默认收货地址：0->否；1->是 */
    @Excel(name = "是否默认收货地址：0->否；1->是")
    private Integer receiveStatus;

    /** 收发货人姓名 */
    @Excel(name = "收发货人姓名")
    private String name;

    /** 收货人电话 */
    @Excel(name = "收货人电话")
    private String phone;

    /** 省/直辖市 */
    @Excel(name = "省/直辖市")
    private String province;

    /** 市 */
    @Excel(name = "市")
    private String city;

    /** 区 */
    @Excel(name = "区")
    private String region;

    /** 详细地址 */
    @Excel(name = "详细地址")
    private String detailAddress;
}
