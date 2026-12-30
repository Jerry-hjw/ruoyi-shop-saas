package com.ruoyi.shop.domain;

import com.baomidou.mybatisplus.annotation.KeySequence;
import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableName;
import com.fasterxml.jackson.annotation.JsonFormat;
import com.ruoyi.common.annotation.Excel;
import lombok.Data;
import lombok.EqualsAndHashCode;
import lombok.NoArgsConstructor;
import lombok.ToString;
import lombok.experimental.Accessors;

import java.io.Serializable;
import java.util.Date;

/**
 * 会员收货地址对象 shop_member_receive_address
 *
 * @author ruoyi
 * @date 2021-03-09
 */
@Data
@ToString
@EqualsAndHashCode
@NoArgsConstructor
@Accessors(chain = true)
@TableName("shop_member_receive_address")
@KeySequence(value = "seq_shop_member_receive_address")
public class ShopMemberReceiveAddress implements Serializable {

private static final long serialVersionUID=1L;


    /** $column.columnComment */
    @TableId(value = "id")
    private Long id;

    /** $column.columnComment */
    @Excel(name = "${comment}" , readConverterExp = "$column.readConverterExp()")
    private Long memberId;

    /** 收货人名称 */
    @Excel(name = "收货人名称")
    private String name;

    /** $column.columnComment */
    @Excel(name = "收货人名称")
    private String phoneNumber;

    /** 是否为默认 */
    @Excel(name = "是否为默认:1为默认")
    private Integer defaultStatus;

    /** 邮政编码 */
    @Excel(name = "邮政编码")
    private String postCode;

    /** 省份/直辖市 */
    @Excel(name = "省份/直辖市")
    private String province;

    /** 城市 */
    @Excel(name = "城市")
    private String city;

    /** 区 */
    @Excel(name = "区")
    private String region;

    /** 详细地址(街道) */
    @Excel(name = "详细地址(街道)")
    private String detailAddress;

    /** 详细地址(街道) */
    @Excel(name = "创建时间")
    @JsonFormat(pattern = "yyyy-MM-dd HH:mm:ss")
    private Date createTime;

    /** 地区编码 */
    @Excel(name = "地区编码")
    private String areaCode;
}
