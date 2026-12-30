package com.ruoyi.shop.controller;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.ruoyi.common.annotation.Log;
import com.ruoyi.common.core.controller.BaseController;
import com.ruoyi.common.core.domain.AjaxResult;
import com.ruoyi.common.core.page.TableDataInfo;
import com.ruoyi.common.enums.BusinessType;
import com.ruoyi.common.utils.StringUtils;
import com.ruoyi.common.utils.poi.ExcelUtil;
import com.ruoyi.shop.domain.ShopPrefrenceArea;
import com.ruoyi.shop.service.IShopPrefrenceAreaService;
import lombok.RequiredArgsConstructor;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;

import java.util.Arrays;
import java.util.List;

/**
 * 优选专区Controller
 *
 * @author ruoyi
 * @date 2020-12-22
 */
@RequiredArgsConstructor(onConstructor_ = @Autowired)
@RestController
@RequestMapping("/shop/prefrenceArea" )
public class ShopPrefrenceAreaController extends BaseController {

    private final IShopPrefrenceAreaService iShopPrefrenceAreaService;

    /**
     * 查询优选专区列表
     */
    @PreAuthorize("@ss.hasPermi('shop:area:list')")
    @GetMapping("/list")
    public TableDataInfo list(ShopPrefrenceArea shopPrefrenceArea)
    {
        startPage();
        LambdaQueryWrapper<ShopPrefrenceArea> lqw = new LambdaQueryWrapper<>();
        if (StringUtils.isNotBlank(shopPrefrenceArea.getName())){
            lqw.like(ShopPrefrenceArea::getName ,shopPrefrenceArea.getName());
        }
        if (StringUtils.isNotBlank(shopPrefrenceArea.getSubTitle())){
            lqw.like(ShopPrefrenceArea::getSubTitle ,shopPrefrenceArea.getSubTitle());
        }
        if (StringUtils.isNotBlank(shopPrefrenceArea.getPic())){
            lqw.like(ShopPrefrenceArea::getPic ,shopPrefrenceArea.getPic());
        }
        if (shopPrefrenceArea.getSort() != null){
            lqw.like(ShopPrefrenceArea::getSort ,shopPrefrenceArea.getSort());
        }
        if (shopPrefrenceArea.getShowStatus() != null){
            lqw.like(ShopPrefrenceArea::getShowStatus ,shopPrefrenceArea.getShowStatus());
        }
        List<ShopPrefrenceArea> list = iShopPrefrenceAreaService.list(lqw);
        return getDataTable(list);
    }


    /**
     * 查询所有优选专区列表
     */
    @GetMapping("/listAll")
    public AjaxResult listAll()
    {
        return AjaxResult.success(iShopPrefrenceAreaService.list());
    }

    /**
     * 导出优选专区列表
     */
    @PreAuthorize("@ss.hasPermi('shop:area:export')" )
    @GetMapping("/export" )
    public AjaxResult export(ShopPrefrenceArea shopPrefrenceArea) {
        LambdaQueryWrapper<ShopPrefrenceArea> lqw = new LambdaQueryWrapper<>(shopPrefrenceArea);
        List<ShopPrefrenceArea> list = iShopPrefrenceAreaService.list(lqw);
        ExcelUtil<ShopPrefrenceArea> util = new ExcelUtil<>(ShopPrefrenceArea.class);
        return util.exportExcel(list, "area" );
    }

    /**
     * 获取优选专区详细信息
     */
    @PreAuthorize("@ss.hasPermi('shop:area:query')" )
    @GetMapping(value = "/{id}" )
    public AjaxResult getInfo(@PathVariable("id" ) Long id) {
        return AjaxResult.success(iShopPrefrenceAreaService.getById(id));
    }

    /**
     * 新增优选专区
     */
    @PreAuthorize("@ss.hasPermi('shop:area:add')" )
    @PostMapping
    public AjaxResult add(@RequestBody ShopPrefrenceArea shopPrefrenceArea) {
        return toAjax(iShopPrefrenceAreaService.save(shopPrefrenceArea) ? 1 : 0);
    }

    /**
     * 修改优选专区
     */
    @PreAuthorize("@ss.hasPermi('shop:area:edit')" )
    @PutMapping
    public AjaxResult edit(@RequestBody ShopPrefrenceArea shopPrefrenceArea) {
        return toAjax(iShopPrefrenceAreaService.updateById(shopPrefrenceArea) ? 1 : 0);
    }

    /**
     * 删除优选专区
     */
    @PreAuthorize("@ss.hasPermi('shop:area:remove')" )
    @DeleteMapping("/{ids}" )
    public AjaxResult remove(@PathVariable Long[] ids) {
        return toAjax(iShopPrefrenceAreaService.removeByIds(Arrays.asList(ids)) ? 1 : 0);
    }

    /**
     * 优选专区详细
     */
    @PreAuthorize("@ss.hasPermi('shop:area:list')" )
    @GetMapping(value = "/details/{id}" )
    public AjaxResult details(@PathVariable("id" ) Long id) {
        return AjaxResult.success(iShopPrefrenceAreaService.getById(id));
    }
}
