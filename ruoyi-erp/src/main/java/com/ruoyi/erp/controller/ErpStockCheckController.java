package com.ruoyi.erp.controller;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.ruoyi.common.annotation.Log;
import com.ruoyi.common.core.controller.BaseController;
import com.ruoyi.common.core.domain.AjaxResult;
import com.ruoyi.common.core.domain.model.LoginUser;
import com.ruoyi.common.core.page.TableDataInfo;
import com.ruoyi.common.core.redis.CacheUtil;
import com.ruoyi.common.enums.BusinessType;
import com.ruoyi.common.utils.poi.ExcelUtil;
import com.ruoyi.erp.common.constant.CacheKeyConstant;
import com.ruoyi.erp.common.enums.ErpStockCheckDetailRfidCheckStatusEnum;
import com.ruoyi.erp.common.exception.CheckException;
import com.ruoyi.model.domain.ErpStockCheck;
import com.ruoyi.erp.form.ErpStockCheckForm;
import com.ruoyi.erp.handler.StockCheckHandler;
import com.ruoyi.model.CheckDetailModel;
import com.ruoyi.model.CheckModel;
import com.ruoyi.model.ErpStockCheckModel;
import com.ruoyi.erp.service.IErpStockCheckDetailService;
import com.ruoyi.erp.service.IErpStockCheckService;
import com.ruoyi.framework.web.service.TokenService;
import lombok.RequiredArgsConstructor;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;

import javax.servlet.http.HttpServletRequest;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

/**
 * 盘点单Controller
 *
 * @author ruoyi
 * @date 2021-04-14
 */
@RequiredArgsConstructor(onConstructor_ = @Autowired)
@RestController
@RequestMapping("/erp/check")
public class ErpStockCheckController extends BaseController {

    private static final Logger log = LoggerFactory.getLogger(ErpStockCheckController.class);

    private final IErpStockCheckService iErpStockCheckService;
    private final IErpStockCheckDetailService iErpStockCheckDetailService;
    private final TokenService tokenService;
    private final StockCheckHandler stockCheckHandler;

    /**
     * 查询盘点单列表
     */
    @PreAuthorize("@ss.hasPermi('erp:check:list')")
    @GetMapping("/list")
    public TableDataInfo list(ErpStockCheckForm queryForm) {
        startPage();
        List<ErpStockCheckModel> list = this.iErpStockCheckService.getModelList(queryForm);
        return getDataTable(list);
    }

    /**
     * 导出盘点单列表
     */
    @PreAuthorize("@ss.hasPermi('erp:check:export')")
    @Log(title = "盘点单", businessType = BusinessType.EXPORT)
    @GetMapping("/export")
    public AjaxResult export(ErpStockCheck erpStockCheck) {
        LambdaQueryWrapper<ErpStockCheck> lqw = new LambdaQueryWrapper<>(erpStockCheck);
        List<ErpStockCheck> list = iErpStockCheckService.list(lqw);
        ExcelUtil<ErpStockCheck> util = new ExcelUtil<>(ErpStockCheck.class);
        return util.exportExcel(list, "check");
    }

    /**
     * 导出盘点单列表
     */
    @PreAuthorize("@ss.hasPermi('erp:check:export')")
    @Log(title = "盘点单明细导出", businessType = BusinessType.EXPORT)
    @GetMapping("/exportDetail")
    public AjaxResult exportDeatil(CheckModel queryModel) {
        ExcelUtil<CheckDetailModel> util = new ExcelUtil<>(CheckDetailModel.class);
        List<CheckDetailModel> checkDetailModelList = iErpStockCheckService.getCheckDetailModelByCheckIdPage(queryModel);
        /*for (CheckDetailModel detail : checkDetailModelList) {
            detail.setSkuStockName(ErpCommonUtil.getSpecStringBySpData(detail.getSkuStockName()));
        }*/
        return util.exportExcel(checkDetailModelList, "StockCheckDetail-" + queryModel.getId());
    }

    /**
     * 创建盘点单
     *
     * @return
     */
    @PostMapping("/addCheck")
    public AjaxResult addCheck(CheckModel checkModel, HttpServletRequest request) {
        try {
            CacheUtil.getLock(CacheKeyConstant.STOCK_LOCK);
            LoginUser loginUser = this.tokenService.getLoginUser(request);
            if (loginUser == null || loginUser.getUser() == null) {
                throw new RuntimeException("找不到登录的用户");
            }
            ErpStockCheck erpStockCheck = this.iErpStockCheckService.addCheck(checkModel.getId(), checkModel.getRemark(), loginUser.getUser().getId());
            return AjaxResult.success(erpStockCheck.getId());
        } catch (Exception e) {
            log.info(e.getMessage(), e);
            return AjaxResult.error(e.getMessage());
        } finally {
            CacheUtil.unlock(CacheKeyConstant.STOCK_LOCK);
        }

    }

    /**
     * 查看盘点详情
     */
    @GetMapping("/getCheckDetailModelByCheckId")
    public TableDataInfo getCheckDetailModelByCheckId(CheckModel checkModel) {
        super.startPage();
        List<CheckDetailModel> checkDetailModelList = iErpStockCheckService.getCheckDetailModelByCheckIdPage(checkModel);
        return super.getDataTable(checkDetailModelList);
    }

    @GetMapping(value = "/getDetailAllList/{id}")
    public AjaxResult getDetailAllList(@PathVariable("id") Long id) {
        if (id == null) {
            return AjaxResult.error();
        }

        CheckModel queryModel = new CheckModel();
        queryModel.setId(id);
        return AjaxResult.success(iErpStockCheckService.getCheckDetailModelByCheckId(queryModel));
    }

