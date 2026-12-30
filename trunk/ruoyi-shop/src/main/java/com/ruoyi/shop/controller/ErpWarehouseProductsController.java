package com.ruoyi.shop.controller;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.core.toolkit.IdWorker;
import com.ruoyi.common.annotation.Log;
import com.ruoyi.common.constant.SystemConfigConstant;
import com.ruoyi.common.core.controller.BaseController;
import com.ruoyi.common.core.domain.AjaxResult;
import com.ruoyi.common.core.page.TableDataInfo;
import com.ruoyi.common.core.redis.CacheUtil;
import com.ruoyi.common.enums.BusinessType;
import com.ruoyi.common.utils.poi.ExcelUtil;
import com.ruoyi.erp.common.constant.CacheKeyConstant;
import com.ruoyi.erp.common.enums.ErpStockCheckStatusEnum;
import com.ruoyi.erp.common.enums.RfidPrintStatusEnum;
import com.ruoyi.erp.common.enums.RfidRetypeStatusEnum;
import com.ruoyi.erp.common.enums.RfidStatusLogOperateTypeEnum;
import com.ruoyi.model.domain.ErpStockCheck;
import com.ruoyi.model.domain.ErpWarehouseProducts;
import com.ruoyi.model.BatchReplayModel;
import com.ruoyi.model.ProductCountBySubWarehouseModel;
import com.ruoyi.model.WarehouseProductsDetailModel;
import com.ruoyi.erp.service.IErpStockCheckService;
import com.ruoyi.erp.service.IErpWarehouseProductsService;
import com.ruoyi.erp.service.IErpWarehouseService;
import com.ruoyi.erp.tools.RfidStatusLogTools;
import com.ruoyi.framework.web.service.SysPermissionService;
import com.ruoyi.shop.domain.ShopProduct;
import com.ruoyi.shop.handler.ImportItemNoHandler;
import com.ruoyi.shop.service.IShopProductService;
import com.ruoyi.system.service.ISysConfigService;
import lombok.RequiredArgsConstructor;
import org.apache.commons.lang3.StringUtils;
import org.apache.commons.lang3.time.DateUtils;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.multipart.MultipartFile;

import javax.servlet.http.HttpServletRequest;
import java.math.BigDecimal;
import java.util.Arrays;
import java.util.Date;
import java.util.List;
import java.util.UUID;

/**
 * 【仓库商品RFID信息】Controller
 *
 * @author ruoyi
 * @date 2021-09-14
 */
@RequiredArgsConstructor(onConstructor_ = @Autowired)
@RestController
@RequestMapping("/erp/warehouseProducts" )
public class ErpWarehouseProductsController extends BaseController {
    private static final Logger log = LoggerFactory.getLogger(ErpWarehouseProductsController.class);
    private final IErpWarehouseProductsService iErpWarehouseProductsService;
    private final ISysConfigService sysConfigService;
    private final IShopProductService shopProductService;
    private final IErpWarehouseService warehouseService;
    private final RfidStatusLogTools rfidStatusLogTools;
    private final IErpStockCheckService erpStockCheckService;
    private final ImportItemNoHandler importItemNoHandler;
    private final SysPermissionService sysPermissionService;

    /**
     * 查询【仓库商品RFID信息】列表
     */
    @PreAuthorize("@ss.hasPermi('erp:warehouseProducts:list')")
    @GetMapping("/list")
    public TableDataInfo list(WarehouseProductsDetailModel warehouseProductsDetailModel, HttpServletRequest request)
    {
        startPage();
        List<WarehouseProductsDetailModel> productsDetailModels = iErpWarehouseProductsService.getList(warehouseProductsDetailModel);
        return getDataTable(productsDetailModels);
    }

    /**
     * 导出【仓库商品RFID信息】列表
     */
    @PreAuthorize("@ss.hasPermi('erp:warehouseProducts:export')" )
    @GetMapping("/export" )
    public AjaxResult export(WarehouseProductsDetailModel warehouseProductsDetailModel) {



        boolean isShowCostPrice =  sysPermissionService.checkPermi("erp:costPrice:view");

        List<WarehouseProductsDetailModel> productsDetailModels = iErpWarehouseProductsService.getList(warehouseProductsDetailModel);
        if (!isShowCostPrice) {
            for (WarehouseProductsDetailModel record : productsDetailModels) {
                record.setCostPrice(BigDecimal.ZERO);
                record.setSingleCostPrice(BigDecimal.ZERO);
                record.setInPrice(BigDecimal.ZERO);
            }
        }
        ExcelUtil<WarehouseProductsDetailModel> util = new ExcelUtil<>(WarehouseProductsDetailModel.class);
        return util.exportExcel(productsDetailModels, "products" );
    }

