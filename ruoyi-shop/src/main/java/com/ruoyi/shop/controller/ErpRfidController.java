package com.ruoyi.shop.controller;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.core.toolkit.IdWorker;
import com.github.pagehelper.PageHelper;
import com.github.pagehelper.PageInfo;
import com.ruoyi.common.annotation.DLock;
import com.ruoyi.common.constant.HttpStatus;
import com.ruoyi.common.constant.SystemConfigConstant;
import com.ruoyi.common.core.controller.BaseController;
import com.ruoyi.common.core.domain.AjaxResult;
import com.ruoyi.common.core.page.TableDataInfo;
import com.ruoyi.common.enums.CommonStatus;
import com.ruoyi.common.utils.poi.ExcelUtil;
import com.ruoyi.erp.common.constant.CacheKeyConstant;
import com.ruoyi.erp.common.enums.*;
import com.ruoyi.model.domain.ErpB2bOrderDetailRfid;
import com.ruoyi.model.domain.ErpWarehouseProducts;
import com.ruoyi.erp.form.ErpRfidForm;
import com.ruoyi.erp.form.PrintRfidForm;
import com.ruoyi.erp.handler.SubInventoryHandler;
import com.ruoyi.model.ProductRfidCheckModel;
import com.ruoyi.model.ProductRfidModel;
import com.ruoyi.model.WarehouseProductsDetailModel;
import com.ruoyi.erp.service.*;
import com.ruoyi.erp.tools.RfidStatusLogTools;
import com.ruoyi.shop.domain.ShopOrderWarehouseProducts;
import com.ruoyi.shop.domain.ShopProduct;
import com.ruoyi.shop.service.*;
import com.ruoyi.system.service.ISysConfigService;
import lombok.RequiredArgsConstructor;
import org.apache.commons.lang3.StringUtils;
import org.apache.commons.lang3.time.DateUtils;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.util.*;

/**
 * RFID Controller
 *
 * @author ruoyi
 * @date 2021-04-14
 */
@RequiredArgsConstructor(onConstructor_ = @Autowired)
@RestController
@RequestMapping("/erp/rfid")
public class ErpRfidController extends BaseController {

    private static final Logger logger = LoggerFactory.getLogger(ErpRfidController.class);

    private final IErpStockTransferDetailService stockTransferDetailService;
    private final IErpStockCheckDetailRfidService stockCheckDetailRfidService;
    private final IErpStockAdjustDetailRfidService stockAdjustDetailRfidService;
    private final IErpStockInService erpStockInService;
    private final IErpStockOutService erpStockOutService;
    private final IErpWarehouseProductsService erpWarehouseProductsService;
    private final IErpConstituteService constituteService;
    private final IShopActivitySkuService shopActivitySkuService;
    private final IShopSeckillActivityTimeSkuService shopSeckillActivityTimeSkuService;
    private final IShopActivitySkuWarehouseProductsService shopActivitySkuWarehouseProductsService;
    private final IShopSeckillSkuWarehouseProductsService shopSeckillSkuWarehouseProductsService;
    private final IShopOrderWarehouseProductsService shopOrderWarehouseProductsService;
    private final RfidStatusLogTools rfidStatusLogTools;
    private final IShopProductService shopProductService;
    private final IErpWarehouseService warehouseService;
    private final ISysConfigService sysConfigService;
    private final IErpCompositeDisassembleSingleRfidService compositeDisassembleSingleRfidService;

    private final SubInventoryHandler subInventoryHandler;
    private final IErpB2bOrderDetailRfidService b2bOrderDetailRfidService;

