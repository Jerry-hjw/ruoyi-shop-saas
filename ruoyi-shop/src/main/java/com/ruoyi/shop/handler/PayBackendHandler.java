package com.ruoyi.shop.handler;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.ruoyi.common.annotation.DLock;
import com.ruoyi.common.core.redis.CacheUtil;
import com.ruoyi.common.enums.MessageTypeEnum;
import com.ruoyi.erp.common.constant.CacheKeyConstant;
import com.ruoyi.erp.common.enums.*;
import com.ruoyi.model.domain.ErpArea;
import com.ruoyi.model.domain.ErpWarehouse;
import com.ruoyi.model.domain.ErpWarehouseProducts;
import com.ruoyi.erp.service.IErpAreaService;
import com.ruoyi.erp.service.IErpWarehouseProductsService;
import com.ruoyi.erp.service.IErpWarehouseService;
import com.ruoyi.erp.tools.RfidStatusLogTools;
import com.ruoyi.shop.common.enums.WarehouseTypeEnum;
import com.ruoyi.shop.common.enums.*;
import com.ruoyi.shop.domain.*;
import com.ruoyi.shop.service.*;
import com.ruoyi.shop.tools.NotifyMessageTools;
import com.ruoyi.shop.tools.SendEmailTools;
import lombok.RequiredArgsConstructor;
import org.apache.commons.lang3.exception.ExceptionUtils;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.BeanUtils;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Component;
import org.springframework.transaction.annotation.Transactional;

import java.util.Date;
import java.util.List;

/**
 * 支付后台回调处理组件
 *
 * @author Ben.
 */
@RequiredArgsConstructor(onConstructor_ = @Autowired)
@Component
public class PayBackendHandler extends Handler {

    private final Logger logger = LoggerFactory.getLogger(PayBackendHandler.class);

    private final IShopOrderService shopOrderService;
    private final IShopOrderItemService shopOrderItemService;
    private final IShopProductService shopProductService;
    private final IShopBondedWarehouseService shopBondedWarehouseService;
    private final IShopDomesticWarehouseService shopDomesticWarehouseService;
    private final IShopOverseasWarehouseService shopOverseasWarehouseService;
    private final IErpAreaService erpAreaService;
    private final IErpWarehouseService erpWarehouseService;
    private final IShopOrderDeliveryService shopOrderDeliveryService;
    private final IShopOrderDeliveryItemService shopOrderDeliveryItemService;
    private final IShopMemberLevelService shopMemberLevelService;
    private final IErpWarehouseProductsService erpWarehouseProductsService;
    private final AccountChangeHandler accountChangeHandler;
//    private final SupplierAccountChangeHandler supplierAccountChangeHandler;
    private final RfidStatusLogTools rfidStatusLogTools;
    private final SendEmailTools sendEmailTools;
    private final IShopActivitySkuWarehouseProductsService shopActivitySkuWarehouseProductsService;
    private final IShopSeckillSkuWarehouseProductsService shopSeckillSkuWarehouseProductsService;
    private final NotifyMessageTools messageTools;
//    private  DefaultTransactionDefinition defaultTransactionDefinition;
//    private  DataSourceTransactionManager dataSourceTransactionManager;
//    private  TransactionStatus transactionStatus;
//    @Autowired
//    private ShopOrderMapper orderMapper;
//    @Autowired
//    private DataSource dataSource;

//
//    private ShopOrder lockOrder(long shopID){
//        dataSourceTransactionManager = new DataSourceTransactionManager(dataSource);
//        defaultTransactionDefinition = new DefaultTransactionDefinition();
//        defaultTransactionDefinition.setPropagationBehavior(TransactionDefinition.PROPAGATION_REQUIRES_NEW);
//        transactionStatus = dataSourceTransactionManager.getTransaction(defaultTransactionDefinition);
//        logger.info("锁住id为1的信息");
//        return orderMapper.SelectOrderByLock(shopID);
//    }


