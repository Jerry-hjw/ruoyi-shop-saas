package com.ruoyi.shop.controller;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.ruoyi.common.annotation.Log;
import com.ruoyi.common.core.controller.BaseController;
import com.ruoyi.common.core.domain.AjaxResult;
import com.ruoyi.common.core.page.TableDataInfo;
import com.ruoyi.common.enums.BusinessType;
import com.ruoyi.common.utils.StringUtils;
import com.ruoyi.common.utils.poi.ExcelUtil;
import com.ruoyi.shop.domain.ShopRate;
import com.ruoyi.shop.domain.ShopRateTemplate;
import com.ruoyi.shop.service.IShopRateService;
import com.ruoyi.shop.service.IShopRateTemplateService;
import lombok.RequiredArgsConstructor;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;

import java.util.Arrays;
import java.util.Date;
import java.util.List;

/**
 * 商城税率模板类型Controller
 *
 * @author ruoyi
 * @date 2021-04-14
 */
@RequiredArgsConstructor(onConstructor_ = @Autowired)
@RestController
@RequestMapping("/shop/rateTemplate" )
public class ShopRateTemplateController extends BaseController {

    private final IShopRateTemplateService iShopRateTemplateService;

    private final IShopRateService iShopRateService;

    /**
     * 查询商城税率模板类型列表
     */
    @PreAuthorize("@ss.hasPermi('shop:rateTemplate:list')")
    @GetMapping("/list")
    public TableDataInfo list(ShopRateTemplate shopRateTemplate)
    {
        startPage();
        LambdaQueryWrapper<ShopRateTemplate> lqw = new LambdaQueryWrapper<>();
        if (StringUtils.isNotBlank(shopRateTemplate.getName())){
            lqw.like(ShopRateTemplate::getName ,shopRateTemplate.getName());
        }
        List<ShopRateTemplate> list = iShopRateTemplateService.list(lqw);
        return getDataTable(list);
    }

    /**
     * 导出商城税率模板类型列表
     */
    @PreAuthorize("@ss.hasPermi('shop:rateTemplate:export')" )
    @Log(title = "商城税率模板类型" , businessType = BusinessType.EXPORT)
    @GetMapping("/export" )
    public AjaxResult export(ShopRateTemplate shopRateTemplate) {
        LambdaQueryWrapper<ShopRateTemplate> lqw = new LambdaQueryWrapper<>(shopRateTemplate);
        List<ShopRateTemplate> list = iShopRateTemplateService.list(lqw);
        ExcelUtil<ShopRateTemplate> util = new ExcelUtil<>(ShopRateTemplate.class);
        return util.exportExcel(list, "rateTemplate" );
    }

    /**
     * 获取商城税率模板类型详细信息
     */
    @PreAuthorize("@ss.hasPermi('shop:rateTemplate:query')" )
    @GetMapping(value = "/{id}" )
    public AjaxResult getInfo(@PathVariable("id" ) Long id) {
        return AjaxResult.success(iShopRateTemplateService.getById(id));
    }

    /**
     * 新增商城税率模板类型
     */
    @PreAuthorize("@ss.hasPermi('shop:rateTemplate:add')" )
    @Log(title = "商城税率模板类型" , businessType = BusinessType.INSERT)
    @PostMapping
    public AjaxResult add(@RequestBody ShopRateTemplate shopRateTemplate) {
        shopRateTemplate.setCreateTime(new Date());
        return toAjax(iShopRateTemplateService.save(shopRateTemplate) ? 1 : 0);
    }

    /**
     * 修改商城税率模板类型
     */
    @PreAuthorize("@ss.hasPermi('shop:rateTemplate:edit')" )
    @Log(title = "商城税率模板类型" , businessType = BusinessType.UPDATE)
    @PutMapping
    public AjaxResult edit(@RequestBody ShopRateTemplate shopRateTemplate) {
        return toAjax(iShopRateTemplateService.updateById(shopRateTemplate) ? 1 : 0);
    }

    /**
     * 删除商城税率模板类型
     */
    @PreAuthorize("@ss.hasPermi('shop:rateTemplate:remove')" )
    @Log(title = "商城税率模板类型" , businessType = BusinessType.DELETE)
    @DeleteMapping("/{ids}" )
    public AjaxResult remove(@PathVariable Long[] ids) {
        LambdaQueryWrapper<ShopRate> lqw = new LambdaQueryWrapper<>();
        lqw.eq(ShopRate::getRateTemplateId,ids[0]);
        ShopRate shopRate = iShopRateService.getOne(lqw);
        boolean b = true;
        if (StringUtils.isNotNull(shopRate)){
            b = iShopRateService.removeById(shopRate.getId());
        }
        return toAjax(b && iShopRateTemplateService.removeByIds(Arrays.asList(ids)) ? 1 : 0);
    }

    /**
     * 商城税率模板类型详细
     */
    @PreAuthorize("@ss.hasPermi('shop:rateTemplate:list')" )
    @GetMapping(value = "/details/{id}" )
    public AjaxResult details(@PathVariable("id" ) Long id) {
        return AjaxResult.success(iShopRateTemplateService.getById(id));
    }

    /**
     * 税率模板列表
     */
    @GetMapping(value = "/listAll" )
    public AjaxResult listAll() {
        return AjaxResult.success(iShopRateTemplateService.list());
    }
}