    /**
     * 查询
     */
    @GetMapping(value = "/getProductRfidList")
    public TableDataInfo getProductRfidList(ErpRfidForm rfidForm) {
        // 时间设置
        this.timeSetting(rfidForm);

        // 分页
        if (rfidForm.getPageSize() != null && rfidForm.getCurrentPage() != null) {
            PageHelper.startPage(rfidForm.getCurrentPage(), rfidForm.getPageSize());
        }

        TableDataInfo rspData = new TableDataInfo();
        List<ProductRfidModel> productRfidModelList = this.getProductRfidModelList(rfidForm);

        if (rfidForm.getType().equals("stockIn")) {
            int printCount = erpStockInService.getPrintCount(rfidForm);
            rspData.setSign(printCount);
        }

        rspData.setCode(HttpStatus.SUCCESS);
        rspData.setMsg("查询成功");
        rspData.setRows(productRfidModelList);
        rspData.setTotal(new PageInfo(productRfidModelList).getTotal());

        return rspData;
    }

    /*
     * 导出
     */
    @GetMapping("/exportProductRfidList")
    public AjaxResult export(ErpRfidForm rfidForm) {
        List<ProductRfidModel> productRfidModelList;
        switch (rfidForm.getType()) {
            case "check":
                productRfidModelList = this.getProductRfidModelList(rfidForm);
                return this.handleExportCheck(rfidForm.getCheckId(), productRfidModelList);
            case "stockIn":
                productRfidModelList = this.getProductRfidModelList(rfidForm);
                return this.handleExportStockIn(productRfidModelList);
            default:
                return AjaxResult.error("ErpRfidController export 找不到可用类型");
        }
    }

    private AjaxResult handleExportCheck(Long checkId, List<ProductRfidModel> productRfidModelList) {
        if (productRfidModelList == null || productRfidModelList.size() == 0) {
            return AjaxResult.error("盘点仓库商品列表为空");
        }
        List<ProductRfidCheckModel> productRfidCheckModelList = new ArrayList<>(productRfidModelList.size());
        ProductRfidCheckModel checkModel;
        for (ProductRfidModel model : productRfidModelList) {
            checkModel = new ProductRfidCheckModel();
            checkModel.setItemNo(model.getItemNo());
            checkModel.setProductId(model.getProductId());
            checkModel.setProductName(model.getProductName());
            checkModel.setSkuStockName(model.getSkuStockName());
            checkModel.setRfid(model.getRfid());
            checkModel.setProductCode(model.getProductCode());
            checkModel.setWarehouseProductsStatus(model.getWarehouseProductsStatus());
            checkModel.setCheckStatus(model.getCheckStatus());
            checkModel.setCreateTime(model.getCreateTime());
            checkModel.setUpdateTime(model.getUpdateTime());
            productRfidCheckModelList.add(checkModel);
        }

        ExcelUtil<ProductRfidCheckModel> util = new ExcelUtil<>(ProductRfidCheckModel.class);
        String sheetName = "仓库商品列表_盘点单号" + checkId;
        return util.exportExcel(productRfidCheckModelList, sheetName);
    }

    private AjaxResult handleExportStockIn(List<ProductRfidModel> productRfidModelList) {
        if (productRfidModelList == null || productRfidModelList.size() == 0) {
            return AjaxResult.error("仓库商品列表为空");
        }
        List<Long> ids = new ArrayList<>();
        for(ProductRfidModel model:productRfidModelList){
            ids.add(model.getId());
        }
        WarehouseProductsDetailModel warehouseProductsDetailModel = new WarehouseProductsDetailModel();
        warehouseProductsDetailModel.setIds(ids);
        List<WarehouseProductsDetailModel> productsDetailModels = erpWarehouseProductsService.getList(warehouseProductsDetailModel);
        ExcelUtil<WarehouseProductsDetailModel> util = new ExcelUtil<>(WarehouseProductsDetailModel.class);
        return util.exportExcel(productsDetailModels, "products" );
    }

