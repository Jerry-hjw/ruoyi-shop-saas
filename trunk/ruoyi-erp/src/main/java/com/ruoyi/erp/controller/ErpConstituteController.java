package com.ruoyi.erp.controller;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.ruoyi.common.annotation.Log;
import com.ruoyi.common.core.controller.BaseController;
import com.ruoyi.common.core.domain.AjaxResult;
import com.ruoyi.common.core.page.TableDataInfo;
import com.ruoyi.common.core.redis.CacheUtil;
import com.ruoyi.common.enums.BusinessType;
import com.ruoyi.common.utils.poi.ExcelUtil;
import com.ruoyi.erp.common.constant.CacheKeyConstant;
import com.ruoyi.model.domain.ErpConstitute;
import com.ruoyi.erp.service.IErpConstituteService;
import com.ruoyi.erp.service.IErpWarehouseProductsService;
import com.ruoyi.model.*;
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
 * 【请填写功能名称】Controller
 *
 * @author ruoyi
 * @date 2021-04-26
 */
@RequiredArgsConstructor(onConstructor_ = @Autowired)
@RestController
@RequestMapping("/erp/constitute")
public class ErpConstituteController extends BaseController {

    private static final Logger log = LoggerFactory.getLogger(ErpConstituteController.class);

    private final IErpConstituteService iErpConstituteService;

    private final IErpWarehouseProductsService erpWarehouseProductsService;

    /**
     * 查询【请填写功能名称】列表
     */
    @PreAuthorize("@ss.hasPermi('erp:constitute:list')")
    @GetMapping("/list")
    public TableDataInfo list(CombinQuery combinQuery, Date inBeginTime, Date inEndTime) {
        startPage();
        List<CombinModel> list = iErpConstituteService.getConstitute(combinQuery);
        return getDataTable(list);
    }

    /**
     * 查询组装单列表
     */
    @PreAuthorize("@ss.hasPermi('erp:constitute:list')")
    @GetMapping("/getByProductCombin")
    public TableDataInfo getByProductCombinList(Integer warehouseType, String name) {
        startPage();
        List<ProductCombinModel> list = iErpConstituteService.getByProductCombin(warehouseType, name);
        return getDataTable(list);
    }

    /**
     * 查询组装单列表
     */
    @PreAuthorize("@ss.hasPermi('erp:constitute:list')")
    @GetMapping("/getByProductDatailCombin")
    public TableDataInfo getByProductDatailCombin(Long productMainId, Long warehouseId, Long warehouseSubId, Integer type) {
//        startPage();
        List<ProductCombinDatailModel> list = iErpConstituteService.getByProductDatailCombin(productMainId, warehouseId, warehouseSubId, type);
        return getDataTable(list);
    }

    /**
     * 查询【拆装】列表
     */
    @GetMapping("/getProductCombinByWarehouseId")
    public TableDataInfo getProduct(Long warehouseId, Long warehouseSubId, String productName) {
        startPage();
        List<ProductCombinModel> list = iErpConstituteService.getProductCombinByWarehouseId(warehouseId, warehouseSubId, productName);
        return getDataTable(list);
    }

    /**
     * 新增【组装单】
     */
    @PreAuthorize("@ss.hasPermi('erp:constitute:add')")
    @Log(title = "新增拆装组装单", businessType = BusinessType.INSERT)
    @PostMapping("/addCombin")
    public AjaxResult addCombin(@RequestBody CombinQuery combinQuery, HttpServletRequest request) {
        iErpConstituteService.addCombin(combinQuery, request);
        return AjaxResult.success();
    }

    /**
     * 修改【组装单】
     * 修改方法相同，没有api调用
     */
    @PreAuthorize("@ss.hasPermi('erp:constitute:add')")
    @Log(title = "拆装组装修改", businessType = BusinessType.INSERT)
    @PostMapping("/updateCombin")
    public AjaxResult updateCombin(CombinQuery combinQuery, HttpServletRequest request) {
        iErpConstituteService.updateCombin(combinQuery, request);
        return AjaxResult.success();
    }

    /**
     * 查询【请填写功能名称】列表
     */
    @PreAuthorize("@ss.hasPermi('erp:constitute:list')")
    @GetMapping("/getConstituteDetail")
    public TableDataInfo getConstituteDetail(Long id, Long warehouseId) {
        List<ProductCombinDatailModel> list = iErpConstituteService.getConstituteDetail(id, warehouseId);
        return getDataTable(list);
    }

    /**
     * 查询【请填写功能名称】列表
     */
    @PreAuthorize("@ss.hasPermi('erp:constitute:list')")
    @GetMapping("/getChangeConstituteDetail")
    public TableDataInfo getChangeConstituteDetail(Long id, Long warehouseId, Long warehouseSubId, Integer type) {
        List<ProductCombinDatailModel> list = iErpConstituteService.getChangeConstituteDetail(id, warehouseId, warehouseSubId, type);
        return getDataTable(list);
    }

    /**
     * 审批【组装单】
     */
    @PreAuthorize("@ss.hasPermi('erp:constitute:approve')")
    @Log(title = "组装审批", businessType = BusinessType.UPDATE)
    @PostMapping("/approval")
    public AjaxResult approval(CombinQuery combinQuery, HttpServletRequest request) {
        try {
//        	CacheUtil.getLock(CacheKeyConstant.STOCK_CONSTITUTE_APPROVE + request.getSession().getId());
            CacheUtil.getLock(CacheKeyConstant.STOCK_LOCK);
            iErpConstituteService.approval(combinQuery, request);
            return AjaxResult.success();
        } catch (Exception e) {
            log.info(e.getMessage(), e);
            return AjaxResult.error(e.getMessage());
        } finally {
//			CacheUtil.unlock(CacheKeyConstant.STOCK_CONSTITUTE_APPROVE + request.getSession().getId());
            CacheUtil.unlock(CacheKeyConstant.STOCK_LOCK);
        }
    }

