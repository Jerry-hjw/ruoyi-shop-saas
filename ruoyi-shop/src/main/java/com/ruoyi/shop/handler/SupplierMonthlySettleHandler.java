package com.ruoyi.shop.handler;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.ruoyi.erp.common.enums.ErpSupplierMonthlySettleStatusEnum;
import com.ruoyi.erp.common.enums.WarehouseProductsLiquidationStatusEnum;
import com.ruoyi.model.domain.ErpSupplier;
import com.ruoyi.model.domain.ErpSupplierMonthlySettle;
import com.ruoyi.model.domain.ErpSupplierMonthlySettleDetail;
import com.ruoyi.model.domain.ErpWarehouseProducts;
import com.ruoyi.erp.mapper.ErpSupplierMonthlySettleMapper;
import com.ruoyi.model.ConstituteRfidModel;
import com.ruoyi.model.ErpSupplierMonthlySettleModel;
import com.ruoyi.erp.service.*;
import com.ruoyi.erp.util.ErpCommonUtil;
import com.ruoyi.shop.domain.ShopProduct;
import com.ruoyi.shop.service.IShopProductService;
import lombok.RequiredArgsConstructor;
import org.apache.commons.lang3.RandomStringUtils;
import org.apache.commons.lang3.time.DateFormatUtils;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Component;

import java.math.BigDecimal;
import java.math.RoundingMode;
import java.util.ArrayList;
import java.util.Date;
import java.util.List;
import java.util.Map;

@RequiredArgsConstructor(onConstructor_ = @Autowired)
@Component
public class SupplierMonthlySettleHandler extends Handler {

    private final Logger logger = LoggerFactory.getLogger(SupplierMonthlySettleHandler.class);

    private final ErpSupplierMonthlySettleMapper supplierMonthlySettleMapper;
    private final IErpSupplierMonthlySettleService supplierMonthlySettleService;
    private final IErpWarehouseProductsService warehouseProductsService;
    private final IErpConstituteService constituteService;
    private final IShopProductService productService;
    private final IErpSupplierMonthlySettleDetailService supplierMonthlySettleDetailService;
    private final IErpSupplierService supplierService;

