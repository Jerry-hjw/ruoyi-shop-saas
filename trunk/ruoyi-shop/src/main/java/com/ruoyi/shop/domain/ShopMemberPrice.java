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
import java.math.BigDecimal;
import java.util.Date;

/**
 * 商品会员价格对象 shop_member_price
 * 
 * @author ruoyi
 * @date 2020-12-22
 */
@Data
@ToString
@EqualsAndHashCode
@NoArgsConstructor
@Accessors(chain = true)
@TableName("shop_member_price")
@KeySequence(value = "seq_shop_member_price")
public class ShopMemberPrice implements Serializable {

private static final long serialVersionUID=1L;


    /** 主键 */
    @TableId(value = "id")
    private Long id;

    /** 商品ID */
    @Excel(name = "商品ID")
    private Long productId;

    /** 会员等级ID */
    @Excel(name = "会员等级ID")
    private Long memberLevelId;

    /** 会员价格 */
    @Excel(name = "会员价格")
    private BigDecimal memberPrice;

    /** 会员等级名称 */
    @Excel(name = "会员等级名称")
    private String memberLevelName;

    /** 创建时间 */
    private Date createTime;
}
