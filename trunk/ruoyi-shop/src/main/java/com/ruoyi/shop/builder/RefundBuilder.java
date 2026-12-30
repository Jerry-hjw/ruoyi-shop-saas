package com.ruoyi.shop.builder;

import com.baomidou.mybatisplus.core.toolkit.IdWorker;
import com.ruoyi.pay.sdk.umf.constant.DecimalFormatConstant;
import com.ruoyi.pay.sdk.umf.core.build.AmountBuilder;
import com.ruoyi.pay.sdk.umf.model.CurrencyType;
import com.ruoyi.pay.sdk.umf.util.DecimalFormatUtils;
import com.ruoyi.pay.sdk.umf.util.GsonUtils;
import com.ruoyi.shop.domain.ShopOrder;
import com.ruoyi.shop.domain.ShopOrderItem;
import com.ruoyi.shop.service.IShopOrderItemService;
import com.ruoyi.shop.service.IShopOrderReturnApplyService;
import com.ruoyi.shop.service.IShopPortionReturnProductService;
import com.umf.api.payments.*;
import org.apache.commons.collections4.CollectionUtils;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Qualifier;
import org.springframework.stereotype.Component;

import java.math.BigDecimal;
import java.util.*;

/**
 * 退款参数构建
 *
 * @author yuelong.liang
 */
@Component
public class RefundBuilder {

    @Autowired
    private IShopPortionReturnProductService shopPortionReturnProductService;

    @Autowired
    @Qualifier("shopOrderRefundApplyService")
    private IShopOrderReturnApplyService shopOrderRefundApplyService;

    @Autowired
    private IShopOrderItemService shopOrderItemService;

    public Refund build(ShopOrder shopOrder, String umfNotifyRefundUrl, boolean isRefundShip) {
        //TODO 暂时将运费改为0.01
//        shopOrder.setFreightAmount(new BigDecimal(0.01));
//        ShopOrderReturnApply shopOrderReturnApply = shopOrderReturnApplyService.getByOrderId(shopOrder.getId());
//        if (shopOrderReturnApply == null) {
//            throw new RuntimeException("该订单未申请退款");
//        }
//        List<ShopPortionReturnProduct> refundList = shopPortionReturnProductService.getPortionReturnProductListByApplyId(shopOrderReturnApply.getId());
        List<ShopOrderItem> refundList = shopOrderItemService.getOrderItemListByOrderId(shopOrder.getId());
        if (CollectionUtils.isEmpty(refundList)) {
            throw new RuntimeException("ShopPortionReturnProductList 为空");
        }
        Refund refund = new Refund();
        refund.setRefundNotifyUrl(umfNotifyRefundUrl);
        // 根据 shopOrder 重新构建 order, 再进行退款
        Payment payment = GsonUtils.jsonToObject(shopOrder.getInitalRequest(), Payment.class);
        if (payment == null) {
            throw new RuntimeException("原订单信息为空");
        }
        // 获取原订单
        Order oriOrder = payment.getOrder();
        Order refundInfo = new Order();
        // 退款唯一 id
        refundInfo.setMerReferenceId(IdWorker.getIdStr());
        // 退款总额(需为 subOrder Amount 的总和, 否则无法通过联动的数据检测)
        refundInfo.setAmount(AmountBuilder.build(DecimalFormatUtils.format(shopOrder.getPayAmount()), CurrencyType.CNY));
        SubOrder oriSubOrder = oriOrder.getSubOrders().get(0);


        // 获取原订单日期
        String merDate = oriOrder.getMerDate();

        List<SubOrder> refundSubOrders = new ArrayList<>();
        // 根据原订单构建退款订单
        SubOrder refundSubOrder = new SubOrder();
        refundSubOrder.setMerSubReferenceId(oriSubOrder.getMerSubReferenceId());
        // 01121990或者01122030, 则需要有 item
        refundSubOrder.setTransCode(oriSubOrder.getTransCode());
        BigDecimal subOrderAmount = BigDecimal.ZERO;
        refundSubOrder.setItems(new LinkedList<Item>());
        Map<String, Item> itemMap = new HashMap<>(oriSubOrder.getItems().size());
        for (Item item : oriSubOrder.getItems()) {
            itemMap.put(item.getMerItemId(), item);
        }
        int index = 0;
        for (ShopOrderItem orderItem : refundList) {
            Item oriItem = itemMap.get(merDate + orderItem.getId());
            Item item = new Item();
            refundSubOrder.getItems().add(item);
            item.setMerItemId(oriItem.getMerItemId());
            item.setItemQuantity(String.valueOf(orderItem.getProductQuantity()));
            item.setType(oriItem.getType());
            // 退款金额
            BigDecimal refundAmount = new BigDecimal(oriItem.getAmount().getTotal());
            if (index++ < 1) {
                // 减去运费
                refundAmount = refundAmount.subtract(shopOrder.getFreightAmount());
            }
            // item 存的是总金额, 将总金额除以数量获得单价
            BigDecimal price = refundAmount.divide(new BigDecimal(oriItem.getItemQuantity()),10, BigDecimal.ROUND_HALF_UP);
            refundAmount = price.multiply(new BigDecimal(orderItem.getProductQuantity()));
            item.setAmount(AmountBuilder.buildTotalCny(refundAmount));
            subOrderAmount = subOrderAmount.add(refundAmount);
        }
        refundSubOrder.setAmount(AmountBuilder.buildCny(subOrderAmount));
        refundSubOrders.add(refundSubOrder);
        refundInfo.setSubOrders(refundSubOrders);
        refundInfo.setAmount(refundSubOrder.getAmount());
        // 退邮费
        if (isRefundShip) {
            Item firstItem = refundSubOrder.getItems().get(0);
            BigDecimal shipPrice = shopOrder.getFreightAmount();
            // 联动支付在下订单时提交的金额已经是减去运费优惠的金额
            // 所以这里加上原本的运费就是正确的金额，不需要再减去运费优惠
//            if (shopOrder.getFreightDiscountAmount() != null) {
//                shipPrice = shopOrder.getShip_price().subtract(shopOrder.getFreightDiscountAmount());
//            }
//            firstItem.getAmount().setTotal(DecimalFormatUtils.format(DecimalFormatConstant.TWO_DECIMALS, new BigDecimal(firstItem.getAmount().getTotal()).add(shipPrice)));
            firstItem.setAmount(AmountBuilder.buildTotalCny(DecimalFormatUtils.format(DecimalFormatConstant.TWO_DECIMALS, new BigDecimal(firstItem.getAmount().getTotal()).add(shipPrice))));
            refundInfo.getAmount().setTotal(DecimalFormatUtils.format(DecimalFormatConstant.TWO_DECIMALS, new BigDecimal(refundInfo.getAmount().getTotal()).add(shipPrice)));
        }

        refund.setOrder(refundInfo);
        return refund;
    }


