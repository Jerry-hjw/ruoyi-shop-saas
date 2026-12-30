package com.ruoyi.erp.service.impl;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.core.toolkit.IdWorker;
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.ruoyi.common.annotation.DLock;
import com.ruoyi.common.enums.SupplierOriginalOrderTypeEnum;
import com.ruoyi.common.enums.SupplierProjectEnum;
import com.ruoyi.erp.common.constant.CacheKeyConstant;
import com.ruoyi.erp.common.enums.ErpSupplierMonthlySettleStatusEnum;
import com.ruoyi.erp.common.enums.WarehouseProductsLiquidationStatusEnum;
import com.ruoyi.model.domain.*;
import com.ruoyi.erp.mapper.ErpSupplierMonthlySettleMapper;
import com.ruoyi.model.ConstituteRfidModel;
import com.ruoyi.model.ErpSupplierMonthlySettleModel;
import com.ruoyi.erp.service.*;
import com.ruoyi.erp.util.ErpCommonUtil;
import com.ruoyi.model.domain.*;
import lombok.RequiredArgsConstructor;
import org.apache.commons.lang3.RandomStringUtils;
import org.apache.commons.lang3.time.DateFormatUtils;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.math.BigDecimal;
import java.util.ArrayList;
import java.util.Date;
import java.util.List;
import java.util.Map;

/**
 * 【供应商月结清算】Service业务层处理
 *
 * @author ruoyi
 * @date 2021-10-21
 */
@Service
@RequiredArgsConstructor(onConstructor_ = @Autowired)
public class ErpSupplierMonthlySettleServiceImpl extends ServiceImpl<ErpSupplierMonthlySettleMapper, ErpSupplierMonthlySettle> implements IErpSupplierMonthlySettleService {

    private final ErpSupplierMonthlySettleMapper supplierMonthlySettleMapper;
    private final IErpSupplierMonthlySettleDetailService supplierMonthlySettleDetailService;
    private final IErpWarehouseProductsService warehouseProductsService;
    private final IErpSupplierAccountService supplierAccountService;
    private final IErpSupplierAccountChangeHistoryService supplierAccountChangeHistoryService;
    private final IErpConstituteService constituteService;

    @Override
    public List<ErpSupplierMonthlySettle> getListByQueryForm(ErpSupplierMonthlySettle queryForm) {
        return supplierMonthlySettleMapper.selectListByQueryForm(queryForm);
    }

    @Override
    public List<ErpSupplierMonthlySettleModel> getErpSupplierMonthlySettleModelList(Long supplierId, Date beginTime, Date endTime) {
        List<ErpSupplierMonthlySettleModel> resultList = new ArrayList<>();

        List<ErpSupplierMonthlySettleModel> supplierMonthlySettleModelList = this.supplierMonthlySettleMapper.selectErpSupplierMonthlySettleModelList(supplierId, beginTime, endTime);
        if (supplierMonthlySettleModelList != null && supplierMonthlySettleModelList.size() > 0) {
            ErpWarehouseProducts setWarehouseProducts;
            for (ErpSupplierMonthlySettleModel model : supplierMonthlySettleModelList) {
                if (model.getProductType() == 1) { // 套装
                    setWarehouseProducts = this.warehouseProductsService.getById(model.getWarehouseProductsId());
                    List<ConstituteRfidModel> constituteRfidModelList = this.constituteService.getListBySetRfid(setWarehouseProducts.getRfid());
                    if (constituteRfidModelList != null && constituteRfidModelList.size() > 0) {
                        ErpSupplierMonthlySettleModel singleSettleModel;

                        ErpWarehouseProducts singleWarehouseProducts;
                        for (ConstituteRfidModel constituteRfidModel : constituteRfidModelList) {
                            singleSettleModel = new ErpSupplierMonthlySettleModel();
                            singleWarehouseProducts = this.warehouseProductsService.getByRfid(constituteRfidModel.getRfid());

                            singleSettleModel.setSupplierId(singleWarehouseProducts.getSupplierId());
                            singleSettleModel.setInPrice(singleWarehouseProducts.getInPrice());
                            singleSettleModel.setOrderId(model.getOrderId());
                            singleSettleModel.setProductId(singleWarehouseProducts.getProductId());
                            singleSettleModel.setSkuStockId(singleWarehouseProducts.getSkuStockId());
                            singleSettleModel.setReceiveTime(model.getReceiveTime());
                            singleSettleModel.setProductType(0);
                            singleSettleModel.setWarehouseProductsId(singleWarehouseProducts.getId());

                            singleSettleModel.setIsSingle(true);

                        }
                    }
                }
                model.setProductPrice(this.getSalePrice(model.getOrderId(), model.getProductId(), model.getSkuStockId()));
                model.setIsSingle(false);
                resultList.add(model);
            }
        }
        return resultList;
    }