    /**
     * 批量导入货位号
     * @return
     */
    @RequestMapping("/importItemNo" )
    public AjaxResult importItemNo(MultipartFile file) {
        AjaxResult ajaxResult = new AjaxResult();
        importItemNoHandler.handle(file,ajaxResult);
        return ajaxResult;
    }

    /**
     * 获取【仓库商品RFID信息】详细信息
     */
    @PreAuthorize("@ss.hasPermi('erp:warehouseProducts:query')" )
    @GetMapping(value = "/{id}" )
    public AjaxResult getInfo(@PathVariable("id" ) Long id) {
        return AjaxResult.success(iErpWarehouseProductsService.getById(id));
    }

    /**
     * 新增【仓库商品RFID信息】
     */
    @PreAuthorize("@ss.hasPermi('erp:warehouseProducts:add')" )
    @Log(title = "【请填写功能名称】" , businessType = BusinessType.INSERT)
    @PostMapping
    public AjaxResult add(@RequestBody ErpWarehouseProducts erpWarehouseProducts) {
        return toAjax(iErpWarehouseProductsService.save(erpWarehouseProducts) ? 1 : 0);
    }

    /**
     * 修改【仓库商品RFID信息】
     */
    @PreAuthorize("@ss.hasPermi('erp:warehouseProducts:edit')" )
    @Log(title = "【修改仓库商品信息】" , businessType = BusinessType.UPDATE)
    @PutMapping
    public AjaxResult edit(@RequestBody ErpWarehouseProducts erpWarehouseProducts) {
        boolean updateStatus = false;
        try {
            ErpWarehouseProducts warehouseProducts = iErpWarehouseProductsService.getById(erpWarehouseProducts.getId());
            List<ErpStockCheck> stockChecks = erpStockCheckService.list(new LambdaQueryWrapper<ErpStockCheck>()
                    .eq(ErpStockCheck::getWarehouseId, warehouseProducts.getWarehouseId())
                    .eq(ErpStockCheck::getStatus, ErpStockCheckStatusEnum.CHECKING.getCode()));
            if (stockChecks != null && stockChecks.size() > 0) {
                return AjaxResult.error("仓库存在盘点中工单，不允许操作");
            }
            CacheUtil.getLock(CacheKeyConstant.WAREHOUSE_PRODUCT_UPDATE);
            log.info("加锁成功:" + CacheKeyConstant.WAREHOUSE_PRODUCT_UPDATE);
            Long logId = this.rfidStatusLogTools.save(warehouseProducts, "修改子仓库前(原)", RfidStatusLogOperateTypeEnum.UPDATE_SUB_WAREHOUSE.getCode(), null);
            warehouseProducts.setWarehouseSubId(erpWarehouseProducts.getWarehouseSubId());
            warehouseProducts.setSalesTime(warehouseProducts.getSalesTime());
            warehouseProducts.setUpdateTime(new Date());
            updateStatus = iErpWarehouseProductsService.updateById(warehouseProducts);
            this.rfidStatusLogTools.save(warehouseProducts, "修改子仓库后(新)", RfidStatusLogOperateTypeEnum.UPDATE_SUB_WAREHOUSE.getCode(), null, logId);
        } catch (Exception e) {
            log.info(e.getMessage(), e);
        } finally {
            CacheUtil.unlock(CacheKeyConstant.WAREHOUSE_PRODUCT_UPDATE);
            log.info("返回解锁:" + CacheKeyConstant.WAREHOUSE_PRODUCT_UPDATE);
        }
        return toAjax(updateStatus ? 1 : 0);
    }

    /**
     * 删除【仓库商品RFID信息】
     */
    @PreAuthorize("@ss.hasPermi('erp:warehouseProducts:remove')" )
    @Log(title = "【请填写功能名称】" , businessType = BusinessType.DELETE)
    @DeleteMapping("/{ids}" )
    public AjaxResult remove(@PathVariable Long[] ids) {
        return toAjax(iErpWarehouseProductsService.removeByIds(Arrays.asList(ids)) ? 1 : 0);
    }

