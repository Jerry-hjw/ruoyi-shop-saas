package com.ruoyi.shop.handler;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.ruoyi.erp.service.*;
import com.ruoyi.model.domain.*;
import com.ruoyi.shop.common.enums.*;
import com.ruoyi.shop.domain.*;
import com.ruoyi.shop.model.DistributorCommissionModel;
import com.ruoyi.shop.model.Profit;
import com.ruoyi.shop.model.Profit2;
import com.ruoyi.shop.model.TmpPrice;
import com.ruoyi.shop.service.*;
import com.ruoyi.shop.utils.CommonUtils;
import com.ruoyi.system.service.ISysConfigService;
import lombok.RequiredArgsConstructor;
import org.apache.commons.lang3.StringUtils;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Component;

import java.math.BigDecimal;
import java.math.RoundingMode;
import java.util.Date;
import java.util.List;
import java.util.Objects;

/**
 * 利润处理组件
 *
 * @author Ben.
 */
@RequiredArgsConstructor(onConstructor_ = @Autowired)
@Component
public final class ProfitHandler extends Handler {

    private static final Logger logger = LoggerFactory.getLogger(ProfitHandler.class);

    private final IShopOrderService shopOrderService;
    private final IShopOrderItemService shopOrderItemService;
    private final IShopDistributorService shopDistributorService;
    private final IErpAreaService erpAreaService;
    private final IErpWarehouseService erpWarehouseService;
    private final IErpInventoryService erpInventoryService;
    private final IShopPortionReturnProductService portionReturnProductService;
    private final IErpTakeAreaService erpTakeAreaService;
    private final IErpWarehouseAreaIntermService erpWarehouseAreaIntermService;
    private final ISysConfigService sysConfigService;
    private final IShopDistributorPromotionService distributorPromotionService;
    private final IShopProductService shopProductService;
    //    private final IShopMemberService shopMemberService;
//    private final IShopMemberPriceService shopMemberPriceService;
    private final IShopDomesticWarehouseService iShopDomesticWarehouseService;
    private final IShopBondedWarehouseService iShopBondedWarehouseService;
    private final IShopOverseasWarehouseService iShopOverseasWarehouseService;
    private final IShopSkuStockService iShopSkuStockService;
    //    private final IErpAccountService erpAccountService;
    private final IShopFranchiseeService franchiseeService;

    public synchronized Profit profitAll(ShopOrder shopOrder) {

        // 计算总成本价
        BigDecimal paymentForGoods = this.calculateShopOrderUnitCost(shopOrder);

        // 积分抵扣金额
        BigDecimal integrationAmount = CommonUtils.amountNotNullHandle(shopOrder.getIntegrationAmount());

        // 优惠券抵扣金额
        BigDecimal couponAmount = CommonUtils.amountNotNullHandle(shopOrder.getCouponAmount());

        // 运费券抵扣金额
        BigDecimal shippingCouponAmount = this.calculateShippingCouponAmount(shopOrder);

        // 会员等级抵扣
        BigDecimal memberDiscountAmount = CommonUtils.amountNotNullHandle(shopOrder.getMemberDiscountAmount());

        // 总收款 = 交易收款 + 积分抵扣 + 优惠券抵扣 + 运费券抵扣 + 会员等级抵扣
        BigDecimal totalIncomeAmount = shopOrder.getPayAmount().add(integrationAmount).add(couponAmount).add(shippingCouponAmount).add(memberDiscountAmount);

        // 原始利润 = 总收款 - 总成本价(没有扣除：税费、运费)
        BigDecimal originalProfit = totalIncomeAmount.subtract(paymentForGoods);

        // 邮费
        BigDecimal shippingAmount = CommonUtils.amountNotNullHandle(shopOrder.getFreightAmount());

        // 总税费
        BigDecimal totalTax = this.calculateTotalTax(shopOrder);

        // 总利润 = 原始利润 - （运费 + 税费）
        // 总利润包含：积分抵扣、优惠券抵扣、会员等级抵扣
        BigDecimal totalProfit = originalProfit.subtract(shippingAmount).subtract(totalTax);

        // 分销商利润
        BigDecimal agentProfit = this.calculateAgentProfit(shopOrder);

        // 二级分销商利润
        BigDecimal secondAgentProfit = this.calculateSecondAgentProfit(shopOrder);


        // 平台利润 = 总利润 - 分销商利润 - 二级分销商利润
        BigDecimal platformProfit = totalProfit.subtract(agentProfit).subtract(secondAgentProfit);

        // 加盟商利润 （加盟商返佣 = 会员价-加盟价）
        TmpPrice franchiseeProfit = this.calculateFranchiseeProfit(shopOrder);

        Profit profit = new Profit();
        profit.setTotalProfit(totalProfit);
        profit.setPlatformProfit(platformProfit);
        profit.setAgentProfit(agentProfit);
        profit.setPaymentForGoods(paymentForGoods);
        profit.setShippingProfit(shippingAmount);
        profit.setShippingCouponAmount(shippingCouponAmount);
        profit.setFreeShipping(false); // TODO 是否包邮
        profit.setTotalTax(totalTax);
        profit.setIntegrationAmount(integrationAmount);
        profit.setCouponAmount(couponAmount);
        profit.setMemberDiscountAmount(memberDiscountAmount);
        profit.setSecondAgentProfit(secondAgentProfit);
        profit.setTmpPrice(franchiseeProfit);
        return profit;

    }

    public synchronized Profit2 profitAll2(ShopOrder shopOrder) {

        // 计算总成本价
        BigDecimal paymentForGoods = this.calculateShopOrderUnitCost(shopOrder);

        // 积分抵扣金额
        BigDecimal integrationAmount = CommonUtils.amountNotNullHandle(shopOrder.getIntegrationAmount());

        // 手续费金额
        BigDecimal chargeAmount = CommonUtils.amountNotNullHandle(shopOrder.getChargeAmount());

        // 优惠券抵扣金额
        BigDecimal couponAmount = CommonUtils.amountNotNullHandle(shopOrder.getCouponAmount());

        // 运费券抵扣金额
        BigDecimal shippingCouponAmount = this.calculateShippingCouponAmount(shopOrder);

        // 会员等级抵扣
        BigDecimal memberDiscountAmount = CommonUtils.amountNotNullHandle(shopOrder.getMemberDiscountAmount());

        // 总收款 = 交易收款 + 积分抵扣 + 优惠券抵扣 + 运费券抵扣 + 会员等级抵扣
        BigDecimal totalIncomeAmount = shopOrder.getPayAmount().add(integrationAmount).add(couponAmount).add(shippingCouponAmount).add(memberDiscountAmount);

        // 原始利润 = 总收款 - 总成本价(没有扣除：税费、运费)
        BigDecimal originalProfit = totalIncomeAmount.subtract(paymentForGoods);

        // 邮费
        BigDecimal shippingAmount = CommonUtils.amountNotNullHandle(shopOrder.getFreightAmount());

        // 总税费
        BigDecimal totalTax = this.calculateTotalTax(shopOrder);

        // 总利润 = 原始利润 - （运费 + 税费）
        // 总利润包含：积分抵扣、优惠券抵扣、会员等级抵扣
        BigDecimal totalProfit = originalProfit.subtract(shippingAmount).subtract(totalTax);

        // 一级和二级分销商/加盟商利润
        DistributorCommissionModel commissionModel = this.calculateAgentProfit2(shopOrder);

        // 平台利润 = 总利润 - 分销商利润 - 二级分销商利润
        BigDecimal platformProfit = totalProfit.subtract(commissionModel.getAgentProfit()).subtract(commissionModel.getSecondAgentProfit());

        Profit2 profit = new Profit2();
        profit.setTotalProfit(totalProfit);
        profit.setPlatformProfit(platformProfit);
        profit.setAgentProfit(commissionModel.getAgentProfit());
        profit.setPaymentForGoods(paymentForGoods);
        profit.setShippingProfit(shippingAmount);
        profit.setShippingCouponAmount(shippingCouponAmount);
        profit.setFreeShipping(false); // 是否包邮
        profit.setTotalTax(totalTax);
        profit.setIntegrationAmount(integrationAmount);
        profit.setChargeAmount(chargeAmount);
        profit.setCouponAmount(couponAmount);
        profit.setMemberDiscountAmount(memberDiscountAmount);
        profit.setSecondAgentProfit(commissionModel.getSecondAgentProfit());
        return profit;
    }

