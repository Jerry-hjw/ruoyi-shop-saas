package com.ruoyi.shop.controller;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.ruoyi.common.annotation.Log;
import com.ruoyi.common.core.controller.BaseController;
import com.ruoyi.common.core.domain.AjaxResult;
import com.ruoyi.common.core.page.TableDataInfo;
import com.ruoyi.common.enums.BusinessType;
import com.ruoyi.common.utils.StringUtils;
import com.ruoyi.common.utils.poi.ExcelUtil;
import com.ruoyi.shop.domain.ShopBrand;
import com.ruoyi.shop.domain.ShopHomeBrand;
import com.ruoyi.shop.service.IShopBrandService;
import com.ruoyi.shop.service.IShopHomeBrandService;
import lombok.RequiredArgsConstructor;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;

import java.util.ArrayList;
import java.util.Arrays;
import java.util.List;

/**
 * 首页推荐品牌Controller
 *
 * @author ruoyi
 * @date 2020-12-30
 */
@RequiredArgsConstructor(onConstructor_ = @Autowired)
@RestController
@RequestMapping("/shop/home_brand" )
public class ShopHomeBrandController extends BaseController {

    private final IShopHomeBrandService iShopHomeBrandService;

    private final IShopBrandService iShopBrandService;

    /**
     * 查询首页推荐品牌列表
     */
    @PreAuthorize("@ss.hasPermi('shop:home_brand:list')")
    @GetMapping("/list")
    public TableDataInfo list(ShopHomeBrand shopHomeBrand)
    {
        startPage();
        LambdaQueryWrapper<ShopHomeBrand> lqw = new LambdaQueryWrapper<>();
        if (StringUtils.isNotBlank(shopHomeBrand.getBrandName())){
            lqw.like(ShopHomeBrand::getBrandName ,shopHomeBrand.getBrandName());
        }
        if (shopHomeBrand.getRecommendStatus() != null){
            lqw.eq(ShopHomeBrand::getRecommendStatus ,shopHomeBrand.getRecommendStatus());
        }
        List<ShopHomeBrand> list = iShopHomeBrandService.list(lqw.orderByAsc(ShopHomeBrand::getSort));
        return getDataTable(list);
    }

    /**
     * 导出首页推荐品牌列表
     */
    @PreAuthorize("@ss.hasPermi('shop:home_brand:export')" )
    @Log(title = "首页推荐品牌" , businessType = BusinessType.EXPORT)
    @GetMapping("/export" )
    public AjaxResult export(ShopHomeBrand shopHomeBrand) {
        LambdaQueryWrapper<ShopHomeBrand> lqw = new LambdaQueryWrapper<>(shopHomeBrand);
        List<ShopHomeBrand> list = iShopHomeBrandService.list(lqw);
        ExcelUtil<ShopHomeBrand> util = new ExcelUtil<>(ShopHomeBrand.class);
        return util.exportExcel(list, "home_brand" );
    }

    /**
     * 获取首页推荐品牌详细信息
     */
    @PreAuthorize("@ss.hasPermi('shop:home_brand:query')" )
    @GetMapping(value = "/{id}" )
    public AjaxResult getInfo(@PathVariable("id" ) Long id) {
        return AjaxResult.success(iShopHomeBrandService.getById(id));
    }

    /**
     * 新增首页推荐品牌
     */
    @PreAuthorize("@ss.hasPermi('shop:home_brand:add')" )
    @Log(title = "首页推荐品牌" , businessType = BusinessType.INSERT)
    @PostMapping("/{ids}" )
    public AjaxResult add(@PathVariable Long[] ids) {
        List<Long> idList = Arrays.asList(ids);
        List<ShopBrand> shopBrandList = iShopBrandService.listByIds(idList);
        List<ShopHomeBrand> shopHomeBrandList = new ArrayList<>();
        for (ShopBrand shopBrand : shopBrandList){
            ShopHomeBrand shopHomeBrand = new ShopHomeBrand();
            shopHomeBrand.setBrandId(shopBrand.getId());
            shopHomeBrand.setBrandName(shopBrand.getName());
            shopHomeBrandList.add(shopHomeBrand);
        }
        return toAjax(iShopHomeBrandService.saveBatch(shopHomeBrandList) ? 1 : 0);
    }

    /**
     * 修改首页推荐品牌
     */
    @PreAuthorize("@ss.hasPermi('shop:home_brand:edit')" )
    @Log(title = "首页推荐品牌" , businessType = BusinessType.UPDATE)
    @PutMapping
    public AjaxResult edit(@RequestBody ShopHomeBrand shopHomeBrand) {
        return toAjax(iShopHomeBrandService.updateById(shopHomeBrand) ? 1 : 0);
    }

    /**
     * 删除首页推荐品牌
     */
    @PreAuthorize("@ss.hasPermi('shop:home_brand:remove')" )
    @Log(title = "首页推荐品牌" , businessType = BusinessType.DELETE)
    @DeleteMapping("/{ids}" )
    public AjaxResult remove(@PathVariable Long[] ids) {
        return toAjax(iShopHomeBrandService.removeByIds(Arrays.asList(ids)) ? 1 : 0);
    }

    /**
     * 首页推荐品牌详细
     */
    @PreAuthorize("@ss.hasPermi('shop:home_brand:list')" )
    @GetMapping(value = "/details/{id}" )
    public AjaxResult details(@PathVariable("id" ) Long id) {
        return AjaxResult.success(iShopHomeBrandService.getById(id));
    }

    @RequestMapping(value = "/recommendStatus", method = RequestMethod.POST)
    public AjaxResult updateRecommendStatus(@RequestBody ShopHomeBrand shopHomeBrand) {
        ShopHomeBrand sb =  iShopHomeBrandService.getById(shopHomeBrand.getId());
        if (sb == null){
            return AjaxResult.error();
        }else{
            sb.setRecommendStatus(shopHomeBrand.getRecommendStatus());
            return AjaxResult.success(iShopHomeBrandService.updateById(sb) ? 1 : 0);
        }

    }

    @PreAuthorize("@ss.hasPermi('shop:home_brand:updateHomeBrandSort')" )
    @Log(title = "推荐品牌排序" , businessType = BusinessType.INSERT)
    @PostMapping("/updateHomeBrandSort")
    public AjaxResult updateHomeBrandSort(@RequestBody ShopHomeBrand shopHomeBrand) {
        ShopHomeBrand sb =  iShopHomeBrandService.getById(shopHomeBrand.getId());
        if (sb == null){
           return AjaxResult.error();
        }
        sb.setSort(shopHomeBrand.getSort());
        return AjaxResult.success(iShopHomeBrandService.updateById(sb));
    }

}