    @Override
    public BigDecimal getSalePrice(Long orderId, Long productId, Long skuId) {
        return this.supplierMonthlySettleMapper.selectSalePrice(orderId, productId, skuId);
    }

    /**
     * 月结报表【审核通过】
     */
    @DLock(key = CacheKeyConstant.ACCOUNT_CHANGE)
    @Override
    public void approve(Long id) {
        // ① 清算单状态设为：已成功
        ErpSupplierMonthlySettle settle = super.getById(id);
//        settle.setStatus(ErpSupplierMonthlySettleStatusEnum.SUCCESS.getCode());

        // ② RFID商品：已清算
        List<ErpSupplierMonthlySettleDetail> settleDetailList = this.supplierMonthlySettleDetailService.list(new LambdaQueryWrapper<ErpSupplierMonthlySettleDetail>().eq(ErpSupplierMonthlySettleDetail::getSupplierId, settle.getSupplierId()));
        List<ErpWarehouseProducts> warehouseProductsList = new ArrayList<>();
        for (ErpSupplierMonthlySettleDetail settleDetail : settleDetailList) {
            ErpWarehouseProducts warehouseProducts = this.warehouseProductsService.getById(settleDetail.getWarehouseProductsId());
            warehouseProducts.setLiquidationStatus(WarehouseProductsLiquidationStatusEnum.DONE.getCode());
            warehouseProductsList.add(warehouseProducts);

            if (settleDetail.getCombineWarehouseProductsId() != null) {
                ErpWarehouseProducts combineWarehouseProducts = this.warehouseProductsService.getById(settleDetail.getCombineWarehouseProductsId());
                combineWarehouseProducts.setLiquidationStatus(WarehouseProductsLiquidationStatusEnum.DONE.getCode());
                this.warehouseProductsService.updateById(combineWarehouseProducts);
            }
        }

        // ③ 将钱从供应商账户扣除
        ErpSupplierAccount supplierAccount = this.supplierAccountService.getOne(new LambdaQueryWrapper<ErpSupplierAccount>().eq(ErpSupplierAccount::getSupplierId, settle.getSupplierId()));
        BigDecimal settleAmount = settle.getSettleAmountTotal() == null ? BigDecimal.ZERO : settle.getSettleAmountTotal();
        BigDecimal supplierAvailableBalance = supplierAccount.getAvailableBalance() == null ? BigDecimal.ZERO : supplierAccount.getAvailableBalance();
        supplierAccount.setAvailableBalance(supplierAvailableBalance.subtract(settleAmount));

        // ④ 构建供应商流水
        ErpSupplierAccountChangeHistory supplierHistory = new ErpSupplierAccountChangeHistory();
        supplierHistory.setSupplierAccountId(supplierAccount.getId());
        supplierHistory.setProject(SupplierProjectEnum.MONTHLY_SETTLE.getCode());
        supplierHistory.setOriginalOrderType(SupplierOriginalOrderTypeEnum.SETTLE.getCode());
        supplierHistory.setOriginalNo(settle.getSettleSn());
        supplierHistory.setSerialNo(String.valueOf(IdWorker.getId()));
        supplierHistory.setCreateTime(new Date());
        supplierHistory.setBeforeChangeAmount(supplierAvailableBalance);
        supplierHistory.setWithdrawalAmount(settleAmount.negate());
        supplierHistory.setAfterChangeAmount(supplierAvailableBalance.subtract(settleAmount));

        // ⑤ 持久化
//        super.updateById(settle);
        this.warehouseProductsService.updateBatchById(warehouseProductsList);
        this.supplierAccountService.updateById(supplierAccount);
        this.supplierAccountChangeHistoryService.save(supplierHistory);

    }