    /**
     * 退款利润
     */
    public Profit refundProfit(ShopOrder shopOrder, ShopOrderReturnApply orderReturnApply) {

        // 退商品总成本价
        BigDecimal refundGoodsPriceSum = orderReturnApply.getRefundUnitCost();

        // 商品总销售价
//        BigDecimal salePriceSum = shopOrder.getTotalAmount();

        // 退商品总销售价
        BigDecimal refundSalePriceSum = orderReturnApply.getReturnSaleAmount();

        // 退款比例 = 退商品总销售价 / 商品总销售价
        BigDecimal refundPercent = CommonUtils.amountNotNullHandle(orderReturnApply.getRefundPercent());

        // 退税费 = 税费 * 退款比例
        BigDecimal refundTax = CommonUtils.amountNotNullHandle(shopOrder.getTax()).multiply(refundPercent).setScale(2, RoundingMode.HALF_UP);

        // 退积分抵扣 = 积分抵扣 * 退款比例
        BigDecimal refundIntegrationAmount = CommonUtils.amountNotNullHandle(shopOrder.getIntegrationAmount()).multiply(refundPercent).setScale(2, RoundingMode.HALF_UP);

        // 退手续费 = 手续费 * 退款比例
        BigDecimal refundChargeAmount = CommonUtils.amountNotNullHandle(shopOrder.getChargeAmount()).multiply(refundPercent).setScale(2, RoundingMode.HALF_UP);

        // 退优惠券抵扣
        BigDecimal refundCouponAmount = this.getRefundCouponAmount(orderReturnApply);

        // 退会员等级抵扣 = 会员等级抵扣 * 退款比例
        BigDecimal refundMemberDiscountAmount = CommonUtils.amountNotNullHandle(shopOrder.getMemberDiscountAmount()).multiply(refundPercent).setScale(2, RoundingMode.HALF_UP);

        // 邮费
        BigDecimal shippingAmount = CommonUtils.amountNotNullHandle(shopOrder.getFreightAmount());
        BigDecimal shippingCouponAmount = CommonUtils.amountNotNullHandle(shopOrder.getShippingCouponAmount());

        // 退交易金额 = 退商品总销售价 - 退积分抵扣 - 退优惠券抵扣 - 退会员等级抵扣 + 邮费 + 退税费
//        BigDecimal refundTradeAmount = refundSalePriceSum.subtract(refundIntegrationAmount).add(shippingAmount).add(refundTax);

        // 退分销商利润
        BigDecimal refundDistributorProfit = this.calculateReturnDistributorProfit(shopOrder, orderReturnApply, 1);

        // 退二级分销商利润
        BigDecimal refundSecondDistributorProfit = this.calculateReturnDistributorProfit(shopOrder, orderReturnApply, 2);

        // 退平台利润 = 退商品总销售价 - 退商品总成本价
        BigDecimal refundPlatFormProfit = refundSalePriceSum.subtract(refundGoodsPriceSum);

        Profit returnProfit = new Profit();

        returnProfit.setPlatformProfit(refundPlatFormProfit);
        returnProfit.setAgentProfit(refundDistributorProfit);
        returnProfit.setPaymentForGoods(refundGoodsPriceSum);
        returnProfit.setShippingProfit(shippingAmount);
        returnProfit.setShippingCouponAmount(shippingCouponAmount);
        returnProfit.setTotalTax(refundTax);
        returnProfit.setIntegrationAmount(refundIntegrationAmount);
        returnProfit.setChargeAmount(refundChargeAmount);
        returnProfit.setCouponAmount(refundCouponAmount); // 退优惠券抵扣
        returnProfit.setMemberDiscountAmount(refundMemberDiscountAmount);
        returnProfit.setFreeShipping(false); // TODO 是否包邮
        returnProfit.setSecondAgentProfit(refundSecondDistributorProfit);
        return returnProfit;

    }

    /**
     * 计算分销商退回分润
     * 保存实际获得的分润
     */
    public BigDecimal calculateReturnDistributorProfit(ShopOrder order, ShopOrderReturnApply orderReturnApply, Integer distributorRank) {
        if (order.getDistributorId() == null && distributorRank == 1) {
            return BigDecimal.ZERO;
        }

        if (order.getSecDistributorId() == null && distributorRank == 2) {
            return BigDecimal.ZERO;
        }

        BigDecimal totalReturnDistributorProfit = BigDecimal.ZERO;
        List<ShopPortionReturnProduct> returnItemList = this.portionReturnProductService.getPortionReturnProductListByApplyId(orderReturnApply.getId());
        if (returnItemList != null && !returnItemList.isEmpty()) {
            for (ShopPortionReturnProduct returnItem : returnItemList) {
                ShopOrderItem orderItem = this.shopOrderItemService.getById(returnItem.getShopItemId());
                BigDecimal itemReturnPercent = new BigDecimal(returnItem.getProductCount()).divide(new BigDecimal(orderItem.getProductQuantity()), 10, RoundingMode.HALF_UP);

                BigDecimal returnDistributorProfit;
                if (distributorRank == 1) {
                    BigDecimal distributorProfit;
                    if(orderItem.getDistributorProfit() == null){
                        distributorProfit = BigDecimal.ZERO;
                    }else {
                        distributorProfit = orderItem.getDistributorProfit();
                    }
                    returnDistributorProfit = distributorProfit.multiply(itemReturnPercent).setScale(2, RoundingMode.HALF_UP);
                    orderItem.setReturnDistributorProfit(returnDistributorProfit);
                } else {
                    BigDecimal secondDistributorProfit;
                    if (orderItem.getSecondDistributorProfit()==null) {
                        secondDistributorProfit = BigDecimal.ZERO;
                    }else{
                        secondDistributorProfit = orderItem.getSecondDistributorProfit();
                    }
                    returnDistributorProfit = secondDistributorProfit.multiply(itemReturnPercent).setScale(2, RoundingMode.HALF_UP);
                    orderItem.setReturnSecondDistributorProfit(returnDistributorProfit);
                }
                totalReturnDistributorProfit = totalReturnDistributorProfit.add(returnDistributorProfit);

                this.shopOrderItemService.updateById(orderItem);
            }
        }

        return totalReturnDistributorProfit;
    }

    public static void main(String[] a) {
        BigDecimal refundGoodsPriceSum = new BigDecimal("498.39"); // 退款成本价
//        BigDecimal salePriceSum = new BigDecimal(15160);
        BigDecimal refundSalePriceSum = new BigDecimal(500);
        BigDecimal integrationAmount = new BigDecimal(200);
        BigDecimal tax = new BigDecimal("29.38");
        BigDecimal distributorProfit = new BigDecimal("76.47");
        BigDecimal shippingAmount = new BigDecimal(6);

        // return new BigDecimal(returnIntegration).divide(deductionPerAmount, 2, BigDecimal.ROUND_HALF_UP);
        BigDecimal refundPercent = new BigDecimal("0.25");

        BigDecimal refundIntegrationAmount = integrationAmount.multiply(refundPercent);
        BigDecimal refundTax = tax.multiply(refundPercent);
        BigDecimal refundDistributorProfit = distributorProfit.multiply(refundPercent);

        BigDecimal refundTradeAmount = refundSalePriceSum.subtract(refundIntegrationAmount).subtract(new BigDecimal("50")).subtract(new BigDecimal("25")).add(shippingAmount).add(refundTax);

        System.out.println("退款比例：" + refundPercent.doubleValue());
        System.out.println("~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~");
        System.out.println("退税：" + refundTax.doubleValue());
        System.out.println("退积分抵扣：" + refundIntegrationAmount.doubleValue());
        System.out.println("退交易金额：" + refundTradeAmount.doubleValue());
        System.out.println("退分销商利润：" + refundDistributorProfit.doubleValue());
        System.out.println("退利润：" + refundSalePriceSum.subtract(refundGoodsPriceSum).doubleValue());

    }

    private BigDecimal getRefundCouponAmount(ShopOrderReturnApply orderReturnApply) {
        BigDecimal refundCouponAmount = BigDecimal.ZERO;
        List<ShopPortionReturnProduct> returnProductList = this.portionReturnProductService.getPortionReturnProductListByApplyId(orderReturnApply.getId());
        for (ShopPortionReturnProduct returnProduct : returnProductList) {
            if (returnProduct.getCouponAmount() != null && returnProduct.getCouponAmount().signum() > 0) {
                refundCouponAmount = refundCouponAmount.add(returnProduct.getCouponAmount());
            }
        }
        return refundCouponAmount;
    }

