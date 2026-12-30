package com.ruoyi.shop.handler;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.core.conditions.update.LambdaUpdateWrapper;
import com.ruoyi.common.annotation.DLock;
import com.ruoyi.erp.common.constant.CacheKeyConstant;
import com.ruoyi.erp.common.enums.*;
import com.ruoyi.erp.service.*;
import com.ruoyi.model.domain.*;
import com.ruoyi.erp.handler.SubInventoryHandler;
import com.ruoyi.erp.mapper.*;
import com.ruoyi.model.StockOutModel;
import com.ruoyi.erp.tools.RfidStatusLogTools;
import com.ruoyi.model.exception.ApiException;
import com.ruoyi.model.exception.PosApiErrorCode;
import com.ruoyi.shop.common.enums.OrderStatusEnum;
import com.ruoyi.shop.common.enums.SalesPointTypeEnum;
import com.ruoyi.shop.domain.ShopActivitySkuWarehouseProducts;
import com.ruoyi.shop.domain.ShopOrderWarehouseProducts;
import com.ruoyi.shop.domain.ShopSeckillSkuWarehouseProducts;
import com.ruoyi.shop.model.FreezeReplaceModel;
import com.ruoyi.shop.service.IShopActivitySkuWarehouseProductsService;
import com.ruoyi.shop.service.IShopOrderWarehouseProductsService;
import com.ruoyi.shop.service.IShopSeckillSkuWarehouseProductsService;
import lombok.RequiredArgsConstructor;
import org.apache.commons.collections.CollectionUtils;
import org.apache.commons.lang3.StringUtils;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.BeanUtils;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Component;
import org.springframework.transaction.annotation.Transactional;

import java.util.*;

/**
 * 账户变动处理组件
 *
 * @author Ben.
 */
@RequiredArgsConstructor(onConstructor_ = @Autowired)
@Component
public class StockOutHandler extends Handler {

    private final Logger logger = LoggerFactory.getLogger(StockOutHandler.class);

    private final IErpStockOutService erpStockOutService;
//    private final ErpStockOutMapper erpStockOutMapper;
    private final ErpStockOutDetailMapper erpStockOutDetailMapper;
    private final ErpInventoryMapper inventoryMapper;
    private final ErpInventoryHistoryMapper inventoryHistoryMapper;
    private final ErpSubInventoryMapper subInventoryMapper;
    private final ErpSubInventoryHistoryMapper subInventoryHistoryMapper;

//    private final IErpInventoryHistoryService erpInventoryHistoryService;

    private final IErpWarehouseProductsService erpWarehouseProductsService;

    private final IErpConstituteService erpConstituteService;

    private final ErpStockOutDetailRfidMapper erpStockOutDetailRfidMapper;

    private final ErpB2bOrderMapper erpB2bOrderMapper;

//    private final IErpStockInService erpStockInService;

    private final IShopActivitySkuWarehouseProductsService shopActivitySkuWarehouseProductsService;

    private final IShopSeckillSkuWarehouseProductsService shopSeckillSkuWarehouseProductsService;

    private final IShopOrderWarehouseProductsService shopOrderWarehouseProductsService;

    private final RfidStatusLogTools rfidStatusLogTools;

    private final IShopTakeDeliveryItemService shopTakeDeliveryItemService;

    private final SubInventoryHandler subInventoryHandler;

    private final IErpB2bOrderDetailRfidService erpB2bOrderDetailRfidService;


