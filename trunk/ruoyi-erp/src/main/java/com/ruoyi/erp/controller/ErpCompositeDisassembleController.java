package com.ruoyi.erp.controller;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.ruoyi.common.annotation.Log;
import com.ruoyi.common.core.controller.BaseController;
import com.ruoyi.common.core.domain.AjaxResult;
import com.ruoyi.common.core.page.TableDataInfo;
import com.ruoyi.common.core.redis.CacheUtil;
import com.ruoyi.common.enums.BusinessType;
import com.ruoyi.common.enums.CommonStatus;
import com.ruoyi.common.utils.poi.ExcelUtil;
import com.ruoyi.erp.common.constant.CacheKeyConstant;
import com.ruoyi.erp.common.enums.*;
import com.ruoyi.erp.form.ErpCompositeDisassembleForm;
import com.ruoyi.erp.form.ErpWarehouseProductsForm;
import com.ruoyi.erp.handler.InventoryHandler;
import com.ruoyi.erp.service.IErpCompositeDisassembleService;
import com.ruoyi.erp.service.IErpWarehouseProductsService;
import com.ruoyi.erp.tools.RfidStatusLogTools;
import com.ruoyi.framework.web.service.TokenService;
import com.ruoyi.model.DisassembleProductModel;
import com.ruoyi.model.ErpCompositeDisassembleModel;
import com.ruoyi.model.ErpWarehouseProductsModel;
import com.ruoyi.model.domain.ErpCompositeDisassemble;
import com.ruoyi.model.domain.ErpWarehouseProducts;
import lombok.RequiredArgsConstructor;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;

import javax.servlet.http.HttpServletRequest;
import java.util.Arrays;
import java.util.Date;
import java.util.List;

/**
 * 复合商品拆装单Controller
 *
 * @author ruoyi
 * @date 2021-12-08
 */
@RequiredArgsConstructor(onConstructor_ = @Autowired)
@RestController
@RequestMapping("/erp/disassemble")
public class ErpCompositeDisassembleController extends BaseController {

    private static final Logger log = LoggerFactory.getLogger(ErpCompositeDisassembleController.class);

    private final IErpCompositeDisassembleService compositeDisassembleService;
    private final IErpWarehouseProductsService warehouseProductsService;
    private final TokenService tokenService;
    private final RfidStatusLogTools rfidStatusLogTools;
    private final InventoryHandler inventoryHandler;

    /**
     * 查询复合商品拆装单列表
     */
    @PreAuthorize("@ss.hasPermi('erp:disassemble:list')")
    @GetMapping("/list")
    public TableDataInfo list(ErpCompositeDisassembleForm queryForm) {
        startPage();
        List<ErpCompositeDisassembleModel> list = this.compositeDisassembleService.getModelListByForm(queryForm);
        if (queryForm.getIsStockIn() != null && queryForm.getIsStockIn().equals(CommonStatus.OK.getCode())) {
            list = compositeDisassembleService.getNewDisassembleList(list);
        }
        return getDataTable(list);
    }

    /**
     * 导出复合商品拆装单列表
     */
    @PreAuthorize("@ss.hasPermi('erp:disassemble:export')")
    @Log(title = "复合商品拆装单", businessType = BusinessType.EXPORT)
    @GetMapping("/export")
    public AjaxResult export(ErpCompositeDisassemble erpCompositeDisassemble) {
        LambdaQueryWrapper<ErpCompositeDisassemble> lqw = new LambdaQueryWrapper<>(erpCompositeDisassemble);
        List<ErpCompositeDisassemble> list = this.compositeDisassembleService.list(lqw);
        ExcelUtil<ErpCompositeDisassemble> util = new ExcelUtil<>(ErpCompositeDisassemble.class);
        return util.exportExcel(list, "disassemble");
    }

    /**
     * 获取复合商品拆装单详细信息
     */
    @PreAuthorize("@ss.hasPermi('erp:disassemble:query')")
    @GetMapping(value = "/{id}")
    public AjaxResult getInfo(@PathVariable("id") Long id) {
        return AjaxResult.success(this.compositeDisassembleService.getById(id));
    }

