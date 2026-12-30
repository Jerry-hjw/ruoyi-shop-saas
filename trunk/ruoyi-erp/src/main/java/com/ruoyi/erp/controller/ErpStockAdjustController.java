package com.ruoyi.erp.controller;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.ruoyi.common.annotation.Log;
import com.ruoyi.common.core.controller.BaseController;
import com.ruoyi.common.core.domain.AjaxResult;
import com.ruoyi.common.core.domain.model.LoginUser;
import com.ruoyi.common.core.page.TableDataInfo;
import com.ruoyi.common.enums.BusinessType;
import com.ruoyi.common.utils.poi.ExcelUtil;
import com.ruoyi.erp.common.enums.ErpStockAdjustStatusEnum;
import com.ruoyi.model.domain.ErpStockAdjust;
import com.ruoyi.model.SelectStockAdjustModel;
import com.ruoyi.model.StockAdjustModel;
import com.ruoyi.erp.service.IErpStockAdjustService;
import com.ruoyi.framework.web.service.TokenService;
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
 * 调节单Controller
 *
 * @author ruoyi
 * @date 2021-04-14
 */
@RequiredArgsConstructor(onConstructor_ = @Autowired)
@RestController
@RequestMapping("/erp/adjust")
public class ErpStockAdjustController extends BaseController {

    private static final Logger log = LoggerFactory.getLogger(ErpStockAdjustController.class);
    private final IErpStockAdjustService iErpStockAdjustService;
    private final TokenService tokenService;

    /**
     * 查询调节单列表
     */
    @PreAuthorize("@ss.hasPermi('erp:adjust:list')")
    @GetMapping("/list")
    public TableDataInfo list(ErpStockAdjust erpStockAdjust, Date inBeginTime, Date inEndTime, Date approverBeginTime, Date approverEndTime) {
        startPage();
        erpStockAdjust.setInBeginTime(inBeginTime);
        erpStockAdjust.setInEndTime(inEndTime);
        erpStockAdjust.setApproverBeginTime(approverBeginTime);
        erpStockAdjust.setApproverEndTime(approverEndTime);
//        List<SelectStockAdjustModel> list = iErpStockAdjustService.selectErpStockAdjustList(erpStockAdjust);
        List<SelectStockAdjustModel> list = iErpStockAdjustService.selectErpStockAdjustListByWarehouseId(erpStockAdjust);

        return getDataTable(list);
    }

    /**
     * 新增调节单
     */
    @PreAuthorize("@ss.hasPermi('erp:adjust:add')")
    @Log(title = "新增调节单", businessType = BusinessType.INSERT)
    @PostMapping("/addStockAdjust")
    public AjaxResult addStockAdjust(StockAdjustModel stockAdjustModel, HttpServletRequest request) {
        iErpStockAdjustService.addStockAdjust(stockAdjustModel, request);
        return AjaxResult.success();
    }

    /**
     * 修改调节单
     */
    @PreAuthorize("@ss.hasPermi('erp:adjust:edit')")
    @Log(title = "修改调节单", businessType = BusinessType.UPDATE)
    @PostMapping("/updateByStockAdjust")
    public AjaxResult updateByStockAdjust(StockAdjustModel stockAdjustModel, HttpServletRequest request) {
        iErpStockAdjustService.updateByStockAdjust(stockAdjustModel, request);
        return AjaxResult.success();
    }

    /**
     * 同意调解并入库
     */
    @PreAuthorize("@ss.hasPermi('erp:adjust:approve')")
    @Log(title = "调节单审批通过", businessType = BusinessType.UPDATE)
    @PostMapping("/addStorage")
    public AjaxResult addStorage(StockAdjustModel stockAdjustModel, HttpServletRequest request) {
        try {
//        	CacheUtil.getLock(CacheKeyConstant.STOCK_ADJUST_APPROVE + request.getSession().getId());
//            CacheUtil.getLock(CacheKeyConstant.STOCK_LOCK);
            iErpStockAdjustService.addStorage(stockAdjustModel, request);
            return AjaxResult.success();
        } catch (Exception e) {
            log.info(e.getMessage(), e);
            return AjaxResult.error(e.getMessage());
        }
//        finally {
//			CacheUtil.unlock(CacheKeyConstant.STOCK_ADJUST_APPROVE + request.getSession().getId());
//            CacheUtil.unlock(CacheKeyConstant.STOCK_LOCK);
//        }
    }

