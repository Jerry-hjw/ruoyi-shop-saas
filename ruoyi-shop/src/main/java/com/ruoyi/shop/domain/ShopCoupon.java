package com.ruoyi.shop.domain;

import com.baomidou.mybatisplus.annotation.KeySequence;
import com.baomidou.mybatisplus.annotation.TableField;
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
import java.math.BigDecimal;
import java.util.Date;


/**
 * 優惠券对象 shop_coupon
 *
 * @author ruoyi
 * @date 2020-12-22
 */
@Data
@ToString
@EqualsAndHashCode
@NoArgsConstructor
@Accessors(chain = true)
@TableName("shop_coupon")
@KeySequence(value = "seq_shop_coupon")
public class ShopCoupon implements Serializable {

    private static final long serialVersionUID = 1L;

    /**
     * ID
     */
    @TableId(value = "id")
    private Long id;

    /**
     * 优惠券类型；0->普通优惠券；1->运费券
     */
    @Excel(name = "优惠券类型")
    private Integer type;

    /**
     * 优惠券获取类型；0->全场赠券；1->会员赠券；2->购物赠券；3->注册赠券 （1 2暂不用 20210415）
     */
    @Excel(name = "优惠券获取类型")
    private Integer gainType;

    /**
     * 优惠券名称
     */
    @Excel(name = "优惠券名称")
    private String name;

    /**
     * 使用平台：0->全部；1->移动；2->PC
     */
    @Excel(name = "使用平台")
    private Integer platform;

    /**
     * 优惠券剩余数量
     */
    @Excel(name = "优惠券剩余数量")
    private Long count;

    /**
     * 金额
     */
    @Excel(name = "金额")
    private BigDecimal amount;

    /**
     * 每人限领张数
     */
    @Excel(name = "每人限领张数")
    private Long perLimit;

    /**
     * 使用门槛；0表示无门槛
     */
    @Excel(name = "使用门槛")
    private BigDecimal minPoint;

    /**
     * 状态（0停用 1开启）
     */
    private Integer status;

    /**
     * 開始時間
     */
    @Excel(name = "開始時間", width = 30, dateFormat = "yyyy-MM-dd HH:mm:ss")
    @JsonFormat(pattern = "yyyy-MM-dd HH:mm:ss")
    private Date startTime;

    /**
     * 結束時間
     */
    @Excel(name = "結束時間", width = 30, dateFormat = "yyyy-MM-dd HH:mm:ss")
    @JsonFormat(pattern = "yyyy-MM-dd HH:mm:ss")
    private Date endTime;

    /**
     * 优惠类型：0->固定面值满减；1->满件折 2->满额折
     */
    @Excel(name = "优惠类型")
    private Integer discountType;

    /**
     * 使用类型：0->全场通用；1->指定分类；2->指定商品；3->指定品牌
     */
    @Excel(name = "使用类型")
    private Integer useType;

    /**
     * 备注
     */
    @Excel(name = "备注")
    private String note;

    /**
     * 发行数量
     */
    @Excel(name = "发行数量")
    private Long publishCount;

    /**
     * 已使用数量
     */
    @Excel(name = "已使用数量")
    private Long useCount;

    /**
     * 领取数量
     */
    @Excel(name = "领取数量")
    private Long receiveCount;

    /**
     * 可以领取的日期
     */
    @Excel(name = "可以领取的日期", width = 30, dateFormat = "yyyy-MM-dd")
    @JsonFormat(pattern = "yyyy-MM-dd")
    private Date enableTime;

    /**
     * 优惠码
     */
    @Excel(name = "优惠码")
    private String code;

    /**
     * 可领取的会员类型：0->无限时
     */
    @Excel(name = "可领取的会员类型")
    private Integer memberLevel;

    /**
     * 指定分类    分類ID
     * 指定商品    商品ID
     */
    @TableField(exist = false)
    private Long[] ids;

    /**
     * 有效日期範圍（0：beginTime，1：endTime）
     */
    @TableField(exist = false)
    private Date[] timeArr;

    private Date createTime;

    private Integer auditStatus;

    @TableField(exist = false)
    private Integer flag;

    /**
     * 期限状态
     */
    @TableField(exist = false)
    private Integer dueTimeStatus;

}