    /**
     * 【审批】复合商品拆装单
     */
    @PreAuthorize("@ss.hasPermi('erp:disassemble:approve')")
    @Log(title = "复合商品拆装单", businessType = BusinessType.UPDATE)
    @PostMapping(value = "/approve")
    public AjaxResult approve(@RequestBody ErpCompositeDisassemble form, HttpServletRequest request) {
        ErpCompositeDisassemble disassemble = this.compositeDisassembleService.getById(form.getId());
        if (disassemble == null) {
            throw new RuntimeException("找不到复合商品拆装单");
        }
        disassemble.setApprovorId(this.tokenService.getLoginUser(request).getUser().getId());
        disassemble.setStatus(form.getStatus());
        disassemble.setRemark(form.getRemark());

        ErpWarehouseProducts warehouseProducts;
        warehouseProducts = this.warehouseProductsService.getById(disassemble.getCompositeWarehouseProductId());
        if (disassemble.getStatus() == ErpCompositeDisassembleStatusEnum.REJECTED.getCode().intValue()) {
            try {
                CacheUtil.getLock(CacheKeyConstant.WAREHOUSE_PRODUCT_UPDATE);
                log.info("加锁成功:" + CacheKeyConstant.WAREHOUSE_PRODUCT_UPDATE);
                Long logId = this.rfidStatusLogTools.save(warehouseProducts, "复合商品拆装审批拒绝前(原)", RfidStatusLogOperateTypeEnum.COMPOSITE_PRODUCT_DISASSEMBLY.getCode(), disassemble.getId().toString());
                warehouseProducts.setStatus(WarehouseProductsStatusEnum.TO_SALE.getCode());
                warehouseProducts.setUpdateTime(new Date());
                this.warehouseProductsService.updateById(warehouseProducts);
                this.rfidStatusLogTools.save(warehouseProducts, "复合商品拆装审批拒绝后(新)", RfidStatusLogOperateTypeEnum.COMPOSITE_PRODUCT_DISASSEMBLY.getCode(), disassemble.getId().toString(), logId);
            } catch (Exception e) {
                log.info(e.getMessage(), e);
            } finally {
                CacheUtil.unlock(CacheKeyConstant.WAREHOUSE_PRODUCT_UPDATE);
                log.info("返回解锁:" + CacheKeyConstant.WAREHOUSE_PRODUCT_UPDATE);
            }
            // 修改库存并出流水
            this.inventoryHandler.updateInventoryAndCreateHistory(warehouseProducts.getWarehouseId(), warehouseProducts.getWarehouseSubId(), warehouseProducts.getProductId(),
                    warehouseProducts.getSkuStockId(), SourceTypeEnums.COMPOSITE_DISASSEMBLE_REJECTED.getCode(), disassemble.getId(), null,
                    warehouseProducts.getUnitId(), warehouseProducts.getProductType(), 1, -1, 0);
        } else if (disassemble.getStatus() == ErpCompositeDisassembleStatusEnum.APPROVED.getCode().intValue()) {
         /*   //判断商品rfid状态是否为待销售
            if (!Objects.equals(warehouseProducts.getStatus(), WarehouseProductsStatusEnum.TO_SALE)) {
                return AjaxResult.error("请检查商品rfid状态");
            }*/
            try {
                CacheUtil.getLock(CacheKeyConstant.WAREHOUSE_PRODUCT_UPDATE);
                log.info("加锁成功:" + CacheKeyConstant.WAREHOUSE_PRODUCT_UPDATE);
                Long logId = this.rfidStatusLogTools.save(warehouseProducts, "复合商品拆装审批通过前(原)", RfidStatusLogOperateTypeEnum.COMPOSITE_PRODUCT_DISASSEMBLY.getCode(), disassemble.getId().toString());
                warehouseProducts.setStatus(WarehouseProductsStatusEnum.ERROR.getCode());
                warehouseProducts.setUpdateTime(new Date());
                this.warehouseProductsService.updateById(warehouseProducts);
                this.rfidStatusLogTools.save(warehouseProducts, "复合商品拆装审批通过后(新)", RfidStatusLogOperateTypeEnum.COMPOSITE_PRODUCT_DISASSEMBLY.getCode(), disassemble.getId().toString(), logId);
            } catch (Exception e) {
                log.info(e.getMessage(), e);
            } finally {
                CacheUtil.unlock(CacheKeyConstant.WAREHOUSE_PRODUCT_UPDATE);
                log.info("返回解锁:" + CacheKeyConstant.WAREHOUSE_PRODUCT_UPDATE);
            }

            // 修改库存并出流水
            this.inventoryHandler.updateInventoryAndCreateHistory(warehouseProducts.getWarehouseId(), warehouseProducts.getWarehouseSubId(), warehouseProducts.getProductId(),
                    warehouseProducts.getSkuStockId(), SourceTypeEnums.COMPOSITE_DISASSEMBLE_APPROVE.getCode(), disassemble.getId(), null,
                    warehouseProducts.getUnitId(), warehouseProducts.getProductType(), 0, -1, 0);

        }

        return toAjax(this.compositeDisassembleService.updateById(disassemble) ? 1 : 0);
    }