    /**
     * pos机确认出仓
     */
    @Transactional(rollbackFor = Exception.class)
    public List<Map<String, Object>> updateComplete(StockOutModel stockOutModel, String[] rfidList, List<String> posOutRfidList, String[] singleRfidList, Integer salePointType)throws Exception {
        //rfidList所有上送的RFID LIST
        //posOutRfidList所有上送的RFID LIST
        //singleRfidLists所有上送的RFID Array
        //感觉都是上送的RFID，为什么要弄这么多个参数？？？？？

        //--------------检查出仓单信息------------
        if (stockOutModel == null || rfidList == null) {
            throw new Exception("stockOut is empty or rfidList is empty");
        }
        ErpStockOut stockOut = erpStockOutService.getBaseMapper().selectById(stockOutModel.getId());
        if (stockOut == null) {
            throw new Exception("找不到对应的出仓单信息： " + stockOutModel.getId());
        }
        if (stockOut.getStatus() != StockOutStatusEnum.APPROVED.getCode()) {
            throw new Exception("此出仓单不是已审批状态： " + stockOut.getId());
        }

        //--------------销售类型的，检查发货单信息------------
        if(stockOut.getStockOutType() == StockOutTypeEnum.SALE.getCode()
                && stockOut.getOrderDeliveryId()!= null) {//销售类型
//            int orderDeliveryStatus = erpStockOutMapper.getShopOrderDeilveryStatus(stockOut.getOrderDeliveryId());
//            if (orderDeliveryStatus != DeliveryEnums.PAYMENTED.getCode().intValue()) {
//                logger.info("关联的发货单" + stockOut.getOrderDeliveryId() + "状态不是待审批状态！");
//                //发货单不是待发货状态
//                throw new Exception("关联的发货单" + stockOut.getOrderDeliveryId() + "状态不是待审批状态！");
//            }

        //--------------自提类型的，检查提货单信息------------
        } else if (stockOut.getStockOutType() == StockOutTypeEnum.SELF_PICKUP.getCode()
                && StringUtils.isNotBlank(stockOut.getDeliveryOutBillNumber())) {
            //自提
            int takeDeilveryStatus = erpStockOutService.getShopTakeDeilveryStatus(Long.parseLong(stockOut.getDeliveryOutBillNumber()));
            if (takeDeilveryStatus != 0) {
                logger.info("关联的提货单" + stockOut.getDeliveryOutBillNumber() + "不是待取货状态，请核对提货单！");
                //发货单不是待发货状态
                throw new Exception("关联的提货单" + stockOut.getDeliveryOutBillNumber() + "不是待取货状态，请核对提货单！");
            }
        }

        //--------------检查库存数是否满足出仓------------
        ErpInventory inventory;
        Map<String, Object> queryDetailMap = new HashMap<>();
        queryDetailMap.put("stock_out_id", stockOut.getId());
        List<ErpStockOutDetail> detailList = erpStockOutDetailMapper.selectByMap(queryDetailMap);
        for (ErpStockOutDetail detail : detailList) {
            logger.info(" check inventory detail : " + stockOut.getWarehouseId() + "   " +detail.getProductId());
            inventory = getInventory(stockOut.getWarehouseId(), detail.getProductId(), detail.getSkuStockId());
            if (inventory == null) {
                throw new Exception("编号为" + detail.getProductId() + "商品找不对应的库存记录！");
            }
            //销售 or 自提 or 内部销售
            if (stockOut.getStockOutType().equals(StockOutTypeEnum.SALE.getCode())
                    || stockOut.getStockOutType().equals(StockOutTypeEnum.SELF_PICKUP.getCode())
                    || stockOut.getStockOutType().equals(StockOutTypeEnum.OFFLINE_SALES.getCode())
                    || stockOut.getStockOutType().equals(StockOutTypeEnum.INNER_SALES.getCode())) {

                if(SalesPointTypeEnum.FRANCHISE.getCode().equals(salePointType)){
                    if (inventory.getStockQuantity() < detail.getOutQty()) {
                        throw new Exception("编号为" + detail.getProductId() + "商品的出仓数量超过待销售库存！");
                    }
                }else{
                    if (inventory.getLockQuantity() < detail.getOutQty()) {
                        throw new Exception("编号为" + detail.getProductId() + "商品的出仓数量超过冻结库存！");
                    }
                }
            } else {
                if (inventory.getStockQuantity() < detail.getOutQty()) {
                    throw new Exception("编号为" + detail.getProductId() + "商品的出仓数量超过库存数量！");
                }
            }
        }

        //--------------检查库存数是否满足出仓------------
        Date now = new Date();
        ErpStockOutDetailRfid detailRfid;
        List<ErpStockOutDetailRfid> erpStockOutDetailRfidList = new ArrayList<>();
        List<Map<String, Object>> errMapList = new ArrayList<>();
        Map<String, Object> errorRfidMap = new HashMap<>();
        //含有单品被替换的套装商品
        Map<Long, ErpWarehouseProducts> combinMap = new HashMap<>();
        //更新RFID信息
        List<ErpWarehouseProducts> rfidRecordList = new ArrayList<>();
        ErpWarehouseProducts warehousesProduct;
        /**
         * 销售出货和自提出仓，需进行替换处理
         * 用POS上送的RFID，替换掉原来关联的RFID
         */
        //统计冻结替换的不同子仓库库存变化
        Map<String, FreezeReplaceModel> replaceMap = new HashMap<>();

        if (StockOutTypeEnum.SALE.getCode() == stockOut.getStockOutType()
                || StockOutTypeEnum.SELF_PICKUP.getCode() == stockOut.getStockOutType()
                || StockOutTypeEnum.INNER_SALES.getCode() == stockOut.getStockOutType()) {

            //-----------检查上送的RFID状态是否正确，待销售，已冻结，待出货，已被组装 状态-------------
            for (String rfid : rfidList) {
                warehousesProduct = erpWarehouseProductsService.getByRfid(rfid);
                if (warehousesProduct == null) {
                    logger.info("找不到对应的RFID信息： " + rfid);
                    errorRfidMap.put("rfid", rfid);
                    errorRfidMap.put("status", -99);
                    errMapList.add(errorRfidMap);
                    continue;
                }
                if (!WarehouseProductsStatusEnum.TO_OUT.getCode().equals(warehousesProduct.getStatus())
                        && !WarehouseProductsStatusEnum.LOCKED.getCode().equals(warehousesProduct.getStatus())
                        && !WarehouseProductsStatusEnum.TO_SALE.getCode().equals(warehousesProduct.getStatus())) {
                    errorRfidMap.put("rfid", rfid);
                    errorRfidMap.put("status", warehousesProduct.getStatus());
                    errorRfidMap.put("productCode", warehousesProduct.getProductCode());
                    errMapList.add(errorRfidMap);
                    continue;
                }
                rfidRecordList.add(warehousesProduct);
            }
            if (!errMapList.isEmpty()) {
                logger.info("update stockOut Complete rfid error: " + errorRfidMap);
                return errMapList;
            }

            //-----------检查上送的RFID状态是否正确，待销售，已冻结，待出货，已被组装 状态-------------
            List<ErpWarehouseProducts> singleList = new ArrayList<>();
            for (String rfid : singleRfidList) {
                warehousesProduct = erpWarehouseProductsService.getByRfid(rfid);
                if (warehousesProduct == null) {
                    logger.info("找不到对应的RFID信息： " + rfid);
                    errorRfidMap.put("rfid", rfid);
                    errorRfidMap.put("status", -99);
                    errMapList.add(errorRfidMap);
                    continue;
                }
                if (!WarehouseProductsStatusEnum.TO_OUT.getCode().equals(warehousesProduct.getStatus())
                        && !WarehouseProductsStatusEnum.LOCKED.getCode().equals(warehousesProduct.getStatus())
                        && !WarehouseProductsStatusEnum.TO_SALE.getCode().equals(warehousesProduct.getStatus())
                        && !WarehouseProductsStatusEnum.ASSEMBLED.getCode().equals(warehousesProduct.getStatus())) {
                    errorRfidMap.put("rfid", rfid);
                    errorRfidMap.put("status", warehousesProduct.getStatus());
                    errorRfidMap.put("productCode", warehousesProduct.getProductCode());
                    errMapList.add(errorRfidMap);
                    continue;
                }
                singleList.add(warehousesProduct);
            }

            //支付完成时，关联的RFID记录
            List<ErpWarehouseProducts> stockOutRfidList = new ArrayList<>();
            if (stockOut.getStockOutType() == StockOutTypeEnum.SALE.getCode()) {
                for (ErpStockOutDetail obj : detailList){
                    List<ErpWarehouseProducts> tempList = erpWarehouseProductsService.getListByStockOutIdAndProduct(stockOut.getId(), obj.getProductId(), obj.getSkuStockId());
                    for (int i = 0; i<obj.getOutQty(); i++){
                        stockOutRfidList.add(tempList.get(i));
                    }
                }

            } else if (stockOut.getStockOutType() == StockOutTypeEnum.SELF_PICKUP.getCode()) {
                stockOutRfidList = erpWarehouseProductsService.getListBySelfPickupStockOutId(stockOut.getId());
                int size = 0;
                for(ErpWarehouseProducts erpWarehouseProducts:stockOutRfidList){
                    boolean isProductSet = erpWarehouseProductsService.isProductSet(erpWarehouseProducts.getProductId()) != 0;
                    if(isProductSet){
                        size = size + erpWarehouseProductsService.getCountBySetId(erpWarehouseProducts.getId());
                    }else{
                        size++;
                    }
                }
                //判断是否为部分提货
                if (size > rfidRecordList.size()) {
                    List<ErpTakeDeliveryItem> erpTakeDeliveryItemList = shopTakeDeliveryItemService.getListByPickUpId(Long.parseLong(stockOut.getDeliveryOutBillNumber()));
                    List<ErpWarehouseProducts> newErpWarehouseProductList = new ArrayList<>();
                    for (ErpTakeDeliveryItem erpTakeDeliveryItem : erpTakeDeliveryItemList) {
                        int i = 0;
                        //如果提货数量小于购买数量则随机取一个rfid进行出仓，否则全部出仓
                        if (erpTakeDeliveryItem.getTakeCount() < erpTakeDeliveryItem.getCount()) {
                            for (ErpWarehouseProducts erpWarehouseProducts : stockOutRfidList) {
                            	
                                //如果已有商品被提货则跳过
                                if (WarehouseProductsStatusEnum.OUT.getCode().equals(erpWarehouseProducts.getStatus())) {
                                    continue;
                                }
                                //判断是否为一个商品，包括判定是否分别为普通商品还是活动商品
                                if ((erpWarehouseProducts.getProductId() + String.valueOf(erpWarehouseProducts.getSkuStockId())).equals((erpTakeDeliveryItem.getProductId() + String.valueOf(erpTakeDeliveryItem.getProductSkuId())))
                                        && erpWarehouseProducts.getWarehouseProductType().equals(erpTakeDeliveryItem.getActivityType())) {
                                    newErpWarehouseProductList.add(erpWarehouseProducts);
                                    i++;
                                }
                                if (i >= erpTakeDeliveryItem.getTakeCount()) {
                                    break;
                                }
                                
                                
                            }
                        } else {
                            for (ErpWarehouseProducts erpWarehouseProducts : stockOutRfidList) {
                                //如果已有商品被提货则跳过
                                if (WarehouseProductsStatusEnum.OUT.getCode().equals(erpWarehouseProducts.getStatus())) {
                                    continue;
                                }
                                //判断是否为一个商品，包括判定是否分别为普通商品还是活动商品
                                if ((erpWarehouseProducts.getProductId() + String.valueOf(erpWarehouseProducts.getSkuStockId())).equals((erpTakeDeliveryItem.getProductId() + String.valueOf(erpTakeDeliveryItem.getProductSkuId())))
                                && erpWarehouseProducts.getWarehouseProductType().equals(erpTakeDeliveryItem.getActivityType())) {
                                    newErpWarehouseProductList.add(erpWarehouseProducts);
                                }
                            }
                        }
                    }
                    stockOutRfidList = newErpWarehouseProductList;
                }
            } else if (stockOut.getStockOutType() == StockOutTypeEnum.INNER_SALES.getCode()) {
                for (ErpStockOutDetail obj : detailList){
                    List<ErpWarehouseProducts> tempList = erpWarehouseProductsService.getListByInnerSaleStockOutIdAndProduct(stockOut.getId(), obj.getProductId(), obj.getSkuStockId());
                    for (int i = 0; i<obj.getOutQty(); i++){
                        stockOutRfidList.add(tempList.get(i));
                    }
                }
            }

            //获取此出仓单含有的所有单品（包括组成套装的单品）
            List<ErpWarehouseProducts> singleStockList = new ArrayList<>();
            for (ErpWarehouseProducts erpWarehouseProducts : stockOutRfidList) {
                Integer productType = erpWarehouseProductsService.isProductSet(erpWarehouseProducts.getProductId());
                //当该商品是套装时，则将套装中的单品添加到singleStockList中
                if (ShopProductType.COMBINPRODUCT.getCode().equals(productType)) {
                    List<ErpWarehouseProducts> erpWarehouseProductsList = erpWarehouseProductsService.getListBySetId(erpWarehouseProducts.getId());
                    singleStockList.addAll(erpWarehouseProductsList);
                } else {
                    singleStockList.add(erpWarehouseProducts);
                }
            }
            //singleStockList 是出仓单的所有商品
            //singleList 是上送的所有商品
            //将上传的rfid商品与出仓单的rfid商品作比较，取出不相同的商品
            //replaceOldList为出仓单中不相同商品
            //replaceNewList为上传的不相同的商品
            List<ErpWarehouseProducts> replaceOldList = new ArrayList<>();
            for(ErpWarehouseProducts erpWarehouseProducts:singleStockList){
                boolean flag = false;
                for(ErpWarehouseProducts erpWarehouseProducts1:singleList){
                    if(erpWarehouseProducts1.getId().equals(erpWarehouseProducts.getId())){
                        flag = true;
                        break;
                    }
                }
                if(!flag){
                    replaceOldList.add(erpWarehouseProducts);
                }
            }


            List<ErpWarehouseProducts> replaceNewList = new ArrayList<>();
            for (ErpWarehouseProducts erpWarehouseProducts : singleList) {
                boolean flag = false;
                for (ErpWarehouseProducts erpWarehouseProducts1 : singleStockList) {
                    if (erpWarehouseProducts1.getId().equals(erpWarehouseProducts.getId())) {
                        flag = true;
                        break;
                    }
                }
                if (!flag) {
                    replaceNewList.add(erpWarehouseProducts);
                }
            }
            //自提出仓，出多少个RFID就替换多少个RFID
            Map<String, String> usedRfid = new HashMap<>();
            if (stockOut.getStockOutType() == StockOutTypeEnum.SELF_PICKUP.getCode()) {
            	/**
            	 * 如果自提出仓失败，则可以检查是否是出仓数量大于可出仓数量。
            	 * 例如一张订单有70瓶酒，提了69瓶，剩下1瓶可以出仓提货。这时再想提9瓶。就会失败了
            	 * 可检查 shop_order_warehouse_products 表
            	 */
                List<ErpWarehouseProducts> tempReplaceOldList = new ArrayList<>();
                for (ErpWarehouseProducts toOutWarehouseProducts : replaceNewList) {

                    for (ErpWarehouseProducts orderWarehouseProducts : replaceOldList) {
                        if (toOutWarehouseProducts.getProductId().compareTo(orderWarehouseProducts.getProductId()) == 0
                                && ((toOutWarehouseProducts.getSkuStockId() == null && orderWarehouseProducts.getSkuStockId() == null)
                                       || (toOutWarehouseProducts.getSkuStockId() != null && orderWarehouseProducts.getSkuStockId() != null
                                       && toOutWarehouseProducts.getSkuStockId().compareTo(orderWarehouseProducts.getSkuStockId()) == 0))) {
                            if (!usedRfid.containsKey(orderWarehouseProducts.getRfid())) {
                                 //同一商品
                                tempReplaceOldList.add(orderWarehouseProducts);
                                usedRfid.put(orderWarehouseProducts.getRfid(), orderWarehouseProducts.getId().toString());
                                break;
                            }

                        }
                    }

                }
                logger.info("xxx xxxxx " + usedRfid );
                replaceOldList = tempReplaceOldList;
                logger.info("tempReplaceOldList " + tempReplaceOldList.size());

            }

            //若不相同商品数量不一致则返回
            if (replaceNewList.size() != replaceOldList.size()) {
                logger.error("替换商品数量不相等");
                if(replaceNewList.size() < 1){
                    throw new ApiException(PosApiErrorCode.CODE_5001.getCode(), "商品不属于同一个套装，请重新选择");
                }
                for (ErpWarehouseProducts erpWarehouseProducts : replaceNewList) {
                	errorRfidMap = new HashMap<String, Object>();
                    errorRfidMap.put("rfid", erpWarehouseProducts.getRfid());
                    errorRfidMap.put("status", -99);
                    errorRfidMap.put("productCode", erpWarehouseProducts.getProductCode());
                    errMapList.add(errorRfidMap);
                }
                return errMapList;
            } else {

                for (ErpWarehouseProducts erpWarehouseProducts : replaceNewList) {

                    if (!erpWarehouseProducts.getStatus().equals(WarehouseProductsStatusEnum.TO_SALE.getCode())
                            && !erpWarehouseProducts.getStatus().equals(WarehouseProductsStatusEnum.LOCKED.getCode())
                            && !erpWarehouseProducts.getStatus().equals(WarehouseProductsStatusEnum.TO_OUT.getCode())) {
                        logger.error("替换商品状态不是待销售，已冻结及待出货状态");
                        errorRfidMap = new HashMap<String, Object>();
                        errorRfidMap.put("rfid", erpWarehouseProducts.getRfid());
                        errorRfidMap.put("status", erpWarehouseProducts.getStatus());
                        errorRfidMap.put("productCode", erpWarehouseProducts.getProductCode());
                        errMapList.add(errorRfidMap);
                    }
                }
            }
            //当存在不相同商品时，将之一一替换
            if (replaceOldList.size() > 0) {
                Map<Long, ErpWarehouseProducts> map = new HashMap<>();
                for (ErpWarehouseProducts erpWarehouseProducts : replaceNewList) {
                    logger.info("replaceNewList  " + erpWarehouseProducts.getId());
                    for (ErpWarehouseProducts erpWarehouseProducts1 : replaceOldList) {
                        logger.info("replaceOldList erpWarehouseProducts1 " + erpWarehouseProducts1.getId());
                        if (erpWarehouseProducts1.isReplaced()) {
                            continue;
                        }

                        //标记需要替换的商品，并将对应替换的新商品绑定到旧商品中
                        if ((erpWarehouseProducts.getProductId().toString() + erpWarehouseProducts.getSkuStockId())
                                .equals(erpWarehouseProducts1.getProductId().toString() + erpWarehouseProducts1.getSkuStockId())) {
                            ErpWarehouseProducts erpWarehouseProducts2 = map.get(erpWarehouseProducts.getId());
                            if (erpWarehouseProducts2 == null) {
                                erpWarehouseProducts1.setReplaced(true);
                                erpWarehouseProducts.setReplaced(true);
                                erpWarehouseProducts1.setReplaceId(erpWarehouseProducts.getId());
                                map.put(erpWarehouseProducts.getId(), erpWarehouseProducts);
                            }
                        }
                    }
                    if (!erpWarehouseProducts.isReplaced()) {
                        logger.error("没有对应替换的商品" + erpWarehouseProducts.getRfid());
                        errorRfidMap.put("rfid", erpWarehouseProducts.getRfid());
                        errorRfidMap.put("status", -99);
                        errMapList.add(errorRfidMap);
                    }
                }

                if (!errMapList.isEmpty()) {
                    return errMapList;
                }
                //替换商品归类好后进行替换
                for (ErpWarehouseProducts tempRfid : replaceOldList) {
                    ErpWarehouseProducts outRfid = map.get(tempRfid.getReplaceId());
                    ErpWarehouseProducts outCopy = new ErpWarehouseProducts();
                    BeanUtils.copyProperties(outRfid, outCopy);
                    //替换活动的关联关系
                    this.replaceActivityRfid(outRfid, tempRfid);
                    Long oldLogId = this.rfidStatusLogTools.save(tempRfid, "出仓替换被替换商品(原)", RfidStatusLogOperateTypeEnum.STOCK_OUT_REPLACE.getCode(), stockOutModel.getId().toString());
                    Long newLogId = this.rfidStatusLogTools.save(outRfid, "出仓替换新商品(原)", RfidStatusLogOperateTypeEnum.STOCK_OUT_REPLACE.getCode(), stockOutModel.getId().toString());
                    Integer uploadRfidStatus = outRfid.getStatus();//上传RFID状态
                    if (WarehouseProductsStatusEnum.ASSEMBLED.getCode().equals(tempRfid.getStatus())) {
                        //将含有被替换的套装商品添加到map
                        ErpWarehouseProducts combinProduct = erpWarehouseProductsService.getSetRfidBySingelRfid(tempRfid.getRfid());
                        combinMap.put(combinProduct.getId(), combinProduct);
                        outRfid.setStatus(tempRfid.getStatus());
                        outRfid.setSalesTime(tempRfid.getSalesTime());
                        outRfid.setLiquidationStatus(tempRfid.getLiquidationStatus());
                        outRfid.setUpdateTime(now);
                        outRfid.setIsAssembled(tempRfid.getIsAssembled());
                        outRfid.setAssemblyOrDisassemblyTime(tempRfid.getAssemblyOrDisassemblyTime());
                        outRfid.setWarehouseProductType(tempRfid.getWarehouseProductType());

                        //替换套装的关联关系
                        erpWarehouseProductsService.replaceConstituteRfid(tempRfid.getId(), outRfid.getId(), ConstituteTypeEnums.ASSEMBLE.getCode());
                        tempRfid.setStatus(outCopy.getStatus());
                        tempRfid.setLiquidationStatus(outCopy.getLiquidationStatus());
                        tempRfid.setWarehouseProductType(outCopy.getWarehouseProductType());
                        tempRfid.setUpdateTime(now);
                        tempRfid.setSalesTime(outCopy.getSalesTime());
                        erpWarehouseProductsService.updateById(outRfid);

                        replaceProductStockRecord(replaceMap,stockOut.getStockOutType(), uploadRfidStatus, tempRfid.getWarehouseSubId(), outRfid.getWarehouseSubId(), outRfid, false);

                    } else {
                        logger.info("outRfid : " + outRfid);
                        logger.info("beReplacedRfid : " + tempRfid);
                        Date saleTime = tempRfid.getSalesTime();
                        //更新出仓的RFID
                        outRfid.setSalesTime(saleTime);
                        outRfid.setUpdateTime(now);
                        outRfid.setStatus(WarehouseProductsStatusEnum.OUT.getCode());
                        outRfid.setLiquidationStatus(WarehouseProductsLiquidationStatusEnum.READY.getCode());
                        outRfid.setWarehouseProductType(tempRfid.getWarehouseProductType());
                        erpWarehouseProductsService.updateById(outRfid);

                        replaceProductStockRecord(replaceMap,stockOut.getStockOutType(), uploadRfidStatus, tempRfid.getWarehouseSubId(), outRfid.getWarehouseSubId(), outRfid, false);

                        tempRfid.setStatus(outCopy.getStatus());
                        tempRfid.setLiquidationStatus(outCopy.getLiquidationStatus());
                        tempRfid.setWarehouseProductType(outCopy.getWarehouseProductType());
                        tempRfid.setUpdateTime(now);
                        tempRfid.setSalesTime(null);

                    }
                    erpWarehouseProductsService.updateById(tempRfid);

                    replaceProductStockRecord(replaceMap,stockOut.getStockOutType(), uploadRfidStatus, tempRfid.getWarehouseSubId(), outRfid.getWarehouseSubId(), tempRfid, true);

                    this.rfidStatusLogTools.save(tempRfid, "出仓替换被替换商品(新)", RfidStatusLogOperateTypeEnum.STOCK_OUT_REPLACE.getCode(), stockOutModel.getId().toString(), oldLogId);
                    this.rfidStatusLogTools.save(outRfid, "出仓替换新商品(新)", RfidStatusLogOperateTypeEnum.STOCK_OUT_REPLACE.getCode(), stockOutModel.getId().toString(), newLogId);
                    //替换订单的关联关系
                    this.replaceOrderRfid(outRfid, tempRfid);
                    //替换内部销售单的关联关系
                    this.replaceB2bOrderRfid(outRfid, tempRfid);

                }
            }

            //将被替换的套装单品剔除，只留下普通商品和套装商品
            List<ErpWarehouseProducts> rfidRecordNewList = new ArrayList<>();
            for (ErpWarehouseProducts erpWarehouseProducts : rfidRecordList) {
                erpWarehouseProducts = erpWarehouseProductsService.getById(erpWarehouseProducts.getId());
                if (!WarehouseProductsStatusEnum.ASSEMBLED.getCode().equals(erpWarehouseProducts.getStatus())) {
                    rfidRecordNewList.add(erpWarehouseProducts);
                }

            }
            //若出现套装内单品全部替换的套装时将该套装重新添加到这个出仓列表中
            for (Map.Entry<Long,ErpWarehouseProducts> entry : combinMap.entrySet()) {
                ErpWarehouseProducts combin = entry.getValue();
                boolean isE = false;
                for (ErpWarehouseProducts erpWarehouseProducts : rfidRecordList) {
                    erpWarehouseProducts = erpWarehouseProductsService.getById(erpWarehouseProducts.getId());
                    if(combin.getId().equals(erpWarehouseProducts.getId())){
                        isE = true;
                    }
                }
                if(!isE){
                    rfidRecordNewList.add(combin);
                }

            }
            rfidRecordList = rfidRecordNewList;


            /**
             * 更新RFID
             */
            boolean isProductSet;//是否是
            ErpWarehouseProducts outRfid ;
            for (ErpWarehouseProducts erpWarehouseProducts : rfidRecordList) {
                outRfid = erpWarehouseProducts;

                isProductSet = erpWarehouseProductsService.isProductSet(outRfid.getProductId()) != 0;
                if (isProductSet) {
                    //将含有被替换单品的套装商品更新组装拆装时间
                    ErpWarehouseProducts combinProduct = combinMap.get(outRfid.getId());
                    if (combinProduct != null) {
                        outRfid.setAssemblyOrDisassemblyTime(now);
                    }
                    logger.info(outRfid.getRfid() + " is productSet , can not to replace other RFID.");
                }

                //更新要出仓的RFID为已出仓
                Long logId = this.rfidStatusLogTools.save(outRfid, "出仓(原)", RfidStatusLogOperateTypeEnum.STOCK_OUT.getCode(), stockOutModel.getId().toString());
                outRfid.setUpdateTime(now);
                outRfid.setStatus(WarehouseProductsStatusEnum.OUT.getCode());
                outRfid.setLiquidationStatus(WarehouseProductsLiquidationStatusEnum.READY.getCode());
                erpWarehouseProductsService.updateById(outRfid);
                this.rfidStatusLogTools.save(outRfid, "出仓(新)", RfidStatusLogOperateTypeEnum.STOCK_OUT.getCode(), stockOutModel.getId().toString(), logId);
            }

            //封装RFID记录与出仓单明细的关系 并将要出仓的RFID状态改为已出仓
            int detailRfidCount ;
            for (ErpWarehouseProducts outRfidRecord : rfidRecordList) {
                detailRfidCount = 0;
                for (ErpStockOutDetail detail : detailList) {
                    if (detail.getProductId().compareTo(outRfidRecord.getProductId()) == 0
                            && ((detail.getSkuStockId() == null && outRfidRecord.getSkuStockId() == null)
                            || (detail.getSkuStockId() != null && outRfidRecord.getSkuStockId() != null
                            && detail.getSkuStockId().compareTo(outRfidRecord.getSkuStockId()) == 0))) {

                        /*
                         * 当出仓单明细存在同一种商品时（同时存在活动商品和普通商品，这两种商品指向同一种商品）
                         * 一个RFID只能对应其中一种商品
                         * 2022-06-14
                         */
                        if (detailRfidCount != 0) {
                            break;
                        }
                        detailRfid = new ErpStockOutDetailRfid(detail.getId(), outRfidRecord.getRfid());
                        erpStockOutDetailRfidList.add(detailRfid);
                        detailRfidCount = 1;
                    }
                }

            }

        } else {

            List<ErpWarehouseProducts> toOutWarehouseProductList ;
            Integer warehouseProductType;
            Integer warehouseProductStatus;
            Date saleTime;
            for (String rfid : rfidList) {
                warehousesProduct = erpWarehouseProductsService.getByRfid(rfid);
                if (warehousesProduct == null) {
                    logger.info("找不到对应的RFID信息： " + rfid);
                    errorRfidMap.put("rfid", rfid);
                    errorRfidMap.put("status", -99);
                    errMapList.add(errorRfidMap);
                    continue;
                }

                /**
                 * 类型为“其他”的出仓单RFID ，如果上送的RFID是冻结状态，则需要找一个RFID状态是待销售的进行替换，上送过来的RFID状态更新为待销售
                 */

                if (stockOut.getStockOutType() == StockOutTypeEnum.OTHER.getCode()) {
                    if (WarehouseProductsStatusEnum.LOCKED.getCode().equals(warehousesProduct.getStatus())
                            || WarehouseProductsStatusEnum.TO_OUT.getCode().equals(warehousesProduct.getStatus())) {

                        Integer outRfidProductType = warehousesProduct.getWarehouseProductType();
                        toOutWarehouseProductList = erpWarehouseProductsService.getByProductInfoStatus(warehousesProduct.getWarehouseId(),
                                warehousesProduct.getProductId(), warehousesProduct.getSkuStockId(), WarehouseProductsStatusEnum.TO_SALE.getCode());
                        if (CollectionUtils.isEmpty(toOutWarehouseProductList)) {
                            throw new Exception(warehousesProduct.getRfid() + "找不到可进行替换的待销售RFID！");
                        }
                        saleTime = toOutWarehouseProductList.get(0).getSalesTime() != null ?
                                new Date(toOutWarehouseProductList.get(0).getSalesTime().getTime()) : null;

                        logger.info("other type out rfid : " + toOutWarehouseProductList.get(0).toString());
                        warehouseProductType = toOutWarehouseProductList.get(0).getWarehouseProductType();
                        warehouseProductStatus = warehousesProduct.getStatus();
                        Integer uploadRfidStatus = warehousesProduct.getStatus();
                        Long logId = this.rfidStatusLogTools.save(toOutWarehouseProductList.get(0), "出仓(原)", RfidStatusLogOperateTypeEnum.STOCK_OUT.getCode(), stockOutModel.getId().toString());

                        toOutWarehouseProductList.get(0).setWarehouseProductType(warehousesProduct.getWarehouseProductType());
                        toOutWarehouseProductList.get(0).setStatus(warehouseProductStatus);
                        toOutWarehouseProductList.get(0).setUpdateTime(stockOutModel.getCompleteTime());
                        toOutWarehouseProductList.get(0).setSalesTime(warehousesProduct.getSalesTime());
                        toOutWarehouseProductList.get(0).setLiquidationStatus(WarehouseProductsLiquidationStatusEnum.PENDING.getCode());
                        //在此进行更新，避免同一批替换中，下一个需要替换的RFID,找到一个已被替代的RFID进行替换。
                        erpWarehouseProductsService.updateById(toOutWarehouseProductList.get(0));

                        replaceProductStockRecord(replaceMap, stockOut.getStockOutType(), uploadRfidStatus, warehousesProduct.getWarehouseSubId(), toOutWarehouseProductList.get(0).getWarehouseSubId(), toOutWarehouseProductList.get(0), false);

                        this.rfidStatusLogTools.save(toOutWarehouseProductList.get(0), "出仓(新)", RfidStatusLogOperateTypeEnum.STOCK_OUT.getCode(), stockOutModel.getId().toString(), logId);

                        warehousesProduct.setStatus(WarehouseProductsStatusEnum.TO_SALE.getCode());
                        warehousesProduct.setLiquidationStatus(WarehouseProductsLiquidationStatusEnum.NON.getCode());
                        warehousesProduct.setWarehouseProductType(warehouseProductType);
                        warehousesProduct.setUpdateTime(now);
                        warehousesProduct.setSalesTime(saleTime);

                        replaceProductStockRecord(replaceMap, stockOut.getStockOutType(), uploadRfidStatus, warehousesProduct.getWarehouseSubId(), toOutWarehouseProductList.get(0).getWarehouseSubId(), warehousesProduct, true);

                        erpWarehouseProductsService.replaceOutOrderRfid(stockOut.getStockOutType(), toOutWarehouseProductList.get(0).getId(),toOutWarehouseProductList.get(0).getRfid(), warehousesProduct.getId());

                        //替换活动的关联关系
                        logger.info("replaceActivityRfid  " + outRfidProductType + "   " + warehousesProduct.getRfid());
                        erpWarehouseProductsService.replaceActivityRfid(outRfidProductType, toOutWarehouseProductList.get(0).getId(), warehousesProduct.getId());
                    }
                    warehousesProduct.setStatus(WarehouseProductsStatusEnum.OUT.getCode());
                } else {
                    warehousesProduct.setStatus(WarehouseProductsStatusEnum.OUT.getCode());
                }

                warehousesProduct.setUpdateTime(stockOutModel.getCompleteTime());

                /**
                 * 其他类型的出仓单，出仓时，将RFID记录的清算状态设为不清算。
                 */
                if (stockOut.getStockOutType() == StockOutTypeEnum.OTHER.getCode()) {
                    warehousesProduct.setLiquidationStatus(WarehouseProductsLiquidationStatusEnum.NON.getCode());

                } else {
                    warehousesProduct.setLiquidationStatus(WarehouseProductsLiquidationStatusEnum.READY.getCode());
                }

                int isRfidMapped = 0;
                //封装RFID记录与出仓单明细的关系
                for (ErpStockOutDetail detail : detailList) {
                    if (detail.getProductId().compareTo(warehousesProduct.getProductId()) == 0
                            && ((detail.getSkuStockId() == null && warehousesProduct.getSkuStockId() == null)
                            || (detail.getSkuStockId() != null && warehousesProduct.getSkuStockId() != null
                            && detail.getSkuStockId().compareTo(warehousesProduct.getSkuStockId()) == 0))) {
                        if (isRfidMapped == 1) {
                            break;
                        }
                        detailRfid = new ErpStockOutDetailRfid(detail.getId(), rfid);
                        erpStockOutDetailRfidList.add(detailRfid);
                        isRfidMapped = 1;
                    }
                }
                //只有这三种状态可以进行RFID 替换:待销售，已冻结，待出货

                rfidRecordList.add(warehousesProduct);
            }

            if (!errMapList.isEmpty()) {
                logger.info("update stockOut Complete rfid error: " + errMapList);
                return errMapList;
            }

            //更新RFID 记录状态
            erpWarehouseProductsService.updateBatchById(rfidRecordList);
        }

        //冻结替换子仓库流水
        for (String key : replaceMap.keySet()){
            FreezeReplaceModel model =replaceMap.get(key);
            //冻结替换库存流水
            subInventoryHandler.updateSubInventoryAndCreateHistory(stockOut.getWarehouseId(),
                    model.getSubWarehouseId(),
                    model.getProductId(),
                    model.getSkuStockId(),
                    SourceTypeEnums.FREEZE_REPLACE.getCode(),
                    stockOut.getId(), "", model.getUnitId(),
                    model.getProductType(),
                    model.getStockQuantity(),
                    model.getLockQuantity(), 0);
        }

        //更新出仓单状态和完成时间
        stockOut.setPosOperator(stockOutModel.getPosOperator());
        stockOut.setTerminalNumber(stockOutModel.getTerminalNumber());
        stockOut.setCompleteTime(stockOutModel.getCompleteTime());
        stockOut.setOutTime(stockOutModel.getCompleteTime());
        stockOut.setStatus(stockOutModel.getStatus());
        erpStockOutService.updateById(stockOut);



        /**
         * 如果是套装商品，则要更新相关的被组装单品的RFID信息
         */
        rfidRecordList.forEach(rfidRecord -> {
            if (ShopProductType.COMBINPRODUCT.getCode().equals(erpWarehouseProductsService.isProductSet(rfidRecord.getProductId()))) {
                try {
                    erpConstituteService.doStockOutRfid(rfidRecord.getId(), stockOut.getStockOutType());
                } catch (Exception e) {
                    logger.info(e.getMessage(), e);
                    throw new RuntimeException(e);
                }
            }

        });


        /**
         * 保存类型为其他的出仓单关的RFID记录
         */
        logger.info("stockOut , begin insert ErpStockOutDetailRfid");
        for (ErpStockOutDetailRfid detailRfidTemp : erpStockOutDetailRfidList) {
            logger.info("insert ErpStockOutDetailRfid : " + detailRfidTemp.toString());
            erpStockOutDetailRfidMapper.insert(detailRfidTemp);
        }

        //更新库存数据，流水
        doOut(stockOut, detailList, erpWarehouseProductsService.lambdaQuery().in(ErpWarehouseProducts::getRfid, posOutRfidList).list(), salePointType);

        return errMapList;
    }