    /**
     * 月结报表【审核拒绝】
     */
    @Override
    public void reject(Long id) {
        // ① 清算单状态设为：已拒绝
        ErpSupplierMonthlySettle settle = super.getById(id);
        settle.setStatus(ErpSupplierMonthlySettleStatusEnum.REJECTED.getCode());

        // ② 将相应的RFID设为待清算
        List<ErpSupplierMonthlySettleDetail> settleDetailList = this.supplierMonthlySettleDetailService.list(new LambdaQueryWrapper<ErpSupplierMonthlySettleDetail>().eq(ErpSupplierMonthlySettleDetail::getSupplierId, settle.getSupplierId()));
        List<ErpWarehouseProducts> warehouseProductsList = new ArrayList<>();
        for (ErpSupplierMonthlySettleDetail settleDetail : settleDetailList) {
            ErpWarehouseProducts warehouseProducts = this.warehouseProductsService.getById(settleDetail.getWarehouseProductsId());
            warehouseProducts.setLiquidationStatus(WarehouseProductsLiquidationStatusEnum.READY.getCode());
            warehouseProductsList.add(warehouseProducts);

            if (settleDetail.getCombineWarehouseProductsId() != null) {
                ErpWarehouseProducts combineWarehouseProducts = this.warehouseProductsService.getById(settleDetail.getCombineWarehouseProductsId());
                combineWarehouseProducts.setLiquidationStatus(WarehouseProductsLiquidationStatusEnum.READY.getCode());
                this.warehouseProductsService.updateById(combineWarehouseProducts);
            }
        }

        // ③ 持久化
        super.updateById(settle);
        this.warehouseProductsService.updateBatchById(warehouseProductsList);
    }

    /**
     * 再次清算
     */
    @Override
    public void reSettle(Long id) {
        ErpSupplierMonthlySettle oldSettle = super.getById(id);

        Map<String, Date> dateMap = ErpCommonUtil.getMonthBeginEndDateMap(ErpCommonUtil.formatMonth(String.valueOf(oldSettle.getSettleMonth())));
        Date beginTime = dateMap.get("beginTime");
        Date endTime = dateMap.get("endTime");

        // ① 构建新月结单
        ErpSupplierMonthlySettle newSettle = new ErpSupplierMonthlySettle();
        newSettle.setSettleSn(DateFormatUtils.format(new Date(), "yyyyMMddHHmmssSSS") + RandomStringUtils.randomNumeric(3));
        newSettle.setCreateTime(new Date());
        newSettle.setSettleMonth(oldSettle.getSettleMonth());
        newSettle.setSupplierId(oldSettle.getSupplierId());
        newSettle.setStatus(ErpSupplierMonthlySettleStatusEnum.WAITING_APPROVE.getCode());
        newSettle.setSettleTimeBegin(beginTime);
        newSettle.setSettleTimeEnd(ErpCommonUtil.getYesterday(endTime));
        super.save(newSettle);

        // ② 插入新月结单详情
        BigDecimal totalInPrice = BigDecimal.ZERO;
        ErpSupplierMonthlySettleDetail settleDetail;
        List<ErpSupplierMonthlySettleModel> monthlySettleModelList = this.getErpSupplierMonthlySettleModelList(oldSettle.getSupplierId(), beginTime, endTime);
        for (ErpSupplierMonthlySettleModel monthlySettleModel : monthlySettleModelList) {

            settleDetail = new ErpSupplierMonthlySettleDetail();
            settleDetail.setSupplierMonthlySettleId(newSettle.getId());
            settleDetail.setSupplierId(oldSettle.getSupplierId());
            settleDetail.setInPrice(monthlySettleModel.getInPrice());
            settleDetail.setOrderId(monthlySettleModel.getOrderId());
            settleDetail.setProductId(monthlySettleModel.getProductId());
            settleDetail.setSkuStockId(monthlySettleModel.getSkuStockId());
            settleDetail.setWarehouseProductsId(monthlySettleModel.getWarehouseProductsId());

            settleDetail.setProductPrice(this.supplierMonthlySettleMapper.selectSalePrice(monthlySettleModel.getOrderId(), monthlySettleModel.getProductId(), monthlySettleModel.getSkuStockId()));
            settleDetail.setSettleAmount(settleDetail.getProductPrice().multiply(new BigDecimal("0.95")));
            totalInPrice = totalInPrice.add(settleDetail.getSettleAmount());

            ErpWarehouseProducts warehouseProducts = this.warehouseProductsService.getById(settleDetail.getWarehouseProductsId());
            warehouseProducts.setLiquidationStatus(WarehouseProductsLiquidationStatusEnum.DOING.getCode());
            this.warehouseProductsService.updateById(warehouseProducts);
            this.supplierMonthlySettleDetailService.save(settleDetail);
        }

        // ③ 将新月结单的ID连到旧单
        oldSettle.setNewSettleSn(newSettle.getSettleSn());
        super.updateById(oldSettle);

        // ④ 更新新单的总额
        newSettle.setSettleAmountTotal(totalInPrice);
        super.updateById(newSettle);

    }

}