    public List<ErpSupplierMonthlySettleModel> getErpSupplierMonthlySettleModelCombineSingleList(Date beginTime, Date endTime) {
        List<ErpSupplierMonthlySettleModel> resultList = new ArrayList<>();
        List<ErpSupplierMonthlySettleModel> supplierMonthlySettleModelList = this.supplierMonthlySettleMapper.selectErpSupplierMonthlySettleModelList(null, beginTime, endTime);
        if (supplierMonthlySettleModelList != null && supplierMonthlySettleModelList.size() > 0) {
            ErpWarehouseProducts setWarehouseProducts;
            for (ErpSupplierMonthlySettleModel model : supplierMonthlySettleModelList) {
                model.setIsSingle(false);
                resultList.add(model);
                if (model.getProductType() == 1) { // 套装
                    setWarehouseProducts = this.warehouseProductsService.getById(model.getWarehouseProductsId());
                    List<ConstituteRfidModel> constituteRfidModelList = this.constituteService.getListBySetRfid(setWarehouseProducts.getRfid());
                    if (constituteRfidModelList != null && constituteRfidModelList.size() > 0) {
                        ErpSupplierMonthlySettleModel singleSettleModel;

                        // 套装总价（所有单品原价合起来，非销售价）
                        ShopProduct combineProduct = this.productService.getById(setWarehouseProducts.getProductId());
                        BigDecimal combineTotalAmount = combineProduct.getCombinOriginalPrice();
                        BigDecimal combineSaleAmount = this.supplierMonthlySettleService.getSalePrice(model.getOrderId(), setWarehouseProducts.getProductId(), null);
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
                            singleSettleModel.setProductPrice(this.calculateSingleProductPrice(combineTotalAmount, combineSaleAmount, singleWarehouseProducts));

                            singleSettleModel.setCombineProductId(model.getProductId());
                            singleSettleModel.setCombineWarehouseProductsId(model.getWarehouseProductsId());

                            resultList.add(singleSettleModel);
                        }
                    }
                }
            }
        }
        return resultList;

    }

    public List<ErpSupplierMonthlySettleModel> getErpSupplierMonthlySettleModelList(Long supplierId, Date beginTime, Date endTime) {
        List<ErpSupplierMonthlySettleModel> resultList = new ArrayList<>();
        List<ErpSupplierMonthlySettleModel> supplierMonthlySettleModelList = this.supplierMonthlySettleMapper.selectErpSupplierMonthlySettleModelList(supplierId, beginTime, endTime);
        if (supplierMonthlySettleModelList != null && supplierMonthlySettleModelList.size() > 0) {
            for (ErpSupplierMonthlySettleModel model : supplierMonthlySettleModelList) {
                model.setProductPrice(this.supplierMonthlySettleService.getSalePrice(model.getOrderId(), model.getProductId(), model.getSkuStockId()));
                model.setIsSingle(false);
                resultList.add(model);
            }
        }
        return resultList;
    }

    private BigDecimal calculateSingleProductPrice(BigDecimal combineTotalAmount, BigDecimal combineSaleAmount, ErpWarehouseProducts singleWarehouseProducts) {

        // 套装单品的价格
        ShopProduct singleProduct = this.productService.getById(singleWarehouseProducts.getProductId());
        BigDecimal singleAmount = singleProduct.getPrice();

        // 单品占比套装
        BigDecimal singlePercent = singleAmount.divide(combineTotalAmount, 10, RoundingMode.HALF_UP);

        return combineSaleAmount.multiply(singlePercent).setScale(2, RoundingMode.HALF_UP);

    }

    /**
     * 再次清算
     */
    public void reSettle(Long id) {
        ErpSupplierMonthlySettle oldSettle = this.supplierMonthlySettleService.getById(id);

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
        this.supplierMonthlySettleService.save(newSettle);

        // ② 插入新月结单详情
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

            settleDetail.setProductPrice(monthlySettleModel.getProductPrice());
            settleDetail.setSettleAmount(settleDetail.getProductPrice().multiply(new BigDecimal("0.95")));

            ErpWarehouseProducts warehouseProducts = this.warehouseProductsService.getById(settleDetail.getWarehouseProductsId());

            warehouseProducts.setLiquidationStatus(WarehouseProductsLiquidationStatusEnum.DOING.getCode());

            this.warehouseProductsService.updateById(warehouseProducts);
            this.supplierMonthlySettleDetailService.save(settleDetail);
        }

        // ③ 清算套装
        List<ErpSupplier> supplierList = this.supplierService.list(new LambdaQueryWrapper<ErpSupplier>().eq(ErpSupplier::getStatus, 1));
        this.settleCombine(supplierList, oldSettle.getSupplierId(), oldSettle.getSettleMonth(), beginTime, endTime);

        // ④ 计算总清算金额
        this.setTotalSettleAmount(newSettle);

        // ⑤ 将新月结单的ID连到旧单
        oldSettle.setNewSettleSn(newSettle.getSettleSn());
        this.supplierMonthlySettleService.updateById(oldSettle);

    }

    /**
     * 清算单品
     */
    public void settleSingle(Long supplierId, int settleMonth, Date beginTime, Date endTime) {
        ErpSupplierMonthlySettle settle = this.supplierMonthlySettleService.getOne(new LambdaQueryWrapper<ErpSupplierMonthlySettle>()
                .eq(ErpSupplierMonthlySettle::getSupplierId, supplierId)
                .eq(ErpSupplierMonthlySettle::getSettleMonth, settleMonth)
                .eq(ErpSupplierMonthlySettle::getStatus, ErpSupplierMonthlySettleStatusEnum.WAITING_APPROVE.getCode())
        );
        List<ErpSupplierMonthlySettleModel> monthlySettleModelList = this.getErpSupplierMonthlySettleModelList(supplierId, beginTime, endTime);

        if (settle == null && (monthlySettleModelList != null && monthlySettleModelList.size() > 0)) {

            // ① 构建月结单
            Date now = new Date();
            settle = new ErpSupplierMonthlySettle();
            settle.setSettleSn(DateFormatUtils.format(now, "yyyyMMddHHmmssSSS") + RandomStringUtils.randomNumeric(3));
            settle.setCreateTime(now);
            settle.setSettleMonth(settleMonth);
            settle.setSupplierId(supplierId);
            settle.setStatus(ErpSupplierMonthlySettleStatusEnum.WAITING_APPROVE.getCode());
            settle.setSettleTimeBegin(beginTime);
            settle.setSettleTimeEnd(ErpCommonUtil.getYesterday(endTime));
            this.supplierMonthlySettleService.save(settle);

            // ② 插入月结单详情
            ErpSupplierMonthlySettleDetail settleDetail;
            for (ErpSupplierMonthlySettleModel monthlySettleModel : monthlySettleModelList) {

                settleDetail = new ErpSupplierMonthlySettleDetail();
                settleDetail.setSupplierMonthlySettleId(settle.getId());
                settleDetail.setSupplierId(supplierId);
                settleDetail.setInPrice(monthlySettleModel.getInPrice());
                settleDetail.setOrderId(monthlySettleModel.getOrderId());
                settleDetail.setProductId(monthlySettleModel.getProductId());
                settleDetail.setSkuStockId(monthlySettleModel.getSkuStockId());
                settleDetail.setWarehouseProductsId(monthlySettleModel.getWarehouseProductsId());

                settleDetail.setProductPrice(monthlySettleModel.getProductPrice());
                settleDetail.setSettleAmount(settleDetail.getProductPrice().multiply(new BigDecimal("0.95")));

                ErpWarehouseProducts warehouseProducts = this.warehouseProductsService.getById(settleDetail.getWarehouseProductsId());

                warehouseProducts.setLiquidationStatus(WarehouseProductsLiquidationStatusEnum.DOING.getCode());

                this.warehouseProductsService.updateById(warehouseProducts);
                this.supplierMonthlySettleDetailService.save(settleDetail);
            }
        }
    }

    /**
     * 清算套装
     */
    public void settleCombine(List<ErpSupplier> supplierList, Long reSettleSupplierId, int settleMonth, Date beginTime, Date endTime) {
        List<ErpSupplierMonthlySettleModel> supplierMonthlySettleModelList = this.getErpSupplierMonthlySettleModelCombineSingleList(beginTime, endTime);
        ErpSupplierMonthlySettleDetail settleDetail;
        for (ErpSupplierMonthlySettleModel model : supplierMonthlySettleModelList) {

            if (model.getIsSingle()) {
                if (this.isSupplierExist(supplierList, model.getSupplierId(), reSettleSupplierId)) {
                    ErpSupplierMonthlySettle settle = this.supplierMonthlySettleService.getOne(new LambdaQueryWrapper<ErpSupplierMonthlySettle>()
                            .eq(ErpSupplierMonthlySettle::getSupplierId, model.getSupplierId())
                            .eq(ErpSupplierMonthlySettle::getSettleMonth, settleMonth)
                            .eq(ErpSupplierMonthlySettle::getStatus, ErpSupplierMonthlySettleStatusEnum.WAITING_APPROVE.getCode())
                    );

                    if (settle == null) {
                        // ① 构建月结单
                        Date now = new Date();
                        settle = new ErpSupplierMonthlySettle();
                        settle.setSettleSn(DateFormatUtils.format(now, "yyyyMMddHHmmssSSS") + RandomStringUtils.randomNumeric(3));
                        settle.setCreateTime(now);
                        settle.setSettleMonth(settleMonth);
                        settle.setSupplierId(model.getSupplierId());
                        settle.setStatus(ErpSupplierMonthlySettleStatusEnum.WAITING_APPROVE.getCode());
                        settle.setSettleTimeBegin(beginTime);
                        settle.setSettleTimeEnd(ErpCommonUtil.getYesterday(endTime));
                        this.supplierMonthlySettleService.save(settle);
                    }

                    // ② 插入月结单详情
                    settleDetail = new ErpSupplierMonthlySettleDetail();
                    settleDetail.setSupplierMonthlySettleId(settle.getId());
                    settleDetail.setSupplierId(model.getSupplierId());
                    settleDetail.setInPrice(model.getInPrice());
                    settleDetail.setOrderId(model.getOrderId());
                    settleDetail.setProductId(model.getProductId());
                    settleDetail.setSkuStockId(model.getSkuStockId());
                    settleDetail.setWarehouseProductsId(model.getWarehouseProductsId());
                    settleDetail.setCombineWarehouseProductsId(model.getCombineWarehouseProductsId());

                    settleDetail.setProductPrice(model.getProductPrice());
                    settleDetail.setSettleAmount(settleDetail.getProductPrice().multiply(new BigDecimal("0.95")));

                    ErpWarehouseProducts warehouseProducts = this.warehouseProductsService.getById(settleDetail.getWarehouseProductsId());

                    warehouseProducts.setLiquidationStatus(WarehouseProductsLiquidationStatusEnum.DOING.getCode());

                    this.warehouseProductsService.updateById(warehouseProducts);
                    this.supplierMonthlySettleDetailService.save(settleDetail);
                }
            } else {
                ErpWarehouseProducts warehouseProducts = this.warehouseProductsService.getById(model.getWarehouseProductsId());
                warehouseProducts.setLiquidationStatus(WarehouseProductsLiquidationStatusEnum.DOING.getCode());
                this.warehouseProductsService.updateById(warehouseProducts);
            }
        }
    }

    private boolean isSupplierExist(List<ErpSupplier> supplierList, Long supplierId, Long reSettleSupplierId) {
        if (supplierList != null && supplierList.size() > 0) {
            for (ErpSupplier o : supplierList) {
                if (reSettleSupplierId == null) {
                    if (supplierId == o.getId().longValue()) {
                        return true;
                    }
                } else {
                    if (supplierId == o.getId().longValue() && supplierId == reSettleSupplierId.longValue()) {
                        return true;
                    }
                }
            }
        }
        return false;
    }

    public void setTotalSettleAmount(ErpSupplierMonthlySettle settle) {
        if (settle != null) {
            List<ErpSupplierMonthlySettleDetail> monthlySettleDetailList = this.supplierMonthlySettleDetailService.list(new LambdaQueryWrapper<ErpSupplierMonthlySettleDetail>().eq(ErpSupplierMonthlySettleDetail::getSupplierMonthlySettleId, settle.getId()));
            if (monthlySettleDetailList != null && monthlySettleDetailList.size() > 0) {
                BigDecimal totalAmount = BigDecimal.ZERO;
                for (ErpSupplierMonthlySettleDetail detail : monthlySettleDetailList) {
                    totalAmount = totalAmount.add(detail.getSettleAmount());
                }
                settle.setSettleAmountTotal(totalAmount);
                this.supplierMonthlySettleService.updateById(settle);
            }
        }
    }

}