    //统计不同子仓库不同商品的冻结替换
    private void replaceProductStockRecord(Map<String, FreezeReplaceModel> replaceMap, Integer stockOutType, Integer uploadRfidStatus,
                                           Long oldSubWarehouseId, Long newSubWarehouseId, ErpWarehouseProducts rfidReplace,
                                           boolean stockAdd){
        //同个子仓库不会产生子库存的冻结替换流水
        if(oldSubWarehouseId.equals(newSubWarehouseId)) {
            return;
        }
        //1.销售、自提、内部销售：如果上传的RFID是待销售，则需产生子库存的冻结替换流水
        //2.其它出仓：如果上传的RFID是已冻结、待出货、已组装，则需产生子库存的冻结替换流水
        if (StockOutTypeEnum.OTHER.getCode() == stockOutType){
            if(uploadRfidStatus.equals(WarehouseProductsStatusEnum.TO_SALE.getCode())){
                return;
            }
        }else {
            if(!uploadRfidStatus.equals(WarehouseProductsStatusEnum.TO_SALE.getCode())){
                return;
            }
        }

        String modelKey = rfidReplace.getWarehouseSubId().toString()+rfidReplace.getProductId()+rfidReplace.getSkuStockId();
        FreezeReplaceModel replaceModel = replaceMap.get(modelKey);
        if(replaceModel != null){
            replaceModel.setLockQuantity(replaceModel.getLockQuantity()+(stockAdd ? -1 : 1));
            replaceModel.setStockQuantity(replaceModel.getStockQuantity()+(stockAdd ? 1 : -1));
        }else {
            replaceModel = new FreezeReplaceModel();
            replaceModel.setProductId(rfidReplace.getProductId());
            replaceModel.setSubWarehouseId(rfidReplace.getWarehouseSubId());
            replaceModel.setSkuStockId(rfidReplace.getSkuStockId());
            replaceModel.setUnitId(rfidReplace.getUnitId());
            replaceModel.setProductType(rfidReplace.getProductType());
            replaceModel.setLockQuantity(stockAdd ? -1 : 1);
            replaceModel.setStockQuantity(stockAdd ? 1 : -1);
            replaceMap.put(modelKey, replaceModel);
        }

    }