    /**
     * 新增复合商品拆装单
     */
    @PreAuthorize("@ss.hasPermi('erp:disassemble:add')")
    @Log(title = "复合商品拆装单", businessType = BusinessType.INSERT)
    @PostMapping
    public AjaxResult add(@RequestBody ErpWarehouseProductsForm form, HttpServletRequest request) {
        return toAjax(this.compositeDisassembleService.createCompositeDisassemble(form, request) ? 1 : 0);
    }

    /**
     * 修改复合商品拆装单
     */
    @PreAuthorize("@ss.hasPermi('erp:disassemble:edit')")
    @Log(title = "复合商品拆装单", businessType = BusinessType.UPDATE)
    @PutMapping
    public AjaxResult edit(@RequestBody ErpCompositeDisassemble erpCompositeDisassemble) {
        return toAjax(this.compositeDisassembleService.updateById(erpCompositeDisassemble) ? 1 : 0);
    }

    /**
     * 删除复合商品拆装单
     */
    @PreAuthorize("@ss.hasPermi('erp:disassemble:remove')")
    @Log(title = "复合商品拆装单", businessType = BusinessType.DELETE)
    @DeleteMapping("/{ids}")
    public AjaxResult remove(@PathVariable Long[] ids) {
        if (ids != null && ids.length > 0) {
            ErpWarehouseProducts warehouseProducts = null;
            ErpCompositeDisassemble disassemble = null;
            for (Long id : ids) {
                try {
                    CacheUtil.getLock(CacheKeyConstant.WAREHOUSE_PRODUCT_UPDATE);
                    log.info("加锁成功:" + CacheKeyConstant.WAREHOUSE_PRODUCT_UPDATE);
                    disassemble = this.compositeDisassembleService.getById(id);
                    warehouseProducts = this.warehouseProductsService.getById(disassemble.getCompositeWarehouseProductId());
                    Long logId = this.rfidStatusLogTools.save(warehouseProducts, "复合商品拆装单【删除】（原）", RfidStatusLogOperateTypeEnum.COMPOSITE_PRODUCT_DISASSEMBLY.getCode(), disassemble.getId().toString());
                    warehouseProducts.setStatus(WarehouseProductsStatusEnum.TO_SALE.getCode());
                    warehouseProducts.setIsReplace(WarehouseProductReplaceEnum.YES_REPLACE.getCode());
                    this.warehouseProductsService.updateById(warehouseProducts);
                    this.rfidStatusLogTools.save(warehouseProducts, "复合商品拆装单【删除】（新）", RfidStatusLogOperateTypeEnum.COMPOSITE_PRODUCT_DISASSEMBLY.getCode(), disassemble.getId().toString(), logId);
                } catch (Exception e) {
                    log.info(e.getMessage(), e);
                } finally {
                    CacheUtil.unlock(CacheKeyConstant.WAREHOUSE_PRODUCT_UPDATE);
                    log.info("返回解锁:" + CacheKeyConstant.WAREHOUSE_PRODUCT_UPDATE);
                }

                if (warehouseProducts != null && disassemble != null) {
                    // 修改库存并出流水
                    this.inventoryHandler.updateInventoryAndCreateHistory(warehouseProducts.getWarehouseId(), warehouseProducts.getWarehouseSubId(), warehouseProducts.getProductId(),
                            warehouseProducts.getSkuStockId(), SourceTypeEnums.COMPOSITE_DISASSEMBLE_DELETED.getCode(), disassemble.getId(), null,
                            warehouseProducts.getUnitId(), warehouseProducts.getProductType(), 1, -1, 0);
                }
            }
            return toAjax(this.compositeDisassembleService.removeByIds(Arrays.asList(ids)) ? 1 : 0);
        } else {
            throw new RuntimeException("复合商品拆装单ID不能为空");
        }
    }

    /**
     * 复合商品拆装单详细
     */
    @PreAuthorize("@ss.hasPermi('erp:disassemble:list')")
    @GetMapping(value = "/details/{id}")
    public AjaxResult details(@PathVariable("id") Long id) {
        return AjaxResult.success(this.compositeDisassembleService.getById(id));
    }

    /**
     * 获取复合商品
     */
    @GetMapping("/listCompositeProduct")
    public TableDataInfo listCompositeProduct(ErpWarehouseProductsForm queryForm) {
        startPage();
        List<ErpWarehouseProductsModel> list = this.warehouseProductsService.getModelListByForm(queryForm);
        return getDataTable(list);
    }


    /**
     * 复合商品拆装单品详细
     */
    @GetMapping(value = "/getDisassembleDetail/{id}")
    public AjaxResult getDisassembleDetail(@PathVariable("id") Long id) {
        List<DisassembleProductModel> disassembleProductModelList = compositeDisassembleService.getDisassembleDetail(id);
        return AjaxResult.success(disassembleProductModelList);
    }
}