    /**
     * 打印RFID标签
     */
    @PostMapping(value = "/toPrintRfid")
    @DLock(key = CacheKeyConstant.PRINT_LOCK)
    public synchronized AjaxResult retypeRfid(PrintRfidForm printRfidForm) {
        if (StringUtils.isNotEmpty(printRfidForm.getProductCode())) {
            ErpWarehouseProducts warehouseProducts = erpWarehouseProductsService.getOne(new LambdaQueryWrapper<ErpWarehouseProducts>()
                    .eq(ErpWarehouseProducts::getProductCode, printRfidForm.getProductCode()));
            String rfid = StringUtils.rightPad(IdWorker.getIdStr(), 24, "0");
            ShopProduct shopProduct = shopProductService.getById(warehouseProducts.getProductId());
            // 商品基础rfid不为空,说明为酒类商品,进行对应的rfid生成
            if (StringUtils.isNotEmpty(shopProduct.getRfId())) {
                rfid = warehouseService.buildRfid(shopProduct.getRfId(), warehouseProducts);
            }
            // 非酒类rfid随机生成并保证唯一
            while (erpWarehouseProductsService.getByRfid(rfid) != null) {
                rfid = StringUtils.rightPad(IdWorker.getIdStr(), 24, "0");
            }

            warehouseProducts.setRetypeTime(new Date());
            warehouseProducts.setPrintStatus(RfidPrintStatusEnum.PRINTING.getCode());
            warehouseProducts.setRfid(rfid.toUpperCase());
            warehouseProducts.setPrintBatchNumber(UUID.randomUUID().toString().replaceAll("-", ""));
            warehouseProducts.setPrintLabelType(printRfidForm.getLabelType());
            erpWarehouseProductsService.updateById(warehouseProducts);
        } else if (printRfidForm.getStockInId() != null) {
            LambdaQueryWrapper<ErpWarehouseProducts> lqw = new LambdaQueryWrapper<>();
            lqw.eq(ErpWarehouseProducts::getStockInId, printRfidForm.getStockInId())
                    .isNull(ErpWarehouseProducts::getRetypeStatus)
                    .eq(ErpWarehouseProducts::getPrintStatus, RfidPrintStatusEnum.NO_PRINTED.getCode());
            if (printRfidForm.getProductId() != null) {
                lqw.eq(ErpWarehouseProducts::getProductId, printRfidForm.getProductId());
            }
            if (printRfidForm.getSkuStockId() != null) {
                lqw.eq(ErpWarehouseProducts::getSkuStockId, printRfidForm.getSkuStockId());
            }
            lqw.orderByAsc(ErpWarehouseProducts::getProductCode);
            List<ErpWarehouseProducts> warehouseProductsList = erpWarehouseProductsService.list(lqw);
            String printBatchNumber = UUID.randomUUID().toString().replaceAll("-", "");
            for (ErpWarehouseProducts warehouseProducts : warehouseProductsList) {
                String rfid = StringUtils.rightPad(IdWorker.getIdStr(), 24, "0");
                ShopProduct shopProduct = shopProductService.getById(warehouseProducts.getProductId());
                if (StringUtils.isNotEmpty(shopProduct.getRfId())) {
                    rfid = warehouseService.buildRfid(shopProduct.getRfId(), warehouseProducts);
                }
                while (erpWarehouseProductsService.getByRfid(rfid) != null) {
                    rfid = StringUtils.rightPad(IdWorker.getIdStr(), 24, "0");
                }

                warehouseProducts.setRetypeTime(new Date());
                warehouseProducts.setPrintStatus(RfidPrintStatusEnum.PRINTING.getCode());
                warehouseProducts.setRfid(rfid.toUpperCase());
                warehouseProducts.setPrintBatchNumber(printBatchNumber);
                warehouseProducts.setPrintLabelType(printRfidForm.getLabelType());
                erpWarehouseProductsService.updateById(warehouseProducts);
            }
        }
        return AjaxResult.success();
    }

