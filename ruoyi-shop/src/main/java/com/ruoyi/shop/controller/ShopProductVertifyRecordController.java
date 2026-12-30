package com.ruoyi.shop.controller;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.ruoyi.common.annotation.Log;
import com.ruoyi.common.core.controller.BaseController;
import com.ruoyi.common.core.domain.AjaxResult;
import com.ruoyi.common.core.page.TableDataInfo;
import com.ruoyi.common.enums.BusinessType;
import com.ruoyi.common.utils.poi.ExcelUtil;
import com.ruoyi.shop.domain.ShopProductVertifyRecord;
import com.ruoyi.shop.service.IShopProductVertifyRecordService;
import lombok.RequiredArgsConstructor;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;

import java.util.Arrays;
import java.util.List;

/**
 * 商品审核记录Controller
 *
 * @author ruoyi
 * @date 2020-12-22
 */
@RequiredArgsConstructor(onConstructor_ = @Autowired)
@RestController
@RequestMapping("/shop/record" )
public class ShopProductVertifyRecordController extends BaseController {

    private final IShopProductVertifyRecordService iShopProductVertifyRecordService;

    /**
     * 查询商品审核记录列表
     */
    @PreAuthorize("@ss.hasPermi('shop:record:list')")
    @GetMapping("/list")
    public TableDataInfo list(ShopProductVertifyRecord shopProductVertifyRecord)
    {
        startPage();
        LambdaQueryWrapper<ShopProductVertifyRecord> lqw = new LambdaQueryWrapper<>();
        List<ShopProductVertifyRecord> list = iShopProductVertifyRecordService.list(lqw);
        return getDataTable(list);
    }

    /**
     * 导出商品审核记录列表
     */
    @PreAuthorize("@ss.hasPermi('shop:record:export')" )
    @Log(title = "商品审核记录" , businessType = BusinessType.EXPORT)
    @GetMapping("/export" )
    public AjaxResult export(ShopProductVertifyRecord shopProductVertifyRecord) {
        LambdaQueryWrapper<ShopProductVertifyRecord> lqw = new LambdaQueryWrapper<>(shopProductVertifyRecord);
        List<ShopProductVertifyRecord> list = iShopProductVertifyRecordService.list(lqw);
        ExcelUtil<ShopProductVertifyRecord> util = new ExcelUtil<>(ShopProductVertifyRecord.class);
        return util.exportExcel(list, "record" );
    }

    /**
     * 获取商品审核记录详细信息
     */
    @PreAuthorize("@ss.hasPermi('shop:record:query')" )
    @GetMapping(value = "/{id}" )
    public AjaxResult getInfo(@PathVariable("id" ) Long id) {
        return AjaxResult.success(iShopProductVertifyRecordService.getById(id));
    }

    /**
     * 新增商品审核记录
     */
    @PreAuthorize("@ss.hasPermi('shop:record:add')" )
    @Log(title = "商品审核记录" , businessType = BusinessType.INSERT)
    @PostMapping
    public AjaxResult add(@RequestBody ShopProductVertifyRecord shopProductVertifyRecord) {
        return toAjax(iShopProductVertifyRecordService.save(shopProductVertifyRecord) ? 1 : 0);
    }

    /**
     * 修改商品审核记录
     */
    @PreAuthorize("@ss.hasPermi('shop:record:edit')" )
    @Log(title = "商品审核记录" , businessType = BusinessType.UPDATE)
    @PutMapping
    public AjaxResult edit(@RequestBody ShopProductVertifyRecord shopProductVertifyRecord) {
        return toAjax(iShopProductVertifyRecordService.updateById(shopProductVertifyRecord) ? 1 : 0);
    }

    /**
     * 删除商品审核记录
     */
    @PreAuthorize("@ss.hasPermi('shop:record:remove')" )
    @Log(title = "商品审核记录" , businessType = BusinessType.DELETE)
    @DeleteMapping("/{ids}" )
    public AjaxResult remove(@PathVariable Long[] ids) {
        return toAjax(iShopProductVertifyRecordService.removeByIds(Arrays.asList(ids)) ? 1 : 0);
    }

    /**
     * 商品审核记录详细
     */
    @PreAuthorize("@ss.hasPermi('shop:record:list')" )
    @GetMapping(value = "/details/{id}" )
    public AjaxResult details(@PathVariable("id" ) Long id) {
        return AjaxResult.success(iShopProductVertifyRecordService.getById(id));
    }
}
