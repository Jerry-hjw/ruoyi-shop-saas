package com.ruoyi.shop.controller;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.ruoyi.common.annotation.Log;
import com.ruoyi.common.core.controller.BaseController;
import com.ruoyi.common.core.domain.AjaxResult;
import com.ruoyi.common.core.page.TableDataInfo;
import com.ruoyi.common.enums.BusinessType;
import com.ruoyi.common.utils.poi.ExcelUtil;
import com.ruoyi.shop.domain.ShopMemberRuleSetting;
import com.ruoyi.shop.service.IShopMemberRuleSettingService;
import lombok.RequiredArgsConstructor;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;

import java.util.Arrays;
import java.util.List;

/**
 * 会员积分成长规则Controller
 *
 * @author ruoyi
 * @date 2021-03-09
 */
@RequiredArgsConstructor(onConstructor_ = @Autowired)
@RestController
@RequestMapping("/shop/memberRuleSetting" )
public class ShopMemberRuleSettingController extends BaseController {

    private final IShopMemberRuleSettingService iShopMemberRuleSettingService;

    /**
     * 查询会员积分成长规则列表
     */
    @PreAuthorize("@ss.hasPermi('shop:memberRuleSetting:list')")
    @GetMapping("/list")
    public TableDataInfo list(ShopMemberRuleSetting shopMemberRuleSetting)
    {
        startPage();
        LambdaQueryWrapper<ShopMemberRuleSetting> lqw = new LambdaQueryWrapper<>();
        List<ShopMemberRuleSetting> list = iShopMemberRuleSettingService.list(lqw);
        return getDataTable(list);
    }

    /**
     * 导出会员积分成长规则列表
     */
    @PreAuthorize("@ss.hasPermi('shop:memberRuleSetting:export')" )
    @Log(title = "会员积分成长规则" , businessType = BusinessType.EXPORT)
    @GetMapping("/export" )
    public AjaxResult export(ShopMemberRuleSetting shopMemberRuleSetting) {
        LambdaQueryWrapper<ShopMemberRuleSetting> lqw = new LambdaQueryWrapper<>(shopMemberRuleSetting);
        List<ShopMemberRuleSetting> list = iShopMemberRuleSettingService.list(lqw);
        ExcelUtil<ShopMemberRuleSetting> util = new ExcelUtil<>(ShopMemberRuleSetting.class);
        return util.exportExcel(list, "memberRuleSetting" );
    }

    /**
     * 获取会员积分成长规则详细信息
     */
    @PreAuthorize("@ss.hasPermi('shop:memberRuleSetting:query')" )
    @GetMapping(value = "/{id}" )
    public AjaxResult getInfo(@PathVariable("id" ) Long id) {
        return AjaxResult.success(iShopMemberRuleSettingService.getById(id));
    }

    /**
     * 新增会员积分成长规则
     */
    @PreAuthorize("@ss.hasPermi('shop:memberRuleSetting:add')" )
    @Log(title = "会员积分成长规则" , businessType = BusinessType.INSERT)
    @PostMapping
    public AjaxResult add(@RequestBody ShopMemberRuleSetting shopMemberRuleSetting) {
        return toAjax(iShopMemberRuleSettingService.save(shopMemberRuleSetting) ? 1 : 0);
    }

    /**
     * 修改会员积分成长规则
     */
    @PreAuthorize("@ss.hasPermi('shop:memberRuleSetting:edit')" )
    @Log(title = "会员积分成长规则" , businessType = BusinessType.UPDATE)
    @PutMapping
    public AjaxResult edit(@RequestBody ShopMemberRuleSetting shopMemberRuleSetting) {
        return toAjax(iShopMemberRuleSettingService.updateById(shopMemberRuleSetting) ? 1 : 0);
    }

    /**
     * 删除会员积分成长规则
     */
    @PreAuthorize("@ss.hasPermi('shop:memberRuleSetting:remove')" )
    @Log(title = "会员积分成长规则" , businessType = BusinessType.DELETE)
    @DeleteMapping("/{ids}" )
    public AjaxResult remove(@PathVariable Long[] ids) {
        return toAjax(iShopMemberRuleSettingService.removeByIds(Arrays.asList(ids)) ? 1 : 0);
    }

    /**
     * 会员积分成长规则详细
     */
    @PreAuthorize("@ss.hasPermi('shop:memberRuleSetting:list')" )
    @GetMapping(value = "/details/{id}" )
    public AjaxResult details(@PathVariable("id" ) Long id) {
        return AjaxResult.success(iShopMemberRuleSettingService.getById(id));
    }
}