    @Transactional(rollbackFor = RuntimeException.class)
    public void handle(ShopOrder shopOrder) {
        try{
            CacheUtil.getLock(CacheKeyConstant.ADDINVOICE + shopOrder.getId());
            //如果订单状态不是待付款，不能进去支付完成回调处理
            ShopOrder shopOrder1 = shopOrderService.getById(shopOrder.getId());
//            ShopOrder shopOrder1=lockOrder(shopOrder.getId());
            if (OrderStatusEnum.PENDING_PAYMENT.getCode().intValue() != shopOrder1.getStatus()) {
                return;
            }
            logger.info("====@@@@@传入二级分销商ID==="+shopOrder.getSecDistributorId());
            shopOrder.setSecDistributorId(shopOrder1.getSecDistributorId());
            logger.info("====@@@@@最新二级分销商ID==="+shopOrder1.getSecDistributorId());
            // 1.更新订单相关信息
            this.updateShopOrder(shopOrder);

            // 2. 生成发货单
            if(!SourceTypeEnum.OFFLINE.getCode().equals(shopOrder.getSourceType()) && !IsPayAtTheStoreEnum.Y.getCode().equals(shopOrder.getIsPayAtTheStore())){
                this.generateOrderOrderDelivery(shopOrder);
            }
            // 3.生成账户流水
            this.generateAccountChangeHistory(shopOrder);

            // 4.生成供应商流水
    //        this.generateSupplierAccountChangeHistory(shopOrder);

            // 5. 增加商品销量数据
            this.productSalesVolumeUp(shopOrder);

            // 6. 会员等级处理
            this.updateMemberLevel(shopOrder);

            // 7. 更新rfid相关表信息
            this.updateRefidRelated(shopOrder);


            // 8. 发送 邮件source_type  2是线下销售
            //TODO 2022/4/2  15:23   线下销售 不用发邮件
            logger.info("====发送邮件==="+shopOrder.getOrderSn());
            if(shopOrder.getSourceType()!=2) {
                logger.info("====非线下销售订单 执行发送邮件==="+shopOrder.getOrderSn());
                sendEmailTools.sendEmailPaymentCompletedDeliveryNotice(shopOrder);
            }else{
                logger.info("====线下销售的商品订单 不发送邮件==="+shopOrder.getOrderSn());
            }
            //发送通知
            messageTools.sendOrderMessage(shopOrder, MessageTypeEnum.ORDER_PAYMENT.getCode());
        } catch (Exception e){
            logger.error(ExceptionUtils.getStackTrace(e));
            throw new RuntimeException(e);
        } finally {
            CacheUtil.unlock(CacheKeyConstant.ADDINVOICE + shopOrder.getId());
        }
    }

    private void updateShopOrder(ShopOrder shopOrder) {
        //修改订单状态为待发货
        shopOrder.setStatus(OrderStatusEnum.PAYMENTED.getCode());
        shopOrder.setPaymentTime(new Date());
//        if(shopOrder.getPayType() == null){
//            shopOrder.setPayType(PayTypeEnum.UMF_DESK.getCode());
//        }
        shopOrderService.updateById(shopOrder);
    }

    private void generateOrderOrderDelivery(ShopOrder shopOrder) {
        if (!shopOrder.getWarehouseType().equals(WarehouseTypeEnum.OVERSEAS.getCode())) {
            //订单地区
            ErpArea area = erpAreaService.getOne(new LambdaQueryWrapper<ErpArea>().eq(ErpArea::getName, shopOrder.getReceiverProvince()));
            //订单仓库
            ErpWarehouse warehouse = erpWarehouseService.getByTypeAndAreaId(shopOrder.getWarehouseType(), area.getId());
            List<ShopOrderItem> orderItemList = shopOrderItemService.list(new LambdaQueryWrapper<ShopOrderItem>().eq(ShopOrderItem::getOrderId, shopOrder.getId()));
            ShopOrderDelivery shopOrderDelivery = new ShopOrderDelivery();
            shopOrderDelivery.setCreateTime(new Date());
            shopOrderDelivery.setOrderId(shopOrder.getId());
            shopOrderDelivery.setDeliveryStatus(DeliveryEnums.PAYMENTED.getCode());
            shopOrderDelivery.setWarehouseId(warehouse.getId());
            shopOrderDeliveryService.save(shopOrderDelivery);
            for (ShopOrderItem shopOrderItem : orderItemList) {
                shopOrderItem.setProductDeliveryQty(shopOrderItem.getProductQuantity().intValue());

                ShopOrderDeliveryItem shopOrderDeliveryItem = new ShopOrderDeliveryItem();
                BeanUtils.copyProperties(shopOrderItem, shopOrderDeliveryItem);
                shopOrderDeliveryItem.setToOutQty(shopOrderItem.getProductQuantity().intValue());
                shopOrderDeliveryItem.setOutQty(0);
                shopOrderDeliveryItem.setDeliveryId(shopOrderDelivery.getId());
                shopOrderDeliveryItemService.save(shopOrderDeliveryItem);

                //更新订单中商品的出货数量
//                shopOrderItemService.updateProductDeliveryQty(shopOrderItem.getId(), shopOrderItem.getProductDeliveryQty() + shopOrderDeliveryItem.getProductQuantity().intValue());
            }
            shopOrderItemService.updateBatchById(orderItemList);
        }

    }