    /**
     * 计算货款
     * 统计订单表商品的成本价
     * 每个 购物车 内的商品成本价需要乘以购物车内该商品的数量
     *
     * @param shopOrder 支付订单
     * @return 总成本
     */
    public BigDecimal calculateShopOrderUnitCost(ShopOrder shopOrder) {
        BigDecimal paymentForGoods = BigDecimal.ZERO;
        List<ShopOrderItem> shopOrderItemList = this.shopOrderItemService.list(new LambdaQueryWrapper<ShopOrderItem>().eq(ShopOrderItem::getOrderId, shopOrder.getId()));
        // 根据收货地址省份名字匹配地区
        // 根据仓库类型和地区获取对应的仓库
        ErpWarehouse warehouse;
        Long warehouseId;
        if (shopOrder.getWarehouseType().equals(WarehouseTypeEnum.OVERSEAS.getCode())) {
            ErpTakeArea takeArea = erpTakeAreaService.getOne(new LambdaQueryWrapper<ErpTakeArea>().eq(ErpTakeArea::getName, shopOrder.getTakeArea()));
            if(takeArea == null){
                warehouseId = shopOrder.getWarehouseId();
            }else{
                ErpWarehouseAreaInterm warehouseAreaInterm = erpWarehouseAreaIntermService.getOne(new LambdaQueryWrapper<ErpWarehouseAreaInterm>()
                        .eq(ErpWarehouseAreaInterm::getTakeAreaId, takeArea.getId())
                        .eq(ErpWarehouseAreaInterm::getIsMainWarehouse, 1));
                warehouseId = warehouseAreaInterm.getWarehouseId();
            }
            warehouse = erpWarehouseService.getById(warehouseId);
        } else {
            //订单地区
            ErpArea area = this.erpAreaService.getOne(new LambdaQueryWrapper<ErpArea>().eq(ErpArea::getName, shopOrder.getReceiverProvince()));
            if(area == null){
                warehouse = erpWarehouseService.getById(shopOrder.getWarehouseId());
            }else{
                warehouse = erpWarehouseService.getByTypeAndAreaId(shopOrder.getWarehouseType(), area.getId());

            }
        }
        for (ShopOrderItem shopOrderItem : shopOrderItemList) {

            LambdaQueryWrapper<ErpInventory> lqw = new LambdaQueryWrapper<>();
            lqw.eq(ErpInventory::getProductId, shopOrderItem.getProductId());
            lqw.eq(ErpInventory::getWarehouseId, warehouse.getId());

            if (shopOrderItem.getProductSkuId() == null) {
                logger.warn("shopOrderItem 无规格，ID：" + shopOrderItem.getId());
            } else {
                lqw.eq(ErpInventory::getSkuStockId, shopOrderItem.getProductSkuId());
            }

            ErpInventory erpInventory = this.erpInventoryService.getOne(lqw);

            // 记录当前此商品对应仓库的成本价
            shopOrderItem.setUnitCost(erpInventory.getUnitCost());
            // 计算订单中每个商品的总成本价 单价 X 数量
            paymentForGoods = paymentForGoods.add(shopOrderItem.getUnitCost().multiply(new BigDecimal(shopOrderItem.getProductQuantity())));
            this.shopOrderItemService.updateById(shopOrderItem);
        }
        shopOrder.setUnitCost(paymentForGoods);
        this.shopOrderService.updateById(shopOrder);
        return paymentForGoods;
    }

//    /**
//     * 统计 退货商品 成本价
//     *
//     * @param returnApply
//     * @return
//     */
//    public BigDecimal calculateOrderReturnApplyUnitCost(ShopOrderReturnApply returnApply) {
//        BigDecimal paymentForGoods = BigDecimal.ZERO;
//        ShopOrderItem orderItem;
//        for (ShopPortionReturnProduct returnProduct : returnApply.getShopPortionReturnProductList()) {
//            orderItem = this.shopOrderItemService.getById(returnProduct.getShopItemId());
//            if (orderItem != null) {
//                paymentForGoods = paymentForGoods.add(orderItem.getUnitCost().multiply(new BigDecimal(returnProduct.getProductCount())));
//            } else {
//                logger.warn("~~~~~~~~~~~~~~~~~~~~~~~~~ 找不到 shopOrderItem ID为：" + returnProduct.getShopItemId());
//            }
//        }
//        return paymentForGoods;
//    }

//    /**
//     * 统计 退回积分抵扣
//     *
//     * @param returnApply
//     * @return
//     */
//    public BigDecimal calculateIntegrationReturnAmount(ShopOrder order, ShopOrderReturnApply returnApply) {
//        Long returnIntegration = returnApply.getIntegration();
//        BigDecimal deductionPerAmount = this.calculateDeductionPerAmount(order.getIntegration(), order.getIntegrationAmount());
//        return new BigDecimal(returnIntegration).divide(deductionPerAmount, 2, RoundingMode.HALF_UP);
//    }

//    /**
//     * 每一元需要抵扣的积分数量
//     *
//     * @return
//     */
//    public BigDecimal calculateDeductionPerAmount(Long integration, BigDecimal integrationAmount) {
//        return new BigDecimal(integration).divide(integrationAmount, 7, RoundingMode.HALF_UP);
//    }

//    /**
//     * 計算最原始的平台总利潤
//     *
//     * @param shopOrder 支付订单
//     * @return 原始总利潤
//     */
//    public BigDecimal calculatePlatformProfit(ShopOrder shopOrder) {
//        return BigDecimal.ZERO;
//    }

    /**
     * 计算运费券抵扣金额
     * 如果运费券金额大于运费，则运费券抵扣金额为运费
     */
    public BigDecimal calculateShippingCouponAmount(ShopOrder shopOrder) {
        BigDecimal shippingCouponAmount = CommonUtils.amountNotNullHandle(shopOrder.getShippingCouponAmount());
        BigDecimal shippingAmount = CommonUtils.amountNotNullHandle(shopOrder.getFreightAmount());
        if (shippingCouponAmount.signum() > 0 && shippingAmount.signum() > 0) {
            if (shippingCouponAmount.compareTo(shippingAmount) > 0) {
                shippingCouponAmount = shippingAmount;
            }
        }
        return shippingCouponAmount;
    }

    /**
     * 计算总税费
     *
     * @param shopOrder 支付订单
     * @return 总税费
     */
    public BigDecimal calculateTotalTax(ShopOrder shopOrder) {
        return shopOrder.getTax();
    }

//    /**
//     * 计算需退税费
//     *
//     * @param returnApply 支付订单
//     * @return 总税费
//     */
//    public BigDecimal calculateReturnTax(ShopOrderReturnApply returnApply) {
//        BigDecimal returnTotalPrice = BigDecimal.ZERO;
//
//        for (ShopPortionReturnProduct returnProduct : returnApply.getShopPortionReturnProductList()) {
//            returnTotalPrice = returnTotalPrice.add(returnProduct.getProductPrice());
//        }
//
//        return TaxUtil.calcTariffTax(returnTotalPrice, this.erpWarehouseService.getById(returnApply.getWarehouseId()).getType());
//    }

    /**
     * 计算分销商利润
     */
    public BigDecimal calculateAgentProfit(ShopOrder shopOrder) {
        if (shopOrder.getDistributorId() == null) {
            return BigDecimal.ZERO;
        }

        BigDecimal totalDistributorProfit = BigDecimal.ZERO;
        BigDecimal shareRatio = BigDecimal.ZERO;
        ShopFranchisee shopFranchisee = null;
        ShopDistributor shopDistributor = this.shopDistributorService.getById(shopOrder.getDistributorId());
        if(shopDistributor != null){
            shareRatio = shopDistributor.getShareRatio().divide(new BigDecimal(100), 10, RoundingMode.HALF_UP);
            shopFranchisee = this.franchiseeService.getByMemberId(shopDistributor.getMemberId());
        }

        List<ShopOrderItem> orderItemList = this.shopOrderItemService.getOrderItemListByOrderId(shopOrder.getId());
        Date now = new Date();
        for (ShopOrderItem orderItem : orderItemList) {
            ShopDistributorPromotion distributorPromotion = this.distributorPromotionService.getOne(new LambdaQueryWrapper<ShopDistributorPromotion>()
                    .eq(ShopDistributorPromotion::getProductId, orderItem.getProductId())
                    .eq(ShopDistributorPromotion::getWarehouseType, shopOrder.getWarehouseType())
                    .eq(ShopDistributorPromotion::getApprovalStatus, DistributorPromotionApprovalStatusEnum.APPROVED.getCode())
                    .le(ShopDistributorPromotion::getBeginTime, now)
                    .gt(ShopDistributorPromotion::getEndTime, now)
                    .ne(ShopDistributorPromotion::getStatus, DistributorPromotionStatusEnum.DEACTIVATED.getCode())
                    .ne(ShopDistributorPromotion::getStatus, DistributorPromotionStatusEnum.OVER.getCode())
            );
            if (distributorPromotion != null) {
                if (distributorPromotion.getPromotionType() == DistributorPromotionTypeEnum.FIXAMOUNT.getCode().intValue()) {
                    orderItem.setDistributorProfit(distributorPromotion.getShareAmount().multiply(new BigDecimal(orderItem.getProductQuantity())));
                } else {
                    BigDecimal promotionShareRatio = distributorPromotion.getShareRatio().divide(new BigDecimal(100), 10, RoundingMode.HALF_UP);
                    //改为按购买价算，不去掉优惠券、会员积分、折扣这些优惠
                    orderItem.setDistributorProfit(orderItem.getProductPrice().multiply(new BigDecimal(orderItem.getProductQuantity())).multiply(promotionShareRatio).setScale(2, RoundingMode.HALF_UP));
//                    orderItem.setDistributorProfit(orderItem.getRealAmount().multiply(promotionShareRatio).setScale(2, RoundingMode.HALF_UP));
                }
            } else {
                //改为按购买价算，不去掉优惠券、会员积分、折扣这些优惠
                orderItem.setDistributorProfit(orderItem.getProductPrice().multiply(new BigDecimal(orderItem.getProductQuantity())).multiply(shareRatio).setScale(2, RoundingMode.HALF_UP));
//                orderItem.setDistributorProfit(orderItem.getRealAmount().multiply(shareRatio).setScale(2, RoundingMode.HALF_UP));
            }
            logger.info("===orderItem:==="+orderItem.getProductName() + ' '+ orderItem.getDistributorProfit());
            totalDistributorProfit = totalDistributorProfit.add(orderItem.getDistributorProfit());
        }


        if(shopFranchisee == null){//如果不是加盟商，就以分销商身份去存商品的一级佣金
            this.shopOrderItemService.updateBatchById(orderItemList);
        }
        return totalDistributorProfit;
    }

