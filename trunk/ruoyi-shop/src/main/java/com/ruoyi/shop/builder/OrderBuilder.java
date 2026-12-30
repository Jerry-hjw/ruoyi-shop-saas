package com.ruoyi.shop.builder;


import com.baomidou.mybatisplus.core.toolkit.IdWorker;
import com.ruoyi.pay.sdk.umf.constant.DateFormatConstant;
import com.ruoyi.pay.sdk.umf.constant.DecimalFormatConstant;
import com.ruoyi.pay.sdk.umf.core.build.AmountBuilder;
import com.ruoyi.pay.sdk.umf.model.TransCodeType;
import com.ruoyi.pay.sdk.umf.util.DecimalFormatUtils;
import com.ruoyi.pay.sdk.umf.util.GsonUtils;
import com.ruoyi.pay.sdk.umf.util.StringUtils;
import com.ruoyi.shop.domain.ShopOrder;
import com.ruoyi.shop.domain.ShopOrderItem;
import com.ruoyi.shop.domain.ShopProduct;
import com.ruoyi.shop.service.IShopOrderItemService;
import com.ruoyi.shop.service.IShopProductService;
import com.umf.api.payments.*;
import com.umf.api.payments.enums.ItemType;
import org.apache.commons.lang3.time.DateFormatUtils;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Component;

import java.math.BigDecimal;
import java.math.RoundingMode;
import java.util.ArrayList;
import java.util.LinkedList;
import java.util.List;

@Component
public class OrderBuilder {

    @Autowired
    private IShopOrderItemService shopOrderItemService;

    @Autowired
    private IShopProductService shopProductService;

