package com.ruoyi.erp.controller;

import com.ruoyi.common.annotation.Log;
import com.ruoyi.common.core.controller.BaseController;
import com.ruoyi.common.core.domain.AjaxResult;
import com.ruoyi.common.core.page.TableDataInfo;
import com.ruoyi.common.enums.BusinessType;
import com.ruoyi.common.utils.StringUtils;
import com.ruoyi.common.utils.poi.ExcelUtil;
import com.ruoyi.model.domain.ErpAccount;
import com.ruoyi.model.domain.ErpAccountChangeHistory;
import com.ruoyi.model.ErpAccountChangeHistoryModel;
import com.ruoyi.erp.service.IErpAccountChangeHistoryService;
import lombok.RequiredArgsConstructor;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;

import java.util.Arrays;
import java.util.List;

/**
 * 账户流水Controller
 *
 * @author ruoyi
 * @date 2021-04-15
 */
@RequiredArgsConstructor(onConstructor_ = @Autowired)
@RestController
@RequestMapping("/erp/accountChangeHistory")
public class ErpAccountChangeHistoryController extends BaseController {

    private final IErpAccountChangeHistoryService iErpAccountChangeHistoryService;

    /**
     * 查询账户流水列表
     */
    @PreAuthorize("@ss.hasPermi('erp:accountChangeHistory:list')")
    @GetMapping("/list")
    public TableDataInfo list(ErpAccountChangeHistory erpAccountChangeHistory, Integer type, String name) {
        startPage();
        this.initQueryForm(erpAccountChangeHistory, type, name);
        List<ErpAccountChangeHistoryModel> list = this.iErpAccountChangeHistoryService.getErpAccountChangeHistoryModelList(erpAccountChangeHistory);
        return getDataTable(list);
    }

    /**
     * 导出账户流水列表
     */
    @PreAuthorize("@ss.hasPermi('erp:accountChangeHistory:export')")
    @Log(title = "账户流水", businessType = BusinessType.EXPORT)
    @GetMapping("/export")
    public AjaxResult export(ErpAccountChangeHistory erpAccountChangeHistory, Integer type, String name) {
        this.initQueryForm(erpAccountChangeHistory, type, name);
        List<ErpAccountChangeHistoryModel> list = this.iErpAccountChangeHistoryService.getErpAccountChangeHistoryModelList(erpAccountChangeHistory);
        ExcelUtil<ErpAccountChangeHistoryModel> util = new ExcelUtil<>(ErpAccountChangeHistoryModel.class);
        return util.exportExcel(list, "accountChangeHistory");
    }

    private void initQueryForm(ErpAccountChangeHistory erpAccountChangeHistory, Integer type, String name) {
        ErpAccount erpAccount = new ErpAccount();
        if (StringUtils.isNotNull(name)) {
            erpAccount.setName(name);
        }
        if (StringUtils.isNotNull(type)) {
            erpAccount.setType(type);
        }
        if (StringUtils.isNotNull(name) || StringUtils.isNotNull(type)) {
            erpAccountChangeHistory.setErpAccount(erpAccount);
        }
    }

    /**
     * 获取账户流水详细信息
     */
    @PreAuthorize("@ss.hasPermi('erp:accountChangeHistory:query')")
    @GetMapping(value = "/{id}")
    public AjaxResult getInfo(@PathVariable("id") Long id) {
        return AjaxResult.success(iErpAccountChangeHistoryService.getById(id));
    }

    /**
     * 新增账户流水
     */
    @PreAuthorize("@ss.hasPermi('erp:accountChangeHistory:add')")
    @Log(title = "账户流水", businessType = BusinessType.INSERT)
    @PostMapping
    public AjaxResult add(@RequestBody ErpAccountChangeHistory erpAccountChangeHistory) {
        return toAjax(iErpAccountChangeHistoryService.save(erpAccountChangeHistory) ? 1 : 0);
    }

    /**
     * 修改账户流水
     */
    @PreAuthorize("@ss.hasPermi('erp:accountChangeHistory:edit')")
    @Log(title = "账户流水", businessType = BusinessType.UPDATE)
    @PutMapping
    public AjaxResult edit(@RequestBody ErpAccountChangeHistory erpAccountChangeHistory) {
        return toAjax(iErpAccountChangeHistoryService.updateById(erpAccountChangeHistory) ? 1 : 0);
    }

    /**
     * 删除账户流水
     */
    @PreAuthorize("@ss.hasPermi('erp:accountChangeHistory:remove')")
    @Log(title = "账户流水", businessType = BusinessType.DELETE)
    @DeleteMapping("/{ids}")
    public AjaxResult remove(@PathVariable Long[] ids) {
        return toAjax(iErpAccountChangeHistoryService.removeByIds(Arrays.asList(ids)) ? 1 : 0);
    }

    /**
     * 账户流水详细
     */
    @PreAuthorize("@ss.hasPermi('erp:accountChangeHistory:list')")
    @GetMapping(value = "/details/{id}")
    public AjaxResult details(@PathVariable("id") Long id) {
        return AjaxResult.success(iErpAccountChangeHistoryService.getById(id));
    }
}
