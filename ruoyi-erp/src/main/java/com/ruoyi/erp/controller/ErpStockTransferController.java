package com.ruoyi.erp.controller;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.github.pagehelper.PageInfo;
import com.ruoyi.common.annotation.Log;
import com.ruoyi.common.constant.HttpStatus;
import com.ruoyi.common.core.controller.BaseController;
import com.ruoyi.common.core.domain.AjaxResult;
import com.ruoyi.common.core.domain.model.LoginUser;
import com.ruoyi.common.core.page.TableDataInfo;
import com.ruoyi.common.core.redis.CacheUtil;
import com.ruoyi.common.enums.BusinessType;
import com.ruoyi.common.utils.poi.ExcelUtil;
import com.ruoyi.erp.common.constant.CacheKeyConstant;
import com.ruoyi.erp.common.enums.StockTransferStatusEnum;
import com.ruoyi.model.domain.ErpStockTransfer;
import com.ruoyi.model.ErpStockTransferModel;
import com.ruoyi.erp.service.IErpStockTransferService;
import com.ruoyi.framework.web.service.TokenService;
import com.ruoyi.system.service.ISysUserService;
import lombok.RequiredArgsConstructor;
import org.apache.commons.lang3.StringUtils;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.BeanUtils;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;

import javax.servlet.http.HttpServletRequest;
import java.text.SimpleDateFormat;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.List;
import java.util.Map;

/**
 * 调拨单Controller
 *
 * @author ruoyi
 * @date 2021-04-14
 */
@RequiredArgsConstructor(onConstructor_ = @Autowired)
@RestController
@RequestMapping("/erp/transfer")
public class ErpStockTransferController extends BaseController {

    private static final Logger log = LoggerFactory.getLogger(ErpStockTransferController.class);

    private final IErpStockTransferService iErpStockTransferService;

    private final TokenService tokenService;

    private final ISysUserService iSysUserService;

    /**
     * 查询调拨单列表
     */
    @PreAuthorize("@ss.hasPermi('erp:transfer:list')")
    @GetMapping("/list")
    public TableDataInfo list(ErpStockTransferModel erpStockTransfer) throws Exception {
        startPage();
        LambdaQueryWrapper<ErpStockTransfer> lqw = new LambdaQueryWrapper<>();
        if (erpStockTransfer.getFromWarehouseId() != null) {
            lqw.eq(ErpStockTransfer::getFromWarehouseId, erpStockTransfer.getFromWarehouseId());
        }
        if (erpStockTransfer.getToWarehouseId() != null) {
            lqw.eq(ErpStockTransfer::getToWarehouseId, erpStockTransfer.getToWarehouseId());
        }
        if (erpStockTransfer.getFromWarehouseSubId() != null) {
            lqw.eq(ErpStockTransfer::getFromWarehouseSubId, erpStockTransfer.getFromWarehouseSubId());
        }
        if (erpStockTransfer.getToWarehouseSubId() != null) {
            lqw.eq(ErpStockTransfer::getToWarehouseSubId, erpStockTransfer.getToWarehouseSubId());
        }
        if (erpStockTransfer.getStatus() != null) {
            lqw.eq(ErpStockTransfer::getStatus, erpStockTransfer.getStatus());
        }
        if (erpStockTransfer.getCreator() != null) {
            lqw.eq(ErpStockTransfer::getCreator, erpStockTransfer.getCreator());
        }
        if (erpStockTransfer.getApprover() != null) {
            lqw.eq(ErpStockTransfer::getApprover, erpStockTransfer.getApprover());
        }
        SimpleDateFormat sdf = new SimpleDateFormat("yyyy-MM-dd HH:mm:ss");
        if (StringUtils.isNotBlank(erpStockTransfer.getApproveTimeBegin())) {
            lqw.ge(ErpStockTransfer::getApproveTime, sdf.parse(erpStockTransfer.getApproveTimeBegin() + " 00:00:00"));
        }
        if (StringUtils.isNotBlank(erpStockTransfer.getApproveTimeEnd())) {
            lqw.le(ErpStockTransfer::getApproveTime, sdf.parse(erpStockTransfer.getApproveTimeEnd() + " 23:59:59"));
        }
        if (StringUtils.isNotBlank(erpStockTransfer.getTransferTimeBegin())) {
            lqw.ge(ErpStockTransfer::getTransferTime, sdf.parse(erpStockTransfer.getTransferTimeBegin() + " 00:00:00"));
        }
        if (StringUtils.isNotBlank(erpStockTransfer.getTransferTimeEnd())) {
            lqw.le(ErpStockTransfer::getTransferTime, sdf.parse(erpStockTransfer.getTransferTimeEnd() + " 23:59:59"));
        }
        lqw.orderByDesc(ErpStockTransfer::getId);
        List<ErpStockTransfer> list = iErpStockTransferService.list(lqw);

        List<ErpStockTransferModel> modelList = new ArrayList<>();
        ErpStockTransferModel model;
        for (ErpStockTransfer record : list) {
            model = new ErpStockTransferModel();
            BeanUtils.copyProperties(record, model);
            model.setCreatorName(iSysUserService.selectUserById(model.getCreator()).getUserName());
            if (model.getApprover() != null) {
                model.setApproverName(iSysUserService.selectUserById(model.getApprover()).getUserName());
            }

            modelList.add(model);
        }

        TableDataInfo rspData = new TableDataInfo();
        rspData.setCode(HttpStatus.SUCCESS);
        rspData.setMsg("查询成功");
        rspData.setRows(modelList);
        rspData.setTotal(new PageInfo<>(list).getTotal());
        return rspData;
    }