    private List<ProductRfidModel> getProductRfidModelList(ErpRfidForm rfidForm) {
        List<ProductRfidModel> productRfidModelList;
        switch (rfidForm.getType()) {
            case "transfer":
                productRfidModelList = this.stockTransferDetailService.getProductRfidList(rfidForm);
                break;
            case "adjust":
                productRfidModelList = this.stockAdjustDetailRfidService.getProductRfidModelList(rfidForm);
                break;
            case "check":
                productRfidModelList = this.stockCheckDetailRfidService.getProductRfidModelList(rfidForm);
                break;
            case "composite":
                productRfidModelList = this.compositeDisassembleSingleRfidService.getProductRfidModelList(rfidForm);
                break;
            case "stockIn":
                productRfidModelList = erpStockInService.getRfidList(rfidForm);
                break;
            case "stockOut":
                productRfidModelList = erpStockOutService.getRfidList(rfidForm);
                break;
            case "activity":
                productRfidModelList = shopActivitySkuService.getRfidList(rfidForm);
                break;
            case "seckill":
                productRfidModelList = shopSeckillActivityTimeSkuService.getRfidList(rfidForm);
                break;
            case "constitute_product":
                productRfidModelList = this.constituteService.getProductRfidModelList(rfidForm, "product");
                break;
            case "constitute_set":
                productRfidModelList = this.constituteService.getProductRfidModelList(rfidForm, "set");
                break;
            case "replace":
                productRfidModelList = this.erpWarehouseProductsService.getReplaceProductList(rfidForm);
                break;
            default:
                logger.warn("~~~~~~~~~~~~~~~~~~~~~~~~ ErpRfidController getRfidModelTableDataInfo 找不到可用类型");
                throw new RuntimeException("ErpRfidController getRfidModelTableDataInfo 找不到可用类型");
        }
        return productRfidModelList;
    }

    private void timeSetting(ErpRfidForm rfidForm) {
        if (rfidForm.getStockInBeginTime() != null) {
            rfidForm.setStockInBeginTime(DateUtils.truncate(rfidForm.getStockInBeginTime(), Calendar.DATE));
        }
        if (rfidForm.getStockInEndTime() != null) {
            rfidForm.setStockInEndTime(DateUtils.ceiling(rfidForm.getStockInEndTime(), Calendar.DATE));
        }

        if (rfidForm.getCreateBeginTime() != null) {
            rfidForm.setCreateBeginTime(DateUtils.truncate(rfidForm.getCreateBeginTime(), Calendar.DATE));
        }
        if (rfidForm.getCreateEndTime() != null) {
            rfidForm.setCreateEndTime(DateUtils.ceiling(rfidForm.getCreateEndTime(), Calendar.DATE));
        }

        if (rfidForm.getUpdateBeginTime() != null) {
            rfidForm.setUpdateBeginTime(DateUtils.truncate(rfidForm.getUpdateBeginTime(), Calendar.DATE));
        }
        if (rfidForm.getUpdateEndTime() != null) {
            rfidForm.setUpdateEndTime(DateUtils.ceiling(rfidForm.getUpdateEndTime(), Calendar.DATE));
        }
    }

