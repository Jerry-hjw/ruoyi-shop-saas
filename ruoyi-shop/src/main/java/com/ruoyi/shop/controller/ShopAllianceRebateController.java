package com.ruoyi.shop.controller;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.ruoyi.common.annotation.Log;
import com.ruoyi.common.core.controller.BaseController;
import com.ruoyi.common.core.domain.AjaxResult;
import com.ruoyi.common.core.page.TableDataInfo;
import com.ruoyi.common.enums.BusinessType;
import com.ruoyi.common.utils.poi.ExcelUtil;
import com.ruoyi.shop.domain.ShopAllianceRebate;
import com.ruoyi.shop.service.IShopAllianceRebateService;
import lombok.RequiredArgsConstructor;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;

import java.util.Arrays;
import java.util.List;

/**
 * 加盟商返利Controller
 *
 * @author ruoyi
 * @date 2021-12-28
 */
@RequiredArgsConstructor(onConstructor_ = @Autowired)
@RestController
@RequestMapping("/shop/alliance/rebate")
public class ShopAllianceRebateController extends BaseController {

    private final IShopAllianceRebateService allianceRebateService;

    /**
     * 查询加盟商返利列表
     */
    @PreAuthorize("@ss.hasPermi('shop:rebate:list')")
    @GetMapping("/list")
    public TableDataInfo list(ShopAllianceRebate shopAllianceRebate) {
//        startPage();
//        LambdaQueryWrapper<ShopAllianceRebate> lqw = new LambdaQueryWrapper<ShopAllianceRebate>();
//        List<ShopAllianceRebate> list = this.allianceRebateService.list(lqw);
//        return getDataTable(list);
        TableDataInfo dataInfo = new TableDataInfo();
        List<ShopAllianceRebate> list = this.allianceRebateService.getList();
        dataInfo.setRows(list);
        dataInfo.setTotal(list.size());
        return dataInfo;
    }

    /**
     * 导出加盟商返利列表
     */
    @PreAuthorize("@ss.hasPermi('shop:rebate:export')")
    @Log(title = "加盟商返利", businessType = BusinessType.EXPORT)
    @GetMapping("/export")
    public AjaxResult export(ShopAllianceRebate shopAllianceRebate) {
        List<ShopAllianceRebate> list = this.allianceRebateService.getList();
        ExcelUtil<ShopAllianceRebate> util = new ExcelUtil<>(ShopAllianceRebate.class);
        return util.exportExcel(list, "rebate");
    }

    /**
     * 获取加盟商返利详细信息
     */
    @PreAuthorize("@ss.hasPermi('shop:rebate:query')")
    @GetMapping(value = "/{id}")
    public AjaxResult getInfo(@PathVariable("id") Long id) {
        return AjaxResult.success(this.allianceRebateService.getById(id));
    }

    /**
     * 新增加盟商返利
     */
    @PreAuthorize("@ss.hasPermi('shop:rebate:add')")
    @Log(title = "加盟商返利", businessType = BusinessType.INSERT)
    @PostMapping
    public AjaxResult add(@RequestBody ShopAllianceRebate shopAllianceRebate) {
        return toAjax(this.allianceRebateService.save(shopAllianceRebate) ? 1 : 0);
    }

    /**
     * 修改加盟商返利
     */
    @PreAuthorize("@ss.hasPermi('shop:rebate:edit')")
    @Log(title = "加盟商返利", businessType = BusinessType.UPDATE)
    @PutMapping
    public AjaxResult edit(@RequestBody ShopAllianceRebate shopAllianceRebate) {
        return toAjax(this.allianceRebateService.updateById(shopAllianceRebate) ? 1 : 0);
    }

    /**
     * 删除加盟商返利
     */
    @PreAuthorize("@ss.hasPermi('shop:rebate:remove')")
    @Log(title = "加盟商返利", businessType = BusinessType.DELETE)
    @DeleteMapping("/{ids}")
    public AjaxResult remove(@PathVariable Long[] ids) {
        return toAjax(this.allianceRebateService.removeByIds(Arrays.asList(ids)) ? 1 : 0);
    }

    /**
     * 加盟商返利详细
     */
    @PreAuthorize("@ss.hasPermi('shop:rebate:list')")
    @GetMapping(value = "/details/{id}")
    public AjaxResult details(@PathVariable("id") Long id) {
        return AjaxResult.success(this.allianceRebateService.getById(id));
    }

}
