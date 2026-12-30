package com.ruoyi.shop.domain;

import com.baomidou.mybatisplus.annotation.KeySequence;
import com.baomidou.mybatisplus.annotation.TableField;
import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableName;
import com.fasterxml.jackson.annotation.JsonFormat;
import com.ruoyi.common.annotation.Excel;
import com.ruoyi.model.domain.ErpWarehouse;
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
 * 订单退货申请对象 shop_order_return_apply
 *
 * @author ruoyi
 * @date 2021-03-09
 */
@Data
@ToString
@EqualsAndHashCode
@NoArgsConstructor
@Accessors(chain = true)
@TableName("shop_order_return_apply")
@KeySequence(value = "seq_shop_order_return_apply")
public class ShopOrderReturnApply implements Serializable {

    private static final long serialVersionUID = 1L;

    /**
     * $column.columnComment
     */
    @TableId(value = "id")
    private Long id;

    /**
     * 订单id
     */
//    @Excel(name = "订单id")
    private Long orderId;

    /**
     * 收货地址表id
     */
//    @Excel(name = "收货地址表id")
    private Long companyAddressId;

    /**
     * 退货商品id
     */
//    @Excel(name = "退货商品id")
    private Long productId;

    /**
     * 订单编号
     */
    @Excel(name = "订单编号",sort = 1)
    private String orderSn;

    /**
     * 申请时间
     */
    @JsonFormat(pattern = "yyyy-MM-dd HH:mm:ss")
    @Excel(name = "申请时间",sort = 2,dateFormat = "yyyy-MM-dd")
    private Date createTime;

    /**
     * 会员ID
     */
//    @Excel(name = "会员用户名")
    private Long memberId;

    /**
     * 退款金额
     */
    @Excel(name = "退款金额",sort = 4)
    private BigDecimal returnAmount;

    /**
     * 退货人姓名
     */
//    @Excel(name = "退货人姓名")
    private String returnName;

    /**
     * 退货人电话
     */
//    @Excel(name = "退货人电话")
    private String returnPhone;

    /**
     * 申请状态：0-&gt;待处理；1-&gt;退货中；2-&gt;已完成；3-&gt;已拒绝
     */
    @Excel(name = "申请状态",readConverterExp = "0=等待审核,1=审核通过,2=商品寄回,3=审核拒绝,4=退款失败,5=退款成功,6=待退款",sort = 5)
    private Integer status;

    /**
     * 处理时间
     */
    @Excel(name = "处理时间", width = 30, dateFormat = "yyyy-MM-dd",sort = 6)
    @JsonFormat(pattern = "yyyy-MM-dd HH:mm:ss")
    private Date handleTime;

    /**
     * 原因
     */
//    @Excel(name = "原因")
    private String reason;

    /**
     * 描述
     */
//    @Excel(name = "描述")
    private String description;

    /**
     * 凭证图片，以逗号隔开
     */
//    @Excel(name = "凭证图片，以逗号隔开")
    private String proofPics;

    /**
     * 处理备注
     */
//    @Excel(name = "处理备注")
    private String handleNote;

    /**
     * 处理人员
     */
//    @Excel(name = "处理人员")
    private String handleMan;

    /**
     * 收货人
     */
//    @Excel(name = "收货人")
    private String receiveMan;

    /**
     * 收货时间
     */
//    @Excel(name = "收货时间", width = 30, dateFormat = "yyyy-MM-dd")
    @JsonFormat(pattern = "yyyy-MM-dd HH:mm:ss")
    private Date receiveTime;

    /**
     * 收货备注
     */
//    @Excel(name = "收货备注")
    private String receiveNote;

    /** 快递公司 */
//    @Excel(name = "快递公司")
    private String expressCompany;

    /** 快递单号*/
//    @Excel(name = "快递单号")
    private String expressNumber;

//    @Excel(name = "需退积分")
    private Long integration;


//    @Excel(name = "仓库id")
    private Long warehouseId;

    /**
     * 退货商品表
     */
    @TableField(exist = false)
    private List<ShopPortionReturnProduct> shopPortionReturnProductList;

    @TableField(exist = false)
    private ShopMember member;

    @TableField(exist = false)
    private ErpWarehouse warehouse;

    /**
     * 退款比例（部分退才需要）
     */
    private BigDecimal refundPercent;

    /**
     * 退款销售金额
     */
    private BigDecimal returnSaleAmount;

    /**
     * 退款商品成本价
     */
    private BigDecimal refundUnitCost;

    /**
     * 退优惠金额
     */
    private BigDecimal refundDiscountAmount;

    @TableField(exist = false)
    private Date applyBeginTime;

    @TableField(exist = false)
    private Date applyEndTime;

    @TableField(exist = false)
    private Date handleBeginTime;

    @TableField(exist = false)
    private Date handleEndTime;

    @TableField(exist = false)
    private Integer isReturnFreight;

    @TableField(exist = false)
    private BigDecimal freight;

    @TableField(exist = false)
    @Excel(name = "用户姓名",sort = 3)
    private String username;

    @TableField(exist = false)
    private String name;

    @TableField(exist = false)
    private String stockOutStatus;

    @TableField(exist = false)
    private Integer type;

    @TableField(exist = false)
    private Integer payType;

    @TableField(exist = false)
    @JsonFormat(pattern = "yyyy-MM-dd HH:mm:ss")
    private Date paymentTime;

    @TableField(exist = false)
    private Integer refundType;

    @TableField(exist = false)
    private Integer sourceType;

    @TableField(exist = false)
    private Integer queryType;

    /**
     * 供应商进货价（退货单单内商品所有相加）
     */
//    private BigDecimal returnSupplierInPriceTotal;
    /** 退款凭证 */
    private String certificate;

    /**
     * 用于退货入仓时查询
     */
    @TableField(exist = false)
    private int forStockIn = 0;

    /**
     * 退手续费金额
     */
    private BigDecimal returnChargeAmount;

    private BigDecimal returnMemberAmount;

    private BigDecimal returnIntegrationAmount;


}
