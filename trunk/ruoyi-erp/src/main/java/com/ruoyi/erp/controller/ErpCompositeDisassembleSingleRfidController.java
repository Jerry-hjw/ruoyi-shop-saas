package com.ruoyi.erp.controller;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.ruoyi.common.annotation.Log;
import com.ruoyi.common.core.controller.BaseController;
import com.ruoyi.common.core.domain.AjaxResult;
import com.ruoyi.common.core.page.TableDataInfo;
import com.ruoyi.common.enums.BusinessType;
import com.ruoyi.common.utils.poi.ExcelUtil;
import com.ruoyi.model.domain.ErpCompositeDisassembleSingleRfid;
import com.ruoyi.erp.service.IErpCompositeDisassembleSingleRfidService;
import lombok.RequiredArgsConstructor;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;

import java.util.Arrays;
import java.util.List;

/**
 * 复合商品拆装组成商品的RFIDController
 *
 * @author ruoyi
 * @date 2021-12-08
 */
@RequiredArgsConstructor(onConstructor_ = @Autowired)
@RestController
@RequestMapping("/erp/rfid")
public class ErpCompositeDisassembleSingleRfidController extends BaseController {

    private final IErpCompositeDisassembleSingleRfidService compositeDisassembleSingleRfidService;

    /**
     * 查询复合商品拆装组成商品的RFID列表
     */
    @PreAuthorize("@ss.hasPermi('erp:rfid:list')")
    @GetMapping("/list")
    public TableDataInfo list(ErpCompositeDisassembleSingleRfid erpCompositeDisassembleSingleRfid) {
        startPage();
        LambdaQueryWrapper<ErpCompositeDisassembleSingleRfid> lqw = new LambdaQueryWrapper<>();
        List<ErpCompositeDisassembleSingleRfid> list = this.compositeDisassembleSingleRfidService.list(lqw);
        return getDataTable(list);
    }

    /**
     * 导出复合商品拆装组成商品的RFID列表
     */
    @PreAuthorize("@ss.hasPermi('erp:rfid:export')")
    @Log(title = "复合商品拆装组成商品的RFID", businessType = BusinessType.EXPORT)
    @GetMapping("/export")
    public AjaxResult export(ErpCompositeDisassembleSingleRfid erpCompositeDisassembleSingleRfid) {
        LambdaQueryWrapper<ErpCompositeDisassembleSingleRfid> lqw = new LambdaQueryWrapper<>(erpCompositeDisassembleSingleRfid);
        List<ErpCompositeDisassembleSingleRfid> list = this.compositeDisassembleSingleRfidService.list(lqw);
        ExcelUtil<ErpCompositeDisassembleSingleRfid> util = new ExcelUtil<>(ErpCompositeDisassembleSingleRfid.class);
        return util.exportExcel(list, "rfid");
    }

    /**
     * 获取复合商品拆装组成商品的RFID详细信息
     */
    @PreAuthorize("@ss.hasPermi('erp:rfid:query')")
    @GetMapping(value = "/{id}")
    public AjaxResult getInfo(@PathVariable("id") Long id) {
        return AjaxResult.success(this.compositeDisassembleSingleRfidService.getById(id));
    }

    /**
     * 新增复合商品拆装组成商品的RFID
     */
    @PreAuthorize("@ss.hasPermi('erp:rfid:add')")
    @Log(title = "复合商品拆装组成商品的RFID", businessType = BusinessType.INSERT)
    @PostMapping
    public AjaxResult add(@RequestBody ErpCompositeDisassembleSingleRfid erpCompositeDisassembleSingleRfid) {
        return toAjax(this.compositeDisassembleSingleRfidService.save(erpCompositeDisassembleSingleRfid) ? 1 : 0);
    }

    /**
     * 修改复合商品拆装组成商品的RFID
     */
    @PreAuthorize("@ss.hasPermi('erp:rfid:edit')")
    @Log(title = "复合商品拆装组成商品的RFID", businessType = BusinessType.UPDATE)
    @PutMapping
    public AjaxResult edit(@RequestBody ErpCompositeDisassembleSingleRfid erpCompositeDisassembleSingleRfid) {
        return toAjax(this.compositeDisassembleSingleRfidService.updateById(erpCompositeDisassembleSingleRfid) ? 1 : 0);
    }

    /**
     * 删除复合商品拆装组成商品的RFID
     */
    @PreAuthorize("@ss.hasPermi('erp:rfid:remove')")
    @Log(title = "复合商品拆装组成商品的RFID", businessType = BusinessType.DELETE)
    @DeleteMapping("/{ids}")
    public AjaxResult remove(@PathVariable Long[] ids) {
        return toAjax(this.compositeDisassembleSingleRfidService.removeByIds(Arrays.asList(ids)) ? 1 : 0);
    }

    /**
     * 复合商品拆装组成商品的RFID详细
     */
    @PreAuthorize("@ss.hasPermi('erp:rfid:list')")
    @GetMapping(value = "/details/{id}")
    public AjaxResult details(@PathVariable("id") Long id) {
        return AjaxResult.success(this.compositeDisassembleSingleRfidService.getById(id));
    }
}