    /**
     * 【仓库商品RFID信息】详细
     */
    @PreAuthorize("@ss.hasPermi('erp:warehouseProducts:detail')" )
    @GetMapping(value = "/details/{id}" )
    public AjaxResult details(@PathVariable("id" ) Long id) {
        return AjaxResult.success(iErpWarehouseProductsService.getById(id));
    }

    /**
     * 重打RFID标签
     */
    @PreAuthorize("@ss.hasPermi('erp:warehouseProducts:retypeRfid')" )
    @PostMapping(value = "/retypeRfid")
    public AjaxResult retypeRfid(@RequestBody BatchReplayModel batchReplayModel) {
        for (Long id : batchReplayModel.getIds()) {
            ErpWarehouseProducts warehouseProducts = iErpWarehouseProductsService.getById(id);
            String rfid = StringUtils.rightPad(IdWorker.getIdStr(), 24, "0");
            ShopProduct shopProduct = shopProductService.getById(warehouseProducts.getProductId());
            if (StringUtils.isNotEmpty(warehouseProducts.getRfid())) {
                rfid = warehouseProducts.getRfid();
            } else if (StringUtils.isEmpty(warehouseProducts.getRfid()) && StringUtils.isNotEmpty(shopProduct.getRfId())) {
                rfid = warehouseService.buildRfid(shopProduct.getRfId(), warehouseProducts);
            } else {
                while (iErpWarehouseProductsService.getByRfid(rfid) != null) {
                    rfid = StringUtils.rightPad(IdWorker.getIdStr(), 24, "0");
                }
            }
            String printBatchNumber = UUID.randomUUID().toString().replaceAll("-", "");
            if (warehouseProducts.getRetypeTime() == null && RfidPrintStatusEnum.NO_PRINTED.getCode().equals(warehouseProducts.getPrintStatus())) {
                return AjaxResult.error("该标签为新标签，不可重打");
            }
            if (warehouseProducts.getRetypeTime() != null
                    && warehouseProducts.getPrintStatus() != null && !warehouseProducts.getPrintStatus().equals(RfidPrintStatusEnum.PRINTING_SUCCEEDED.getCode())) {
                int second = Integer.parseInt(sysConfigService.getConfigValueByConfigKey(SystemConfigConstant.CAN_RETYPE_RFID_TIME));
                if (DateUtils.addSeconds(warehouseProducts.getRetypeTime(), second).compareTo(new Date()) > 0) {
                    return AjaxResult.error("该标签未过可重打时间");
                } else {
                    warehouseProducts.setRetypeStatus(RfidRetypeStatusEnum.YES.getCode());
                    warehouseProducts.setRetypeTime(new Date());
                    warehouseProducts.setRfid(rfid);
                    warehouseProducts.setPrintStatus(RfidPrintStatusEnum.PRINTING.getCode());
                    warehouseProducts.setPrintBatchNumber(printBatchNumber);
                    warehouseProducts.setPrintLabelType(batchReplayModel.getLabelType());
                }
            } else {
                warehouseProducts.setRetypeStatus(RfidRetypeStatusEnum.YES.getCode());
                warehouseProducts.setRetypeTime(new Date());
                warehouseProducts.setRfid(rfid);
                warehouseProducts.setPrintStatus(RfidPrintStatusEnum.PRINTING.getCode());
                warehouseProducts.setPrintBatchNumber(printBatchNumber);
                warehouseProducts.setPrintLabelType(batchReplayModel.getLabelType());
            }
            iErpWarehouseProductsService.updateById(warehouseProducts);
        }
        return AjaxResult.success();
    }

    /**
     * 查询【仓库商品RFID信息】列表
     */
    @PreAuthorize("@ss.hasPermi('erp:warehouseProducts:productCountBySubWarehouse')")
    @GetMapping("/productCountBySubWarehouse")
    public TableDataInfo productCountBySubWarehouse(ProductCountBySubWarehouseModel model)
    {
        startPage();
        List<ProductCountBySubWarehouseModel> productsDetailModels = iErpWarehouseProductsService.productCountBySubWarehouse(model);
        return getDataTable(productsDetailModels);
    }
}
