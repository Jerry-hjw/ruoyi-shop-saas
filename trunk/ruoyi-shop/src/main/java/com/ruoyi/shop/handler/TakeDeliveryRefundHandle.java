package com.ruoyi.shop.handler;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.ruoyi.common.annotation.DLock;
import com.ruoyi.erp.common.constant.CacheKeyConstant;
import com.ruoyi.erp.common.enums.*;
import com.ruoyi.model.domain.ErpStockOut;
import com.ruoyi.model.domain.ErpTakeDeliveryItem;
import com.ruoyi.model.domain.ErpWarehouseProducts;
import com.ruoyi.erp.handler.InventoryHandler;
import com.ruoyi.erp.handler.SubInventoryHandler;
import com.ruoyi.model.SubInventorModel;
import com.ruoyi.erp.service.IErpStockOutService;
import com.ruoyi.erp.service.IErpWarehouseProductsService;
import com.ruoyi.erp.service.IShopTakeDeliveryItemService;
import com.ruoyi.erp.tools.RfidStatusLogTools;
import com.ruoyi.shop.common.enums.OrderWarehoustProductRefundTypeEnum;
import com.ruoyi.shop.common.enums.ProductType;
import com.ruoyi.shop.common.enums.WarehouseTypeEnum;
import com.ruoyi.shop.domain.*;
import com.ruoyi.shop.model.refund.GoodsDetailModel;
import com.ruoyi.shop.service.*;
import lombok.RequiredArgsConstructor;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Component;

import java.util.*;

@RequiredArgsConstructor(onConstructor_ = @Autowired)
@Component
public class TakeDeliveryRefundHandle extends Handler{

//    private final Logger logger = LoggerFactory.getLogger(TakeDeliveryRefundHandle.class);
    private final IShopPortionReturnProductService shopPortionReturnProductService;
    private final IShopTakeDeliveryItemService shopTakeDeliveryItemService;
    private final IShopOrderService shopOrderService;
    private final IShopOrderWarehouseProductsService shopOrderWarehouseProductsService;
    private final IErpWarehouseProductsService erpWarehouseProductsService;
    private final IShopPortionReturnProductRfidService shopPortionReturnProductRfidService;
    private final IShopProductService shopProductService;
    private final IShopBondedWarehouseService shopBondedWarehouseService;
    private final IShopDomesticWarehouseService shopDomesticWarehouseService;
    private final IShopOverseasWarehouseService shopOverseasWarehouseService;
    private final IErpStockOutService erpStockOutService;
    private final RfidStatusLogTools rfidStatusLogTools;
    private final SubInventoryHandler subInventoryHandler;
    private final InventoryHandler inventoryHandler;

//    private final ShopOrderDeliveryItemMapper shopOrderDeliveryItemMapper;

    @DLock(key = CacheKeyConstant.STOCK_LOCK)
    public synchronized void handle(List<ShopOrderItem> orderItemList, ShopOrderReturnApply shopOrderReturnApply) {
        // 回退流水
        this.handleOrderReturnInventory(orderItemList, null, shopOrderReturnApply);

        // 更新退货单为待退款
        this.checkStatus(shopOrderReturnApply,shopOrderService.getById(shopOrderReturnApply.getOrderId()));

    }

/*    @DLock(key = __REDACTED_SECRET__)
    public synchronized void handle(List<ShopOrderItem> orderItemList, List<GoodsDetailModel> productList, ShopOrderReturnApply shopOrderReturnApply) {
        // 回退流水
        this.handleOrderReturnInventory(orderItemList, productList, shopOrderReturnApply);

        // 更新退货单为待退款
        this.checkStatus(shopOrderReturnApply,shopOrderService.getById(shopOrderReturnApply.getOrderId()));
    }*/

