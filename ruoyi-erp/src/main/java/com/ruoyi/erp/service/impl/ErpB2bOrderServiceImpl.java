package com.ruoyi.erp.service.impl;

import com.alibaba.fastjson.JSON;
import com.alibaba.fastjson.TypeReference;
import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.core.toolkit.IdWorker;
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.ruoyi.common.annotation.DLock;
import com.ruoyi.common.enums.*;
import com.ruoyi.erp.common.constant.CacheKeyConstant;
import com.ruoyi.erp.common.enums.*;
import com.ruoyi.erp.handler.InventoryHandler;
import com.ruoyi.erp.handler.SubInventoryHandler;
import com.ruoyi.erp.mapper.ErpB2bOrderDetailMapper;
import com.ruoyi.erp.mapper.ErpB2bOrderMapper;
import com.ruoyi.erp.service.*;
import com.ruoyi.erp.tools.ForeignPostTools;
import com.ruoyi.erp.tools.RfidStatusLogTools;
import com.ruoyi.framework.web.service.TokenService;
import com.ruoyi.model.*;
import com.ruoyi.model.api.v1.request.body.foreign.ForeignGetB2bOrderListRequestBody;
import com.ruoyi.model.api.v1.request.body.foreign.ForeignGetOrderDetailRequestBody;
import com.ruoyi.model.api.v1.request.body.foreign.ForeignSavePurchaseRequestBody;
import com.ruoyi.model.api.v1.response.ApiResponse;
import com.ruoyi.model.api.v1.response.body.foreign.ForeignGetB2bOrderListResponseBody;
import com.ruoyi.model.api.v1.response.body.foreign.ForeignGetOrderDetailResponseBody;
import com.ruoyi.model.api.v1.response.body.foreign.ForeignResponseBody;
import com.ruoyi.model.domain.*;
import com.ruoyi.model.exception.ApiErrorCode;
import com.ruoyi.model.exception.ApiException;
import lombok.RequiredArgsConstructor;
import org.apache.commons.lang3.StringUtils;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.BeanUtils;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import javax.servlet.http.HttpServletRequest;
import java.math.BigDecimal;
import java.util.*;

/**
 * 【内部销售单】Service业务层处理
 *
 * @author ruoyi
 * @date 2021-09-22
 */
@Service
@RequiredArgsConstructor(onConstructor_ = @Autowired)
public class ErpB2bOrderServiceImpl extends ServiceImpl<ErpB2bOrderMapper, ErpB2bOrder> implements IErpB2bOrderService {

    private static final Logger log = LoggerFactory.getLogger(ErpB2bOrderServiceImpl.class);
    @Value("${common.platformType}")
    private String platformType;

    private final ErpB2bOrderMapper erpB2bOrderMapper;

    private final TokenService tokenService;

    private final ErpB2bOrderDetailMapper erpB2bOrderDetailMapper;

    private final IErpB2bOrderDetailService erpB2bOrderDetailService;

    private final SubInventoryHandler subInventoryHandler;

    private final IErpWarehouseProductsService erpWarehouseProductsService;

    private final IErpAccountService erpAccountService;

    private final IErpAccountChangeHistoryService erpAccountChangeHistoryService;

    private final IErpB2bOrderDetailRfidService erpB2bOrderDetailRfidService;

    private final InventoryHandler inventoryHandler;

    private final RfidStatusLogTools rfidStatusLogTools;

    private final IErpSubInventoryService erpSubInventoryService;

    private final IErpPlatformService erpPlatformService;

    private final ForeignPostTools foreignPostTools;

    private final IErpShopProductCombinRemovableService shopProductCombinRemovableService;
    private final IErpShopProductAttributeService shopProductAttributeService;
    private final IErpShopProductAttributeValueService shopProductAttributeValueService;
    private final IErpShopOverseasWarehouseService shopOverseasWarehouseService;
    private final IErpShopDomesticWarehouseService shopDomesticWarehouseService;
    private final IErpShopBondedWarehouseService shopBondedWarehouseService;
    private final IErpWarehouseService erpWarehouseService;
    private final IErpShopProductService erpShopProductService;


