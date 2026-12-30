package com.ruoyi.tx.controller;

import com.ruoyi.common.annotation.Log;
import com.ruoyi.common.core.controller.BaseController;
import com.ruoyi.common.core.domain.AjaxResult;
import com.ruoyi.common.core.page.TableDataInfo;
import com.ruoyi.common.enums.BusinessType;
import com.ruoyi.common.utils.poi.ExcelUtil;
import com.ruoyi.tx.domain.TxBusinessCode;
import com.ruoyi.tx.service.ITxBusinessCodeService;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.multipart.MultipartFile;

import java.util.Arrays;
import java.util.List;

/**
 * 业务代码
 */
@RestController
@RequestMapping("/tx/business")
@Slf4j
public class TxBusinessCodeController extends BaseController {

    @Autowired
    private ITxBusinessCodeService iTxBusinessCodeService;

    /**
     * 查询业务代码列表
     */
    @PreAuthorize("@ss.hasPermi('tx:business:list')")
    @GetMapping("/list")
    public TableDataInfo list(TxBusinessCode txBusinessCode)
    {
        startPage();
        List<TxBusinessCode> list = iTxBusinessCodeService.list(txBusinessCode);
        return getDataTable(list);
    }


    /**
     * 获取【请填写功能名称】详细信息
     */
    @PreAuthorize("@ss.hasPermi('tx:business:query')" )
    @GetMapping(value = "/{id}" )
    public AjaxResult getInfo(@PathVariable("id" ) Long id) {
        return AjaxResult.success(iTxBusinessCodeService.getById(id));
    }

    /**
     * 新增业务代码
     */
    @PreAuthorize("@ss.hasPermi('tx:business:add')" )
    @PostMapping
    public AjaxResult add(@RequestBody TxBusinessCode txBusinessCode) {
        return toAjax(iTxBusinessCodeService.insertBusinessCode(txBusinessCode));
    }

    /**
     * 修改业务代码
     */
    @PreAuthorize("@ss.hasPermi('tx:business:edit')" )
    @PutMapping
    public AjaxResult edit(@RequestBody TxBusinessCode txBusinessCode) {
        return toAjax(iTxBusinessCodeService.updateById(txBusinessCode) ? 1 : 0);
    }

    /**
     * 刪除业务代码
     */
    @PreAuthorize("@ss.hasPermi('tx:business:remove')" )
    @DeleteMapping("/{ids}" )
    public AjaxResult remove(@PathVariable Long[] ids) {
        return toAjax(iTxBusinessCodeService.removeByIds(Arrays.asList(ids)) ? 1 : 0);
    }

    @PreAuthorize("@ss.hasPermi('tx:business:import')")
    @PostMapping("/importBusiness")
    public AjaxResult importData(MultipartFile file) throws Exception
    {
        ExcelUtil<TxBusinessCode> util = new ExcelUtil<TxBusinessCode>(TxBusinessCode.class);
        List<TxBusinessCode> businessList = util.importExcel(file.getInputStream());
        String message = iTxBusinessCodeService.importBusinessCode(businessList);
        return AjaxResult.success(message);
    }

    @GetMapping("/importTemplate")
    public AjaxResult importTemplate()
    {
        ExcelUtil<TxBusinessCode> util = new ExcelUtil<TxBusinessCode>(TxBusinessCode.class);
        return util.importTemplateExcel("业务代码");
    }

}