    /**
     * 根据 shopOrder 构建 Order
     * Order 的 Amount 为所有 SubOrder 的总和
     * 但是 shopOrder 的 totalPrice 是已经经过计算的了
     * 所以需要重新计算 amount
     * <p>
     * 联动支付的 api 接口, order, subOrder, item 三个对象都有 amount
     * subOrder 的 amount 总额是 item 的总和
     * order 的 amount 是 subOrder 的总和
     * 如果数据不正确调用下单接口就回失败
     * <p>
     * 所以在此方法构建 Order 对象时必须保证计算后的 amount 数据累积是一致的
     * 并且和 shopOrder 的 totalPrice 是一致的
     * <p>
     * order -> suborder 对应 shopOrder
     * items 对应 shopOrder 的 gcs -> goods
     *
     * @param shopOrder
     * @return Order
     */
    public Order build(ShopOrder shopOrder) {
        // Order 对象
        Order order = new Order();
        // 今天 yyyyMMdd
        String today = DateFormatUtils.format(System.currentTimeMillis(), DateFormatConstant.SHORT_DATE);
        order.setMerDate(today);
        //
//        order.setMerReferenceId(shopOrder.getOrder_id());
        order.setMerReferenceId(IdWorker.getIdStr());
        order.setSubOrders(new ArrayList<SubOrder>());
        // 购物车集合
        List<ShopOrderItem> shopOrderItemList = shopOrderItemService.getOrderItemListByOrderId(shopOrder.getId());
        BigDecimal totalPrice = new BigDecimal(0);
        // 计算 amount , 每个商品减去优惠券平均价格再加上税费
        BigDecimal memberDiscountAmount = BigDecimal.ZERO;
        //积分金额
        BigDecimal integrationAmount = BigDecimal.ZERO;
        int count = 0;
        StringBuilder stringBuilder = new StringBuilder();
        // 统计商品总数
        for (ShopOrderItem shopOrderItem : shopOrderItemList) {
            count += shopOrderItem.getProductQuantity();
            stringBuilder.append(shopOrderItem.getProductName());
            stringBuilder.append("  ");
        }
        if(stringBuilder.length() > 12){
            order.setOrderSummary(stringBuilder.substring(0,8) + "....");
        }else{
            order.setOrderSummary(stringBuilder.toString());
        }
        //会员等级折扣
        if (shopOrder.getMemberDiscountAmount() != null && count > 0 && shopOrder.getMemberDiscountAmount().compareTo(BigDecimal.ZERO) == 1) {
            memberDiscountAmount = shopOrder.getMemberDiscountAmount().divide(new BigDecimal(count), 10, RoundingMode.HALF_UP);
        }
        // 计算商品积分所用的优惠金额, 再平均到每个商品价格
        if(shopOrder.getIntegrationAmount() != null && shopOrder.getIntegrationAmount().compareTo(BigDecimal.ZERO) == 1){
            integrationAmount = shopOrder.getIntegrationAmount().divide(new BigDecimal(count), 10, RoundingMode.HALF_UP);
        }
        // 构建 subOrder
        SubOrder subOrder = buildSubOrder(shopOrder,shopOrderItemList);
        for (ShopOrderItem shopOrderItem : shopOrderItemList) {
            // amount, 减去优惠券平均金额 TODO 暂时改为0.01
            if(shopOrderItem.getCouponAmount() == null){
                shopOrderItem.setCouponAmount(BigDecimal.ZERO);
            }
            BigDecimal goodsPrice = ((shopOrderItem.getProductPrice().subtract(memberDiscountAmount).subtract(integrationAmount)).multiply(new BigDecimal(shopOrderItem.getProductQuantity())).subtract(shopOrderItem.getCouponAmount()));
            goodsPrice = goodsPrice.add(shopOrderItem.getTax());
//            BigDecimal goodsPrice = new BigDecimal(0.01);
            // 统计订单总额
            totalPrice = totalPrice.add(goodsPrice);
            // 构建 item
            Item item = buildItem(today, goodsPrice, shopOrderItem);
            subOrder.getItems().add(item);
        }
        Amount subAmount = AmountBuilder.buildCny(totalPrice);
        subOrder.setAmount(subAmount);
        List<SubOrder> subOrderList = new ArrayList<>(2);
        subOrderList.add(subOrder);
        order.setSubOrders(subOrderList);

        // 运费加到第一个商品, item 为一个商品, 运费不能单独使用 item
        // 运费需除以第一个商品的数量, 平均
        if (shopOrder.getFreightAmount() != null && shopOrder.getFreightAmount().signum() > 0) {
            //TODO 暂时把金额改为 0.01
//            BigDecimal shipPrice = new BigDecimal(0.01);
            BigDecimal shipPrice = shopOrder.getFreightAmount();
            // 如果运费优惠不为空，减去运费优惠
            if(shopOrder.getShippingCouponAmount() != null) {
            	shipPrice = shipPrice.subtract(shopOrder.getShippingCouponAmount());
            }
            Amount firstSubOrderAmount = subOrderList.get(0).getAmount();
            firstSubOrderAmount.setTotal(DecimalFormatUtils.format(DecimalFormatConstant.TWO_DECIMALS, new BigDecimal(firstSubOrderAmount.getTotal()).add(shipPrice)));
            Amount firstItemAmount = subOrder.getItems().get(0).getAmount();
            firstItemAmount.setTotal(DecimalFormatUtils.format(DecimalFormatConstant.TWO_DECIMALS, new BigDecimal(firstItemAmount.getTotal()).add(shipPrice)));
            totalPrice = totalPrice.add(shipPrice);
        }
        //手续费
        if(shopOrder.getChargeAmount() != null && shopOrder.getChargeAmount().signum() > 0) {
            Amount firstSubOrderAmount = subOrderList.get(0).getAmount();
            firstSubOrderAmount.setTotal(DecimalFormatUtils.format(DecimalFormatConstant.TWO_DECIMALS, new BigDecimal(firstSubOrderAmount.getTotal()).add(shopOrder.getChargeAmount())));
            Amount firstItemAmount = subOrder.getItems().get(0).getAmount();
            firstItemAmount.setTotal(DecimalFormatUtils.format(DecimalFormatConstant.TWO_DECIMALS, new BigDecimal(firstItemAmount.getTotal()).add(shopOrder.getChargeAmount())));
            totalPrice = totalPrice.add(shopOrder.getChargeAmount());
        }
        Amount amount = AmountBuilder.buildCny(totalPrice);
        order.setAmount(amount);
        return order;
    }

    /**
     * 根据 OrderForm 创建 Order
     * 报关
     *
     * @param shopOrder shopOrder
     * @return Order
     */
    public Order buildApplyCustoms(ShopOrder shopOrder) {
        Order order = build(shopOrder);
        List<SubOrder> subOrderList = order.getSubOrders();
        if (subOrderList.size() == 1) {
            SubOrder subOrder = subOrderList.get(0);
            subOrder.setIsCustoms("TRUE");
            subOrder.setTransCode(TransCodeType.SHOPPING_ONLINE_CLEARANCE_OF_GOODS.getBusinessCode());
        } else {
            for (int i = 0; i < subOrderList.size() - 1; i++) {
                SubOrder subOrder = subOrderList.get(i);
                subOrder.setIsCustoms("TRUE");
                subOrder.setTransCode(TransCodeType.SHOPPING_ONLINE_CLEARANCE_OF_GOODS.getBusinessCode());
            }
        }
        return order;
    }

