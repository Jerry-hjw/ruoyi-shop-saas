package com.ruoyi.erp.controller;

import com.alibaba.fastjson.JSONObject;
import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;

import java.util.List;
import java.util.Arrays;

import com.ruoyi.common.config.RuoYiConfig;
import com.ruoyi.common.core.domain.model.LoginUser;
import com.ruoyi.common.utils.StringUtils;
import com.ruoyi.common.utils.file.FileUploadUtils;
import com.ruoyi.common.utils.file.FileUtils;
import com.ruoyi.erp.service.IErpB2bPurchaseOrderDetailService;
import com.ruoyi.erp.service.IErpB2bPurchaseOrderService;
import com.ruoyi.framework.web.service.TokenService;
import com.ruoyi.model.ErpB2bPurchaseOrderDetailModel;
import com.ruoyi.model.ErpB2bPurchaseOrderModel;
import com.ruoyi.model.ErpPurchaseOrderDetailModel;
import com.ruoyi.model.domain.ErpB2bPurchaseOrder;
import com.ruoyi.model.domain.ErpB2bPurchaseOrderDetail;
import com.ruoyi.model.domain.ErpPurchaseOrder;
import lombok.RequiredArgsConstructor;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;
import com.ruoyi.common.annotation.Log;
import com.ruoyi.common.core.controller.BaseController;
import com.ruoyi.common.core.domain.AjaxResult;
import com.ruoyi.common.enums.BusinessType;
import com.ruoyi.common.utils.poi.ExcelUtil;
import com.ruoyi.common.core.page.TableDataInfo;
import org.springframework.web.multipart.MultipartFile;

import javax.servlet.http.HttpServletRequest;
import javax.servlet.http.HttpServletResponse;

/**
 * 【请填写功能名称】Controller
 *
 * @author ruoyi
 * @date 2023-06-25
 */
@RequiredArgsConstructor(onConstructor_ = @Autowired)
@RestController
@RequestMapping("/erp/b2bPurchaseOrderDetail" )
public class ErpB2bPurchaseOrderDetailController extends BaseController {

    private final IErpB2bPurchaseOrderDetailService iErpB2bPurchaseOrderDetailService;

    /**
     * 查询【请填写功能名称】列表
     */
    @PreAuthorize("@ss.hasPermi('erp:b2bPurchaseOrderDetail:list')")
    @GetMapping("/list")
    public TableDataInfo list(ErpB2bPurchaseOrderDetail erpB2bPurchaseOrderDetail)
    {
        startPage();
        LambdaQueryWrapper<ErpB2bPurchaseOrderDetail> lqw = new LambdaQueryWrapper<ErpB2bPurchaseOrderDetail>();
        List<ErpB2bPurchaseOrderDetail> list = iErpB2bPurchaseOrderDetailService.list(lqw);
        return getDataTable(list);
    }

    /**
     * 导出【请填写功能名称】列表
     */
    @PreAuthorize("@ss.hasPermi('erp:b2bPurchaseOrderDetail:export')" )
    @Log(title = "【请填写功能名称】" , businessType = BusinessType.EXPORT)
    @GetMapping("/export" )
    public AjaxResult export(ErpB2bPurchaseOrderDetail erpB2bPurchaseOrderDetail) {
        LambdaQueryWrapper<ErpB2bPurchaseOrderDetail> lqw = new LambdaQueryWrapper<ErpB2bPurchaseOrderDetail>(erpB2bPurchaseOrderDetail);
        List<ErpB2bPurchaseOrderDetail> list = iErpB2bPurchaseOrderDetailService.list(lqw);
        ExcelUtil<ErpB2bPurchaseOrderDetail> util = new ExcelUtil<ErpB2bPurchaseOrderDetail>(ErpB2bPurchaseOrderDetail. class);
        return util.exportExcel(list, "detail" );
    }

    /**
     * 获取【请填写功能名称】详细信息
     */
    @PreAuthorize("@ss.hasPermi('erp:b2bPurchaseOrderDetail:query')" )
    @GetMapping(value = "/{id}" )
    public AjaxResult getInfo(@PathVariable("id" ) Long id) {
        return AjaxResult.success(iErpB2bPurchaseOrderDetailService.getById(id));
    }

    /**
     * 新增【请填写功能名称】
     */
    @PreAuthorize("@ss.hasPermi('erp:b2bPurchaseOrderDetail:add')" )
    @Log(title = "【请填写功能名称】" , businessType = BusinessType.INSERT)
    @PostMapping
    public AjaxResult add(@RequestBody ErpB2bPurchaseOrderDetail erpB2bPurchaseOrderDetail) {
        return toAjax(iErpB2bPurchaseOrderDetailService.save(erpB2bPurchaseOrderDetail) ? 1 : 0);
    }

    /**
     * 修改【请填写功能名称】
     */
    @PreAuthorize("@ss.hasPermi('erp:b2bPurchaseOrderDetail:edit')" )
    @Log(title = "【请填写功能名称】" , businessType = BusinessType.UPDATE)
    @PutMapping
    public AjaxResult edit(@RequestBody ErpB2bPurchaseOrderDetail erpB2bPurchaseOrderDetail) {
        return toAjax(iErpB2bPurchaseOrderDetailService.updateById(erpB2bPurchaseOrderDetail) ? 1 : 0);
    }

    /**
     * 删除【请填写功能名称】
     */
    @PreAuthorize("@ss.hasPermi('erp:b2bPurchaseOrderDetail:remove')" )
    @Log(title = "【请填写功能名称】" , businessType = BusinessType.DELETE)
    @DeleteMapping("/{ids}" )
    public AjaxResult remove(@PathVariable Long[] ids) {
        return toAjax(iErpB2bPurchaseOrderDetailService.removeByIds(Arrays.asList(ids)) ? 1 : 0);
    }

    /**
     * 【请填写功能名称】详细
     */
    @PreAuthorize("@ss.hasPermi('erp:b2bPurchaseOrderDetail:list')" )
    @GetMapping(value = "/details/{id}" )
    public AjaxResult details(@PathVariable("id" ) Long id) {
        return AjaxResult.success(iErpB2bPurchaseOrderDetailService.getById(id));
    }

}
