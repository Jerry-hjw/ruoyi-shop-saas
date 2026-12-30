package com.ruoyi.shop.controller;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.ruoyi.common.annotation.Log;
import com.ruoyi.common.core.controller.BaseController;
import com.ruoyi.common.core.domain.AjaxResult;
import com.ruoyi.common.core.page.TableDataInfo;
import com.ruoyi.common.enums.BusinessType;
import com.ruoyi.common.utils.StringUtils;
import com.ruoyi.common.utils.poi.ExcelUtil;
import com.ruoyi.shop.domain.ShopArea;
import com.ruoyi.shop.service.IShopAreaService;
import lombok.RequiredArgsConstructor;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;

import java.util.Arrays;
import java.util.List;

/**
 * 商城地区Controller
 *
 * @author ruoyi
 * @date 2021-03-22
 */
@RequiredArgsConstructor(onConstructor_ = @Autowired)
@RestController
@RequestMapping("/shop/area" )
public class ShopAreaController extends BaseController {

    private final IShopAreaService iShopAreaService;

    /**
     * 查询商城地区列表
     */
    @PreAuthorize("@ss.hasPermi('shop:area:list')")
    @GetMapping("/list")
    public TableDataInfo list(ShopArea shopArea)
    {
        startPage();
        LambdaQueryWrapper<ShopArea> lqw = new LambdaQueryWrapper<>();
        if (StringUtils.isNotBlank(shopArea.getName())){
            lqw.like(ShopArea::getName ,shopArea.getName());
        }
        if (shopArea.getParentId() != null){
            lqw.like(ShopArea::getParentId ,shopArea.getParentId());
        }
        if (shopArea.getLevel() != null){
            lqw.like(ShopArea::getLevel ,shopArea.getLevel());
        }
        List<ShopArea> list = iShopAreaService.list(lqw);
        return getDataTable(list);
    }

    /**
     * 导出商城地区列表
     */
    @PreAuthorize("@ss.hasPermi('shop:area:export')" )
    @GetMapping("/export" )
    public AjaxResult export(ShopArea shopArea) {
        LambdaQueryWrapper<ShopArea> lqw = new LambdaQueryWrapper<>(shopArea);
        List<ShopArea> list = iShopAreaService.list(lqw);
        ExcelUtil<ShopArea> util = new ExcelUtil<>(ShopArea.class);
        return util.exportExcel(list, "area" );
    }

    /**
     * 获取商城地区详细信息
     */
    @PreAuthorize("@ss.hasPermi('shop:area:query')" )
    @GetMapping(value = "/{id}" )
    public AjaxResult getInfo(@PathVariable("id" ) Long id) {
        return AjaxResult.success(iShopAreaService.getById(id));
    }

    /**
     * 新增商城地区
     */
    @PreAuthorize("@ss.hasPermi('shop:area:add')" )
    @PostMapping
    public AjaxResult add(@RequestBody ShopArea shopArea) {
        return toAjax(iShopAreaService.save(shopArea) ? 1 : 0);
    }

    /**
     * 修改商城地区
     */
    @PreAuthorize("@ss.hasPermi('shop:area:edit')" )
    @PutMapping
    public AjaxResult edit(@RequestBody ShopArea shopArea) {
        return toAjax(iShopAreaService.updateById(shopArea) ? 1 : 0);
    }

    /**
     * 删除商城地区
     */
    @PreAuthorize("@ss.hasPermi('shop:area:remove')" )
    @DeleteMapping("/{ids}" )
    public AjaxResult remove(@PathVariable Long[] ids) {
        return toAjax(iShopAreaService.removeByIds(Arrays.asList(ids)) ? 1 : 0);
    }

    /**
     * 商城地区详细
     */
    @PreAuthorize("@ss.hasPermi('shop:area:list')" )
    @GetMapping(value = "/details/{id}" )
    public AjaxResult details(@PathVariable("id" ) Long id) {
        return AjaxResult.success(iShopAreaService.getById(id));
    }

    @GetMapping(value = "/getArea")
    public AjaxResult getArea(){
        return AjaxResult.success(iShopAreaService.getArea());
    }
}