    /**
     * 根据 OrderForm 创建 Order
     * 不报关
     *
     * @param shopOrder shopOrder
     * @return Order
     */
    public Order buildNotApplyCustoms(ShopOrder shopOrder) {
        Order order = build(shopOrder);
        List<SubOrder> subOrderList = order.getSubOrders();
        for (SubOrder subOrder : subOrderList) {
            subOrder.setIsCustoms("FALSE");
            subOrder.setTransCode(TransCodeType.SHOPPING_ONLINE.getBusinessCode());
        }
        return order;
    }

    /**
     * Order 的 amount 对应 SubOrder 的 amount
     * SubOrder 的 item 对应 GoodsCartList
     *
     * @param shopOrder shopOrder
     * @return SubOrder
     */
    public SubOrder buildSubOrder(ShopOrder shopOrder,List<ShopOrderItem> shopOrderItemList) {
        List<Item> itemList = new ArrayList<>(shopOrderItemList.size());
        SubOrder subOrder = new SubOrder();
        subOrder.setMerSubReferenceId(IdWorker.getIdStr());
        subOrder.setItems(itemList);
        return subOrder;
    }

    public SubOrder buildOldSubOrder(ShopOrder shopOrder,List<ShopOrderItem> shopOrderItemList) {
        List<Item> itemList = new ArrayList<>(shopOrderItemList.size());
        SubOrder subOrder = new SubOrder();
        Payment payment = GsonUtils.jsonToObject(shopOrder.getInitalRequest(), Payment.class);
        subOrder.setMerSubReferenceId(payment.getOrder().getSubOrders().get(0).getMerSubReferenceId());
        subOrder.setItems(itemList);
        return subOrder;
    }

    /**
     * 根据 shopOrder 的原始下单 reqeust 构建报关 SubOrder 对象
     *
     * @param shopOrder 订单实体
     * @return SubOrder
     */
    public SubOrder buildApplyToCustomsSubOrder(ShopOrder shopOrder) {
        // 根据下单时的 request 构建报关子订单
        Payment payment = GsonUtils.jsonToObject(shopOrder.getInitalRequest(), Payment.class);
        SubOrder subOrder = payment.getOrder().getSubOrders().get(0);
        // 只需要原始 SubOrder 的 mer_sub_reference_id
        // item 只需要原始的 mer_item_id
        SubOrder customsSubOrder = new SubOrder();
        customsSubOrder.setMerSubReferenceId(subOrder.getMerSubReferenceId());
        customsSubOrder.setAmount(subOrder.getAmount());
        List<Item> items = new LinkedList<>();
        for (Item item : subOrder.getItems()) {
            Item customsItem = new Item();
            item.setMerItemId(customsItem.getMerItemId());
        }
        customsSubOrder.setItems(items);
        return customsSubOrder;
    }

    /**
     * 构建运费 SubOrder
     *
     * @param shopOrder 订单
     * @return SubOrder
     */
    public Item buildShipItem(ShopOrder shopOrder) {
        // 如果订单的运费不为空且不为 0
        if (shopOrder.getFreightAmount() != null && shopOrder.getFreightAmount().compareTo(BigDecimal.ZERO) != 0) {
            Amount amount = AmountBuilder.buildCny(shopOrder.getFreightAmount());
            Item item = new Item();
            item.setItemQuantity("1");
            item.setType(ItemType.OTHER);
            item.setName("运费");
            item.setDescription("运费");
            item.setMerItemId(shopOrder.getOrderSn() + 1);
            item.setAmount(amount);
            return item;
        }
        return null;
    }

    public Item buildItem(String today, BigDecimal goodsPrice, ShopOrderItem shopOrderItem) {
        ShopProduct shopProduct = shopProductService.getById(shopOrderItem.getProductId());
        Item item = new Item();
        item.setMerItemId(today + shopOrderItem.getId());
        item.setType(ItemType.OTHER);
        item.setItemQuantity(String.valueOf(shopOrderItem.getProductQuantity()));
        String detail = StringUtils.filterSymbol(shopProduct.getDetailDesc());
        int umfMaxSize = 63;
        if (detail != null && detail.length() > umfMaxSize) {
            detail = detail.substring(0, umfMaxSize);
        }
        // 过滤特殊字符
        item.setDescription(detail);
        int nameMaxSize = 255;
        String name = StringUtils.filterSymbol(shopProduct.getName());
        if (name != null && name.length() > nameMaxSize) {
            name = name.substring(0, nameMaxSize);
        }
        item.setName(name);
        item.setAmount(AmountBuilder.buildCny(goodsPrice));
        return item;
    }

}
