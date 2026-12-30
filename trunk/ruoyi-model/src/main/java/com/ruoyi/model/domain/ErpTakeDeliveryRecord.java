package com.ruoyi.model.domain;

import com.baomidou.mybatisplus.annotation.KeySequence;
import com.baomidou.mybatisplus.annotation.TableField;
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
import java.util.List;

/**
 * 【请填写功能名称】对象 shop_take_delivery_record
 *
 * @author ruoyi
 * @date 2021-05-29
 */
@Data
@ToString
@EqualsAndHashCode
@NoArgsConstructor
@Accessors(chain = true)
@TableName("shop_take_delivery_record")
@KeySequence(value = "seq_shop_take_delivery_record")
public class ErpTakeDeliveryRecord implements Serializable {

    private static final long serialVersionUID = 1L;

    /**
     * 主键id
     */
    @Excel(name = "提货单编号", sort = 1)
    private Long id;

    /**
     * 订单id
     */
    private Long orderId;

    /**
     * 订单编号
     */
    @Excel(name = "订单编号", sort = 8)
    private String orderSn;

    /**
     * 货物总数量
     */
//    @Excel(name = "货物总数量")
    private Integer totalCount;

    /**
     * 货物总价格
     */
    @Excel(name = "订单金额", sort = 9)
    private BigDecimal totalAmount;

    /**
     * 客户id
     */
//    @Excel(name = "客户id")
    private Long memberId;

    /**
     * 提货时间
     */
    @JsonFormat(pattern = "yyyy-MM-dd HH:mm:ss")
    @Excel(name = "创建时间", dateFormat = "yyyy-MM-dd HH:mm:ss", sort = 3)
    private Date createTime;

    /**
     * 操作员id
     */
//    @Excel(name = "操作员id")
    private Long operatorId;

    /**
     * 客户证件类型
     */
//    @Excel(name = "客户证件类型")
    private Integer idType;

    /**
     * 客户证件号
     */
//    @Excel(name = "客户证件号")
    private String idNumber;

    /**
     * 客户证件姓名
     */
//    @Excel(name = "客户证件姓名")
    private String idName;

    @Excel(name = "提货状态", readConverterExp = "0=待取货,1=已提货,2=已取消", sort = 4)
    private Integer status;

    //    @Excel(name = "更新时间")
    private Date updateTime;

    //    @Excel(name = "终端机id")
    private Long posId;

    //    @Excel(name = "提货人手机号")
    private String pickUpPhone;

    /**
     * 区号
     */
    private String pickUpAreaCode;

    @Excel(name = "提货地点", sort = 5)
    private String pickUpPoint;

    @Excel(name = "提货码", sort = 2)
    private String pickUpSn;

    //    @Excel(name = "二维码生成时间")
    private Date qrcodeTime;

    //    @Excel(name = "提货人类型 0=自提； 1=代提")
    private Integer takeType;

    //    @Excel(name = "仓库id")
    private Long warehouseId;

    @Excel(name = "提货时间", dateFormat = "yyyy-MM-dd HH:mm:ss", sort = 6)
    private Date expectDeliveryTime;

    //    @Excel(name = "仓库出仓状态" readConverterExp = "0=未出仓,1=出仓中,2=已出仓,3-已退仓")
    private Integer stockOutStatus;


    /**
     * 提货销售点
     */
    private Long pickUpSalesPointId;

    /**
     * 用户账号
     */
    @TableField(exist = false)
    @Excel(name = "用户账号", sort = 7)
    private String memberName;

    /**
     * 订单状态
     */
    @TableField(exist = false)
    @Excel(name = "订单状态", sort = 10, readConverterExp = "0=待付款,1=已存仓,2=待提货,3=已收货,4=已取消,5=已完成,6=已退款")
    private Integer orderStatus;

    @TableField(exist = false)
    private String idTypeName;

    @TableField(exist = false)
    private String point;

    @TableField(exist = false)
    private List<ErpTakeDeliveryItem> erpTakeDeliveryItems;

    @TableField(exist = false)
    private Date beginTime;

    @TableField(exist = false)
    private Date endTime;

    @TableField(exist = false)
    private Long queryId;

    @TableField(exist = false)
    private Integer payType;

    @TableField(exist = false)
    private Integer queryType;

    @TableField(exist = false)
    private Integer warehouseSubId;


}