    private ErpInventory getInventory(Long warehouseId, Long ProductId, Long skuStockId) {
        LambdaQueryWrapper<ErpInventory> lqw = new LambdaQueryWrapper<>();
        lqw.eq(ErpInventory::getWarehouseId, warehouseId);
        lqw.eq(ErpInventory::getProductId, ProductId);
        if (skuStockId == null) {
            lqw.isNull(ErpInventory::getSkuStockId);
        } else {
            lqw.eq(ErpInventory::getSkuStockId, skuStockId);
        }

        return inventoryMapper.selectOne(lqw);
    }

    private ErpSubInventory getSubInventory(Long warehouseId, Long warehouseSubId, Long ProductId, Long skuStockId) {
        LambdaQueryWrapper<ErpSubInventory> lqw = new LambdaQueryWrapper<>();
        lqw.eq(ErpSubInventory::getWarehouseId, warehouseId);
        lqw.eq(ErpSubInventory::getWarehouseSubId, warehouseSubId);
        lqw.eq(ErpSubInventory::getProductId, ProductId);
        if (skuStockId == null) {
            lqw.isNull(ErpSubInventory::getSkuStockId);
        } else {
            lqw.eq(ErpSubInventory::getSkuStockId, skuStockId);
        }

        return subInventoryMapper.selectOne(lqw);
    }


