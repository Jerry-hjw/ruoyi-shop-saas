package com.ruoyi.erp.controller;

import com.alibaba.fastjson.JSON;
import com.alibaba.fastjson.TypeReference;
import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.ruoyi.common.annotation.Log;
import com.ruoyi.common.core.controller.BaseController;
import com.ruoyi.common.core.domain.AjaxResult;
import com.ruoyi.common.core.page.TableDataInfo;
import com.ruoyi.common.enums.BusinessType;
import com.ruoyi.common.utils.StringUtils;
import com.ruoyi.common.utils.poi.ExcelUtil;
import com.ruoyi.model.domain.*;
import com.ruoyi.model.ErpWarehouseModel;
import com.ruoyi.model.WarehouseAreaModel;
import com.ruoyi.erp.service.*;
import com.ruoyi.erp.tools.ForeignPostTools;
import com.ruoyi.framework.web.service.SysPermissionService;
import com.ruoyi.model.api.v1.AuthForeignHead;
import com.ruoyi.model.api.v1.request.ApiAuthForeignRequest;
import com.ruoyi.model.api.v1.request.body.foreign.ForeignGetErpWarehouseRequestBody;
import com.ruoyi.model.api.v1.request.body.foreign.ForeignGetWarehouseListRequestBody;
import com.ruoyi.model.api.v1.response.ApiResponse;
import com.ruoyi.model.api.v1.response.body.foreign.*;
import com.ruoyi.model.domain.*;
import com.ruoyi.model.exception.ApiErrorCode;
import lombok.RequiredArgsConstructor;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;

import java.text.SimpleDateFormat;
import java.util.*;

/**
 * 仓库Controller
 *
 * @author ruoyi
 * @date 2021-04-09
 */
@RequiredArgsConstructor(onConstructor_ = @Autowired)
@RestController
@RequestMapping("/erp/warehouse")
public class ErpWarehouseController extends BaseController {

    @Value("${common.platformType:HK}")
    private String platformType;

    private final IErpWarehouseService erpWarehouseService;

    private final IErpTakeAreaService takeAreaService;

    private final IErpWarehouseAreaIntermService warehouseAreaIntermService;

    private final IErpWarehouseSubService erpWarehouseSubService;

    private final SysPermissionService sysPermissionService;
    private final ForeignPostTools foreignPostTools;

    private final IErpPlatformService erpPlatformService;

    /**
     * 查询仓库列表
     */
    @PreAuthorize("@ss.hasPermi('erp:warehouse:list')")
    @GetMapping("/list")
    public TableDataInfo list(ErpWarehouseModel erpWarehouse) throws Exception {
        startPage();
        LambdaQueryWrapper<ErpWarehouse> lqw = new LambdaQueryWrapper<>();
        if (StringUtils.isNotBlank(erpWarehouse.getName())) {
            lqw.like(ErpWarehouse::getName, erpWarehouse.getName());
        }
        if (erpWarehouse.getType() != null) {
            lqw.eq(ErpWarehouse::getType, erpWarehouse.getType());
        }
        if (erpWarehouse.getAreaId() != null) {
            lqw.eq(ErpWarehouse::getAreaId, erpWarehouse.getAreaId());
        }
        if (erpWarehouse.getStatus() != null) {
            lqw.eq(ErpWarehouse::getStatus, erpWarehouse.getStatus());
        }
        SimpleDateFormat sdf = new SimpleDateFormat("yyyy-MM-dd HH:mm:ss");
        if (StringUtils.isNotBlank(erpWarehouse.getCreateTimeBegin())) {
            lqw.ge(ErpWarehouse::getCreateTime, sdf.parse(erpWarehouse.getCreateTimeBegin() + " 00:00:00"));
        }
        if (StringUtils.isNotBlank(erpWarehouse.getCreateTimeEnd())) {
            lqw.le(ErpWarehouse::getCreateTime, sdf.parse(erpWarehouse.getCreateTimeEnd() + " 23:59:59"));
        }

        lqw.orderByDesc(ErpWarehouse::getCreateTime);
        List<ErpWarehouse> list = erpWarehouseService.list(lqw);
        return getDataTable(list);
    }

