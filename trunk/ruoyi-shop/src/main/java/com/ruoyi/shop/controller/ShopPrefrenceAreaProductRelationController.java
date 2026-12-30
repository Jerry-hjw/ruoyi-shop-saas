package com.ruoyi.shop.controller;

import com.ruoyi.common.core.controller.BaseController;
import lombok.RequiredArgsConstructor;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

/**
 * 优选专区和产品关系Controller
 *
 * @author ruoyi
 * @date 2020-12-22
 */
@RequiredArgsConstructor(onConstructor_ = @Autowired)
@RestController
@RequestMapping("/shop/relation" )
public class ShopPrefrenceAreaProductRelationController extends BaseController {

//    private final IShopPrefrenceAreaProductRelationService iShopPrefrenceAreaProductRelationService;

    /**
     * 查询优选专区和产品关系列表
     */
//    @PreAuthorize("@ss.hasPermi('shop:relation:list')")
//    @GetMapping("/list")
//    public TableDataInfo list(ShopPrefrenceAreaProductRelation shopPrefrenceAreaProductRelation)
//    {
//        startPage();
//        LambdaQueryWrapper<ShopPrefrenceAreaProductRelation> lqw = new LambdaQueryWrapper<ShopPrefrenceAreaProductRelation>();
//        List<ShopPrefrenceAreaProductRelation> list = iShopPrefrenceAreaProductRelationService.list(lqw);
//        return getDataTable(list);
//    }
//
//    /**
//     * 导出优选专区和产品关系列表
//     */
//    @PreAuthorize("@ss.hasPermi('shop:relation:export')" )
//    @Log(title = "优选专区和产品关系" , businessType = BusinessType.EXPORT)
//    @GetMapping("/export" )
//    public AjaxResult export(ShopPrefrenceAreaProductRelation shopPrefrenceAreaProductRelation) {
//        LambdaQueryWrapper<ShopPrefrenceAreaProductRelation> lqw = new LambdaQueryWrapper<ShopPrefrenceAreaProductRelation>(shopPrefrenceAreaProductRelation);
//        List<ShopPrefrenceAreaProductRelation> list = iShopPrefrenceAreaProductRelationService.list(lqw);
//        ExcelUtil<ShopPrefrenceAreaProductRelation> util = new ExcelUtil<ShopPrefrenceAreaProductRelation>(ShopPrefrenceAreaProductRelation. class);
//        return util.exportExcel(list, "relation" );
//    }
//
//    /**
//     * 获取优选专区和产品关系详细信息
//     */
//    @PreAuthorize("@ss.hasPermi('shop:relation:query')" )
//    @GetMapping
//    public AjaxResult getInfo(@PathVariable("id" ) Long id) {
//        return AjaxResult.success(iShopPrefrenceAreaProductRelationService.getById(id));
//    }
//
//    /**
//     * 新增优选专区和产品关系
//     */
//    @PreAuthorize("@ss.hasPermi('shop:relation:add')" )
//    @Log(title = "优选专区和产品关系" , businessType = BusinessType.INSERT)
//    @PostMapping
//    public AjaxResult add(@RequestBody ShopPrefrenceAreaProductRelation shopPrefrenceAreaProductRelation) {
//        return toAjax(iShopPrefrenceAreaProductRelationService.save(shopPrefrenceAreaProductRelation) ? 1 : 0);
//    }
//
//    /**
//     * 修改优选专区和产品关系
//     */
//    @PreAuthorize("@ss.hasPermi('shop:relation:edit')" )
//    @Log(title = "优选专区和产品关系" , businessType = BusinessType.UPDATE)
//    @PutMapping
//    public AjaxResult edit(@RequestBody ShopPrefrenceAreaProductRelation shopPrefrenceAreaProductRelation) {
//        return toAjax(iShopPrefrenceAreaProductRelationService.updateById(shopPrefrenceAreaProductRelation) ? 1 : 0);
//    }
//
//    /**
//     * 删除优选专区和产品关系
//     */
//    @PreAuthorize("@ss.hasPermi('shop:relation:remove')" )
//    @Log(title = "优选专区和产品关系" , businessType = BusinessType.DELETE)
//    @DeleteMapping("/{ids}" )
//    public AjaxResult remove(@PathVariable Long[] ids) {
//        return toAjax(iShopPrefrenceAreaProductRelationService.removeByIds(Arrays.asList(ids)) ? 1 : 0);
//    }
//
//    /**
//     * 优选专区和产品关系详细
//     */
//    @PreAuthorize("@ss.hasPermi('shop:relation:list')" )
//    @GetMapping(value = "/details/{id}" )
//    public AjaxResult details(@PathVariable("id" ) Long id) {
//        return AjaxResult.success(iShopPrefrenceAreaProductRelationService.getById(id));
//    }
}