    private void doOut(ErpStockOut stockOut, List<ErpStockOutDetail> detailList, List<ErpWarehouseProducts> rfidRecordList, Integer salePointType) {
        Date now = new Date();

        ErpInventory inventory ;
        ErpInventoryHistory inventoryHistory ;
        boolean isProductSet = false;//是否是套装
        for (ErpStockOutDetail detail : detailList) {
            if (detail.getOutQty()==0){
                continue;
            }
            if (!isProductSet) {
                isProductSet = erpWarehouseProductsService.isProductSet(detail.getProductId()) != 0;
            }


            logger.info("begin to update inventory: " + stockOut.getWarehouseId() + "   " +detail.getProductId());

            inventory = getInventory(stockOut.getWarehouseId(), detail.getProductId(), detail.getSkuStockId());

            logger.info(" update inventory: " + inventory.toString());

            // 更新冻结库存数量
            //销售 or 自提 or 线下销售
            if (stockOut.getStockOutType().equals(StockOutTypeEnum.SALE.getCode())
                    || stockOut.getStockOutType().equals(StockOutTypeEnum.SELF_PICKUP.getCode())
                    || stockOut.getStockOutType().equals(StockOutTypeEnum.INNER_SALES.getCode())) {
                inventory.setLockQuantity(inventory.getLockQuantity() - detail.getOutQty());
                logger.info("update inventory lockQty: " + inventory.getLockQuantity());
            } else if(stockOut.getStockOutType().equals(StockOutTypeEnum.OFFLINE_SALES.getCode())){
                if(salePointType != null && salePointType.equals(2)){
                    inventory.setStockQuantity(inventory.getStockQuantity() - detail.getOutQty());
                }else {
                    inventory.setLockQuantity(inventory.getLockQuantity() - detail.getOutQty());
                }
                logger.info("update inventory stockQty: " + inventory.getStockQuantity());
            }else {
                inventory.setStockQuantity(inventory.getStockQuantity() - detail.getOutQty());
                logger.info("update inventory stockQty: " + inventory.getStockQuantity());
            }

            //更新库存
            updateInventoryQty(inventory);

            // 添加流水
            inventoryHistory = new ErpInventoryHistory();
            inventoryHistory.setCreateTime(now);
            inventoryHistory.setWarehouseId(stockOut.getWarehouseId());
            inventoryHistory.setProductId(detail.getProductId());
            inventoryHistory.setSkuStockId(detail.getSkuStockId());
            inventoryHistory.setUnitId(inventory.getUnitId());

            inventoryHistory.setSourceType(2);// 出仓单
            inventoryHistory.setSourceId(stockOut.getId());

            //销售 or 自提 or 线下销售
            if (stockOut.getStockOutType().equals(StockOutTypeEnum.SALE.getCode())
                    || stockOut.getStockOutType().equals(StockOutTypeEnum.SELF_PICKUP.getCode())
                    || stockOut.getStockOutType().equals(StockOutTypeEnum.INNER_SALES.getCode())) {
                inventoryHistory.setLockBeforeQuantity(inventory.getLockQuantity() + detail.getOutQty());
                inventoryHistory.setLockChangeQuantity(-detail.getOutQty());
                inventoryHistory.setLockAfterQuantity(inventory.getLockQuantity());
            }else if(stockOut.getStockOutType().equals(StockOutTypeEnum.OFFLINE_SALES.getCode())){
                if(salePointType != null && salePointType.equals(2)) {
                    inventoryHistory.setBeforeQuantity(inventory.getStockQuantity() + detail.getOutQty());
                    inventoryHistory.setChangeQuantity(-detail.getOutQty());
                    inventoryHistory.setAfterQuantity(inventory.getStockQuantity());
                }else {
                    inventoryHistory.setLockBeforeQuantity(inventory.getLockQuantity() + detail.getOutQty());
                    inventoryHistory.setLockChangeQuantity(-detail.getOutQty());
                    inventoryHistory.setLockAfterQuantity(inventory.getLockQuantity());
                }
            }else {
                inventoryHistory.setBeforeQuantity(inventory.getStockQuantity() + detail.getOutQty());
                inventoryHistory.setChangeQuantity(-detail.getOutQty());
                inventoryHistory.setAfterQuantity(inventory.getStockQuantity());
            }

            inventoryHistoryMapper.insert(inventoryHistory);
            logger.info("add inventory history: " + inventoryHistory);

            //更新子库存以及子库存流水
            updateSubInventoryAndHistory(stockOut, detail, salePointType);

        }
        if (isProductSet) {
            //套装中的单品商品库存要更新
            updateSetDetailRfidInventory(stockOut, rfidRecordList);
            //更新套装中的子库存以及子库存流水
            updateSetDetailRfidSubInventory(stockOut, rfidRecordList);
        }


//        /**
//         * 自提类型的出仓单，审批后将对应的提货单中的出仓标识改为已出仓
//         */
//        if (stockOut.getStockOutType() == StockOutTypeEnum.SELF_PICKUP.getCode()
//                && StringUtils.isNotBlank(stockOut.getDeliveryOutBillNumber())) {//自提
//
//            logger.info("update takeDeliveryStockOutStatus: " + stockOut.getDeliveryOutBillNumber());
//            erpStockOutMapper.updateShopTakeDeliveryStockOutStatus(Long.parseLong(stockOut.getDeliveryOutBillNumber()), 1);
//
//            logger.info("updateShopTakeDeliveryItemStockOutStatus: " + stockOut.getDeliveryOutBillNumber());
//            erpStockOutMapper.updateShopTakeDeliveryItemStockOutStatus(Long.parseLong(stockOut.getDeliveryOutBillNumber()), 1);
//        }

        if (stockOut.getStockOutType() == StockOutTypeEnum.SALE.getCode()) {//销售
            logger.info("updateShopOrderDeliverStatus: " + stockOut.getOrderDeliveryId());
            if (CollectionUtils.isEmpty(erpStockOutService.checkOrderDeliveryIsAllOut(stockOut.getOrderDeliveryId()))
                && checkDeliveryAllStockOut(stockOut.getOrderDeliveryId(), stockOut.getId())) {
                //set status=8 已发货
                //将发货单状态改为已发货
                erpStockOutService.updateShopOrderDeliverStatus(stockOut.getOrderDeliveryId(), DeliveryEnums.SHIPPED.getCode(), now);
                //将订单状态更新为发货
                logger.info("updateShopOrderStatus: " + stockOut.getDeliveryOutBillNumber());
                erpStockOutService.updateShopOrderStatusWarehouseSubId(stockOut.getDeliveryOutBillNumber(), OrderStatusEnum.SHIPPED.getCode(), stockOut.getWarehouseSubId());
            } else {
                logger.info("order delivery[" + stockOut.getOrderDeliveryId() + "] not all out");
            }
        } else  if (stockOut.getStockOutType() == StockOutTypeEnum.INNER_SALES.getCode()) {
            //将对应内部销售单变成已完成
            logger.info("updateB2borderStatus" + stockOut.getDeliveryOutBillNumber());
            erpB2bOrderMapper.OrderStockOutFinish(Long.parseLong(stockOut.getDeliveryOutBillNumber()));
        }

    }