    /**
     * 导出调拨单列表
     */
    @PreAuthorize("@ss.hasPermi('erp:transfer:export')")
    @Log(title = "调拨单", businessType = BusinessType.EXPORT)
    @GetMapping("/export")
    public AjaxResult export(ErpStockTransfer erpStockTransfer) {
        LambdaQueryWrapper<ErpStockTransfer> lqw = new LambdaQueryWrapper<>(erpStockTransfer);
        List<ErpStockTransfer> list = iErpStockTransferService.list(lqw);
        ExcelUtil<ErpStockTransfer> util = new ExcelUtil<>(ErpStockTransfer.class);
        return util.exportExcel(list, "transfer");
    }

    /**
     * 获取调拨单详细信息
     */
    @PreAuthorize("@ss.hasPermi('erp:transfer:list')")
    @GetMapping(value = "/{id}")
    public AjaxResult getInfo(@PathVariable("id") Long id) {
        return AjaxResult.success(iErpStockTransferService.getById(id));
    }

    /**
     * 新增调拨单
     */
//    @PreAuthorize("@ss.hasPermi('erp:transfer:add')" )
//    @Log(title = "调拨单" , businessType = BusinessType.INSERT)
//    @PostMapping
//    public AjaxResult add(ErpStockTransferModel erpStockTransfer) {
//        return toAjax(iErpStockTransferService.createStockTransfer(erpStockTransfer) ? 1 : 0);
//    }
    @Log(title = "调拨单", businessType = BusinessType.INSERT)
    @PostMapping()
    public AjaxResult add(@RequestBody ErpStockTransferModel erpStockTransfer, HttpServletRequest request) {
        LoginUser loginUser = tokenService.getLoginUser(request);
        erpStockTransfer.setCreator(loginUser.getUser().getId());
        return toAjax(iErpStockTransferService.createStockTransfer(erpStockTransfer) ? 1 : 0);
    }

    /**
     * 添加进货内容
     */
    @RequestMapping(value = "/createTransfer", method = {RequestMethod.POST})
    public AjaxResult addStockIn(ErpStockTransferModel erpStockTransfer, HttpServletRequest request) {
        LoginUser loginUser = tokenService.getLoginUser(request);
        erpStockTransfer.setCreator(loginUser.getUser().getId());
        return toAjax(iErpStockTransferService.createStockTransfer(erpStockTransfer) ? 1 : 0);
    }

    /**
     * 修改调拨单
     */
    @PreAuthorize("@ss.hasPermi('erp:transfer:edit')")
    @Log(title = "调拨单", businessType = BusinessType.UPDATE)
    @PutMapping
    public AjaxResult edit(@RequestBody ErpStockTransferModel erpStockTransfer) {
        return toAjax(iErpStockTransferService.updateTransfer(erpStockTransfer));
    }

    /**
     * 删除调拨单
     */
    @PreAuthorize("@ss.hasPermi('erp:transfer:remove')")
    @Log(title = "调拨单", businessType = BusinessType.DELETE)
    @DeleteMapping("/{ids}")
    public AjaxResult remove(@PathVariable Long[] ids) {

        return toAjax(iErpStockTransferService.removeStockTransferByIds(Arrays.asList(ids)));
    }

    /**
     * 调拨单详细
     */
    @PreAuthorize("@ss.hasPermi('erp:transfer:list')")
    @GetMapping(value = "/details/{id}")
    public AjaxResult details(@PathVariable("id") Long id) {
        return AjaxResult.success(iErpStockTransferService.getStockTransferById(id));
    }

    /**
     * 调拨单审批
     */
    @Log(title = "调拨单审批", businessType = BusinessType.UPDATE)
    @PreAuthorize("@ss.hasPermi('erp:transfer:approve')")
    @GetMapping(value = "/approveTransfer")
    public AjaxResult approveTransfer(Long id, Integer status, String rejectReason,
                                      HttpServletRequest request) {
        try {
//    		CacheUtil.getLock(CacheKeyConstant.STOCK_TRANSFER_APPROVE + request.getSession().getId());
            CacheUtil.getLock(CacheKeyConstant.STOCK_LOCK);
            LoginUser loginUser = tokenService.getLoginUser(request);
            Map<String, String> approveResultMap = iErpStockTransferService
                    .approveTransfer(id, status, loginUser.getUser().getId(), rejectReason);
            if ("success".equals(approveResultMap.get("status"))) {
                return AjaxResult.success();
            } else {
                return AjaxResult.error(approveResultMap.get("msg"));
            }
        } catch (Exception e) {
            log.info(e.getMessage(), e);
            return AjaxResult.error(e.getMessage());
        } finally {
//			CacheUtil.unlock(CacheKeyConstant.STOCK_TRANSFER_APPROVE + request.getSession().getId());
            CacheUtil.unlock(CacheKeyConstant.STOCK_LOCK);
        }
    }

    //调拨单取消
    @Log(title = "调拨单取消", businessType = BusinessType.UPDATE)
    @PreAuthorize("@ss.hasPermi('erp:transfer:cancel')")
    @PutMapping(value = "/cancel/{id}")
    public AjaxResult cancel(@PathVariable("id") Long id) {
        ErpStockTransfer stockTransfer = iErpStockTransferService.getById(id);
        if (stockTransfer == null) {
            return AjaxResult.error("该调拨单不存在");
        }
        if (!StockTransferStatusEnum.APPROVED.getCode().equals(stockTransfer.getStatus())) {
            return AjaxResult.error("该调拨单不处于已审批状态，不能取消");
        }
        stockTransfer.setStatus(StockTransferStatusEnum.CANCELLED.getCode());
        return toAjax(iErpStockTransferService.updateById(stockTransfer) ? 1 : 0);
    }

}