    private void handleOrderReturnInventory(List<ShopOrderItem> orderItemList, List<GoodsDetailModel> productList, ShopOrderReturnApply shopOrderReturnApply) {

        List<ShopPortionReturnProduct> returnProductList = shopPortionReturnProductService.list(new LambdaQueryWrapper<ShopPortionReturnProduct>().eq(ShopPortionReturnProduct::getReturnApplyId, shopOrderReturnApply.getId()));

            returnProductList = getRefundItemListByOverseas(shopOrderReturnApply,returnProductList);

        List<ShopOrderItem> needReturnItemList;
        if (productList != null && productList.size() > 0) {
            needReturnItemList = getOrderItems(orderItemList, productList,returnProductList);
        } else {
            needReturnItemList = getNeedReturnItemList(orderItemList, returnProductList);
        }

        int OutQty;

        for (ShopOrderItem shopOrderItem : needReturnItemList) {
//            Map<String, FreezeReplaceModel> returnSubMap = new HashMap<>();
            //更新rfid商品相关数据
            OutQty=0;
            Map<String, SubInventorModel> oSubWarehouses =  this.updateRfidProduct(shopOrderItem);
            if (oSubWarehouses.size()>0){
                SubInventorModel subInventorModel;
                for (Map.Entry<String, SubInventorModel> oitem : oSubWarehouses.entrySet())
                {
                    subInventorModel = oitem.getValue();
                    subInventoryHandler.updateSubInventoryAndCreateHistory(
                            subInventorModel.getWarehouseId(),
                            subInventorModel.getWarehouseSubId(),
                            subInventorModel.getProductId(),
                            subInventorModel.getSkuStockId(),
                            SourceTypeEnums.cancelOrder.getCode(),
                            shopOrderReturnApply.getId(),
                            "",
                            subInventorModel.getUnitId(),
                            subInventorModel.getProductType(),
                            subInventorModel.getQty().intValue(),
                            -subInventorModel.getQty().intValue(),
                            0);
                    OutQty+=subInventorModel.getQty().intValue();

                }
            }

            inventoryHandler.updateInventoryAndCreateHistory(shopOrderItem.getWarehouseId(),
                    shopOrderItem.getProductId(),shopOrderItem.getProductSkuId(),SourceTypeEnums.cancelOrder.getCode(),
                    shopOrderItem.getOrderId(),"",shopOrderItem.getErpUnitId(),shopOrderItem.getProductType(),
                    OutQty,-OutQty,0);
            //更新销量
            this.productSalesVolumeUp(shopOrderItem);
        }
    }




    private void checkStatus(ShopOrderReturnApply shopOrderReturnApply, ShopOrder order) {
       // boolean  isReturnStockIn=false;
        //判断有没有已审批的出仓单，如果存在则取消该出仓单
            List<ErpStockOut> erpStockOutList = erpStockOutService.getBytakeOrderId(order.getId(),StockOutStatusEnum.APPROVED.getCode());
            for(ErpStockOut erpStockOut:erpStockOutList){
                erpStockOut.setStatus(StockOutStatusEnum.CANCELLED.getCode());
                erpStockOutService.updateById(erpStockOut);
            }
    }

    // 剔除未退款商品
    private List<ShopOrderItem> getOrderItems(List<ShopOrderItem> orderItemList, List<GoodsDetailModel> productList, List<ShopPortionReturnProduct> returnProductList) {
        List<ShopOrderItem> orderItems = new ArrayList<>();
        for (ShopOrderItem shopOrderItem : orderItemList) {
            for (ShopPortionReturnProduct returnProduct : returnProductList) {
                if (shopOrderItem.getId().equals(returnProduct.getShopItemId())) {
                    shopOrderItem.setPortionReturnProductId(returnProduct.getId());
                }
            }
            for (GoodsDetailModel productDetailModel : productList) {
                if (shopOrderItem.getId().equals(productDetailModel.getId())) {
                    if (productDetailModel.getCount() > 0) {
                        shopOrderItem.setProductQuantity(productDetailModel.getCount().longValue());
                        orderItems.add(shopOrderItem);
                    }
                }
            }
        }
        return orderItems;
    }

    private List<ShopOrderItem> getNeedReturnItemList(List<ShopOrderItem> orderItemList, List<ShopPortionReturnProduct> returnProductList) {
        List<ShopOrderItem> orderItems = new ArrayList<>();
        for (ShopOrderItem shopOrderItem : orderItemList) {
            for (ShopPortionReturnProduct returnProduct : returnProductList) {
                if (shopOrderItem.getId().equals(returnProduct.getShopItemId())) {
                    shopOrderItem.setProductQuantity(returnProduct.getProductCount());
                    shopOrderItem.setPortionReturnProductId(returnProduct.getId());
                    orderItems.add(shopOrderItem);
                }
            }
        }
        return orderItems;
    }