    private void updateSetDetailRfidSubInventory(ErpStockOut stockOut, List<ErpWarehouseProducts> rfidRecordList) {
        ErpSubInventory inventory;
        Date now = new Date();
        Map<String, ErpSubInventory> invMap = new HashMap<>();
        Map<String, Integer> detailOutQtyMap = new HashMap<>();
        for (ErpWarehouseProducts outRfid : rfidRecordList) {

            if (!WarehouseProductTypeEnum.COMBIN.getCode().equals(outRfid.getWarehouseProductType())) {
                continue;
            }

            inventory = getSubInventory(outRfid.getWarehouseId(),outRfid.getWarehouseSubId(), outRfid.getProductId(), outRfid.getSkuStockId());
            if (inventory == null) {
                throw new RuntimeException("can not found erp_inventory record : " + outRfid);
            }

            if (detailOutQtyMap.get(inventory.getId().toString()) == null) {
                detailOutQtyMap.put(inventory.getId().toString(), 1);
            } else {
                detailOutQtyMap.put(inventory.getId().toString(),
                        detailOutQtyMap.get(inventory.getId().toString()) + 1);
            }

            if (invMap.containsKey(inventory.getId().toString())) {
                continue;
            }
            invMap.put(inventory.getId().toString(), inventory);
            logger.info("updateSetDetailRfidInventory : " + inventory);
        }

        invMap.forEach((invId, invy) -> {
            if (invy.getConstituteQuantity() == null) {
                throw new RuntimeException("inventory getConstituteQuantity is null : " + invy);
            }
            int changeQty = detailOutQtyMap.get(invy.getId().toString());
            invy.setConstituteQuantity(invy.getConstituteQuantity() - changeQty);
            updateSubInventoryQty(invy);

            ErpSubInventoryHistory invyHistory ;
            invyHistory = new ErpSubInventoryHistory();
            invyHistory.setCreateTime(now);
            invyHistory.setWarehouseId(stockOut.getWarehouseId());
            invyHistory.setWarehouseSubId(stockOut.getWarehouseSubId());
            invyHistory.setProductId(invy.getProductId());
            invyHistory.setSkuStockId(invy.getSkuStockId());
            invyHistory.setUnitId(invy.getUnitId());

            invyHistory.setSourceType(2);// 出仓单
            invyHistory.setSourceId(stockOut.getId());

            invyHistory.setConstituteBeforeQuantity(invy.getConstituteQuantity() + changeQty);
            invyHistory.setConstituteChangeQuantity(-changeQty);
            invyHistory.setConstituteAfterQuantity(invyHistory.getConstituteBeforeQuantity() - changeQty);

            subInventoryHistoryMapper.insert(invyHistory);
            logger.info("constitute detail add inventory history: " + invyHistory);

        });
    }