    @GetMapping("/listForOptions")
    public TableDataInfo listForOptions(ErpWarehouseModel erpWarehouse) throws Exception {
        return list(erpWarehouse);
    }


    /**
     * 导出仓库列表
     */
    @PreAuthorize("@ss.hasPermi('erp:warehouse:export')")
    @Log(title = "仓库", businessType = BusinessType.EXPORT)
    @GetMapping("/export")
    public AjaxResult export(ErpWarehouse erpWarehouse) {
        LambdaQueryWrapper<ErpWarehouse> lqw = new LambdaQueryWrapper<>(erpWarehouse);
        List<ErpWarehouse> list = erpWarehouseService.list(lqw);
        ExcelUtil<ErpWarehouse> util = new ExcelUtil<>(ErpWarehouse.class);
        return util.exportExcel(list, "warehouse");
    }

    /**
     * 获取仓库详细信息
     */
    @PreAuthorize("@ss.hasPermi('erp:warehouse:query')")
    @GetMapping(value = "/{id}")
    public AjaxResult getInfo(@PathVariable("id") Long id) {
        return AjaxResult.success(erpWarehouseService.getById(id));
    }

    /**
     * 新增仓库
     */
    @PreAuthorize("@ss.hasPermi('erp:warehouse:add')")
    @Log(title = "仓库", businessType = BusinessType.INSERT)
    @PostMapping
    public AjaxResult add(@RequestBody ErpWarehouse erpWarehouse) {
        erpWarehouse.setCreateTime(new Date());
        if (erpWarehouseService.getByCode(erpWarehouse.getCode()) != null || handleGetWarehouse(erpWarehouse.getCode())) {
            return AjaxResult.error("新增仓库失败，仓库编码 " + erpWarehouse.getCode() + " 已存在");
        }
        boolean success = erpWarehouseService.save(erpWarehouse);
        if (success) {
            ErpWarehouseSub warehouseSub = new ErpWarehouseSub();
            warehouseSub.setName("默认子仓库");
            warehouseSub.setCreateTime(new Date());
            warehouseSub.setWarehouseId(erpWarehouse.getId());
            erpWarehouseSubService.save(warehouseSub);
        }
        return toAjax(success ? 1 : 0);
    }

    /**
     * 修改仓库
     */
    @PreAuthorize("@ss.hasPermi('erp:warehouse:edit')")
    @Log(title = "仓库", businessType = BusinessType.UPDATE)
    @PutMapping
    public AjaxResult edit(@RequestBody ErpWarehouse erpWarehouse) {
        ErpWarehouse warehouse = erpWarehouseService.getOne(new LambdaQueryWrapper<ErpWarehouse>()
                .eq(ErpWarehouse::getCode, erpWarehouse.getCode())
                .ne(ErpWarehouse::getId, erpWarehouse.getId()));
        if (warehouse != null) {
            return AjaxResult.error("修改仓库失败，仓库编码 " + erpWarehouse.getCode() + " 已存在");
        }
        return toAjax(erpWarehouseService.updateById(erpWarehouse) ? 1 : 0);
    }

    /**
     * 删除仓库
     */
    @PreAuthorize("@ss.hasPermi('erp:warehouse:remove')")
    @Log(title = "仓库", businessType = BusinessType.DELETE)
    @DeleteMapping("/{ids}")
    public AjaxResult remove(@PathVariable Long[] ids) {
        for (Long warehouseId : ids) {
            boolean isDel = erpWarehouseService.deleteWarehouse(warehouseId);
            if (isDel) {
                return AjaxResult.success();
            } else {
                return AjaxResult.error("仓库已关联操作，不允许删除。");
            }
        }
        return toAjax(erpWarehouseService.removeByIds(Arrays.asList(ids)) ? 1 : 0);
    }

    /**
     * 仓库详细
     */
    @PreAuthorize("@ss.hasPermi('erp:warehouse:list')")
    @GetMapping(value = "/details/{id}")
    public AjaxResult details(@PathVariable("id") Long id) {
        return AjaxResult.success(erpWarehouseService.getById(id));
    }