    @PreAuthorize("@ss.hasPermi('erp:rfid:chooseWarehouseProduct')")
    @PostMapping(value = "/chooseWarehouseProduct")
    @DLock(key = CacheKeyConstant.WAREHOUSE_PRODUCT_UPDATE)
    public AjaxResult chooseWarehouseProduct(ErpRfidForm rfidForm) {
        ErpWarehouseProducts oldWarehouseProduct = erpWarehouseProductsService.getById(rfidForm.getOldWarehouseProductId());
        ErpWarehouseProducts replaceWarehouseProduct = erpWarehouseProductsService.getById(rfidForm.getReplaceWarehouseProductId());
        Long newLogId = this.rfidStatusLogTools.save(replaceWarehouseProduct, "冻结替换新商品(原)", RfidStatusLogOperateTypeEnum.FREEZE_REPLACE.getCode(), "-1");

        //如果是待出货，要更换对应订单绑定的RFID, 区分线上订单和内部销售订单
        if(oldWarehouseProduct.getStatus().equals(WarehouseProductsStatusEnum.TO_OUT.getCode())){
//            ShopOrderWarehouseProducts orderRFID = shopOrderWarehouseProductsService.getByWarehouseProductsId(oldWarehouseProduct.getId());
            ShopOrderWarehouseProducts orderRFID = shopOrderWarehouseProductsService.getByWarehouseProductsIdWithNoRefund(oldWarehouseProduct.getId());
            if(orderRFID != null){
                orderRFID.setWarehouseProductsId(replaceWarehouseProduct.getId());
                shopOrderWarehouseProductsService.updateById(orderRFID);
            }else {
                ErpB2bOrderDetailRfid b2bOrderRFID = b2bOrderDetailRfidService.getByWarehouseProductsId(oldWarehouseProduct.getId());
                if(b2bOrderRFID != null){
                    b2bOrderRFID.setWarehouseProductId(replaceWarehouseProduct.getId());
                    b2bOrderRFID.setRfid(replaceWarehouseProduct.getRfid());
                    b2bOrderDetailRfidService.updateById(b2bOrderRFID);
                }
            }
        }

        Date now = new Date();
        //若为活动商品则将活动关联表进行更新
        if (WarehouseProductTypeEnum.ACTIVITY.getCode().equals(oldWarehouseProduct.getWarehouseProductType())) {
            shopActivitySkuWarehouseProductsService.updateRfid(oldWarehouseProduct.getId(), replaceWarehouseProduct.getId());
        } else if (WarehouseProductTypeEnum.SECKILL.getCode().equals(oldWarehouseProduct.getWarehouseProductType())) {
            shopSeckillSkuWarehouseProductsService.updateRfid(oldWarehouseProduct.getId(), replaceWarehouseProduct.getId());
        }
        //若为已售出但为出货商品则将订单商品关联表更新
        shopOrderWarehouseProductsService.updateRfid(oldWarehouseProduct.getId(), replaceWarehouseProduct.getId());
        replaceWarehouseProduct.setSalesTime(oldWarehouseProduct.getSalesTime());
        replaceWarehouseProduct.setUpdateTime(now);
        replaceWarehouseProduct.setStatus(oldWarehouseProduct.getStatus());
        replaceWarehouseProduct.setWarehouseProductType(oldWarehouseProduct.getWarehouseProductType());
        replaceWarehouseProduct.setLiquidationStatus(oldWarehouseProduct.getLiquidationStatus());
        erpWarehouseProductsService.updateById(replaceWarehouseProduct);
        this.rfidStatusLogTools.save(replaceWarehouseProduct, "冻结替换新商品(新)", RfidStatusLogOperateTypeEnum.FREEZE_REPLACE.getCode(), "-1", newLogId);

        subInventoryHandler.updateSubInventoryAndCreateHistory(replaceWarehouseProduct.getWarehouseId(),
                replaceWarehouseProduct.getWarehouseSubId(),
                replaceWarehouseProduct.getProductId(),
                replaceWarehouseProduct.getSkuStockId(),
                SourceTypeEnums.FREEZE_REPLACE.getCode(), null, "",
                replaceWarehouseProduct.getUnitId(),
                replaceWarehouseProduct.getProductType(),
                -1,
                1, 0);


        //更新旧商品记录
        Long oldLogId = this.rfidStatusLogTools.save(oldWarehouseProduct, "冻结替换被替换商品(原)", RfidStatusLogOperateTypeEnum.FREEZE_REPLACE.getCode(), "-1");
        oldWarehouseProduct.setUpdateTime(now);
        oldWarehouseProduct.setSalesTime(null);
        oldWarehouseProduct.setWarehouseProductType(WarehouseProductTypeEnum.COMMON.getCode());
        oldWarehouseProduct.setLiquidationStatus(WarehouseProductsLiquidationStatusEnum.PENDING.getCode());
        oldWarehouseProduct.setStatus(WarehouseProductsStatusEnum.TO_SALE.getCode());
        erpWarehouseProductsService.updateById(oldWarehouseProduct);
        this.rfidStatusLogTools.save(oldWarehouseProduct, "冻结替换被替换商品(新)", RfidStatusLogOperateTypeEnum.FREEZE_REPLACE.getCode(), "-1", oldLogId);

        subInventoryHandler.updateSubInventoryAndCreateHistory(oldWarehouseProduct.getWarehouseId(),
                oldWarehouseProduct.getWarehouseSubId(),
                oldWarehouseProduct.getProductId(),
                oldWarehouseProduct.getSkuStockId(),
                SourceTypeEnums.FREEZE_REPLACE.getCode(), null, "",
                oldWarehouseProduct.getUnitId(),
                oldWarehouseProduct.getProductType(),
                1,
                -1, 0);
        return AjaxResult.success();
    }

