package com.ruoyi.shop.controller;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.ruoyi.common.annotation.Log;
import com.ruoyi.common.core.controller.BaseController;
import com.ruoyi.common.core.domain.AjaxResult;
import com.ruoyi.common.core.page.TableDataInfo;
import com.ruoyi.common.enums.BusinessType;
import com.ruoyi.common.utils.StringUtils;
import com.ruoyi.common.utils.poi.ExcelUtil;
import com.ruoyi.shop.domain.ShopExpressCompany;
import com.ruoyi.shop.service.IShopExpressCompanyService;
import lombok.RequiredArgsConstructor;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;

import java.util.Arrays;
import java.util.List;

/**
 * 快递公司Controller
 *
 * @author ruoyi
 * @date 2021-03-30
 */
@RequiredArgsConstructor(onConstructor_ = @Autowired)
@RestController
@RequestMapping("/system/company" )
public class ShopExpressCompanyController extends BaseController {

    private final IShopExpressCompanyService iShopExpressCompanyService;

    /**
     * 查询快递公司列表
     */
    @PreAuthorize("@ss.hasPermi('system:company:list')")
    @GetMapping("/list")
    public TableDataInfo list(ShopExpressCompany shopExpressCompany)
    {
        startPage();
        LambdaQueryWrapper<ShopExpressCompany> lqw = new LambdaQueryWrapper<>();
        if (StringUtils.isNotBlank(shopExpressCompany.getCompanyName())){
            lqw.like(ShopExpressCompany::getCompanyName ,shopExpressCompany.getCompanyName());
        }
        if (shopExpressCompany.getCompanyStatus() != null){
            lqw.like(ShopExpressCompany::getCompanyStatus ,shopExpressCompany.getCompanyStatus());
        }
        if (shopExpressCompany.getCompanySequence() != null){
            lqw.like(ShopExpressCompany::getCompanySequence ,shopExpressCompany.getCompanySequence());
        }
        if (StringUtils.isNotBlank(shopExpressCompany.getCompanyType())){
            lqw.like(ShopExpressCompany::getCompanyType ,shopExpressCompany.getCompanyType());
        }
        List<ShopExpressCompany> list = iShopExpressCompanyService.list(lqw);
        return getDataTable(list);
    }
    
    /**
     * 别的功能界面上物流公司下拉框所用
     */
    @GetMapping("/listForOptions")
    public TableDataInfo listForOptions(ShopExpressCompany shopExpressCompany){
        startPage();
        LambdaQueryWrapper<ShopExpressCompany> lqw = new LambdaQueryWrapper<>();
        if (StringUtils.isNotBlank(shopExpressCompany.getCompanyName())){
            lqw.like(ShopExpressCompany::getCompanyName ,shopExpressCompany.getCompanyName());
        }
        if (shopExpressCompany.getCompanyStatus() != null){
            lqw.like(ShopExpressCompany::getCompanyStatus ,shopExpressCompany.getCompanyStatus());
        }
        if (shopExpressCompany.getCompanySequence() != null){
            lqw.like(ShopExpressCompany::getCompanySequence ,shopExpressCompany.getCompanySequence());
        }
        if (StringUtils.isNotBlank(shopExpressCompany.getCompanyType())){
            lqw.like(ShopExpressCompany::getCompanyType ,shopExpressCompany.getCompanyType());
        }
        List<ShopExpressCompany> list = iShopExpressCompanyService.list(lqw);
        return getDataTable(list);
    }

    /**
     * 导出快递公司列表
     */
    @PreAuthorize("@ss.hasPermi('system:company:export')" )
    @Log(title = "快递公司" , businessType = BusinessType.EXPORT)
    @GetMapping("/export" )
    public AjaxResult export(ShopExpressCompany shopExpressCompany) {
        LambdaQueryWrapper<ShopExpressCompany> lqw = new LambdaQueryWrapper<>(shopExpressCompany);
        List<ShopExpressCompany> list = iShopExpressCompanyService.list(lqw);
        ExcelUtil<ShopExpressCompany> util = new ExcelUtil<>(ShopExpressCompany.class);
        return util.exportExcel(list, "company" );
    }

    /**
     * 获取快递公司详细信息
     */
    @PreAuthorize("@ss.hasPermi('system:company:query')" )
    @GetMapping(value = "/{id}" )
    public AjaxResult getInfo(@PathVariable("id" ) Long id) {
        return AjaxResult.success(iShopExpressCompanyService.getById(id));
    }

    /**
     * 新增快递公司
     */
    @PreAuthorize("@ss.hasPermi('system:company:add')" )
    @Log(title = "快递公司" , businessType = BusinessType.INSERT)
    @PostMapping
    public AjaxResult add(@RequestBody ShopExpressCompany shopExpressCompany) {
        return toAjax(iShopExpressCompanyService.save(shopExpressCompany) ? 1 : 0);
    }

    /**
     * 修改快递公司
     */
    @PreAuthorize("@ss.hasPermi('system:company:edit')" )
    @Log(title = "快递公司" , businessType = BusinessType.UPDATE)
    @PutMapping
    public AjaxResult edit(@RequestBody ShopExpressCompany shopExpressCompany) {
        return toAjax(iShopExpressCompanyService.updateById(shopExpressCompany) ? 1 : 0);
    }

    /**
     * 删除快递公司
     */
    @PreAuthorize("@ss.hasPermi('system:company:remove')" )
    @Log(title = "快递公司" , businessType = BusinessType.DELETE)
    @DeleteMapping("/{ids}" )
    public AjaxResult remove(@PathVariable Long[] ids) {
        return toAjax(iShopExpressCompanyService.removeByIds(Arrays.asList(ids)) ? 1 : 0);
    }

    /**
     * 快递公司详细
     */
    @PreAuthorize("@ss.hasPermi('system:company:list')" )
    @GetMapping(value = "/details/{id}" )
    public AjaxResult details(@PathVariable("id" ) Long id) {
        return AjaxResult.success(iShopExpressCompanyService.getById(id));
    }
}