    /**
     * 获取仓库配送地区
     */
    @PostMapping(value = "/getWarehouseArea/{id}")
    public AjaxResult getWarehouseArea(@PathVariable("id") Long id) {
        return AjaxResult.success(erpWarehouseService.selectAreaList(id));
    }

    /**
     * 保存仓库配送地区
     */
    @PostMapping(value = "/saveWarehouseArea")
    public AjaxResult saveWarehouseArea(@RequestBody WarehouseAreaModel warehouseArea) {
//    	Arrays.asList(areaIdList)
        return AjaxResult.success(erpWarehouseService.saveWarehouseArea(
                warehouseArea.getAreaIdList(), warehouseArea.getWarehouseId()));
    }


    /**
     * 提货地区列表
     */
    @GetMapping("/takeAreaList")
    public TableDataInfo takeAreaList(ErpTakeArea queryParams) {
        startPage();
        LambdaQueryWrapper<ErpTakeArea> lqw = new LambdaQueryWrapper<>();
        lqw.orderByDesc(ErpTakeArea::getCreateTime);
        List<ErpTakeArea> list = takeAreaService.list(lqw);
        return getDataTable(list);
    }

    /**
     * 保存仓库配送地区
     */
    @PostMapping(value = "/saveTakeArea")
    public AjaxResult saveTakeArea(@RequestBody ErpWarehouseAreaInterm warehouseAreaInterm) {
        try {
            warehouseAreaIntermService.saveTakeArea(warehouseAreaInterm);
        } catch (Exception e) {
            e.printStackTrace();
            return AjaxResult.error(e.getLocalizedMessage());
        }
        return AjaxResult.success();
    }


    /**
     * 获取仓库提货地区
     */
    @GetMapping(value = "/getTakeAreaByWarehouseId/{warehouseId}")
    public AjaxResult getTakeAreaByWarehouseId(@PathVariable("warehouseId") Long warehouseId) {
        return AjaxResult.success(warehouseAreaIntermService.getByWarehouseId(warehouseId));
    }

    @GetMapping("/getPlatformList")
    public AjaxResult getPlatformList() {
        return AjaxResult.success(erpPlatformService.getList(platformType));
    }

    /**
     * 检查是否有权限查看成本价
     */
    @GetMapping(value = "/checkShowCostPrice")
    public AjaxResult checkShowCostPrice() {

        // 库存，库存流水 ,子仓库查询，仓库商品明细等页面用到些标识
        int isShowCostPrice = sysPermissionService.checkPermi("erp:costPrice:view") ? 1 : 0;

        return AjaxResult.success(isShowCostPrice);
    }

    /**
     * 检查是否有权限查看未销售库存商品成本价
     */
    @GetMapping(value = "/checkShowCostPrice4UnSale")
    public AjaxResult checkShowCostPrice4UnSale() {

        // 库存，库存流水 ,子仓库查询，仓库商品明细等页面用到些标识
        int isShowCostPrice = sysPermissionService.checkPermi("erp:unSaleCostPrice:view") ? 1 : 0;

        return AjaxResult.success(isShowCostPrice);
    }

    ////调用中心服务器的同步方法
    public Boolean handleGetWarehouse(String code){
        boolean result = false;
        ErpPlatform currentPlatform = erpPlatformService.getByTips(platformType);
        List<ErpPlatform> list = erpPlatformService.list();
        for (ErpPlatform platform : list) {
            if (!Objects.equals(currentPlatform.getId(), platform.getId())) {
                ForeignGetErpWarehouseRequestBody body = new ForeignGetErpWarehouseRequestBody();
                body.setCode(code);
                String resp = foreignPostTools.postToCenter(platform.getApiUrl()+"/shop-foreign/warehouse/getErpWarehouse",currentPlatform.getId(), platform.getApiKey(), body);
                ApiResponse<ForeignGetWarehouseDetailResponseBody> apiResponse = JSON.parseObject(resp, new TypeReference<ApiResponse<ForeignGetWarehouseDetailResponseBody>>(){});
                if(apiResponse.getHead().getCode().equals(ApiErrorCode.CODE_00.getCode())){
                    result = true;
                    break;
                }
            }
        }
        return result;
    }
}
