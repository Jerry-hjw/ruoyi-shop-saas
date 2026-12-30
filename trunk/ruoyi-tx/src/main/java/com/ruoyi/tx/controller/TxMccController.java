package com.ruoyi.tx.controller;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.ruoyi.common.annotation.Log;
import com.ruoyi.common.core.controller.BaseController;
import com.ruoyi.common.core.domain.AjaxResult;
import com.ruoyi.common.core.page.TableDataInfo;
import com.ruoyi.common.enums.BusinessType;
import com.ruoyi.common.utils.poi.ExcelUtil;
import com.ruoyi.tx.domain.TxMcc;
import com.ruoyi.tx.service.ITxMccService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.multipart.MultipartFile;

import java.util.Arrays;
import java.util.List;

/**
 * Mcc行业代码Controller
 * 
 * @author ruoyi
 * @date 2020-08-13
 */
@RestController
@RequestMapping("/tx/mcc" )
public class TxMccController extends BaseController {

    @Autowired
    private ITxMccService iTxMccService;

    /**
     * 查询Mcc行业代码列表
     */
    @PreAuthorize("@ss.hasPermi('tx:mcc:list')")
    @GetMapping("/list")
    public TableDataInfo list(TxMcc txMcc)
    {
        startPage();
        List<TxMcc> list = iTxMccService.list(txMcc);
        return getDataTable(list);
    }

    /**
     * 导出【请填写功能名称】列表
     */
    @PreAuthorize("@ss.hasPermi('tx:mcc:export')" )
    @GetMapping("/export" )
    public AjaxResult export(TxMcc txMcc) {
        LambdaQueryWrapper<TxMcc> lqw = new LambdaQueryWrapper<TxMcc>(txMcc);
        List<TxMcc> list = iTxMccService.list(lqw);
        ExcelUtil<TxMcc> util = new ExcelUtil<TxMcc>(TxMcc. class);
        return util.exportExcel(list, "mcc" );
    }

    /**
     * 获取【请填写功能名称】详细信息
     */
    @PreAuthorize("@ss.hasPermi('tx:mcc:query')" )
    @GetMapping(value = "/{id}" )
    public AjaxResult getInfo(@PathVariable("id" ) Long id) {
        return AjaxResult.success(iTxMccService.getById(id));
    }

    /**
     * 新增MCC行业代码
     */
    @PreAuthorize("@ss.hasPermi('tx:mcc:add')" )
    @PostMapping
    public AjaxResult add(@RequestBody TxMcc txMcc) {
        return toAjax(iTxMccService.insertMcc(txMcc));
    }

    /**
     * 修改MCC行业代码
     */
    @PreAuthorize("@ss.hasPermi('tx:mcc:edit')" )
    @PutMapping
    public AjaxResult edit(@RequestBody TxMcc txMcc) {
        return toAjax(iTxMccService.updateById(txMcc) ? 1 : 0);
    }

    /**
     * 刪除MCC行业代码
     */
    @PreAuthorize("@ss.hasPermi('tx:mcc:remove')" )
    @DeleteMapping("/{ids}" )
    public AjaxResult remove(@PathVariable Long[] ids) {
        return toAjax(iTxMccService.removeByIds(Arrays.asList(ids)) ? 1 : 0);
    }

    @PreAuthorize("@ss.hasPermi('tx:mcc:import')")
    @PostMapping("/importMcc")
    public AjaxResult importData(MultipartFile file) throws Exception
    {
        ExcelUtil<TxMcc> util = new ExcelUtil<TxMcc>(TxMcc.class);
        List<TxMcc> mccList = util.importExcel(file.getInputStream());
        String message = iTxMccService.importMcc(mccList);
        return AjaxResult.success(message);
    }

    @GetMapping("/importTemplate")
    public AjaxResult importTemplate()
    {
        ExcelUtil<TxMcc> util = new ExcelUtil<TxMcc>(TxMcc.class);
        return util.importTemplateExcel("Mcc行业代码");
    }
}