    /**
     * 处理rfid表数据
     * @param shopOrderItem
     */
    @DLock(key = CacheKeyConstant.WAREHOUSE_PRODUCT_UPDATE)
    public Map<String, SubInventorModel>  updateRfidProduct(ShopOrderItem shopOrderItem){
        //取出跟订单商品所有的rfid商品
        Map<String, SubInventorModel> map = new HashMap<>();

        List<ShopOrderWarehouseProducts> shopOrderWarehouseProductsList = shopOrderWarehouseProductsService.getListByOrderItemIdAndStatus(shopOrderItem.getId(), WarehouseProductsStatusEnum.TO_OUT.getCode());

        if (shopOrderWarehouseProductsList == null || shopOrderWarehouseProductsList.isEmpty()) {
            return map;
        }

        String SubWarehouseKey;
        SubInventorModel subInventorModel;
        for (ShopOrderWarehouseProducts shopOrderWarehouseProducts:shopOrderWarehouseProductsList) {
            shopOrderWarehouseProducts.setIsRefund(OrderWarehoustProductRefundTypeEnum.Y.getCode());
            ErpWarehouseProducts erpWarehouseProducts = erpWarehouseProductsService.getById(shopOrderWarehouseProducts.getWarehouseProductsId());
            Long logId = this.rfidStatusLogTools.save(erpWarehouseProducts,"销售退货回滚状态(原)", RfidStatusLogOperateTypeEnum.SALE.getCode(),shopOrderItem.getOrderId().toString());
            //如果是活动商品则判断活动是否结束，如果结束则rfid商品变为待销售状态，未结束则变为已冻结状态
            if(!WarehouseProductTypeEnum.COMMON.getCode().equals(erpWarehouseProducts.getWarehouseProductType())){
//                    erpWarehouseProducts.setStatus(WarehouseProductsStatusEnum.TO_SALE.getCode());
                erpWarehouseProducts.setWarehouseProductType(WarehouseProductTypeEnum.COMMON.getCode());
            }
            erpWarehouseProducts.setStatus(WarehouseProductsStatusEnum.TO_SALE.getCode());
            erpWarehouseProducts.setLiquidationStatus(WarehouseProductsLiquidationStatusEnum.PENDING.getCode());
            erpWarehouseProducts.setUpdateTime(new Date());
            erpWarehouseProducts.setSalesTime(null);
            //更新rfid表和删除订单商品表的关联表数据
            erpWarehouseProductsService.updateById(erpWarehouseProducts);
            this.rfidStatusLogTools.save(erpWarehouseProducts,"销售退货回滚状态(新)", RfidStatusLogOperateTypeEnum.SALE.getCode(),shopOrderItem.getOrderId().toString(),logId);
            shopOrderWarehouseProductsService.updateById(shopOrderWarehouseProducts);
            shopPortionReturnProductRfidService.saveByRfid(shopOrderItem.getPortionReturnProductId(),erpWarehouseProducts.getRfid());
            SubWarehouseKey=erpWarehouseProducts.getSubwarehouseKey();
            subInventorModel=map.get(SubWarehouseKey);
            if (subInventorModel== null) {
                subInventorModel=new SubInventorModel(erpWarehouseProducts.getWarehouseId(), erpWarehouseProducts.getWarehouseSubId(),
                        erpWarehouseProducts.getProductId(),erpWarehouseProducts.getSkuStockId(), 1L, erpWarehouseProducts.getUnitId(), erpWarehouseProducts.getProductType());
                map.put(SubWarehouseKey, subInventorModel);
            }else {
                subInventorModel.setQty(subInventorModel.getQty()+1);
            }
        }

        return map;
    }

    public void productSalesVolumeUp(ShopOrderItem orderItem) {
        shopProductService.addSale(orderItem.getProductId(),-orderItem.getProductQuantity());
        if (ProductType.SINGPRODUCT.getCode().equals(orderItem.getProductType())) {
            if (WarehouseTypeEnum.BONDED.getCode().equals(orderItem.getWarehouseType())) {
                shopBondedWarehouseService.addSale(orderItem.getProductWarehouseId(),-orderItem.getProductQuantity());
            } else if (WarehouseTypeEnum.DOMESTIC.getCode().equals(orderItem.getWarehouseType())) {
                shopDomesticWarehouseService.addSale(orderItem.getProductWarehouseId(),-orderItem.getProductQuantity());
            } else {
                shopOverseasWarehouseService.addSale(orderItem.getProductWarehouseId(),-orderItem.getProductQuantity());
            }
        }
    }

    private List<ShopPortionReturnProduct> getRefundItemListByOverseas(ShopOrderReturnApply shopOrderReturnApply, List<ShopPortionReturnProduct> returnProductList){
        List<ErpTakeDeliveryItem> erpTakeDeliveryItemList = shopTakeDeliveryItemService.getStockOutList(shopOrderReturnApply.getOrderId());
        List<ShopPortionReturnProduct> returnProductListNew = new ArrayList<>();
        for(ShopPortionReturnProduct shopPortionReturnProduct:returnProductList){
            boolean isAllOut = false;
            for(ErpTakeDeliveryItem erpTakeDeliveryItem : erpTakeDeliveryItemList){
                if(erpTakeDeliveryItem.getOrderItemId().equals(shopPortionReturnProduct.getShopItemId())){
                    if(erpTakeDeliveryItem.getTotalCount()==shopPortionReturnProduct.getProductCount().intValue()){
                        isAllOut = true;
                    }else{
                        shopPortionReturnProduct.setProductCount(shopPortionReturnProduct.getProductCount()- erpTakeDeliveryItem.getTotalCount());
                    }
                }
            }
            if(!isAllOut){
                returnProductListNew.add(shopPortionReturnProduct);
            }
        }
        return returnProductListNew;
    }
}