    /**
     * 刷新库存
     *
     * @param checkModel
     * @return
     */
    @PostMapping("/refresh")
    public AjaxResult refresh(CheckModel checkModel) {
        iErpStockCheckService.refresh(checkModel);
        return AjaxResult.success();
    }

    /**
     * 保存库存
     *
     * @param checkModel
     * @return
     */
    @PostMapping("/preservation")
    public AjaxResult preservation(CheckModel checkModel) {
        iErpStockCheckService.preservation(checkModel);
        return AjaxResult.success();
    }

    /**
     * 盘点审核
     */
    @PreAuthorize("@ss.hasPermi('erp:check:approve')")
    @PostMapping("/approval")
    public AjaxResult approval(Long id, HttpServletRequest request) {
        try {
            CacheUtil.getLock(CacheKeyConstant.STOCK_LOCK);
            LoginUser loginUser = this.tokenService.getLoginUser(request);
            Long userId = loginUser.getUser().getId();
            this.stockCheckHandler.checkApproval(id, userId);
            return AjaxResult.success();
        } catch (CheckException e) {
            log.info(e.getMessage(), e);
            return AjaxResult.success(e.getMessage(), e.getMessageList());
        } catch (Exception e) {
            log.info(e.getMessage(), e);
            return AjaxResult.error(e.getMessage());
        } finally {
            CacheUtil.unlock(CacheKeyConstant.STOCK_LOCK);
        }
    }

    /**
     * 审批库存
     *
     * @param checkModel
     * @return
     */
    @PostMapping("/refuse")
    public AjaxResult refuse(CheckModel checkModel, HttpServletRequest request) {
        iErpStockCheckService.refuse(checkModel, request);
        return AjaxResult.success();
    }

    /**
     * 获取盘点单详细信息
     */
    @PreAuthorize("@ss.hasPermi('erp:check:query')")
    @GetMapping(value = "/{id}")
    public AjaxResult getInfo(@PathVariable("id") Long id) {
        return AjaxResult.success(iErpStockCheckService.getById(id));
    }

    /**
     * 是否还有未盘点
     */
    @GetMapping(value = "/checkComplete/{checkId}")
    public AjaxResult checkComplete(@PathVariable("checkId") Long checkId) {
        int checkedQuantity = this.iErpStockCheckService.countCheckQuantity(checkId, ErpStockCheckDetailRfidCheckStatusEnum.CHECKED.getCode());
        int allNeedCheckQuantity = this.iErpStockCheckService.countCheckQuantity(checkId, null);
        boolean isCheckAll = allNeedCheckQuantity == checkedQuantity;
        if (isCheckAll) {
            return AjaxResult.success("全部盘点完", true);
        }
        return AjaxResult.success("还有未盘点", false);
    }

    /**
     * 获取盘点数
     */
    @GetMapping(value = "/getCheckQuantity/{checkId}")
    public AjaxResult getCheckQuantity(@PathVariable("checkId") Long checkId) {
        int checkedQuantity = this.iErpStockCheckService.countCheckQuantity(checkId, ErpStockCheckDetailRfidCheckStatusEnum.CHECKED.getCode());
        int notCheckQuantity = this.iErpStockCheckService.countCheckQuantity(checkId, ErpStockCheckDetailRfidCheckStatusEnum.UNCHECK.getCode());
        int allNeedCheckQuantity = this.iErpStockCheckService.countCheckQuantity(checkId, null);
        Map<String, Integer> quantityMap = new HashMap<>();
        quantityMap.put("checkedQuantity", checkedQuantity);
        quantityMap.put("notCheckQuantity", notCheckQuantity);
        quantityMap.put("allNeedCheckQuantity", allNeedCheckQuantity);
        return AjaxResult.success(quantityMap);
    }

    /**
     * 新增盘点单
     */
    @PreAuthorize("@ss.hasPermi('erp:check:add')")
    @Log(title = "盘点单", businessType = BusinessType.INSERT)
    @PostMapping
    public AjaxResult add(@RequestBody ErpStockCheck erpStockCheck) {
        return toAjax(iErpStockCheckService.save(erpStockCheck) ? 1 : 0);
    }

    /**
     * 修改盘点单
     */
    @PreAuthorize("@ss.hasPermi('erp:check:edit')")
    @Log(title = "盘点单", businessType = BusinessType.UPDATE)
    @PutMapping
    public AjaxResult edit(@RequestBody ErpStockCheck erpStockCheck) {
        return toAjax(iErpStockCheckService.updateById(erpStockCheck) ? 1 : 0);
    }

    /**
     * 删除盘点单
     */
    @PreAuthorize("@ss.hasPermi('erp:check:remove')")
    @Log(title = "盘点单", businessType = BusinessType.DELETE)
    @DeleteMapping("/{ids}")
    public AjaxResult remove(@PathVariable Long[] ids) {
        if (ids != null) {
            for (Long id : ids) {
                if (iErpStockCheckService.getById(id).getStatus() == 0) {
                    iErpStockCheckDetailService.deleteByCheckId(id);
                }

                iErpStockCheckService.removeById(id);
            }

            return AjaxResult.success();
        } else {
            return AjaxResult.error();
        }

    }

    /**
     * 盘点单详细
     */
    @PreAuthorize("@ss.hasPermi('erp:check:list')")
    @GetMapping(value = "/details/{id}")
    public AjaxResult details(@PathVariable("id") Long id) {
        return AjaxResult.success(iErpStockCheckService.getById(id));
    }

}