    @DLock(key = CacheKeyConstant.STOCK_LOCK)
    private void updateSubInventoryAndHistory(ErpStockOut stockOut, ErpStockOutDetail detail, Integer salePointType) {

        ErpSubInventory subInventory = getSubInventory(stockOut.getWarehouseId(), stockOut.getWarehouseSubId(), detail.getProductId(), detail.getSkuStockId());
        ErpSubInventoryHistory subInventoryHistory;

        logger.info(" update inventory: " + subInventory.toString());

        // 更新冻结库存数量
        //销售 or 自提 or 线下销售
        if (stockOut.getStockOutType().equals(StockOutTypeEnum.SALE.getCode())
                || stockOut.getStockOutType().equals(StockOutTypeEnum.SELF_PICKUP.getCode())
                || stockOut.getStockOutType().equals(StockOutTypeEnum.INNER_SALES.getCode())) {
            subInventory.setLockQuantity(subInventory.getLockQuantity() - detail.getOutQty());
            logger.info("update inventory lockQty: " + subInventory.getLockQuantity());
        }else if(stockOut.getStockOutType().equals(StockOutTypeEnum.OFFLINE_SALES.getCode())){
            if(salePointType != null && salePointType.equals(2)) {
                subInventory.setStockQuantity(subInventory.getStockQuantity() - detail.getOutQty());
            }else {
                subInventory.setLockQuantity(subInventory.getLockQuantity() - detail.getOutQty());
            }
            logger.info("update inventory stockQty: " + subInventory.getStockQuantity());
        }else {
            subInventory.setStockQuantity(subInventory.getStockQuantity() - detail.getOutQty());
            logger.info("update inventory stockQty: " + subInventory.getStockQuantity());
        }

        //更新子库存
        updateSubInventoryQty(subInventory);

        // 添加子库存流水
        subInventoryHistory = new ErpSubInventoryHistory();
        subInventoryHistory.setCreateTime(new Date());
        subInventoryHistory.setWarehouseId(stockOut.getWarehouseId());
        subInventoryHistory.setWarehouseSubId(stockOut.getWarehouseSubId());
        subInventoryHistory.setProductId(detail.getProductId());
        subInventoryHistory.setSkuStockId(detail.getSkuStockId());
        subInventoryHistory.setUnitId(subInventory.getUnitId());

        subInventoryHistory.setSourceType(2);// 出仓单
        subInventoryHistory.setSourceId(stockOut.getId());

        //销售 or 自提 or 线下销售
        if (stockOut.getStockOutType().equals(StockOutTypeEnum.SALE.getCode())
                || stockOut.getStockOutType().equals(StockOutTypeEnum.SELF_PICKUP.getCode())
                || stockOut.getStockOutType().equals(StockOutTypeEnum.INNER_SALES.getCode())) {
            subInventoryHistory.setLockBeforeQuantity(subInventory.getLockQuantity() + detail.getOutQty());
            subInventoryHistory.setLockChangeQuantity(-detail.getOutQty());
            subInventoryHistory.setLockAfterQuantity(subInventory.getLockQuantity());
        }else if(stockOut.getStockOutType().equals(StockOutTypeEnum.OFFLINE_SALES.getCode())){
            if(salePointType != null && salePointType.equals(2)) {
                subInventoryHistory.setBeforeQuantity(subInventory.getStockQuantity() + detail.getOutQty());
                subInventoryHistory.setChangeQuantity(-detail.getOutQty());
                subInventoryHistory.setAfterQuantity(subInventory.getStockQuantity());
            }else {
                subInventoryHistory.setLockBeforeQuantity(subInventory.getLockQuantity() + detail.getOutQty());
                subInventoryHistory.setLockChangeQuantity(-detail.getOutQty());
                subInventoryHistory.setLockAfterQuantity(subInventory.getLockQuantity());
            }
        }else {
            subInventoryHistory.setBeforeQuantity(subInventory.getStockQuantity() + detail.getOutQty());
            subInventoryHistory.setChangeQuantity(-detail.getOutQty());
            subInventoryHistory.setAfterQuantity(subInventory.getStockQuantity());
        }

        subInventoryHistoryMapper.insert(subInventoryHistory);
        logger.info("add inventory history: " + subInventoryHistory);

    }

    private void updateSubInventoryQty(ErpSubInventory subInventory) {
        subInventoryMapper.update(subInventory, new LambdaUpdateWrapper<ErpSubInventory>()
                .eq(ErpSubInventory::getId, subInventory.getId())
                .eq(ErpSubInventory::getWarehouseId, subInventory.getWarehouseId())
                .eq(ErpSubInventory::getWarehouseSubId, subInventory.getWarehouseSubId()));
    }

    @DLock(key = CacheKeyConstant.STOCK_LOCK)
    private void updateSetDetailRfidInventory(ErpStockOut stockOut,
                                              List<ErpWarehouseProducts> rfidRecordList) {

        ErpInventory inventory;
        Date now = new Date();
        Map<String, ErpInventory> invMap = new HashMap<>();
        Map<String, Integer> detailOutQtyMap = new HashMap<>();
        for (ErpWarehouseProducts outRfid : rfidRecordList) {

            if (!WarehouseProductTypeEnum.COMBIN.getCode().equals(outRfid.getWarehouseProductType())) {
                continue;
            }

            inventory = getInventory(outRfid.getWarehouseId(), outRfid.getProductId(), outRfid.getSkuStockId());
            if (inventory == null) {
                throw new RuntimeException("can not found erp_inventory record : " + outRfid);
            }

            if (detailOutQtyMap.get(inventory.getId().toString()) == null) {
                detailOutQtyMap.put(inventory.getId().toString(), 1);
            } else {
                detailOutQtyMap.put(inventory.getId().toString(),
                        detailOutQtyMap.get(inventory.getId().toString()) + 1);
            }

            if (invMap.containsKey(inventory.getId().toString())) {
                continue;
            }
            invMap.put(inventory.getId().toString(), inventory);
            logger.info("updateSetDetailRfidInventory : " + inventory);
        }

        invMap.forEach((invId, invy) -> {
            if (invy.getConstituteQuantity() == null) {
                throw new RuntimeException("inventory getConstituteQuantity is null : " + invy);
            }
            int changeQty = detailOutQtyMap.get(invy.getId().toString());
            invy.setConstituteQuantity(invy.getConstituteQuantity() - changeQty);
            updateInventoryQty(invy);

            ErpInventoryHistory invyHistory;
            invyHistory = new ErpInventoryHistory();
            invyHistory.setCreateTime(now);
            invyHistory.setWarehouseId(stockOut.getWarehouseId());
            invyHistory.setProductId(invy.getProductId());
            invyHistory.setSkuStockId(invy.getSkuStockId());
            invyHistory.setUnitId(invy.getUnitId());

            invyHistory.setSourceType(2);// 出仓单
            invyHistory.setSourceId(stockOut.getId());

            invyHistory.setConstituteBeforeQuantity(invy.getConstituteQuantity() + changeQty);
            invyHistory.setConstituteChangeQuantity(-changeQty);
            invyHistory.setConstituteAfterQuantity(invyHistory.getConstituteBeforeQuantity() - changeQty);

            inventoryHistoryMapper.insert(invyHistory);
            logger.info("constitute detail add inventory history: " + invyHistory);

        });
    }