    /**
     * 拒绝调节请求
     *
     * @param stockAdjustModel
     * @param request
     * @return
     */
    @PreAuthorize("@ss.hasPermi('erp:adjust:approve')")
    @Log(title = "调节单拒绝", businessType = BusinessType.UPDATE)
    @RequestMapping(value = "/rejectStockIn", method = {RequestMethod.POST})
    public AjaxResult rejectStockIn(StockAdjustModel stockAdjustModel, HttpServletRequest request) {
        ErpStockAdjust erpStockAdjust = iErpStockAdjustService.getById(stockAdjustModel.getAdjustId());
        erpStockAdjust.setApproveTime(new Date());
        erpStockAdjust.setRejectReason(stockAdjustModel.getRejectReason());
        LoginUser loginUser = this.tokenService.getLoginUser(request);
        erpStockAdjust.setApprover(loginUser.getUser().getId());
        erpStockAdjust.setStatus(2);//已拒绝
        iErpStockAdjustService.updateById(erpStockAdjust);
        return AjaxResult.success();
    }


    /**
     * 导出调节单列表
     */
    @PreAuthorize("@ss.hasPermi('erp:adjust:export')")
    @Log(title = "调节单", businessType = BusinessType.EXPORT)
    @GetMapping("/export")
    public AjaxResult export(ErpStockAdjust erpStockAdjust) {
        LambdaQueryWrapper<ErpStockAdjust> lqw = new LambdaQueryWrapper<>(erpStockAdjust);
        List<ErpStockAdjust> list = iErpStockAdjustService.list(lqw);
        ExcelUtil<ErpStockAdjust> util = new ExcelUtil<>(ErpStockAdjust.class);
        return util.exportExcel(list, "adjust");
    }

    /**
     * 获取调节单详细信息
     */
    @PreAuthorize("@ss.hasPermi('erp:adjust:query')")
    @GetMapping(value = "/{id}")
    public AjaxResult getInfo(@PathVariable("id") Long id) {
        return AjaxResult.success(iErpStockAdjustService.getById(id));
    }

    /**
     * 新增调节单
     */
    @PreAuthorize("@ss.hasPermi('erp:adjust:add')")
    @Log(title = "调节单", businessType = BusinessType.INSERT)
    @PostMapping
    public AjaxResult add(@RequestBody ErpStockAdjust erpStockAdjust) {
        return toAjax(iErpStockAdjustService.save(erpStockAdjust) ? 1 : 0);
    }

    /**
     * 修改调节单
     */
    @PreAuthorize("@ss.hasPermi('erp:adjust:edit')")
    @Log(title = "调节单", businessType = BusinessType.UPDATE)
    @PutMapping
    public AjaxResult edit(@RequestBody ErpStockAdjust erpStockAdjust) {
        return toAjax(iErpStockAdjustService.updateById(erpStockAdjust) ? 1 : 0);
    }

    /**
     * 删除调节单
     */
    @PreAuthorize("@ss.hasPermi('erp:adjust:remove')")
    @Log(title = "调节单", businessType = BusinessType.DELETE)
    @DeleteMapping("/{ids}")
    public AjaxResult remove(@PathVariable Long[] ids) {
        return toAjax(iErpStockAdjustService.removeByIds(Arrays.asList(ids)) ? 1 : 0);
    }

    /**
     * 调节单详细
     */
    @PreAuthorize("@ss.hasPermi('erp:adjust:list')")
    @GetMapping(value = "/details/{id}")
    public AjaxResult details(@PathVariable("id") Long id) {
        return AjaxResult.success(iErpStockAdjustService.getById(id));
    }

    //调节单取消
    @Log(title = "调节单取消", businessType = BusinessType.UPDATE)
    @PreAuthorize("@ss.hasPermi('erp:adjust:cancel')")
    @PutMapping(value = "/cancel/{id}")
    public AjaxResult cancel(@PathVariable("id") Long id) {
        ErpStockAdjust stockAdjust = iErpStockAdjustService.getById(id);
        if (stockAdjust == null) {
            return AjaxResult.error("该调节单不存在");
        }
        if (!ErpStockAdjustStatusEnum.WAITING_ADJUST.getCode().equals(stockAdjust.getStatus())) {
            return AjaxResult.error("该调节单不处于待调节状态，不能取消");
        }
        stockAdjust.setStatus(ErpStockAdjustStatusEnum.CANCELLED.getCode());
        return toAjax(iErpStockAdjustService.updateById(stockAdjust) ? 1 : 0);
    }
}