    /**
     * 重新打印RFID标签
     */
    @PostMapping(value = "/toPrintRfidAgain")
    @DLock(key = CacheKeyConstant.PRINT_LOCK)
    public synchronized AjaxResult retypeRfidAgain(PrintRfidForm printRfidForm) {
        if (StringUtils.isNotEmpty(printRfidForm.getProductCode())) {
            ErpWarehouseProducts warehouseProducts = erpWarehouseProductsService.getOne(new LambdaQueryWrapper<ErpWarehouseProducts>()
                    .eq(ErpWarehouseProducts::getProductCode, printRfidForm.getProductCode()));
            String rfid = StringUtils.rightPad(IdWorker.getIdStr(), 24, "0");
            ShopProduct shopProduct = shopProductService.getById(warehouseProducts.getProductId());
            if (StringUtils.isNotEmpty(warehouseProducts.getRfid())) {
                rfid = warehouseProducts.getRfid();
            } else if (StringUtils.isEmpty(warehouseProducts.getRfid()) && StringUtils.isNotEmpty(shopProduct.getRfId())) {
                rfid = warehouseService.buildRfid(shopProduct.getRfId(), warehouseProducts);
            } else {
                while (erpWarehouseProductsService.getByRfid(rfid) != null) {
                    rfid = StringUtils.rightPad(IdWorker.getIdStr(), 24, "0");
                }
            }
            String printBatchNumber = UUID.randomUUID().toString().replaceAll("-", "");
            if (warehouseProducts.getRetypeTime() == null && RfidPrintStatusEnum.NO_PRINTED.getCode().equals(warehouseProducts.getPrintStatus())) {
                return AjaxResult.error("该标签为新标签，不可重打");
            }
            if (warehouseProducts.getRetypeTime() != null) {
                if (warehouseProducts.getPrintStatus() != null && !warehouseProducts.getPrintStatus().equals(RfidPrintStatusEnum.PRINTING_SUCCEEDED.getCode())) {
                    int second = Integer.parseInt(sysConfigService.getConfigValueByConfigKey(SystemConfigConstant.CAN_RETYPE_RFID_TIME));
                    if (DateUtils.addSeconds(warehouseProducts.getRetypeTime(), second).compareTo(new Date()) > 0) {
                        return AjaxResult.error("该标签未过可重打时间");
                    } else {
                        warehouseProducts.setRetypeStatus(RfidRetypeStatusEnum.YES.getCode());
                        warehouseProducts.setRetypeTime(new Date());
                        warehouseProducts.setRfid(rfid);
                        warehouseProducts.setPrintStatus(RfidPrintStatusEnum.PRINTING.getCode());
                        warehouseProducts.setPrintBatchNumber(printBatchNumber);
                        warehouseProducts.setPrintLabelType(printRfidForm.getLabelType());
                    }
                } else {
                    warehouseProducts.setRetypeStatus(RfidRetypeStatusEnum.YES.getCode());
                    warehouseProducts.setRetypeTime(new Date());
                    warehouseProducts.setRfid(rfid);
                    warehouseProducts.setPrintStatus(RfidPrintStatusEnum.PRINTING.getCode());
                    warehouseProducts.setPrintBatchNumber(printBatchNumber);
                    warehouseProducts.setPrintLabelType(printRfidForm.getLabelType());
                }
                erpWarehouseProductsService.updateById(warehouseProducts);
            }

        } else if (printRfidForm.getStockInId() != null) {
            LambdaQueryWrapper<ErpWarehouseProducts> lqw = new LambdaQueryWrapper<>();
            lqw.eq(ErpWarehouseProducts::getStockInId, printRfidForm.getStockInId())
                    .in(ErpWarehouseProducts::getPrintStatus, Arrays.asList(RfidPrintStatusEnum.PRINTING.getCode(),
                            RfidPrintStatusEnum.PRINTING_SUCCEEDED.getCode(),
                            RfidPrintStatusEnum.PRINTING_FAILED.getCode()))
                    .eq(ErpWarehouseProducts::getProductId, printRfidForm.getProductId());
            if (printRfidForm.getSkuStockId() != null) {
                lqw.eq(ErpWarehouseProducts::getSkuStockId, printRfidForm.getSkuStockId());
            }
            lqw.orderByAsc(ErpWarehouseProducts::getProductCode);
            List<ErpWarehouseProducts> warehouseProductsList = erpWarehouseProductsService.list(lqw);
            String printBatchNumber = UUID.randomUUID().toString().replaceAll("-", "");
            for (ErpWarehouseProducts warehouseProducts : warehouseProductsList) {
                String rfid = StringUtils.rightPad(IdWorker.getIdStr(), 24, "0");
                ShopProduct shopProduct = shopProductService.getById(warehouseProducts.getProductId());
                if (StringUtils.isNotEmpty(warehouseProducts.getRfid())) {
                    rfid = warehouseProducts.getRfid();
                } else if (StringUtils.isEmpty(warehouseProducts.getRfid()) && StringUtils.isNotEmpty(shopProduct.getRfId())) {
                    rfid = warehouseService.buildRfid(shopProduct.getRfId(), warehouseProducts);
                } else {
                    while (erpWarehouseProductsService.getByRfid(rfid) != null) {
                        rfid = StringUtils.rightPad(IdWorker.getIdStr(), 24, "0");
                    }
                }
                if (warehouseProducts.getRetypeTime() != null) {
                    if (!warehouseProducts.getPrintStatus().equals(RfidPrintStatusEnum.PRINTING_SUCCEEDED.getCode())) {
                        int second = Integer.parseInt(sysConfigService.getConfigValueByConfigKey(SystemConfigConstant.CAN_RETYPE_RFID_TIME));
                        if (DateUtils.addSeconds(warehouseProducts.getRetypeTime(), second).compareTo(new Date()) > 0) {
                            return AjaxResult.error("该标签未过可重打时间");
                        } else {
                            warehouseProducts.setRetypeStatus(RfidRetypeStatusEnum.YES.getCode());
                            warehouseProducts.setRetypeTime(new Date());
                            warehouseProducts.setRfid(rfid);
                            warehouseProducts.setPrintStatus(RfidPrintStatusEnum.PRINTING.getCode());
                            warehouseProducts.setPrintBatchNumber(printBatchNumber);
                            warehouseProducts.setPrintLabelType(printRfidForm.getLabelType());
                        }
                    } else {
                        warehouseProducts.setRetypeStatus(RfidRetypeStatusEnum.YES.getCode());
                        warehouseProducts.setRetypeTime(new Date());
                        warehouseProducts.setRfid(rfid);
                        warehouseProducts.setPrintStatus(RfidPrintStatusEnum.PRINTING.getCode());
                        warehouseProducts.setPrintBatchNumber(printBatchNumber);
                        warehouseProducts.setPrintLabelType(printRfidForm.getLabelType());
                    }
                    erpWarehouseProductsService.updateById(warehouseProducts);
                }
            }
        }
        return AjaxResult.success();
    }

    @GetMapping(value = "/queryTotalPrintStatus")
    public AjaxResult queryTotalPrintStatus() {
        Integer printStatus = Integer.parseInt(sysConfigService.getConfigValueByConfigKey(SystemConfigConstant.TOTAL_PRINTING_STATUS));
        if (printStatus.equals(CommonStatus.DISABLE.getCode())) {
            return AjaxResult.error("打印机总状态处于暂停状态，请到监控模块重新启动后重试");
        }
        return AjaxResult.success();
    }
}