    /**
     * 出仓更新库存数
     */
    private void updateInventoryQty(ErpInventory inventory) {
        LambdaUpdateWrapper<ErpInventory> updateWrapper = new LambdaUpdateWrapper<>();

        updateWrapper.eq(ErpInventory::getId, inventory.getId());

        inventoryMapper.update(inventory, updateWrapper);
    }

//    /**
//     * @param outRfid 上送上来的RFID
//     * @param beReplacedRfidList 可以被替换的RFID 列表,支付完成时，关联的RFID
//     * @param usedReplaceRfidList 已被用来替换过的RFID 列表
//     * @return
//     */
//    public  ErpWarehouseProducts findReplaceRfid(ErpWarehouseProducts outRfid,
//                                                 List<ErpWarehouseProducts> beReplacedRfidList, List<ErpWarehouseProducts> outRfidList, List<String> usedReplaceRfidList) {
//
//        ErpWarehouseProducts replaceRfid ;
//
//        boolean isExist ;
//
//        for (ErpWarehouseProducts beReplaced : beReplacedRfidList) {
//
//            if (!(beReplaced.getProductId().compareTo(outRfid.getProductId()) == 0
//                    && ((beReplaced.getSkuStockId() == null && outRfid.getSkuStockId() == null)
//                    || (beReplaced.getSkuStockId() != null && outRfid.getSkuStockId() != null
//                    && beReplaced.getSkuStockId().compareTo(outRfid.getSkuStockId()) == 0)))) {
//                //过滤掉与出仓商品不同的商品
//                continue;
//            }
//            isExist = false;
//            for (ErpWarehouseProducts out : outRfidList) {
//                if (beReplaced.getId().compareTo(out.getId()) == 0) {
//                    isExist = true;
//                    break;
//                }
//            }
//            if (isExist) {//已存在，无需被替换
//                logger.info(beReplaced.getRfid() +  " does not need to be replaced, it's exists ");
//                if (usedReplaceRfidList.contains(beReplaced.getRfid())) {
//                    continue;
//                } else {
//                    usedReplaceRfidList.add(beReplaced.getRfid());
//                }
//                return beReplaced;
//            } else {
//                if (usedReplaceRfidList.contains(beReplaced.getRfid())) {
//                    continue;
//                } else {
//                    usedReplaceRfidList.add(beReplaced.getRfid());
//                }
//
//                replaceRfid = beReplaced;
//                logger.info(beReplaced.getRfid() +  " is replaced by " + outRfid.getRfid());
//                return replaceRfid;
//            }
//
//        }
//        logger.info("this RFID can not found other RFID to be replaced : " + outRfid.getRfid());
//        return outRfid;
//    }

    /**
     * 活动商品换货
     */
    public void replaceActivityRfid(ErpWarehouseProducts newProduct,
                                    ErpWarehouseProducts oldProduct){
        List<ShopActivitySkuWarehouseProducts> oldAc = null;
        List<ShopActivitySkuWarehouseProducts> newAc = null;
        List<ShopSeckillSkuWarehouseProducts> oldSeckill = null;
        List<ShopSeckillSkuWarehouseProducts> newSeckill = null;
        if(WarehouseProductTypeEnum.ACTIVITY.getCode().equals(oldProduct.getWarehouseProductType())){
            oldAc = shopActivitySkuWarehouseProductsService.getListByWarehouseProductId(oldProduct.getId());
        }else if(WarehouseProductTypeEnum.SECKILL.getCode().equals(oldProduct.getWarehouseProductType())){
            oldSeckill = shopSeckillSkuWarehouseProductsService.getListByWarehouseProductId(oldProduct.getId());
        }
        if(WarehouseProductTypeEnum.ACTIVITY.getCode().equals(newProduct.getWarehouseProductType())){
            newAc = shopActivitySkuWarehouseProductsService.getListByWarehouseProductId(newProduct.getId());
        }else if(WarehouseProductTypeEnum.SECKILL.getCode().equals(newProduct.getWarehouseProductType())){
            newSeckill = shopSeckillSkuWarehouseProductsService.getListByWarehouseProductId(newProduct.getId());
        }
        if(oldAc != null){
            for(ShopActivitySkuWarehouseProducts shopActivitySkuWarehouseProducts:oldAc){
                shopActivitySkuWarehouseProducts.setWarehouseProductsId(newProduct.getId());
                shopActivitySkuWarehouseProductsService.updateById(shopActivitySkuWarehouseProducts);
            }
        }
        if(newAc != null){
            for(ShopActivitySkuWarehouseProducts shopActivitySkuWarehouseProducts:newAc){
                shopActivitySkuWarehouseProducts.setWarehouseProductsId(oldProduct.getId());
                shopActivitySkuWarehouseProductsService.updateById(shopActivitySkuWarehouseProducts);
            }
        }
        if(oldSeckill != null){
            for(ShopSeckillSkuWarehouseProducts shopActivitySkuWarehouseProducts:oldSeckill){
                shopActivitySkuWarehouseProducts.setWarehouseProductsId(newProduct.getId());
                shopSeckillSkuWarehouseProductsService.updateById(shopActivitySkuWarehouseProducts);
            }
        }
        if(newSeckill != null){
            for(ShopSeckillSkuWarehouseProducts shopActivitySkuWarehouseProducts:newSeckill){
                shopActivitySkuWarehouseProducts.setWarehouseProductsId(oldProduct.getId());
                shopSeckillSkuWarehouseProductsService.updateById(shopActivitySkuWarehouseProducts);
            }
        }
    }

    /**
     * 订单关联关系替换
     */
    public void replaceOrderRfid(ErpWarehouseProducts newProduct,
                                    ErpWarehouseProducts oldProduct){
        LambdaQueryWrapper<ShopOrderWarehouseProducts> queryWrapper = new LambdaQueryWrapper<>();
        queryWrapper.eq(ShopOrderWarehouseProducts::getWarehouseProductsId,newProduct.getId());
        queryWrapper.ne(ShopOrderWarehouseProducts::getIsRefund,1);
        ShopOrderWarehouseProducts newOrder = shopOrderWarehouseProductsService.getOne(queryWrapper);
        queryWrapper = new LambdaQueryWrapper<>();
        queryWrapper.eq(ShopOrderWarehouseProducts::getWarehouseProductsId,oldProduct.getId());
        queryWrapper.ne(ShopOrderWarehouseProducts::getIsRefund,1);
        ShopOrderWarehouseProducts oldOrder = shopOrderWarehouseProductsService.getOne(queryWrapper);
        if(newOrder != null){
            newOrder.setWarehouseProductsId(oldProduct.getId());
            shopOrderWarehouseProductsService.updateById(newOrder);
        }
        if(oldOrder != null){
            oldOrder.setWarehouseProductsId(newProduct.getId());
            shopOrderWarehouseProductsService.updateById(oldOrder);
        }
    }

    public void replaceB2bOrderRfid(ErpWarehouseProducts newProduct,
                                 ErpWarehouseProducts oldProduct){
        ErpB2bOrderDetailRfid newOrder = erpB2bOrderDetailRfidService.getOnGoingByRfid(newProduct.getId());
        ErpB2bOrderDetailRfid oldOrder = erpB2bOrderDetailRfidService.getOnGoingByRfid(oldProduct.getId());
        if(newOrder != null){
            newOrder.setWarehouseProductId(oldProduct.getId());
            newOrder.setRfid(oldProduct.getRfid());
            erpB2bOrderDetailRfidService.updateById(newOrder);
        }
        if(oldOrder != null){
            oldOrder.setWarehouseProductId(newProduct.getId());
            oldOrder.setRfid(newProduct.getRfid());
            erpB2bOrderDetailRfidService.updateById(oldOrder);
        }
    }

    /**
     * 检查 这送货单关联的出仓单是否还有未取消或未完的
     * @param orderDeliveryId
     * @param stockOutId
     * @return
     */
    private boolean checkDeliveryAllStockOut (Long orderDeliveryId, Long stockOutId) {

//        LambdaQueryWrapper<ErpStockOut> lqw = new LambdaQueryWrapper<>();
//        lqw.select(ErpStockOut::getId, ErpStockOut::getStatus);
//        lqw.eq(ErpStockOut::getOrderDeliveryId, orderDeliveryId);
//        lqw.eq(ErpStockOut::getStockOutType, StockOutTypeEnum.SALE.getCode());
//
//        List<ErpStockOut> list =  erpStockOutMapper.selectList(lqw);
//        if (CollectionUtils.isEmpty(list)) {
//            return true;
//        }
//        for (ErpStockOut stockOut : list) {
//            if ((!stockOut.getId().equals(stockOutId))
//                && StockOutStatusEnum.APPROVED.getCode() == stockOut.getStatus()) {
//                return false;
//            }
//        }
//        return true;
        LambdaQueryWrapper<ErpStockOut> lqw = new LambdaQueryWrapper<>();
        lqw.eq(ErpStockOut::getOrderDeliveryId, orderDeliveryId);
        lqw.eq(ErpStockOut::getStockOutType, StockOutTypeEnum.SALE.getCode());
        lqw.eq(ErpStockOut::getStatus,StockOutStatusEnum.APPROVED.getCode());
        lqw.ne(ErpStockOut::getId,stockOutId);
        int count=erpStockOutService.count(lqw);
        return count==0;
    }

    public static void main(String[] args) {

        for (int i =0; i < 6;i++) {
            System.out.println("aaaaa " + i);

            for (int dd =0; dd < 6;dd++) {
                System.out.println("dd " + dd);
                if (dd + i > 3) {
                    break;
                }
            }

        }
    }
}