    public DistributorCommissionModel calculateAgentProfit2(ShopOrder shopOrder) {
        logger.info("===AgentProfit2 开始计算一级和二级分销商/加盟商利润===");
        DistributorCommissionModel commissionModel = new DistributorCommissionModel();
        commissionModel.setAgentProfit(BigDecimal.ZERO);
        commissionModel.setSecondAgentProfit(BigDecimal.ZERO);
        if (shopOrder.getDistributorId() == null) {
            return commissionModel;
        }
        //被禁用也不算一级和二级佣金
        ShopDistributor shopDistributor = this.shopDistributorService.getValidById(shopOrder.getDistributorId());
        if(shopDistributor == null) {
            return commissionModel;
        }
        ShopFranchisee shopFranchisee = this.franchiseeService.getByMemberId(shopDistributor.getMemberId());
        ShopFranchisee orderFranchisee = franchiseeService.getByMemberId(shopOrder.getMemberId());
        boolean isFranchiseeSelfOrder = false;
        if(shopFranchisee != null && orderFranchisee != null && Objects.equals(shopFranchisee.getId(), orderFranchisee.getId())){
            //加盟商自己下單，不計算一级和二级佣金
            isFranchiseeSelfOrder = true;
            logger.info("===AgentProfit2 加盟商自己下的单===");
        }

        //二级分销商
        ShopDistributor secondShopDistributor = null;
        if (shopOrder.getSecDistributorId() != null) {
            secondShopDistributor = this.shopDistributorService.getValidById(shopOrder.getSecDistributorId());
        }

        if (secondShopDistributor == null) {
            logger.info("===AgentProfit2 二级分销商不存在===");
        }

        BigDecimal totalProfit = BigDecimal.ZERO;//一级
        BigDecimal secondTotalProfit = BigDecimal.ZERO;//二级
        BigDecimal shareRatio = shopDistributor.getShareRatio().divide(new BigDecimal(100), 10, RoundingMode.HALF_UP);
        BigDecimal secondShareRatio;
        String shareRatioString = this.sysConfigService.getConfigValueByConfigKey("second.distributor.profit.percent");
        if (StringUtils.isBlank(shareRatioString)) {
            secondShareRatio = BigDecimal.ZERO;
        } else {
            secondShareRatio = new BigDecimal(shareRatioString.trim()).divide(new BigDecimal(100), 10, RoundingMode.HALF_UP);
        }
        logger.info("===AgentProfit2 二级分销比例："+secondShareRatio);

        BigDecimal lowSecondShareRatio;
        String lowShareRatioString = this.sysConfigService.getConfigValueByConfigKey("second.distributor.low.profit.percent");
        if (StringUtils.isBlank(lowShareRatioString)) {
            lowSecondShareRatio = BigDecimal.ZERO;
        } else {
            lowSecondShareRatio = new BigDecimal(lowShareRatioString.trim()).divide(new BigDecimal(100), 10, RoundingMode.HALF_UP);
        }
        logger.info("===AgentProfit2 低佣商品二级分销比例："+secondShareRatio);

        List<ShopOrderItem> orderItemList = this.shopOrderItemService.getOrderItemListByOrderId(shopOrder.getId());
        for (ShopOrderItem orderItem : orderItemList) {
            if (shopFranchisee == null){
                logger.info("===AgentProfit2 开始计算商品一级和二级分销商利润===");
                //是否特殊佣金商品
                ShopDistributorPromotion distributorPromotion = this.distributorPromotionService.getValidByProductId(orderItem.getProductId(), orderItem.getWarehouseType());
                if (distributorPromotion != null) {
                    if (distributorPromotion.getPromotionType() == DistributorPromotionTypeEnum.FIXAMOUNT.getCode().intValue()) {
                        orderItem.setDistributorProfit(distributorPromotion.getShareAmount().multiply(new BigDecimal(orderItem.getProductQuantity())));
                    } else {
                        BigDecimal promotionShareRatio = distributorPromotion.getShareRatio().divide(new BigDecimal(100), 10, RoundingMode.HALF_UP);
                        orderItem.setDistributorProfit(orderItem.getProductPrice().multiply(new BigDecimal(orderItem.getProductQuantity())).multiply(promotionShareRatio).setScale(2, RoundingMode.HALF_UP));
                    }
                    if (secondShopDistributor != null) {
                        if(orderItem.getDistributorProfit() != null && orderItem.getDistributorProfit().compareTo(BigDecimal.ZERO) > 0){
                            //①低佣产品，订单中如果包含这个产品，要按这个产品一级分佣的50%计算给二级分销商
                            //②高佣产品，还是按照普通的xx%计算给二级分销商
                            //按普通商品一级分佣计算结果，跟计算好的特殊佣金商品比较，小于等于则为高佣
                            BigDecimal normalProfit = orderItem.getProductPrice().multiply(new BigDecimal(orderItem.getProductQuantity())).multiply(shareRatio).setScale(2, RoundingMode.HALF_UP);
                            if(normalProfit.compareTo(orderItem.getDistributorProfit()) <= 0){
                                orderItem.setSecondDistributorProfit(orderItem.getProductPrice().multiply(new BigDecimal(orderItem.getProductQuantity())).multiply(secondShareRatio).setScale(2, RoundingMode.HALF_UP));
                            }else {
                                orderItem.setSecondDistributorProfit(orderItem.getDistributorProfit().multiply(lowSecondShareRatio).setScale(2, RoundingMode.HALF_UP));
                            }
                        }
                    }
                } else {
                    orderItem.setDistributorProfit(orderItem.getProductPrice().multiply(new BigDecimal(orderItem.getProductQuantity())).multiply(shareRatio).setScale(2, RoundingMode.HALF_UP));
                    if (secondShopDistributor != null) {
                        if((orderItem.getDistributorProfit() != null && orderItem.getDistributorProfit().compareTo(BigDecimal.ZERO) > 0)) {
                            orderItem.setSecondDistributorProfit(orderItem.getProductPrice().multiply(new BigDecimal(orderItem.getProductQuantity())).multiply(secondShareRatio).setScale(2, RoundingMode.HALF_UP));
                        }
                    }
                }
            }else {
                BigDecimal franchiseePrice = orderItem.getFranchiseePrice() == null ? BigDecimal.ZERO : orderItem.getFranchiseePrice();
                BigDecimal commission = (new BigDecimal(String.valueOf(orderItem.getProductPrice())).subtract(franchiseePrice)).multiply(new BigDecimal(String.valueOf(orderItem.getProductQuantity())));
                logger.info("===AgentProfit2 加盟商佣金==="+commission);
                if(commission.compareTo(BigDecimal.ZERO) <= 0){
                    if(!isFranchiseeSelfOrder) {
                        orderItem.setDistributorProfit(BigDecimal.ZERO);
                    }
                    if (secondShopDistributor != null) {
                        if(isFranchiseeSelfOrder){//加盟自己下单，现在先都算，后面搞定会员价后再判断是否大于0
                            orderItem.setSecondDistributorProfit(orderItem.getProductPrice().multiply(new BigDecimal(orderItem.getProductQuantity())).multiply(secondShareRatio).setScale(2, RoundingMode.HALF_UP));
                        }else {
                            orderItem.setSecondDistributorProfit(BigDecimal.ZERO);
                        }
                    }
                }else{
                    if(!isFranchiseeSelfOrder) {
                        orderItem.setDistributorProfit(commission);
                    }
                    if (secondShopDistributor != null) {
                        if((orderItem.getDistributorProfit() != null && orderItem.getDistributorProfit().compareTo(BigDecimal.ZERO) > 0) || isFranchiseeSelfOrder) {
                            orderItem.setSecondDistributorProfit(orderItem.getProductPrice().multiply(new BigDecimal(orderItem.getProductQuantity())).multiply(secondShareRatio).setScale(2, RoundingMode.HALF_UP));
                        }
                    }
                }
            }
            if (orderItem.getSecondDistributorProfit() != null) {
                secondTotalProfit = secondTotalProfit.add(orderItem.getSecondDistributorProfit());
            }
            if (orderItem.getDistributorProfit() != null) {
                totalProfit = totalProfit.add(orderItem.getDistributorProfit());
            }
        }
        commissionModel.setAgentProfit(totalProfit);
        commissionModel.setSecondAgentProfit(secondTotalProfit);
        this.shopOrderItemService.updateBatchById(orderItemList);

        return commissionModel;
    }


    /**
     * 计算二级分销商利润
     */
    public BigDecimal calculateSecondAgentProfit(ShopOrder order) {
        if (order.getSecDistributorId() == null) {
            return BigDecimal.ZERO;
        }

        BigDecimal totalDistributorProfit = BigDecimal.ZERO;

        BigDecimal shareRatio;
        String shareRatioString = this.sysConfigService.getConfigValueByConfigKey("second.distributor.profit.percent");
        if (StringUtils.isBlank(shareRatioString)) {
            shareRatio = BigDecimal.ZERO;
        } else {
            shareRatio = new BigDecimal(shareRatioString.trim()).divide(new BigDecimal(100), 10, RoundingMode.HALF_UP);
        }

        List<ShopOrderItem> orderItemList = this.shopOrderItemService.getOrderItemListByOrderId(order.getId());
        for (ShopOrderItem orderItem : orderItemList) {
            //改为按购买价算，不去掉优惠券、会员积分、折扣这些优惠
            orderItem.setSecondDistributorProfit(orderItem.getProductPrice().multiply(new BigDecimal(orderItem.getProductQuantity())).multiply(shareRatio).setScale(2, RoundingMode.HALF_UP));
//            orderItem.setSecondDistributorProfit(orderItem.getRealAmount().multiply(shareRatio).setScale(2, RoundingMode.HALF_UP));
            totalDistributorProfit = totalDistributorProfit.add(orderItem.getSecondDistributorProfit());
        }

        this.shopOrderItemService.updateBatchById(orderItemList);
        return totalDistributorProfit;
    }


//    /**
//     * 分销商 退回利润
//     */
//    public BigDecimal calculateAgentReturnProfit(ShopOrder shopOrder, BigDecimal totalReturnProfit) {
//        BigDecimal shareRatio = shopOrder.getIntegrationAmount().divide(new BigDecimal(shopOrder.getIntegration()), 7, BigDecimal.ROUND_HALF_UP);
//        return totalReturnProfit.multiply(shareRatio).setScale(2, RoundingMode.HALF_UP);
//    }