    /**
     * 审批【拆装单】
     */
    @PreAuthorize("@ss.hasPermi('erp:constitute:approve')")
    @Log(title = "拆装审批", businessType = BusinessType.UPDATE)
    @PostMapping("/destuffingApproval")
    public AjaxResult destuffingApproval(CombinQuery combinQuery, HttpServletRequest request) {

        try {
//			CacheUtil.getLock(CacheKeyConstant.STOCK_CONSTITUTE_APPROVE + request.getSession().getId());
            CacheUtil.getLock(CacheKeyConstant.STOCK_LOCK);
            iErpConstituteService.destuffingApproval(combinQuery, request);
            return AjaxResult.success();

        } catch (Exception e) {
            log.info(e.getMessage(), e);
            return AjaxResult.error(e.getMessage());
        } finally {
            CacheUtil.unlock(CacheKeyConstant.STOCK_LOCK);
//			CacheUtil.unlock(CacheKeyConstant.STOCK_CONSTITUTE_APPROVE + request.getSession().getId());
        }
    }

    /**
     * 拒接
     *
     * @param combinQuery
     * @param request
     * @return
     */
    @PreAuthorize("@ss.hasPermi('erp:constitute:approve')")
    @Log(title = "拆装组装拒绝", businessType = BusinessType.INSERT)
    @PostMapping("/reject")
    public AjaxResult reject(CombinQuery combinQuery, HttpServletRequest request) {
        iErpConstituteService.reject(combinQuery, request);
        return AjaxResult.success();
    }

    /**
     * 导出【请填写功能名称】列表
     */
    @PreAuthorize("@ss.hasPermi('erp:constitute:export')")
    @Log(title = "导出拆装组装", businessType = BusinessType.EXPORT)
    @GetMapping("/export")
    public AjaxResult export(ErpConstitute erpConstitute) {
        LambdaQueryWrapper<ErpConstitute> lqw = new LambdaQueryWrapper<>(erpConstitute);
        List<ErpConstitute> list = iErpConstituteService.list(lqw);
        ExcelUtil<ErpConstitute> util = new ExcelUtil<>(ErpConstitute.class);
        return util.exportExcel(list, "constitute");
    }

    /**
     * 获取【请填写功能名称】详细信息
     */
    @GetMapping(value = "/{id}")
    public AjaxResult getInfo(@PathVariable("id") Long id) {
        return AjaxResult.success(iErpConstituteService.getById(id));
    }

    /**
     * 新增【请填写功能名称】
     */
    @PreAuthorize("@ss.hasPermi('erp:constitute:add')")
    @Log(title = "创建拆装组装单", businessType = BusinessType.INSERT)
    @PostMapping
    public AjaxResult add(@RequestBody CombinQuery combinQuery, HttpServletRequest request) {

        try {
//    		CacheUtil.getLock(CacheKeyConstant.STOCK_CONSTITUTE_ADD + request.getSession().getId());
            CacheUtil.getLock(CacheKeyConstant.STOCK_LOCK);
            iErpConstituteService.addCombin(combinQuery, request);
        } catch (Exception e) {
            log.info(e.getMessage(), e);
            return AjaxResult.error(e.getMessage());
        } finally {
//			CacheUtil.unlock(CacheKeyConstant.STOCK_CONSTITUTE_ADD + request.getSession().getId());
            CacheUtil.unlock(CacheKeyConstant.STOCK_LOCK);
        }

        return AjaxResult.success();
    }

    /**
     * 修改【请填写功能名称】
     */
    @PreAuthorize("@ss.hasPermi('erp:constitute:edit')")
    @Log(title = "编辑组装拆装单", businessType = BusinessType.UPDATE)
    @PutMapping
    public AjaxResult edit(@RequestBody CombinQuery combinQuery, HttpServletRequest request) {

        try {
            iErpConstituteService.updateCombin(combinQuery, request);
        } catch (Exception e) {
            log.info(e.getMessage(), e);
            return AjaxResult.error(e.getMessage());
        }

        return AjaxResult.success();

    }

    /**
     * 删除【请填写功能名称】
     */
    @PreAuthorize("@ss.hasPermi('erp:constitute:remove')")
    @Log(title = "【请填写功能名称】", businessType = BusinessType.DELETE)
    @DeleteMapping("/{ids}")
    public AjaxResult remove(@PathVariable Long[] ids) {
        int result = 0;
        if (ids != null) {
            for (Long id : ids) {
                iErpConstituteService.deleteByConstituteId(id);
            }
            result = iErpConstituteService.removeByIds(Arrays.asList(ids)) ? 1 : 0;
        }
        return toAjax(result);
    }

    /**
     * 【请填写功能名称】详细
     */
    @PreAuthorize("@ss.hasPermi('erp:constitute:list')")
    @GetMapping(value = "/details/{id}")
    public AjaxResult details(@PathVariable("id") Long id) {
        return AjaxResult.success(iErpConstituteService.getById(id));
    }

    /**
     * 查询【请填写功能名称】列表
     */
    @GetMapping("/rfidList")
    public TableDataInfo rfidList(Long constituteId, Integer type) {

        List<WarehouseProductModel> list = erpWarehouseProductsService.getListByConstituteId(constituteId, type);
        return getDataTable(list);
    }

}
