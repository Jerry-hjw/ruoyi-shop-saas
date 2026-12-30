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
import com.ruoyi.erp.common.enums.ErpB2bOrderStatusEnum;
import com.ruoyi.model.domain.ErpB2bOrder;
import com.ruoyi.model.B2bOrderModel;
import com.ruoyi.erp.service.IErpB2bOrderService;
import com.ruoyi.framework.web.service.TokenService;
import com.ruoyi.model.exception.ApiException;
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
 * 【内部销售单】Controller
 *
 * @author ruoyi
 * @date 2021-09-22
 */
@RequiredArgsConstructor(onConstructor_ = @Autowired)
@RestController
@RequestMapping("/erp/b2bOrder")
public class ErpB2bOrderController extends BaseController {

    private static final Logger log = LoggerFactory.getLogger(ErpB2bOrderController.class);

    private final IErpB2bOrderService iErpB2bOrderService;

    private final TokenService tokenService;

    /**
     * 查询【内部销售单】列表
     */
    @PreAuthorize("@ss.hasPermi('erp:b2bOrder:list')")
    @GetMapping("/list")
    public TableDataInfo list(B2bOrderModel b2bOrderModel) {
        startPage();
        List<B2bOrderModel> b2bOrderModelList = iErpB2bOrderService.getB2bOrderList(b2bOrderModel);
        return getDataTable(b2bOrderModelList);
    }

    /**
     * 导出【内部销售单】列表
     */
    @PreAuthorize("@ss.hasPermi('erp:b2bOrder:export')")
    @GetMapping("/export")
    public AjaxResult export(ErpB2bOrder erpB2bOrder) {
        LambdaQueryWrapper<ErpB2bOrder> lqw = new LambdaQueryWrapper<>(erpB2bOrder);
        List<ErpB2bOrder> list = iErpB2bOrderService.list(lqw);
        ExcelUtil<ErpB2bOrder> util = new ExcelUtil<>(ErpB2bOrder.class);
        return util.exportExcel(list, "order");
    }

    /**
     * 获取【内部销售单】详细信息
     */
    @PreAuthorize("@ss.hasPermi('erp:b2bOrder:query')")
    @GetMapping("/{id}")
    public AjaxResult getInfo(@PathVariable("id") Long id) {
        B2bOrderModel b2bOrderModel = iErpB2bOrderService.getB2bOrderBy(id);
        return AjaxResult.success(b2bOrderModel);
    }

    /**
     * 查询【内部销售单】列表
     */
    @PreAuthorize("@ss.hasPermi('erp:b2bOrder:list')")
    @GetMapping("/slaveList")
    public TableDataInfo slaveList(B2bOrderModel b2bOrderModel) {
        startPage();
        List<B2bOrderModel> b2bOrderModelList = iErpB2bOrderService.handleB2bOrderListByOrderModel(b2bOrderModel);
        return getDataTable(b2bOrderModelList);
    }


    /**
     * 新增【内部销售单】
     */
    @PreAuthorize("@ss.hasPermi('erp:b2bOrder:add')")
    @PostMapping
    public AjaxResult add(B2bOrderModel b2bOrderModel, HttpServletRequest request) {
        iErpB2bOrderService.saveB2bOrder(b2bOrderModel, request);
        if (b2bOrderModel.getB2bOrderId() == null) {
            return AjaxResult.success("新增成功");
        } else {
            return AjaxResult.success("修改成功");
        }
    }

    /**
     * 修改【内部销售单】
     */
    @PreAuthorize("@ss.hasPermi('erp:b2bOrder:edit')")
    @PutMapping
    public AjaxResult edit(@RequestBody ErpB2bOrder erpB2bOrder) {
        return toAjax(iErpB2bOrderService.updateById(erpB2bOrder) ? 1 : 0);
    }

    /**
     * 删除【内部销售单】
     */
    @PreAuthorize("@ss.hasPermi('erp:b2bOrder:remove')")
    @DeleteMapping("/{ids}")
    public AjaxResult remove(@PathVariable Long[] ids) {
        return toAjax(iErpB2bOrderService.removeByIds(Arrays.asList(ids)) ? 1 : 0);
    }

    /**
     * 【内部销售单】详细
     */
    @PreAuthorize("@ss.hasPermi('erp:b2bOrder:details')")
    @GetMapping(value = "/detail/{id}")
    public AjaxResult details(@PathVariable Long id) {
        B2bOrderModel b2bOrderModel = iErpB2bOrderService.getB2bOrderBy(id);
        return AjaxResult.success(b2bOrderModel);
    }

    /**
     * 内部销售审批通过
     */
    @PreAuthorize("@ss.hasPermi('erp:b2bOrder:approve')")
    @PostMapping("/auditPass")
    public AjaxResult auditPass(B2bOrderModel b2bOrderModel, HttpServletRequest request) {
        try {
            CacheUtil.getLock(CacheKeyConstant.STOCK_LOCK);
            iErpB2bOrderService.auditPass(b2bOrderModel, request);
            return AjaxResult.success();
        }catch (RuntimeException e) {
            log.info(e.getMessage(), e);
            return AjaxResult.error(e.getMessage());
        } catch (Exception e) {
            log.info(e.getMessage(), e);
            return AjaxResult.error(e.getMessage());
        } finally {
            CacheUtil.unlock(CacheKeyConstant.STOCK_LOCK);
        }
    }

    /**
     * 审核拒绝
     */
    @PreAuthorize("@ss.hasPermi('erp:b2bOrder:reviewReject')")
    @PostMapping("/reviewReject")
    public AjaxResult reviewReject(B2bOrderModel b2bOrderModel, HttpServletRequest request) {
        ErpB2bOrder b2bOrder = iErpB2bOrderService.getById(b2bOrderModel.getB2bOrderId());
        b2bOrder.setStatus(ErpB2bOrderStatusEnum.REJECTED.getCode());
        b2bOrder.setApproveTime(new Date());
        b2bOrder.setRejectReason(b2bOrderModel.getRejectReason());
        b2bOrder.setApprove(tokenService.getLoginUser(request).getUser().getId());
        iErpB2bOrderService.updateById(b2bOrder);
        return AjaxResult.success();
    }
}