    @Override
    public List<B2bOrderModel> getB2bOrderList(B2bOrderModel b2bOrderModel) {
        return erpB2bOrderMapper.getB2bOrderList(b2bOrderModel);
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public void saveB2bOrder(B2bOrderModel b2bOrderModel, HttpServletRequest request) {
        ErpB2bOrder b2bOrder;
        if (b2bOrderModel.getB2bOrderId() == null) {
            ErpPlatform platform = erpPlatformService.getByTips(platformType);
            b2bOrder = new ErpB2bOrder();
            b2bOrder.setWarehouseId(b2bOrderModel.getWarehouseId());
            b2bOrder.setWarehouseSubId(b2bOrderModel.getWarehouseSubId());
            b2bOrder.setCustomerId(b2bOrderModel.getCustomerId());
            b2bOrder.setPaymentType(b2bOrderModel.getPaymentType());
            b2bOrder.setCreateTime(new Date());
            b2bOrder.setRemark(b2bOrderModel.getRemark());
            b2bOrder.setStatus(ErpB2bOrderStatusEnum.CREATED.getCode());
            b2bOrder.setCreator(this.tokenService.getLoginUser(request).getUser().getId());
            b2bOrder.setToPlatformId(b2bOrderModel.getToPlatformId());
            b2bOrder.setFromPlatformId(platform.getId());
            b2bOrder.setToWarehouseType(b2bOrderModel.getToWarehouseType());
            this.save(b2bOrder);
        } else {
            b2bOrder = getById(b2bOrderModel.getB2bOrderId());
            b2bOrder.setWarehouseId(b2bOrderModel.getWarehouseId());
            b2bOrder.setWarehouseSubId(b2bOrderModel.getWarehouseSubId());
            b2bOrder.setCustomerId(b2bOrderModel.getCustomerId());
            b2bOrder.setPaymentType(b2bOrderModel.getPaymentType());
            b2bOrder.setRemark(b2bOrderModel.getRemark());
            b2bOrder.setCreator(this.tokenService.getLoginUser(request).getUser().getId());
            b2bOrder.setToPlatformId(b2bOrderModel.getToPlatformId());
            b2bOrder.setToWarehouseType(b2bOrderModel.getToWarehouseType());
            this.updateById(b2bOrder);
            LambdaQueryWrapper<ErpB2bOrderDetail> lqy = new LambdaQueryWrapper<>();
            lqy.eq(ErpB2bOrderDetail::getB2bOrderId, b2bOrder.getId());
            erpB2bOrderDetailMapper.delete(lqy);
        }
        if (StringUtils.isNotBlank(b2bOrderModel.getB2bOrder())) {
            saveDetail(b2bOrder, b2bOrderModel.getB2bOrder());
        }
    }

    @Override
    public B2bOrderModel getB2bOrderBy(Long id) {
        ErpB2bOrder b2bOrder = getById(id);
        B2bOrderModel b2bOrderModel = new B2bOrderModel();
        b2bOrderModel.setB2bOrderId(b2bOrder.getId());
        BeanUtils.copyProperties(b2bOrder, b2bOrderModel);
        List<B2bOrderDetailModel> b2bOrderDetailModels = new ArrayList<>();
        List<B2bOrderDetailModel> b2bOrderDetailList = erpB2bOrderDetailMapper.getB2bOrderDetailList(b2bOrder.getId());
        for (B2bOrderDetailModel orderDetailModel : b2bOrderDetailList) {
            B2bOrderDetailModel b2bOrderDetailModel = new B2bOrderDetailModel();
            BeanUtils.copyProperties(orderDetailModel, b2bOrderDetailModel);
            ErpSubInventory subInventory = erpSubInventoryService.getSubInventory(b2bOrder.getWarehouseId(), b2bOrder.getWarehouseSubId(), orderDetailModel.getProductId(), orderDetailModel.getSkuStockId());
            if (subInventory != null) {
                b2bOrderDetailModel.setLockQuantity(subInventory.getLockQuantity());
                b2bOrderDetailModel.setStockQuantity(subInventory.getStockQuantity());
            }
            b2bOrderDetailModels.add(b2bOrderDetailModel);
        }
        b2bOrderModel.setB2bOrderDetailModelList(b2bOrderDetailModels);
        String json = JSON.toJSONString(b2bOrderDetailModels);
        b2bOrderModel.setB2bOrder(json);
        return b2bOrderModel;
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public void auditPass(B2bOrderModel b2bOrderModel, HttpServletRequest request) {
        ErpB2bOrder b2bOrder = getById(b2bOrderModel.getB2bOrderId());
        //检查内部销售单
        checkB2bOrder(b2bOrder);

        b2bOrder.setApproveTime(new Date());
        b2bOrder.setApprove(this.tokenService.getLoginUser(request).getUser().getId());
        b2bOrder.setStatus(ErpB2bOrderStatusEnum.APPROVD.getCode());
        //冻结库存以及生成流水记录
        b2bOrderHandle(b2bOrderModel);

        //获取内部销售单详情
        List<ErpB2bOrderDetail> b2bOrderDetailList = erpB2bOrderDetailService.list(new LambdaQueryWrapper<ErpB2bOrderDetail>()
                .eq(ErpB2bOrderDetail::getB2bOrderId, b2bOrder.getId()));
        if(b2bOrderDetailList.isEmpty()){
            throw new RuntimeException("该内部销售单商品信息为空");
        }

        for (ErpB2bOrderDetail erpB2bOrderDetail : b2bOrderDetailList) {
            if (erpB2bOrderDetail.getPrice().compareTo(BigDecimal.ZERO) < 1) {
                throw new RuntimeException("产品：" + erpB2bOrderDetail.getProductId() + "的内部销售价尚未填写，不能通过审核！");
            }
        }

        this.updateById(b2bOrder);
        handleSavePurchase(b2bOrder);
    }

    private void saveInStockCost(B2bOrderModel erpB2bOrder, List<ErpB2bOrderDetail> b2bOrderDetailList) {
        List<B2bOrderDetailModel> b2bOrderDetailModelList = JSON.parseObject(erpB2bOrder.getB2bOrder(), new TypeReference<List<B2bOrderDetailModel>>() {
        });

        ErpB2bOrderDetail b2bOrderDetail;
        List<ErpB2bOrderDetail> updateList = new ArrayList<>();
        if (b2bOrderDetailModelList != null && b2bOrderDetailModelList.size() > 0) {
            for (B2bOrderDetailModel orderDetailModel : b2bOrderDetailModelList) {
                if (orderDetailModel.getInStockCost().compareTo(BigDecimal.ZERO) > 0) {
                    b2bOrderDetail = getB2bOrderDetail(b2bOrderDetailList, orderDetailModel.getId());
                    if (b2bOrderDetail != null) {
                        b2bOrderDetail.setInStockCost(orderDetailModel.getInStockCost());
                        updateList.add(b2bOrderDetail);
                    }
                }else{
                    throw new RuntimeException("入仓成本价必须大于0");
                }
            }
            if (updateList.size() > 0) {
                erpB2bOrderDetailService.updateBatchById(updateList);
            }
        }

    }

    private ErpB2bOrderDetail getB2bOrderDetail(List<ErpB2bOrderDetail> b2bOrderDetailList, long itemId) {
        ErpB2bOrderDetail result = null;
        for (ErpB2bOrderDetail erpB2bOrderDetail : b2bOrderDetailList) {
            if (erpB2bOrderDetail.getId() == itemId) {
                result = erpB2bOrderDetail;
                break;
            }
        }
        return result;
    }

    private void saveDetail(ErpB2bOrder erpB2bOrder, String b2bOrder) {
        List<B2bOrderDetailModel> b2bOrderDetailModelList = JSON.parseObject(b2bOrder, new TypeReference<List<B2bOrderDetailModel>>() {
        });
        List<ErpB2bOrderDetail> updateList = new ArrayList<>();
        BigDecimal salesPrice;
        if (b2bOrderDetailModelList != null && b2bOrderDetailModelList.size() > 0) {
            for (B2bOrderDetailModel orderDetailModel : b2bOrderDetailModelList) {
                salesPrice = orderDetailModel.getPrice();
                if (salesPrice != null && salesPrice.compareTo(BigDecimal.ZERO) > 0) {
                    ErpB2bOrderDetail b2bOrderDetail = new ErpB2bOrderDetail();
                    b2bOrderDetail.setB2bOrderId(erpB2bOrder.getId());
                    b2bOrderDetail.setProductId(orderDetailModel.getProductId());
                    b2bOrderDetail.setProductCode(orderDetailModel.getProductCode());
                    b2bOrderDetail.setSkuStockId(orderDetailModel.getSkuStockId());
                    b2bOrderDetail.setUnitId(orderDetailModel.getUnitId());
                    b2bOrderDetail.setCostPrice(orderDetailModel.getCostPrice());
                    b2bOrderDetail.setPrice(salesPrice);
                    b2bOrderDetail.setQuantity(orderDetailModel.getQuantity());
                    b2bOrderDetail.setTotalAmount(salesPrice.multiply(new BigDecimal(orderDetailModel.getQuantity())));
                    updateList.add(b2bOrderDetail);

                } else {
                    throw new RuntimeException("商品：" + orderDetailModel.getProductId() + " 的销售价必须大于0");
                }
            }
            erpB2bOrderDetailService.saveBatch(updateList);
        }
    }

    private void checkB2bOrder(ErpB2bOrder b2bOrder) {
        if (b2bOrder == null) {
            throw new RuntimeException("该内部销售单不存在");
        }
        if (!b2bOrder.getStatus().equals(ErpB2bOrderStatusEnum.CREATED.getCode())) {
            throw new RuntimeException("该内部销售单不处于待审批状态");
        }
    }

    /**
     * 内部销售单审核通过处理
     *
     * @param b2bOrderModel
     */
    private synchronized void b2bOrderHandle(B2bOrderModel b2bOrderModel) {
        List<ErpB2bOrderDetail> b2bOrderDetailList = erpB2bOrderDetailService.list(new LambdaQueryWrapper<ErpB2bOrderDetail>()
                .eq(ErpB2bOrderDetail::getB2bOrderId, b2bOrderModel.getB2bOrderId()));
        if (b2bOrderDetailList != null && b2bOrderDetailList.size() > 0) {
            //1.rfid列表变成待出货状态, 并返回待出货的列表
            List<ErpB2bOrderDetailRfid> b2bOrderDetailRfidList = updateRfidStatusAndGetList(b2bOrderModel, b2bOrderDetailList);
            //2.冻结库存
            handleOrderInventory(b2bOrderModel, b2bOrderDetailList, b2bOrderDetailRfidList);
            //3.生成账户流水
            generateAccountChangeHistory(b2bOrderModel, b2bOrderDetailList);
        }
    }

    public void revokeB2bOrderHandle(Long orderId, Long warehouseId) {
        List<ErpWarehouseProducts> warehouseProducts = revokeUpdateRfidStatusAndGetList(orderId);
        revokeHandleOrderInventory(orderId, warehouseId, warehouseProducts);
        revokeGenerateAccountChangeHistory(orderId);
    }


    @DLock(key = CacheKeyConstant.STOCK_LOCK)
    public void handleOrderInventory(B2bOrderModel b2bOrderModel, List<ErpB2bOrderDetail> b2bOrderDetailList,
                                     List<ErpB2bOrderDetailRfid> b2bOrderDetailRfidList) {
        for (ErpB2bOrderDetail b2bOrderDetail : b2bOrderDetailList) {
            inventoryHandler.updateInventoryAndCreateHistory(b2bOrderModel.getWarehouseId(), b2bOrderDetail.getProductId(), b2bOrderDetail.getSkuStockId(),
                    SourceTypeEnums.b2bOrder.getCode(), b2bOrderModel.getId(), "", b2bOrderDetail.getUnitId(),
                    ShopProductType.SINGPRODUCT.getCode(), -b2bOrderDetail.getQuantity(), b2bOrderDetail.getQuantity(), 0);
        }

        //更新子仓库库存，记录子仓库流水
        Map<String, SubInventorModel> oSubWarehouses = new HashMap<>();
        ErpWarehouseProducts erpWarehouseProducts;
        String mapKey;
        SubInventorModel subInventorModel;
        for (ErpB2bOrderDetailRfid detailRfid : b2bOrderDetailRfidList) {
            erpWarehouseProducts = detailRfid.getWarehouseProducts();

            mapKey = erpWarehouseProducts.getSubwarehouseKey();
            subInventorModel = oSubWarehouses.get(mapKey);
            if (subInventorModel == null) {
                subInventorModel = new SubInventorModel(erpWarehouseProducts.getWarehouseId(), erpWarehouseProducts.getWarehouseSubId(),
                        erpWarehouseProducts.getProductId(), erpWarehouseProducts.getSkuStockId(), 1L, erpWarehouseProducts.getUnitId(),
                        erpWarehouseProducts.getProductType());
                oSubWarehouses.put(mapKey, subInventorModel);
            } else {
                subInventorModel.setQty(subInventorModel.getQty() + 1);
            }
        }

        for (Map.Entry<String, SubInventorModel> oitem : oSubWarehouses.entrySet()) {
            subInventorModel = oitem.getValue();
            subInventoryHandler.updateSubInventoryAndCreateHistory(
                    subInventorModel.getWarehouseId(),
                    subInventorModel.getWarehouseSubId(),
                    subInventorModel.getProductId(),
                    subInventorModel.getSkuStockId(),
                    SourceTypeEnums.b2bOrder.getCode(),
                    b2bOrderModel.getId(),
                    "",
                    subInventorModel.getUnitId(),
                    subInventorModel.getProductType(),
                    -subInventorModel.getQty().intValue(),
                    subInventorModel.getQty().intValue(),
                    0);
        }
    }

    @DLock(key = CacheKeyConstant.STOCK_LOCK)
    public void revokeHandleOrderInventory(Long orderId, Long warehouseId, List<ErpWarehouseProducts> erpWarehouseProductList) {
        for (ErpB2bOrderDetail b2bOrderDetail : erpB2bOrderDetailService.getListById(orderId)) {
            inventoryHandler.updateInventoryAndCreateHistory(warehouseId, b2bOrderDetail.getProductId(), b2bOrderDetail.getSkuStockId(),
                    SourceTypeEnums.b2bOrder.getCode(), orderId, "", b2bOrderDetail.getUnitId(),
                    ShopProductType.SINGPRODUCT.getCode(), b2bOrderDetail.getQuantity(), -b2bOrderDetail.getQuantity(), 0);
        }

        //更新子仓库库存，记录子仓库流水
        Map<String, SubInventorModel> oSubWarehouses = new HashMap<>();
        String mapKey;
        SubInventorModel subInventorModel;
        for (ErpWarehouseProducts warehouseProduct : erpWarehouseProductList) {
            mapKey = warehouseProduct.getSubwarehouseKey();
            subInventorModel = oSubWarehouses.get(mapKey);
            if (subInventorModel == null) {
                subInventorModel = new SubInventorModel(warehouseProduct.getWarehouseId(), warehouseProduct.getWarehouseSubId(),
                        warehouseProduct.getProductId(), warehouseProduct.getSkuStockId(), 1L, warehouseProduct.getUnitId(),
                        warehouseProduct.getProductType());
                oSubWarehouses.put(mapKey, subInventorModel);
            } else {
                subInventorModel.setQty(subInventorModel.getQty() + 1);
            }
        }

        for (Map.Entry<String, SubInventorModel> oitem : oSubWarehouses.entrySet()) {
            subInventorModel = oitem.getValue();
            subInventoryHandler.updateSubInventoryAndCreateHistory(
                    subInventorModel.getWarehouseId(),
                    subInventorModel.getWarehouseSubId(),
                    subInventorModel.getProductId(),
                    subInventorModel.getSkuStockId(),
                    SourceTypeEnums.b2bOrder.getCode(),
                    orderId,
                    "",
                    subInventorModel.getUnitId(),
                    subInventorModel.getProductType(),
                    subInventorModel.getQty().intValue(),
                    -subInventorModel.getQty().intValue(),
                    0);
        }
    }


    @DLock(key = CacheKeyConstant.WAREHOUSE_PRODUCT_UPDATE)
    private List<ErpWarehouseProducts> revokeUpdateRfidStatusAndGetList(Long orderId) {
        List<String> rfidList = erpB2bOrderDetailRfidService.getRfidListById(orderId);
        List<ErpWarehouseProducts> warehouseProducts = erpWarehouseProductsService.getListByRfidList(rfidList);
        Date now = new Date();
        for (ErpWarehouseProducts erpWarehouseProducts : warehouseProducts) {
            Long logId = this.rfidStatusLogTools.save(erpWarehouseProducts, "内部销售(原)", RfidStatusLogOperateTypeEnum.B2B.getCode(), orderId.toString());
            erpWarehouseProducts.setStatus(WarehouseProductsStatusEnum.TO_SALE.getCode());
            erpWarehouseProducts.setUpdateTime(now);
            erpWarehouseProductsService.updateById(erpWarehouseProducts);
            this.rfidStatusLogTools.save(erpWarehouseProducts, "内部销售(新)", RfidStatusLogOperateTypeEnum.B2B.getCode(), orderId.toString(), logId);
        }
        return warehouseProducts;
    }

    @DLock(key = CacheKeyConstant.WAREHOUSE_PRODUCT_UPDATE)
    private List<ErpB2bOrderDetailRfid> updateRfidStatusAndGetList(B2bOrderModel b2bOrderModel, List<ErpB2bOrderDetail> b2bOrderDetailList) {
        List<ErpWarehouseProducts> erpWarehouseProductsList;
        List<ErpB2bOrderDetailRfid> erpB2bOrderDetailRfidList = new ArrayList<>();
        ErpWarehouseProducts erpWarehouseProducts;
        Date now = new Date();
        for (ErpB2bOrderDetail b2bOrderDetail : b2bOrderDetailList) {
            erpWarehouseProductsList = erpWarehouseProductsService.getByProductInfoStatusAndType(b2bOrderModel.getWarehouseId(), b2bOrderModel.getWarehouseSubId(),
                    b2bOrderDetail.getProductId(), b2bOrderDetail.getSkuStockId(),
                    WarehouseProductsStatusEnum.TO_SALE.getCode(), WarehouseProductTypeEnum.COMMON.getCode());
            if (erpWarehouseProductsList == null || erpWarehouseProductsList.size() == 0) {
                throw new RuntimeException("编号为：" + b2bOrderDetail.getProductId() + " 的商品找不到对应的RFID列表");
            }
            for (int i = 0; i < b2bOrderDetail.getQuantity(); i++) {
                erpWarehouseProducts = erpWarehouseProductsList.get(i);
                Long logId = this.rfidStatusLogTools.save(erpWarehouseProducts, "内部销售(原)", RfidStatusLogOperateTypeEnum.B2B.getCode(), b2bOrderDetail.getId().toString());
                erpWarehouseProducts.setStatus(WarehouseProductsStatusEnum.TO_OUT.getCode());
                erpWarehouseProducts.setUpdateTime(now);
                ErpB2bOrderDetailRfid b2bOrderDetailRfid = saveB2bOrderDetailRfid(b2bOrderModel.getB2bOrderId(), b2bOrderDetail.getId(), erpWarehouseProducts);
                b2bOrderDetailRfid.setWarehouseProducts(erpWarehouseProducts);
                erpWarehouseProductsService.updateById(erpWarehouseProducts);
                this.rfidStatusLogTools.save(erpWarehouseProducts, "内部销售(新)", RfidStatusLogOperateTypeEnum.B2B.getCode(), b2bOrderDetail.getId().toString(), logId);
                erpB2bOrderDetailRfidList.add(b2bOrderDetailRfid);
            }
        }
        return erpB2bOrderDetailRfidList;
    }

    private ErpB2bOrderDetailRfid saveB2bOrderDetailRfid(Long b2bOrderId, Long b2bOrderDetailId, ErpWarehouseProducts erpWarehouseProducts) {
        if (StringUtils.isEmpty(erpWarehouseProducts.getRfid())) {
            throw new RuntimeException("编号为：" + erpWarehouseProducts.getProductId() + "的商品的RFID为空");
        }
        ErpB2bOrderDetailRfid b2bOrderDetailRfid = new ErpB2bOrderDetailRfid();
        b2bOrderDetailRfid.setB2bOrderId(b2bOrderId);
        b2bOrderDetailRfid.setB2bOrderDetailId(b2bOrderDetailId);
        b2bOrderDetailRfid.setWarehouseProductId(erpWarehouseProducts.getId());
        b2bOrderDetailRfid.setRfid(erpWarehouseProducts.getRfid());
        erpB2bOrderDetailRfidService.save(b2bOrderDetailRfid);
        return b2bOrderDetailRfid;
    }

    @DLock(key = CacheKeyConstant.ACCOUNT_CHANGE)
    public void generateAccountChangeHistory(B2bOrderModel b2bOrderModel, List<ErpB2bOrderDetail> b2bOrderDetailList) {

        // 判断是否已经生成账户流水，如果已生成则不需要重新生成
        int count = erpAccountChangeHistoryService.count(new LambdaQueryWrapper<ErpAccountChangeHistory>()
                .eq(ErpAccountChangeHistory::getOriginalNo, b2bOrderModel.getB2bOrderId())
                .eq(ErpAccountChangeHistory::getOriginalOrderType, OriginalOrderTypeEnum.B2B_ORDER.getCode()));
        if (count > 0) {
            return;
        }

        //计算内部销售商品总额
        Profit profit = getProfit(b2bOrderDetailList);

        // 流水记录 list, 计算完成后该 list 里流水记录实体按照顺序持久化到数据库
        List<ErpAccountChangeHistory> recordList = new ArrayList<>();
        HashSet<ErpAccount> accountList = new HashSet<>();
        ErpAccountChangeHistory record;

        // 平台清算户
        ErpAccount platformCollectionAccount = this.erpAccountService.getSystemAccountByAccountNo(SystemAccountEnum.PLATFORM_COLLECTION_ACCOUNT.getCode());
        // 货款户
        ErpAccount paymentForGoodsAccount = this.erpAccountService.getSystemAccountByAccountNo(SystemAccountEnum.PLATFORM_PAYMENT_FOR_GOODS_ACCOUNT.getCode());
        // 平台利润户
        ErpAccount platformProfitAccount = this.erpAccountService.getSystemAccountByAccountNo(SystemAccountEnum.PLATFORM_PROFIT_ACCOUNT.getCode());

        //① 清算户            进   交易收款         -->（消费者-   清算户+）

        record = createSystemAccountChangeHistory(platformCollectionAccount, profit.getTotalProfit().add(profit.getPaymentForGoods()), ProjectEnum.TRADE_COLLECTION.getCode(), OriginalOrderTypeEnum.B2B_ORDER.getCode(), b2bOrderModel.getB2bOrderId());
        recordList.add(record);
        accountList.add(platformCollectionAccount);

        //② 货款户            进   货款              -->（清算户-   货款户+）
        // (1).生成一条 平台清算户 出金 记录，金额为进货款
        BigDecimal paymentForGoodsAmount = profit.getPaymentForGoods(); //总货款
        record = createSystemAccountChangeHistory(platformCollectionAccount, paymentForGoodsAmount.negate(), ProjectEnum.TRADE_GOODS_MONEY.getCode(), OriginalOrderTypeEnum.B2B_ORDER.getCode(), b2bOrderModel.getB2bOrderId());
        recordList.add(record);
        // (2). 生成一条 平台货款户 入金 记录，金额为进货款
        record = createSystemAccountChangeHistory(paymentForGoodsAccount, paymentForGoodsAmount, ProjectEnum.TRADE_GOODS_MONEY.getCode(), OriginalOrderTypeEnum.B2B_ORDER.getCode(), b2bOrderModel.getB2bOrderId());
        recordList.add(record);
        accountList.add(paymentForGoodsAccount);

        //③ 平台利润户        进   平台利润         -->（清算户-   平台利润户+）
        int totalProfit = profit.getTotalProfit().signum();
        if (totalProfit > 0) {
            // (1).生成一条平台清算户支出金额记录，金额为总利润
            record = createSystemAccountChangeHistory(platformCollectionAccount, profit.getTotalProfit().abs().negate(), ProjectEnum.TRADE_PROFIT.getCode(), OriginalOrderTypeEnum.B2B_ORDER.getCode(), b2bOrderModel.getB2bOrderId());
            recordList.add(record);
            // (2).生成一条平台利润户存入金额记录，金额为总利润，如果为负则生成的是：平台利润户支出记录
            record = createSystemAccountChangeHistory(platformProfitAccount, profit.getTotalProfit(), ProjectEnum.TRADE_PROFIT.getCode(), OriginalOrderTypeEnum.B2B_ORDER.getCode(), b2bOrderModel.getB2bOrderId());
            recordList.add(record);
            accountList.add(platformProfitAccount);
        }

        //持久化
        erpAccountService.updateBatchById(accountList);
        erpAccountChangeHistoryService.saveBatch(recordList);
    }

    @DLock(key = CacheKeyConstant.ACCOUNT_CHANGE)
    public void revokeGenerateAccountChangeHistory(Long orderId) {
        // 流水记录 list, 计算完成后该 list 里流水记录实体按照顺序持久化到数据库
        List<ErpAccountChangeHistory> oldRecordList =erpAccountChangeHistoryService.getByNoAndType(orderId.toString(), OriginalOrderTypeEnum.B2B_ORDER.getCode());
        for (ErpAccountChangeHistory history : oldRecordList){
            ErpAccount account = erpAccountService.getById(history.getAccountId());
            BigDecimal amount = (history.getDepositedAmount() == null ? history.getWithdrawalAmount() : history.getDepositedAmount()).negate();
            ErpAccountChangeHistory record = createSystemAccountChangeHistory(account, amount, ProjectEnum.TRADE_COLLECTION_REFUND.getCode(), OriginalOrderTypeEnum.B2B_ORDER.getCode(), orderId);
            erpAccountService.updateById(account);
            erpAccountChangeHistoryService.save(record);
        }
    }


    @Override
    public List<B2bOrderModel> handleB2bOrderListByOrderModel(B2bOrderModel b2bOrderModel) {
        List<B2bOrderModel> list = new ArrayList<>();
        ErpPlatform currentPlatform = erpPlatformService.getByTips(platformType);
        List<ErpPlatform> platformList = erpPlatformService.list();
        ForeignGetB2bOrderListRequestBody body = new ForeignGetB2bOrderListRequestBody();
        BeanUtils.copyProperties(b2bOrderModel, body);
        for (ErpPlatform platform : platformList) {
            if (!Objects.equals(currentPlatform.getId(), platform.getId())) {
                try {
                    String url = platform.getApiUrl()+"/shop-foreign/innerSale/getB2bOrderList";
                    String resp = foreignPostTools.postToCenter(url,currentPlatform.getId(),platform.getApiKey(), body);
                    ApiResponse<ForeignGetB2bOrderListResponseBody> apiResponse = JSON.parseObject(resp, new TypeReference<ApiResponse<ForeignGetB2bOrderListResponseBody>>(){});
                    if(apiResponse.getHead().getCode().equals(ApiErrorCode.CODE_00.getCode())) {
                        list.addAll(apiResponse.getBody().getB2bOrderModelList());
                    }
                }catch (Exception ignored){
                }
            }
        }

        Collections.sort(list, new Comparator<B2bOrderModel>() {
            @Override
            public int compare(B2bOrderModel o1, B2bOrderModel o2) {
                return o2.getCreateTime().compareTo(o1.getCreateTime());
            }
        });
        return list;
    }

    private Profit getProfit(List<ErpB2bOrderDetail> b2bOrderDetailList) {
        Profit profit = new Profit();
        //计算成本价（内部销售单每件商品成本价总和） 和 总收款（内部销售单每件商品销售价总和）
        Map<String, BigDecimal> map = getCostPriceAndTotalAmount(b2bOrderDetailList);

        //利润 总收款 - 成本价
        BigDecimal totalProfit = map.get("totalIncomeAmount").subtract(map.get("paymentForGoods"));

        profit.setTotalProfit(totalProfit);
        profit.setPlatformProfit(totalProfit);
        profit.setPaymentForGoods(map.get("paymentForGoods"));
        return profit;
    }

    private Map<String, BigDecimal> getCostPriceAndTotalAmount(List<ErpB2bOrderDetail> b2bOrderDetailList) {
        Map<String, BigDecimal> map = new HashMap<>();
        BigDecimal paymentForGoods = BigDecimal.ZERO;
        BigDecimal totalIncomeAmount = BigDecimal.ZERO;
        BigDecimal qty;
        for (ErpB2bOrderDetail b2bOrderDetail : b2bOrderDetailList) {
            qty = new BigDecimal(b2bOrderDetail.getQuantity());
            paymentForGoods = paymentForGoods.add(b2bOrderDetail.getCostPrice().multiply(qty));
            totalIncomeAmount = totalIncomeAmount.add(b2bOrderDetail.getPrice().multiply(qty));
        }
        map.put("paymentForGoods", paymentForGoods);
        map.put("totalIncomeAmount", totalIncomeAmount);
        return map;
    }

    private ErpAccountChangeHistory createSystemAccountChangeHistory(ErpAccount platformCollectionAccount, BigDecimal totalProfit, Integer projectType, Integer originalOrderType, Long b2bOrderId) {
        ErpAccountChangeHistory accountChangeHistory = new ErpAccountChangeHistory();
        accountChangeHistory.setAccountId(platformCollectionAccount.getId());
        accountChangeHistory.setSubAccountType(SubAccountTypeEnum.AVAILABLE_BALANCE.getCode());
        accountChangeHistory.setProject(projectType);
        accountChangeHistory.setOriginalOrderType(originalOrderType);
        accountChangeHistory.setOriginalNo(String.valueOf(b2bOrderId));

        //流水号
        accountChangeHistory.setSerialNo(String.valueOf(IdWorker.getId()));
        // 变动前金额 - 拿系统账户的可用余额
        accountChangeHistory.setBeforeChangeAmount(platformCollectionAccount.getAvailableBalance());
        if (totalProfit.doubleValue() > 0) {
            //存入金额
            accountChangeHistory.setDepositedAmount(totalProfit);
        } else {
            //支出金额
            accountChangeHistory.setWithdrawalAmount(totalProfit);
        }
        //变动后金额
        accountChangeHistory.setAfterChangeAmount(platformCollectionAccount.getAvailableBalance().add(totalProfit));
        //更新系统账户可用余额
        platformCollectionAccount.setAvailableBalance(accountChangeHistory.getAfterChangeAmount());
        accountChangeHistory.setCreateTime(new Date());
        accountChangeHistory.setIsNeedUnfreeze(NeedUnFreezeEnum.NOT_NEED.getCode());
        return accountChangeHistory;
    }


    ////调用平台对外方法-新增内部销售采购单
    public void handleSavePurchase(ErpB2bOrder b2bOrder){
        ErpPlatform platform = erpPlatformService.getById(b2bOrder.getToPlatformId());
        ErpPlatform currentPlatform = erpPlatformService.getByTips(this.platformType);
        ForeignSavePurchaseRequestBody body = new ForeignSavePurchaseRequestBody();
        body.setB2bPurchaseOrderSn(b2bOrder.getId().toString());
        body.setCreator(b2bOrder.getCreator());
        body.setFormPlatformId(currentPlatform.getId());
        body.setCurrency(currentPlatform.getCurrency());
        body.setWarehouseType(b2bOrder.getToWarehouseType());

        List<B2bOrderDetailModel> detailModelList = erpB2bOrderDetailService.getErpB2bOrderDetail(b2bOrder.getId());
        if(detailModelList == null){
            throw new ApiException(ApiErrorCode.CODE_02.getCode(), "订单不存在");
        }

        //商品详情
        List<ErpB2bPurchaseOrderDetailModel> postDetailModelList = new ArrayList<>();
        for (B2bOrderDetailModel model : detailModelList ){
            model.setCapacity(getAttribute(model.getProductAttributeCategoryId(), model.getProductId(), b2bOrder.getWarehouseId(), "容量"));
            model.setYear(getAttribute(model.getProductAttributeCategoryId(), model.getProductId(), b2bOrder.getWarehouseId(), "年份"));
            model.setPackingQty(1);

            if(model.getIsRemovable().equals(1)){
                ErpShopProductCombinRemovable combinRemovable = shopProductCombinRemovableService.getByMainProduct(model.getProductId());
                if(combinRemovable != null){
                    model.setPackingQty(combinRemovable.getProductCombinStock());
                    InnerSaleProductModel productModel =  erpShopProductService.getInnerProduct(combinRemovable.getProductCombinId());
                    productModel.setCombinStock(shopProductCombinRemovableService.getByMainProduct(model.getProductId()).getProductCombinStock());
                    productModel.setCapacity(getAttribute(productModel.getProductAttributeCategoryId(), productModel.getProductId(), b2bOrder.getWarehouseId(), "容量"));
                    productModel.setYear(getAttribute(productModel.getProductAttributeCategoryId(), productModel.getProductId(), b2bOrder.getWarehouseId(), "年份"));
                    model.setProductCombin(productModel);
                }
            }
            ErpB2bPurchaseOrderDetailModel detailModel = new ErpB2bPurchaseOrderDetailModel();
            BeanUtils.copyProperties(model, detailModel);
            postDetailModelList.add(detailModel);
        }
        body.setB2bPurchaseOrderDetailList(postDetailModelList);


        String resp = foreignPostTools.postToCenter(platform.getApiUrl()+"/shop-foreign/innerSale/addPurchase", currentPlatform.getId(), platform.getApiKey(), body);
        ApiResponse<ForeignResponseBody> apiResponse = JSON.parseObject(resp, new TypeReference<ApiResponse<ForeignResponseBody>>(){});
        if(apiResponse == null) {
            throw new RuntimeException("添加内部采购单失败");
        }
        if(!apiResponse.getHead().getCode().equals(ApiErrorCode.CODE_00.getCode())){
            throw new RuntimeException(apiResponse.getHead().getMessage());
        }
    }

    private String getAttribute(Long aId, Long productId, Long warehouseId, String name){
        ErpShopProductAttribute pAttribute = shopProductAttributeService.getByNameAndType(aId, name, 1);
        if (pAttribute != null) {
            Integer warehouseType = erpWarehouseService.getWarehouseType(warehouseId);
            Long productWarehouseId;
            if (warehouseType.equals(WarehouseTypeEnum.BONDED.getCode())) {
                productWarehouseId = shopBondedWarehouseService.getOneByProductId(productId).getId();
            } else if (warehouseType.equals(WarehouseTypeEnum.DOMESTIC.getCode())) {
                productWarehouseId = shopDomesticWarehouseService.getOneByProductId(productId).getId();
            } else {
                productWarehouseId = shopOverseasWarehouseService.getOneByProductId(productId).getId();
            }
            ErpShopProductAttributeValue attributeValue = shopProductAttributeValueService.getOneAttribute(productWarehouseId, warehouseType, pAttribute.getId());
            if(attributeValue != null){
                return attributeValue.getValue();
            }
        }
        return null;
    }

}