    private void generateAccountChangeHistory(ShopOrder shopOrder) {
        this.accountChangeHandler.generatePayAccountChangeHistory2(shopOrder);
    }

//    private void generateSupplierAccountChangeHistory(ShopOrder shopOrder) {
//        this.supplierAccountChangeHandler.generatePayAccountChangeHistory(shopOrder);
//    }

    private void productSalesVolumeUp(ShopOrder shopOrder) {
        List<ShopOrderItem> orderItemList = shopOrderItemService.list(new LambdaQueryWrapper<ShopOrderItem>().eq(ShopOrderItem::getOrderId, shopOrder.getId()));
        for (ShopOrderItem orderItem : orderItemList) {
            shopProductService.addSale(orderItem.getProductId(),orderItem.getProductQuantity());
            if (ProductType.SINGPRODUCT.getCode().equals(orderItem.getProductType())) {
                if (WarehouseTypeEnum.BONDED.getCode().equals(orderItem.getWarehouseType())) {
                    shopBondedWarehouseService.addSale(orderItem.getProductWarehouseId(),orderItem.getProductQuantity());
                } else if (WarehouseTypeEnum.DOMESTIC.getCode().equals(orderItem.getWarehouseType())) {
                    shopDomesticWarehouseService.addSale(orderItem.getProductWarehouseId(),orderItem.getProductQuantity());
                } else {
                    shopOverseasWarehouseService.addSale(orderItem.getProductWarehouseId(),orderItem.getProductQuantity());
                }
            }
        }
    }

    private void updateMemberLevel(ShopOrder shopOrder) {
        if(shopOrder.getMemberId() == null){
            return;
        }
        shopMemberLevelService.updateLevelByMemberId(shopOrder.getMemberId());
    }

    @DLock(key = CacheKeyConstant.WAREHOUSE_PRODUCT_UPDATE)
    public void updateRefidRelated(ShopOrder shopOrder){
        Date now = new Date();
        List<ShopOrderItem> shopOrderItemList = shopOrderItemService.getOrderItemListByOrderId(shopOrder.getId());
        List<ErpWarehouseProducts> erpWarehouseProductsList ;
        for(ShopOrderItem shopOrderItem:shopOrderItemList){
            erpWarehouseProductsList = erpWarehouseProductsService.getListByOrderItemId(shopOrderItem.getOrderId(),shopOrderItem.getId());
            for(ErpWarehouseProducts erpWarehouseProducts:erpWarehouseProductsList){
                Long logId = this.rfidStatusLogTools.save(erpWarehouseProducts,"销售支付完成订单(原)", RfidStatusLogOperateTypeEnum.SALE.getCode(),shopOrder.getId().toString());
                if(SourceTypeEnum.OFFLINE.getCode().equals(shopOrder.getSourceType())){
                    erpWarehouseProducts.setStatus(WarehouseProductsStatusEnum.TO_OUT.getCode());
                }else{
                    erpWarehouseProducts.setStatus(WarehouseProductsStatusEnum.TO_OUT.getCode());
                    erpWarehouseProducts.setLiquidationStatus(WarehouseProductsLiquidationStatusEnum.READY.getCode());
                }
                erpWarehouseProducts.setSalesTime(new Date());
                erpWarehouseProducts.setUpdateTime(now);
                erpWarehouseProductsService.updateById(erpWarehouseProducts);
                this.rfidStatusLogTools.save(erpWarehouseProducts,"销售支付完成订单(新)", RfidStatusLogOperateTypeEnum.SALE.getCode(),shopOrder.getId().toString(),logId);

                //更新活动商品明细RFID状态为 2-已销售
                if(WarehouseProductTypeEnum.ACTIVITY.getCode().equals(erpWarehouseProducts.getWarehouseProductType())){
                    ShopActivitySkuWarehouseProducts obj = shopActivitySkuWarehouseProductsService.getByWarehouseProductsId(erpWarehouseProducts.getId(), ActivityStatusEnum.UNPAID.getCode());
                    if(obj != null){
                        obj.setStatus(ActivityStatusEnum.SOLD.getCode());
                        shopActivitySkuWarehouseProductsService.updateById(obj);
                    }
                }else if(WarehouseProductTypeEnum.SECKILL.getCode().equals(erpWarehouseProducts.getWarehouseProductType())){
                    ShopSeckillSkuWarehouseProducts obj = shopSeckillSkuWarehouseProductsService.getByWarehouseProductsId(erpWarehouseProducts.getId(),ActivityStatusEnum.UNPAID.getCode());
                    if(obj != null){
                        obj.setStatus(ActivityStatusEnum.SOLD.getCode());
                        shopSeckillSkuWarehouseProductsService.updateById(obj);
                    }
                }
            }
        }
    }

}