    /**
     * 加盟商 利润 （加盟商返佣 = 会员价-加盟价）
     */
    public TmpPrice calculateFranchiseeProfit(ShopOrder shopOrder) {

        List<ShopOrderItem> shopOrderItemList = this.shopOrderItemService.list(
                new LambdaQueryWrapper<ShopOrderItem>()
                        .eq(ShopOrderItem::getOrderId, shopOrder.getId()));
        //会员价
//        BigDecimal tmpTotalMemberPrice = BigDecimal.ZERO;
        //初级加盟价格
//        BigDecimal tmpAgentPricePrice = BigDecimal.ZERO;
        BigDecimal totalAgentPrice = BigDecimal.ZERO;
        //高级加盟价格
//        BigDecimal tmpSecAgentPricePrice = BigDecimal.ZERO;
        BigDecimal totalSecAgentPricePrice = BigDecimal.ZERO;
        //区域加盟价格
//        BigDecimal tmpRegionalAgentPricePrice = BigDecimal.ZERO;
        BigDecimal totalRegionalAgentPrice= BigDecimal.ZERO;
        //省级加盟价格
//        BigDecimal tmpProvincialAgentPricePrice = BigDecimal.ZERO;
        BigDecimal totalProvincialAgentPrice = BigDecimal.ZERO;

        Integer franchiseeLevel = -1;//所属加盟商等级（用于判断是否计算shop_order_item的佣金）
        ShopFranchisee orderFranchisee = franchiseeService.getByMemberId(shopOrder.getMemberId());
        if(orderFranchisee != null){
            franchiseeLevel = -1;//只要是加盟商身份下单，那就不计算佣金
        }else if(shopOrder.getDistributorId() != null){
            ShopDistributor distributor = shopDistributorService.getById(shopOrder.getDistributorId());
            if(distributor != null){
                ShopFranchisee franchisee = franchiseeService.getByMemberId(distributor.getMemberId());
                if (franchisee != null){
                    franchiseeLevel = franchisee.getType();
                }
            }
        }



        logger.info("============加盟价格计算开始===============");
        for (ShopOrderItem shopOrderItem : shopOrderItemList) {
            logger.info("shopOrderItem.getProductId()->"+shopOrderItem.getProductId());
            logger.info("shopOrderItem.getWarehouseType()->"+shopOrderItem.getWarehouseType());

            //TODO 2022/4/6  17:31 是否复核商品
            ShopProduct shopProduct = shopProductService.getById(shopOrderItem.getProductId());
            if(shopProduct.getProductType().equals(1)) {
                logger.info("=====复合商品 銷售价-加盟价======"+shopOrder.getOrderSn());
                //会员价
//                tmpTotalMemberPrice = tmpTotalMemberPrice.add(new BigDecimal(String.valueOf(shopProduct.getPrice())).multiply(new BigDecimal(String.valueOf(shopOrderItem.getProductQuantity()))));
//                logger.info("会员价->"+tmpTotalMemberPrice);
                // 销售价格-加盟价=加盟价分佣
                if( (new BigDecimal(String.valueOf(shopOrderItem.getProductPrice())).subtract(new BigDecimal(String.valueOf(shopProduct.getAgentPrice())))).compareTo(BigDecimal.ZERO)>0 ) {
                    //初级加盟价格
//                    tmpAgentPricePrice = tmpAgentPricePrice.add(new BigDecimal(String.valueOf(shopProduct.getAgentPrice())).multiply(new BigDecimal(String.valueOf(shopOrderItem.getProductQuantity()))));
                    BigDecimal commission = (new BigDecimal(String.valueOf(shopOrderItem.getProductPrice())).subtract(new BigDecimal(String.valueOf(shopProduct.getAgentPrice())))).multiply(new BigDecimal(String.valueOf(shopOrderItem.getProductQuantity())));
                    totalAgentPrice = totalAgentPrice.add(commission);
                    if(franchiseeLevel.equals(FranchiseeTypeEnum.JUNIOR_FRANCHISEE.getCode())){
                        shopOrderItem.setDistributorProfit(commission);
                        shopOrderItem.setFranchiseePrice(shopProduct.getAgentPrice());
                    }
                    logger.info("初级加盟价格-> 訂單："+shopOrderItem.getOrderSn()+ " 商品名：" +shopOrderItem.getProductName()+ " 銷售價："  +shopOrderItem.getProductPrice() + " 加盟价："  +shopProduct.getAgentPrice() + " 數量：" + shopOrderItem.getProductQuantity() );
                    logger.info("初级加盟獲得分成->："+totalAgentPrice);
                }

                if( (new BigDecimal(String.valueOf(shopOrderItem.getProductPrice())).subtract(new BigDecimal(String.valueOf(shopProduct.getSecAgentPrice())))).compareTo(BigDecimal.ZERO)>0 ) {
                    //高级加盟价格
//                    tmpSecAgentPricePrice = tmpSecAgentPricePrice.add(new BigDecimal(String.valueOf(shopProduct.getSecAgentPrice())).multiply(new BigDecimal(String.valueOf(shopOrderItem.getProductQuantity()))));
                    BigDecimal commission =  (new BigDecimal(String.valueOf(shopOrderItem.getProductPrice())).subtract(new BigDecimal(String.valueOf(shopProduct.getSecAgentPrice())))).multiply(new BigDecimal(String.valueOf(shopOrderItem.getProductQuantity())));
                    totalSecAgentPricePrice = totalSecAgentPricePrice.add(commission);
                    if(franchiseeLevel.equals(FranchiseeTypeEnum.SENIOR_FRANCHISEE.getCode())){
                        shopOrderItem.setDistributorProfit(commission);
                        shopOrderItem.setFranchiseePrice(shopProduct.getSecAgentPrice());
                    }
                    logger.info("高級加盟价格-> 訂單："+shopOrderItem.getOrderSn()+ " 商品名：" +shopOrderItem.getProductName()+ " 銷售價："  +shopOrderItem.getProductPrice() + " 加盟价："  +shopProduct.getSecAgentPrice() + " 數量：" + shopOrderItem.getProductQuantity() );
                    logger.info("高級加盟獲得分成->："+totalSecAgentPricePrice);
                }
                if( (new BigDecimal(String.valueOf(shopOrderItem.getProductPrice())).subtract(new BigDecimal(String.valueOf(shopProduct.getRegionalAgentPrice())))).compareTo(BigDecimal.ZERO)>0 ) {
                    //区级加盟价格
//                    tmpRegionalAgentPricePrice = tmpRegionalAgentPricePrice.add(new BigDecimal(String.valueOf(shopProduct.getRegionalAgentPrice())).multiply(new BigDecimal(String.valueOf(shopOrderItem.getProductQuantity()))));
                    BigDecimal commission = (new BigDecimal(String.valueOf(shopOrderItem.getProductPrice())).subtract(new BigDecimal(String.valueOf(shopProduct.getRegionalAgentPrice())))).multiply(new BigDecimal(String.valueOf(shopOrderItem.getProductQuantity())));
                    totalRegionalAgentPrice = totalRegionalAgentPrice.add(commission);
                    if(franchiseeLevel.equals(FranchiseeTypeEnum.REGIONAL_FRANCHISEE.getCode())){
                        shopOrderItem.setDistributorProfit(commission);
                        shopOrderItem.setFranchiseePrice(shopProduct.getRegionalAgentPrice());
                    }
                    logger.info("区级加盟价格-> 訂單："+shopOrderItem.getOrderSn()+ " 商品名：" +shopOrderItem.getProductName()+ " 銷售價："  +shopOrderItem.getProductPrice() + " 加盟价："  +shopProduct.getRegionalAgentPrice() +" 數量：" + shopOrderItem.getProductQuantity() );
                    logger.info("区级加盟獲得分成->："+totalRegionalAgentPrice);
                }
                if( (new BigDecimal(String.valueOf(shopOrderItem.getProductPrice())).subtract(new BigDecimal(String.valueOf(shopProduct.getProvincialAgentPrice())))).compareTo(BigDecimal.ZERO)>0 ) {
                    //省級加盟价格
//                    tmpProvincialAgentPricePrice = tmpProvincialAgentPricePrice.add(new BigDecimal(String.valueOf(shopProduct.getProvincialAgentPrice())).multiply(new BigDecimal(String.valueOf(shopOrderItem.getProductQuantity()))));
                    BigDecimal commission = (new BigDecimal(String.valueOf(shopOrderItem.getProductPrice())).subtract(new BigDecimal(String.valueOf(shopProduct.getProvincialAgentPrice())))).multiply(new BigDecimal(String.valueOf(shopOrderItem.getProductQuantity())));
                    totalProvincialAgentPrice = totalProvincialAgentPrice.add(commission);
                    if(franchiseeLevel.equals(FranchiseeTypeEnum.PROVINCIAL_FRANCHISEE.getCode())){
                        shopOrderItem.setDistributorProfit(commission);
                        shopOrderItem.setFranchiseePrice(shopProduct.getProvincialAgentPrice());
                    }
                    logger.info("省級加盟价格-> 訂單："+shopOrderItem.getOrderSn()+ " 商品名：" +shopOrderItem.getProductName()+ " 銷售價："  +shopOrderItem.getProductPrice() + " 加盟价："  +shopProduct.getProvincialAgentPrice() +" 數量：" + shopOrderItem.getProductQuantity() );
                    logger.info("省級加盟獲得分成->："+totalProvincialAgentPrice);
                }
            }else if(shopProduct.getProductType().equals(0)) {
                if(shopOrderItem.getProductSkuId()!=null && shopOrderItem.getProductSkuId()>0) {
                    //是多规格
                    ShopSkuStock shopSkuStock = this.getSkuStockPrice(shopOrderItem.getProductSkuId(),shopOrderItem.getProductId());
                    //获取所属仓库的价格
                    logger.info("=====是多规格 单品 会员价-加盟价======"+shopOrder.getOrderSn());
                    logger.info("获取所属仓库的价格->"+shopSkuStock);
                    //会员价
//                    tmpTotalMemberPrice = tmpTotalMemberPrice.add(new BigDecimal(String.valueOf(shopSkuStock.getPrice())).multiply(new BigDecimal(String.valueOf(shopOrderItem.getProductQuantity()))));
//                    logger.info("会员价->"+tmpTotalMemberPrice);
                    if( (new BigDecimal(String.valueOf(shopOrderItem.getProductPrice())).subtract(new BigDecimal(String.valueOf(shopSkuStock.getAgentPrice())))).compareTo(BigDecimal.ZERO)>0 ) {
                        //初级加盟价格
//                        tmpAgentPricePrice = tmpAgentPricePrice.add(new BigDecimal(String.valueOf(shopSkuStock.getAgentPrice())).multiply(new BigDecimal(String.valueOf(shopOrderItem.getProductQuantity()))));
                        BigDecimal commission = (new BigDecimal(String.valueOf(shopOrderItem.getProductPrice())).subtract(new BigDecimal(String.valueOf(shopSkuStock.getAgentPrice())))).multiply(new BigDecimal(String.valueOf(shopOrderItem.getProductQuantity())));
                        totalAgentPrice=totalAgentPrice.add(commission);
                        if(franchiseeLevel.equals(FranchiseeTypeEnum.JUNIOR_FRANCHISEE.getCode())){
                            shopOrderItem.setDistributorProfit(commission);
                            shopOrderItem.setFranchiseePrice(shopSkuStock.getAgentPrice());
                        }
                        logger.info("初级加盟价格-> 訂單："+shopOrderItem.getOrderSn()+ " 商品名：" +shopOrderItem.getProductName()+ " 銷售價："  +shopOrderItem.getProductPrice() + " 加盟价："  +shopSkuStock.getAgentPrice() +" 數量：" + shopOrderItem.getProductQuantity() );
                        logger.info("初级加盟獲得分成->："+totalAgentPrice);
                    }
                    if( (new BigDecimal(String.valueOf(shopOrderItem.getProductPrice())).subtract(new BigDecimal(String.valueOf(shopSkuStock.getSecAgentPrice())))).compareTo(BigDecimal.ZERO)>0 ) {
                        //高级加盟价格
//                        tmpSecAgentPricePrice = tmpSecAgentPricePrice.add(new BigDecimal(String.valueOf(shopSkuStock.getSecAgentPrice())).multiply(new BigDecimal(String.valueOf(shopOrderItem.getProductQuantity()))));
                        BigDecimal commission = (new BigDecimal(String.valueOf(shopOrderItem.getProductPrice())).subtract(new BigDecimal(String.valueOf(shopSkuStock.getSecAgentPrice())))).multiply(new BigDecimal(String.valueOf(shopOrderItem.getProductQuantity())));
                        totalSecAgentPricePrice=totalSecAgentPricePrice.add(commission);
                        if(franchiseeLevel.equals(FranchiseeTypeEnum.SENIOR_FRANCHISEE.getCode())){
                            shopOrderItem.setDistributorProfit(commission);
                            shopOrderItem.setFranchiseePrice(shopSkuStock.getSecAgentPrice());
                        }
                        logger.info("高級加盟价格-> 訂單："+shopOrderItem.getOrderSn()+ " 商品名：" +shopOrderItem.getProductName()+ " 銷售價："  +shopOrderItem.getProductPrice() +" 加盟价："  +shopSkuStock.getSecAgentPrice() + " 數量：" + shopOrderItem.getProductQuantity() );
                        logger.info("高級加盟獲得分成->："+totalSecAgentPricePrice);
                    }
                    if( (new BigDecimal(String.valueOf(shopOrderItem.getProductPrice())).subtract(new BigDecimal(String.valueOf(shopSkuStock.getRegionalAgentPrice())))).compareTo(BigDecimal.ZERO)>0 ) {
                        //区级加盟价格
//                        tmpRegionalAgentPricePrice = tmpRegionalAgentPricePrice.add(new BigDecimal(String.valueOf(shopSkuStock.getRegionalAgentPrice())).multiply(new BigDecimal(String.valueOf(shopOrderItem.getProductQuantity()))));
                        BigDecimal commission = (new BigDecimal(String.valueOf(shopOrderItem.getProductPrice())).subtract(new BigDecimal(String.valueOf(shopSkuStock.getRegionalAgentPrice())))).multiply(new BigDecimal(String.valueOf(shopOrderItem.getProductQuantity())));
                        totalRegionalAgentPrice=totalRegionalAgentPrice.add(commission);
                        if(franchiseeLevel.equals(FranchiseeTypeEnum.REGIONAL_FRANCHISEE.getCode())){
                            shopOrderItem.setDistributorProfit(commission);
                            shopOrderItem.setFranchiseePrice(shopSkuStock.getRegionalAgentPrice());
                        }
                        logger.info("区级加盟价格-> 訂單："+shopOrderItem.getOrderSn()+ " 商品名：" +shopOrderItem.getProductName()+ " 銷售價："  +shopOrderItem.getProductPrice() + " 加盟价："  +shopSkuStock.getRegionalAgentPrice() +" 數量：" + shopOrderItem.getProductQuantity() );
                        logger.info("区级加盟獲得分成->："+totalRegionalAgentPrice);
                    }
                    if( (new BigDecimal(String.valueOf(shopOrderItem.getProductPrice())).subtract(new BigDecimal(String.valueOf(shopSkuStock.getProvincialAgentPrice())))).compareTo(BigDecimal.ZERO)>0 ) {
                        //省級加盟价格
//                        tmpProvincialAgentPricePrice = tmpProvincialAgentPricePrice.add(new BigDecimal(String.valueOf(shopSkuStock.getProvincialAgentPrice())).multiply(new BigDecimal(String.valueOf(shopOrderItem.getProductQuantity()))));
                        BigDecimal commission = (new BigDecimal(String.valueOf(shopOrderItem.getProductPrice())).subtract(new BigDecimal(String.valueOf(shopSkuStock.getProvincialAgentPrice())))).multiply(new BigDecimal(String.valueOf(shopOrderItem.getProductQuantity())));
                        totalProvincialAgentPrice=totalProvincialAgentPrice.add(commission);
                        if(franchiseeLevel.equals(FranchiseeTypeEnum.PROVINCIAL_FRANCHISEE.getCode())){
                            shopOrderItem.setDistributorProfit(commission);
                            shopOrderItem.setFranchiseePrice(shopSkuStock.getProvincialAgentPrice());
                        }
                        logger.info("省級加盟价格-> 訂單："+shopOrderItem.getOrderSn()+ " 商品名：" +shopOrderItem.getProductName()+ " 銷售價："  +shopOrderItem.getProductPrice() + " 加盟价："  +shopSkuStock.getProvincialAgentPrice() +" 數量：" + shopOrderItem.getProductQuantity() );
                        logger.info("省級加盟獲得分成->："+totalProvincialAgentPrice);
                    }
                } else {
                    //不是多规格
                    ShopSuperWarehouse shopSuperWarehouse =  this.getShopSuperWarehouse(shopOrderItem.getProductId(),shopOrderItem.getWarehouseType());
                    //获取所属仓库的价格
                    logger.info("=====不是多规格 单品 会员价-加盟价======"+shopOrder.getOrderSn());
                    logger.info("获取所属仓库的价格->"+shopSuperWarehouse);
                    //会员价
//                    tmpTotalMemberPrice = tmpTotalMemberPrice.add(new BigDecimal(String.valueOf(shopSuperWarehouse.getPrice())).multiply(new BigDecimal(String.valueOf(shopOrderItem.getProductQuantity()))));
//                    logger.info("会员价->"+tmpTotalMemberPrice);
                    if( (new BigDecimal(String.valueOf(shopOrderItem.getProductPrice())).subtract(new BigDecimal(String.valueOf(shopSuperWarehouse.getAgentPrice())))).compareTo(BigDecimal.ZERO)>0 ) {
                        //初级加盟价格
//                        tmpAgentPricePrice = tmpAgentPricePrice.add(new BigDecimal(String.valueOf(shopSuperWarehouse.getAgentPrice())).multiply(new BigDecimal(String.valueOf(shopOrderItem.getProductQuantity()))));
                        BigDecimal commission = (new BigDecimal(String.valueOf(shopOrderItem.getProductPrice())).subtract(new BigDecimal(String.valueOf(shopSuperWarehouse.getAgentPrice())))).multiply(new BigDecimal(String.valueOf(shopOrderItem.getProductQuantity())));
                        totalAgentPrice=totalAgentPrice.add(commission);
                        if(franchiseeLevel.equals(FranchiseeTypeEnum.JUNIOR_FRANCHISEE.getCode())){
                            shopOrderItem.setDistributorProfit(commission);
                            shopOrderItem.setFranchiseePrice(shopSuperWarehouse.getAgentPrice());
                        }
                        logger.info("初级加盟价格-> 訂單："+shopOrderItem.getOrderSn()+ " 商品名：" +shopOrderItem.getProductName()+ " 銷售價："  +shopOrderItem.getProductPrice() + " 加盟价："  +shopSuperWarehouse.getAgentPrice() + " 數量：" + shopOrderItem.getProductQuantity() );
                        logger.info("初级加盟獲得分成->："+totalAgentPrice);
                    }
                    if( (new BigDecimal(String.valueOf(shopOrderItem.getProductPrice())).subtract(new BigDecimal(String.valueOf(shopSuperWarehouse.getSecAgentPrice())))).compareTo(BigDecimal.ZERO)>0 ) {
                        //高级加盟价格
//                        tmpSecAgentPricePrice = tmpSecAgentPricePrice.add(new BigDecimal(String.valueOf(shopSuperWarehouse.getSecAgentPrice())).multiply(new BigDecimal(String.valueOf(shopOrderItem.getProductQuantity()))));
                        BigDecimal commission = (new BigDecimal(String.valueOf(shopOrderItem.getProductPrice())).subtract(new BigDecimal(String.valueOf(shopSuperWarehouse.getSecAgentPrice())))).multiply(new BigDecimal(String.valueOf(shopOrderItem.getProductQuantity())));
                        totalSecAgentPricePrice=totalSecAgentPricePrice.add(commission);
                        if(franchiseeLevel.equals(FranchiseeTypeEnum.SENIOR_FRANCHISEE.getCode())){
                            shopOrderItem.setDistributorProfit(commission);
                            shopOrderItem.setFranchiseePrice(shopSuperWarehouse.getSecAgentPrice());
                        }
                        logger.info("高級加盟价格-> 訂單："+shopOrderItem.getOrderSn()+ " 商品名：" +shopOrderItem.getProductName()+ " 銷售價："  +shopOrderItem.getProductPrice() + " 加盟价："  +shopSuperWarehouse.getSecAgentPrice() +" 數量：" + shopOrderItem.getProductQuantity() );
                        logger.info("高級加盟獲得分成->："+totalSecAgentPricePrice);
                    }
                    if( (new BigDecimal(String.valueOf(shopOrderItem.getProductPrice())).subtract(new BigDecimal(String.valueOf(shopSuperWarehouse.getRegionalAgentPrice())))).compareTo(BigDecimal.ZERO)>0 ) {
                        //区级加盟价格
//                        tmpRegionalAgentPricePrice = tmpRegionalAgentPricePrice.add(new BigDecimal(String.valueOf(shopSuperWarehouse.getRegionalAgentPrice())).multiply(new BigDecimal(String.valueOf(shopOrderItem.getProductQuantity()))));
                        BigDecimal commission = (new BigDecimal(String.valueOf(shopOrderItem.getProductPrice())).subtract(new BigDecimal(String.valueOf(shopSuperWarehouse.getRegionalAgentPrice())))).multiply(new BigDecimal(String.valueOf(shopOrderItem.getProductQuantity())));
                        totalRegionalAgentPrice=totalRegionalAgentPrice.add(commission);
                        if(franchiseeLevel.equals(FranchiseeTypeEnum.REGIONAL_FRANCHISEE.getCode())){
                            shopOrderItem.setDistributorProfit(commission);
                            shopOrderItem.setFranchiseePrice(shopSuperWarehouse.getRegionalAgentPrice());
                        }
                        logger.info("区级加盟价格-> 訂單："+shopOrderItem.getOrderSn()+ " 商品名：" +shopOrderItem.getProductName()+ " 銷售價："  +shopOrderItem.getProductPrice() + " 加盟价："  +shopSuperWarehouse.getRegionalAgentPrice() +" 數量：" + shopOrderItem.getProductQuantity() );
                        logger.info("区级加盟獲得分成->："+totalRegionalAgentPrice);
                    }
                    if( (new BigDecimal(String.valueOf(shopOrderItem.getProductPrice())).subtract(new BigDecimal(String.valueOf(shopSuperWarehouse.getProvincialAgentPrice())))).compareTo(BigDecimal.ZERO)>0 ) {
                        //省級加盟价格
//                        tmpProvincialAgentPricePrice = tmpProvincialAgentPricePrice.add(new BigDecimal(String.valueOf(shopSuperWarehouse.getProvincialAgentPrice())).multiply(new BigDecimal(String.valueOf(shopOrderItem.getProductQuantity()))));
                        BigDecimal commission = (new BigDecimal(String.valueOf(shopOrderItem.getProductPrice())).subtract(new BigDecimal(String.valueOf(shopSuperWarehouse.getProvincialAgentPrice())))).multiply(new BigDecimal(String.valueOf(shopOrderItem.getProductQuantity())));
                        totalProvincialAgentPrice=totalProvincialAgentPrice.add(commission);
                        if(franchiseeLevel.equals(FranchiseeTypeEnum.PROVINCIAL_FRANCHISEE.getCode())){
                            shopOrderItem.setDistributorProfit(commission);
                            shopOrderItem.setFranchiseePrice(shopSuperWarehouse.getProvincialAgentPrice());
                        }
                        logger.info("省級加盟价格-> 訂單："+shopOrderItem.getOrderSn()+ " 商品名：" +shopOrderItem.getProductName()+ " 銷售價："  +shopOrderItem.getProductPrice() + " 加盟价："  +shopSuperWarehouse.getProvincialAgentPrice() +" 數量：" + shopOrderItem.getProductQuantity() );
                        logger.info("省級加盟獲得分成->："+totalProvincialAgentPrice);
                    }
                    logger.info("数量--》"+shopOrderItem.getProductQuantity());
                }
            }
        }
        logger.info("============计算END===============");

        if(franchiseeLevel >= 0){
            this.shopOrderItemService.updateBatchById(shopOrderItemList);
        }

        TmpPrice tmpPrice = new TmpPrice();
//        tmpPrice.setTmpTotalMemberPrice(tmpTotalMemberPrice);
//        tmpPrice.setTmpAgentPricePrice(tmpAgentPricePrice);
//        tmpPrice.setTmpSecAgentPricePrice(tmpSecAgentPricePrice);
//        tmpPrice.setTmpRegionalAgentPricePrice(tmpRegionalAgentPricePrice);
//        tmpPrice.setTmpProvincialAgentPricePrice(tmpProvincialAgentPricePrice);

        tmpPrice.setTotalAgentPrice(totalAgentPrice);
        tmpPrice.setTotalSecAgentPrice(totalSecAgentPricePrice);
        tmpPrice.setTotalRegionalAgentPrice(totalRegionalAgentPrice);
        tmpPrice.setTotalProvincialAgentPrice(totalProvincialAgentPrice);
        logger.info("============totalAgentPrice TOTLE==============="+totalAgentPrice);
        logger.info("============totalSecAgentPricePrice TOTLE==============="+totalSecAgentPricePrice);
        logger.info("============totalRegionalAgentPrice TOTLE==============="+totalRegionalAgentPrice);
        logger.info("============totalProvincialAgentPrice TOTLE==============="+totalProvincialAgentPrice);

        return tmpPrice;
    }


//    public TmpPrice calculateFranchiseeProfit(ShopOrder shopOrder) {

//
//        List<ShopOrderItem> shopOrderItemList = this.shopOrderItemService.list(
//                new LambdaQueryWrapper<ShopOrderItem>()
//                        .eq(ShopOrderItem::getOrderId, shopOrder.getId()));
//        //会员价
//        BigDecimal tmpTotalMemberPrice = BigDecimal.ZERO;
//        //初级加盟价格
//        BigDecimal tmpAgentPricePrice = BigDecimal.ZERO;
//        //高级加盟价格
//        BigDecimal tmpSecAgentPricePrice = BigDecimal.ZERO;
//        //区域加盟价格
//        BigDecimal tmpRegionalAgentPricePrice = BigDecimal.ZERO;
//        //省级加盟价格
//        BigDecimal tmpProvincialAgentPricePrice = BigDecimal.ZERO;
//
//        logger.info("============加盟价格计算开始===============");
//        for (ShopOrderItem shopOrderItem : shopOrderItemList) {
//            logger.info("shopOrderItem.getProductId()->"+shopOrderItem.getProductId());
//            logger.info("shopOrderItem.getWarehouseType()->"+shopOrderItem.getWarehouseType());
//
//            if(tmpTotalMemberPrice.compareTo(BigDecimal.ZERO)<0) {
//                tmpTotalMemberPrice = BigDecimal.ZERO;
//            }
//            if(tmpAgentPricePrice.compareTo(BigDecimal.ZERO)<0) {
//                tmpAgentPricePrice = BigDecimal.ZERO;
//            }
//            if(tmpSecAgentPricePrice.compareTo(BigDecimal.ZERO)<0) {
//                tmpSecAgentPricePrice = BigDecimal.ZERO;
//            }
//            if(tmpRegionalAgentPricePrice.compareTo(BigDecimal.ZERO)<0) {
//                tmpRegionalAgentPricePrice = BigDecimal.ZERO;
//            }
//            if(tmpProvincialAgentPricePrice.compareTo(BigDecimal.ZERO)<0) {
//                tmpProvincialAgentPricePrice = BigDecimal.ZERO;
//            }
//
//            //TODO 2022/4/6  17:31 是否复核商品
//            ShopProduct shopProduct = shopProductService.getById(shopOrderItem.getProductId());
//            if(shopProduct.getProductType().equals(1)) {
//                logger.info("=====复合商品 会员价-加盟价======"+shopOrder.getOrderSn());
//                //会员价
//                tmpTotalMemberPrice = tmpTotalMemberPrice.add(new BigDecimal(String.valueOf(shopProduct.getPrice())).multiply(new BigDecimal(String.valueOf(shopOrderItem.getProductQuantity()))));
//                logger.info("会员价->"+tmpTotalMemberPrice);
//
//
//                //初级加盟价格
//                tmpAgentPricePrice = tmpAgentPricePrice.add(new BigDecimal(String.valueOf(shopProduct.getAgentPrice())).multiply(new BigDecimal(String.valueOf(shopOrderItem.getProductQuantity()))));
//                logger.info("初级加盟价格->"+tmpAgentPricePrice);
//                //高级加盟价格
//                tmpSecAgentPricePrice = tmpSecAgentPricePrice.add(new BigDecimal(String.valueOf(shopProduct.getSecAgentPrice())).multiply(new BigDecimal(String.valueOf(shopOrderItem.getProductQuantity()))));
//                logger.info("高级加盟价格->"+tmpSecAgentPricePrice);
//                //区级加盟价格
//                tmpRegionalAgentPricePrice = tmpRegionalAgentPricePrice.add(new BigDecimal(String.valueOf(shopProduct.getRegionalAgentPrice())).multiply(new BigDecimal(String.valueOf(shopOrderItem.getProductQuantity()))));
//                logger.info("区级加盟价格->"+tmpRegionalAgentPricePrice);
//                //高级加盟价格
//                tmpProvincialAgentPricePrice = tmpProvincialAgentPricePrice.add(new BigDecimal(String.valueOf(shopProduct.getProvincialAgentPrice())).multiply(new BigDecimal(String.valueOf(shopOrderItem.getProductQuantity()))));
//                logger.info("高级加盟价格->"+tmpProvincialAgentPricePrice);
//                logger.info("数量--》"+shopOrderItem.getProductQuantity());
//            }else if(shopProduct.getProductType().equals(0)) {
//                if(shopOrderItem.getProductSkuId()!=null && shopOrderItem.getProductSkuId()>0) {
//                   //是多规格
//                    ShopSkuStock shopSkuStock = this.getSkuStockPrice(shopOrderItem.getProductSkuId(),shopOrderItem.getProductId());
//                    //获取所属仓库的价格
//                    logger.info("=====是多规格 单品 会员价-加盟价======"+shopOrder.getOrderSn());
//                    logger.info("获取所属仓库的价格->"+shopSkuStock);
//                    //会员价
//                    tmpTotalMemberPrice = tmpTotalMemberPrice.add(new BigDecimal(String.valueOf(shopSkuStock.getPrice())).multiply(new BigDecimal(String.valueOf(shopOrderItem.getProductQuantity()))));
//                    logger.info("会员价->"+tmpTotalMemberPrice);
//                    //初级加盟价格
//                    tmpAgentPricePrice = tmpAgentPricePrice.add(new BigDecimal(String.valueOf(shopSkuStock.getAgentPrice())).multiply(new BigDecimal(String.valueOf(shopOrderItem.getProductQuantity()))));
//                    logger.info("初级加盟价格->"+tmpAgentPricePrice);
//                    //高级加盟价格
//                    tmpSecAgentPricePrice = tmpSecAgentPricePrice.add(new BigDecimal(String.valueOf(shopSkuStock.getSecAgentPrice())).multiply(new BigDecimal(String.valueOf(shopOrderItem.getProductQuantity()))));
//                    logger.info("高级加盟价格->"+tmpSecAgentPricePrice);
//                    //区级加盟价格
//                    tmpRegionalAgentPricePrice = tmpRegionalAgentPricePrice.add(new BigDecimal(String.valueOf(shopSkuStock.getRegionalAgentPrice())).multiply(new BigDecimal(String.valueOf(shopOrderItem.getProductQuantity()))));
//                    logger.info("区级加盟价格->"+tmpRegionalAgentPricePrice);
//                    //高级加盟价格
//                    tmpProvincialAgentPricePrice = tmpProvincialAgentPricePrice.add(new BigDecimal(String.valueOf(shopSkuStock.getProvincialAgentPrice())).multiply(new BigDecimal(String.valueOf(shopOrderItem.getProductQuantity()))));
//                    logger.info("高级加盟价格->"+tmpProvincialAgentPricePrice);
//                    logger.info("数量--》"+shopOrderItem.getProductQuantity());
//                } else {
//                    //不是多规格
//                    ShopSuperWarehouse shopSuperWarehouse =  this.getShopSuperWarehouse(shopOrderItem.getProductId(),shopOrderItem.getWarehouseType());
//                    //获取所属仓库的价格
//                    logger.info("=====不是多规格 单品 会员价-加盟价======"+shopOrder.getOrderSn());
//                    logger.info("获取所属仓库的价格->"+shopSuperWarehouse);
//                    //会员价
//                    tmpTotalMemberPrice = tmpTotalMemberPrice.add(new BigDecimal(String.valueOf(shopSuperWarehouse.getPrice())).multiply(new BigDecimal(String.valueOf(shopOrderItem.getProductQuantity()))));
//                    logger.info("会员价->"+tmpTotalMemberPrice);
//                    //初级加盟价格
//                    tmpAgentPricePrice = tmpAgentPricePrice.add(new BigDecimal(String.valueOf(shopSuperWarehouse.getAgentPrice())).multiply(new BigDecimal(String.valueOf(shopOrderItem.getProductQuantity()))));
//                    logger.info("初级加盟价格->"+tmpAgentPricePrice);
//                    //高级加盟价格
//                    tmpSecAgentPricePrice = tmpSecAgentPricePrice.add(new BigDecimal(String.valueOf(shopSuperWarehouse.getSecAgentPrice())).multiply(new BigDecimal(String.valueOf(shopOrderItem.getProductQuantity()))));
//                    logger.info("高级加盟价格->"+tmpSecAgentPricePrice);
//                    //区级加盟价格
//                    tmpRegionalAgentPricePrice = tmpRegionalAgentPricePrice.add(new BigDecimal(String.valueOf(shopSuperWarehouse.getRegionalAgentPrice())).multiply(new BigDecimal(String.valueOf(shopOrderItem.getProductQuantity()))));
//                    logger.info("区级加盟价格->"+tmpRegionalAgentPricePrice);
//                    //高级加盟价格
//                    tmpProvincialAgentPricePrice = tmpProvincialAgentPricePrice.add(new BigDecimal(String.valueOf(shopSuperWarehouse.getProvincialAgentPrice())).multiply(new BigDecimal(String.valueOf(shopOrderItem.getProductQuantity()))));
//                    logger.info("高级加盟价格->"+tmpProvincialAgentPricePrice);
//                    logger.info("数量--》"+shopOrderItem.getProductQuantity());
//                }
//            }
//        }
//        logger.info("============计算END===============");
//        TmpPrice tmpPrice = new TmpPrice();
//        tmpPrice.setTmpTotalMemberPrice(tmpTotalMemberPrice);
//        tmpPrice.setTmpAgentPricePrice(tmpAgentPricePrice);
//        tmpPrice.setTmpSecAgentPricePrice(tmpSecAgentPricePrice);
//        tmpPrice.setTmpRegionalAgentPricePrice(tmpRegionalAgentPricePrice);
//        tmpPrice.setTmpProvincialAgentPricePrice(tmpProvincialAgentPricePrice);
//        logger.info("============tmpTotalMemberPrice TOTLE==============="+tmpTotalMemberPrice);
//        logger.info("============tmpAgentPricePrice TOTLE==============="+tmpAgentPricePrice);
//        logger.info("============tmpSecAgentPricePrice TOTLE==============="+tmpSecAgentPricePrice);
//        logger.info("============tmpRegionalAgentPricePrice TOTLE==============="+tmpRegionalAgentPricePrice);
//        logger.info("============tmpProvincialAgentPricePrice TOTLE==============="+tmpProvincialAgentPricePrice);
//        return tmpPrice;
//    }

    private ShopSkuStock getSkuStockPrice(Long skuId,Long productId) {
        LambdaQueryWrapper<ShopSkuStock> lqw = new LambdaQueryWrapper<>();
        lqw.eq(ShopSkuStock::getId,skuId);
        lqw.eq(ShopSkuStock::getProductId,productId);
        return iShopSkuStockService.getOne(lqw);
    }

    private ShopSuperWarehouse getShopSuperWarehouse(Long productId, Integer warehouseType) {

        ShopSuperWarehouse shopSuperWarehouse;

        if(WarehouseTypeEnum.BONDED.getCode().equals(warehouseType)){
            shopSuperWarehouse = iShopBondedWarehouseService.getOneByProductId(productId);
        }else if(WarehouseTypeEnum.DOMESTIC.getCode().equals(warehouseType)){
            shopSuperWarehouse = iShopDomesticWarehouseService.getOneByProductId(productId);
        }else{
            shopSuperWarehouse = iShopOverseasWarehouseService.getOneByProductId(productId);
        }
        return shopSuperWarehouse;
    }
}