    //

    /** TODO 用以数据问题，需要直接代码手工退款
     * 手工退款，只需要将shopOrder和ShopOrderItem的数据就能退款
     * @param shopOrder
     * @param umfNotifyRefundUrl 退款回调地址，开发环境生产都可以。可以使用生产环境系统参数中的退款回调地址
     * @return
     */
    public Refund buildTest(ShopOrder shopOrder, String umfNotifyRefundUrl) {
        //TODO 暂时将运费改为0.01
//        shopOrder.setFreightAmount(new BigDecimal(0.01));
//        ShopOrderReturnApply shopOrderReturnApply = shopOrderReturnApplyService.getByOrderId(shopOrder.getId());
//        if (shopOrderReturnApply == null) {
//            throw new RuntimeException("该订单未申请退款");
//        }
//        List<ShopPortionReturnProduct> refundList = shopPortionReturnProductService.getPortionReturnProductListByApplyId(shopOrderReturnApply.getId());
        List<ShopOrderItem> refundList = shopOrderItemService.getOrderItemListByOrderId(shopOrder.getId());
        if (CollectionUtils.isEmpty(refundList)) {
            throw new RuntimeException("ShopPortionReturnProductList 为空");
        }
        Refund refund = new Refund();
        refund.setRefundNotifyUrl(umfNotifyRefundUrl);
        // 根据 shopOrder 重新构建 order, 再进行退款
        Payment payment = GsonUtils.jsonToObject(shopOrder.getInitalRequest(), Payment.class);
        if (payment == null) {
            throw new RuntimeException("原订单信息为空");
        }
        // 获取原订单
        Order oriOrder = payment.getOrder();
        SubOrder oriSubOrder = oriOrder.getSubOrders().get(0);
        // 获取原订单日期
        String merDate = oriOrder.getMerDate();
        Order refundInfo = new Order();
        // 退款唯一 id
        refundInfo.setMerReferenceId(IdWorker.getIdStr());
        // 退款总额(需为 subOrder Amount 的总和, 否则无法通过联动的数据检测)
        refundInfo.setAmount(AmountBuilder.build(DecimalFormatUtils.format(shopOrder.getPayAmount()), CurrencyType.CNY));
        List<SubOrder> refundSubOrders = new ArrayList<>();
        // 根据原订单构建退款订单
        SubOrder refundSubOrder = new SubOrder();
        refundSubOrder.setMerSubReferenceId(oriSubOrder.getMerSubReferenceId());
        // 01121990或者01122030, 则需要有 item
        refundSubOrder.setTransCode(oriSubOrder.getTransCode());
        BigDecimal subOrderAmount = BigDecimal.ZERO;
        refundSubOrder.setItems(new LinkedList<Item>());
        Map<String, Item> itemMap = new HashMap<>(oriSubOrder.getItems().size());
        for (Item item : oriSubOrder.getItems()) {
            itemMap.put(item.getMerItemId(), item);
        }
        int index = 0;
        for (ShopOrderItem orderItem : refundList) {
            Item oriItem = itemMap.get(merDate + orderItem.getId());
            Item item = new Item();
            refundSubOrder.getItems().add(item);
            item.setMerItemId(oriItem.getMerItemId());
            item.setItemQuantity(String.valueOf(orderItem.getProductQuantity()));
            item.setType(oriItem.getType());
            // 退款金额
            BigDecimal refundAmount = new BigDecimal(oriItem.getAmount().getTotal());
            if (index++ < 1) {
                // 减去运费
                refundAmount = refundAmount.subtract(shopOrder.getFreightAmount());
            }
            // item 存的是总金额, 将总金额除以数量获得单价
            BigDecimal price = refundAmount.divide(new BigDecimal(oriItem.getItemQuantity()),10, BigDecimal.ROUND_HALF_UP);
            refundAmount = price.multiply(new BigDecimal(orderItem.getProductQuantity()));
            item.setAmount(AmountBuilder.buildTotalCny(refundAmount));
            subOrderAmount = subOrderAmount.add(refundAmount);
        }
        refundSubOrder.setAmount(AmountBuilder.buildCny(subOrderAmount));
        refundSubOrders.add(refundSubOrder);
        refundInfo.setSubOrders(refundSubOrders);
        refundInfo.setAmount(refundSubOrder.getAmount());

        refund.setOrder(refundInfo);
        return refund;
    }

}
