package com.ruoyi.shop.controller;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.ruoyi.common.annotation.Log;
import com.ruoyi.common.core.controller.BaseController;
import com.ruoyi.common.core.domain.AjaxResult;
import com.ruoyi.common.core.page.TableDataInfo;
import com.ruoyi.common.enums.BusinessType;
import com.ruoyi.common.utils.StringUtils;
import com.ruoyi.common.utils.poi.ExcelUtil;
import com.ruoyi.shop.domain.ShopTransportTemplate;
import com.ruoyi.shop.service.IShopTransportTemplateService;
import lombok.RequiredArgsConstructor;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.Map;

/**
 * 商城运费模板Controller
 *
 * @author ruoyi
 * @date 2021-03-19
 */
@RequiredArgsConstructor(onConstructor_ = @Autowired)
@RestController
@RequestMapping("/shop/template" )
public class ShopTransportTempleteController extends BaseController {

    private final IShopTransportTemplateService iShopTransportTempleteService;

    /**
     * 查询商城运费模板列表
     */
    @PreAuthorize("@ss.hasPermi('shop:template:list')")
    @GetMapping("/list")
    public TableDataInfo list(ShopTransportTemplate shopTransportTemplate)
    {
        startPage();
        LambdaQueryWrapper<ShopTransportTemplate> lqw = new LambdaQueryWrapper<>();
        if (StringUtils.isNotBlank(shopTransportTemplate.getName())){
            lqw.like(ShopTransportTemplate::getName , shopTransportTemplate.getName());
        }
        if (shopTransportTemplate.getChargeWay() != null){
            lqw.like(ShopTransportTemplate::getChargeWay , shopTransportTemplate.getChargeWay());
        }
        lqw.orderByDesc(ShopTransportTemplate::getCreateTime);
        List<ShopTransportTemplate> list = iShopTransportTempleteService.list(lqw);
        return getDataTable(list);
    }

    /**
     * 查询商城运费模板列表
     */
//    @PreAuthorize("@ss.hasPermi('shop:template:list')")
    @GetMapping("/listAll")
    public AjaxResult listAll(ShopTransportTemplate shopTransportTemplate)
    {
        LambdaQueryWrapper<ShopTransportTemplate> lqw = new LambdaQueryWrapper<>();
        if (StringUtils.isNotBlank(shopTransportTemplate.getName())){
            lqw.like(ShopTransportTemplate::getName , shopTransportTemplate.getName());
        }
        if (shopTransportTemplate.getChargeWay() != null){
            lqw.like(ShopTransportTemplate::getChargeWay , shopTransportTemplate.getChargeWay());
        }
        List<ShopTransportTemplate> list = iShopTransportTempleteService.list(lqw);
        return AjaxResult.success(list);
    }

    /**
     * 导出商城运费模板列表
     */
    @PreAuthorize("@ss.hasPermi('shop:template:export')" )
    @GetMapping("/export" )
    public AjaxResult export(ShopTransportTemplate shopTransportTemplate) {
        LambdaQueryWrapper<ShopTransportTemplate> lqw = new LambdaQueryWrapper<>(shopTransportTemplate);
        List<ShopTransportTemplate> list = iShopTransportTempleteService.list(lqw);
        ExcelUtil<ShopTransportTemplate> util = new ExcelUtil<>(ShopTransportTemplate.class);
        return util.exportExcel(list, "templete" );
    }

    /**
     * 获取商城运费模板详细信息
     */
    @PreAuthorize("@ss.hasPermi('shop:template:query')" )
    @GetMapping(value = "/{id}" )
    public AjaxResult getInfo(@PathVariable("id" ) Long id) {
        return AjaxResult.success(iShopTransportTempleteService.getTemplateInfo(id));
    }

    /**
     * 新增商城运费模板
     */
    @PreAuthorize("@ss.hasPermi('shop:template:add')" )
    @PostMapping
    public AjaxResult add(@RequestBody Map<String,Object> data) {
        return toAjax(iShopTransportTempleteService.saveTemplate(data) ? 1 : 0);
    }

    /**
     * 修改商城运费模板
     */
    @PreAuthorize("@ss.hasPermi('shop:template:edit')" )
    @Log(title = "商城运费模板" , businessType = BusinessType.UPDATE)
    @PutMapping
    public AjaxResult edit(@RequestBody Map<String,Object> data) {
        return toAjax(iShopTransportTempleteService.updateTemplate(data) ? 1 : 0);
    }

    /**
     * 删除商城运费模板
     */
    @PreAuthorize("@ss.hasPermi('shop:template:remove')" )
    @Log(title = "商城运费模板" , businessType = BusinessType.DELETE)
    @DeleteMapping("/{ids}" )
    public AjaxResult remove(@PathVariable Long[] ids) {
        return toAjax(iShopTransportTempleteService.deleteTemplate(ids[0]) ? 1 : 0);
    }

    /**
     * 商城运费模板详细
     */
    @PreAuthorize("@ss.hasPermi('shop:template:list')" )
    @GetMapping(value = "/details/{id}" )
    public AjaxResult details(@PathVariable("id" ) Long id) {
        return AjaxResult.success(iShopTransportTempleteService.getById(id));
    }
}
