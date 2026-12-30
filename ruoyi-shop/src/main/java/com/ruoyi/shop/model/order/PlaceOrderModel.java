package com.ruoyi.shop.model.order;

import com.ruoyi.shop.domain.ShopCartItem;
import lombok.Data;

import java.math.BigDecimal;
import java.util.List;

@Data
public class PlaceOrderModel {

    private BigDecimal totalPrice;

    private BigDecimal payPrice;

    private BigDecimal shipPrice;

    private BigDecimal tax;

    private BigDecimal couponPrice;

    private BigDecimal shipCouponPrice;

    private BigDecimal integrationPrice;

    private Long integration;

    private List<ProductModel> productModelList;

    private MemberAddressModel memberAddressModel;

    private MemberCouponModel memberCouponModel;

    private MemberCouponModel memberShipCouponModel;

    private List<MemberCouponModel> memberCouponList;

    private List<MemberCouponModel> memberCouponDisabledList;

    private MemberKycModel memberKycModel;

    private Integer isIntegration;

    private String takeArea;

    private String mapPath;

    private Integer transFee;

    private BigDecimal couponProductPrice;

    private BigDecimal memberDiscountAmount;

    /**
     * 提交类型：0.购物车，1.立即购买
     */
    private Integer submitType;
    /**
     * 当提交类型为立即购买时改对象不为空
     */
    private ShopCartItem shopCartItem;
    /**
     * 订单备注
     */
    private String note;

}
