package com.ruoyi.shop.controller;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.ruoyi.common.annotation.Log;
import com.ruoyi.common.core.controller.BaseController;
import com.ruoyi.common.core.domain.AjaxResult;
import com.ruoyi.common.core.page.TableDataInfo;
import com.ruoyi.common.enums.BusinessType;
import com.ruoyi.common.utils.poi.ExcelUtil;
import com.ruoyi.shop.domain.ShopMemberStatisticsInfo;
import com.ruoyi.shop.service.IShopMemberStatisticsInfoService;
import lombok.RequiredArgsConstructor;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;

import java.util.Arrays;
import java.util.List;

/**
 * 会员统计信息Controller
 *
 * @author ruoyi
 * @date 2021-03-09
 */
@RequiredArgsConstructor(onConstructor_ = @Autowired)
@RestController
@RequestMapping("/shop/memberStatisticsInfo" )
public class ShopMemberStatisticsInfoController extends BaseController {

    private final IShopMemberStatisticsInfoService iShopMemberStatisticsInfoService;

    /**
     * 查询会员统计信息列表
     */
    @PreAuthorize("@ss.hasPermi('shop:memberStatisticsInfo:list')")
    @GetMapping("/list")
    public TableDataInfo list(ShopMemberStatisticsInfo shopMemberStatisticsInfo)
    {
        startPage();
        LambdaQueryWrapper<ShopMemberStatisticsInfo> lqw = new LambdaQueryWrapper<>();
        List<ShopMemberStatisticsInfo> list = iShopMemberStatisticsInfoService.list(lqw);
        return getDataTable(list);
    }

    /**
     * 导出会员统计信息列表
     */
    @PreAuthorize("@ss.hasPermi('shop:memberStatisticsInfo:export')" )
    @Log(title = "会员统计信息" , businessType = BusinessType.EXPORT)
    @GetMapping("/export" )
    public AjaxResult export(ShopMemberStatisticsInfo shopMemberStatisticsInfo) {
        LambdaQueryWrapper<ShopMemberStatisticsInfo> lqw = new LambdaQueryWrapper<>(shopMemberStatisticsInfo);
        List<ShopMemberStatisticsInfo> list = iShopMemberStatisticsInfoService.list(lqw);
        ExcelUtil<ShopMemberStatisticsInfo> util = new ExcelUtil<>(ShopMemberStatisticsInfo.class);
        return util.exportExcel(list, "memberStatisticsInfo" );
    }

    /**
     * 获取会员统计信息详细信息
     */
    @PreAuthorize("@ss.hasPermi('shop:memberStatisticsInfo:query')" )
    @GetMapping(value = "/{id}" )
    public AjaxResult getInfo(@PathVariable("id" ) Long id) {
        return AjaxResult.success(iShopMemberStatisticsInfoService.getById(id));
    }

    /**
     * 新增会员统计信息
     */
    @PreAuthorize("@ss.hasPermi('shop:memberStatisticsInfo:add')" )
    @Log(title = "会员统计信息" , businessType = BusinessType.INSERT)
    @PostMapping
    public AjaxResult add(@RequestBody ShopMemberStatisticsInfo shopMemberStatisticsInfo) {
        return toAjax(iShopMemberStatisticsInfoService.save(shopMemberStatisticsInfo) ? 1 : 0);
    }

    /**
     * 修改会员统计信息
     */
    @PreAuthorize("@ss.hasPermi('shop:memberStatisticsInfo:edit')" )
    @Log(title = "会员统计信息" , businessType = BusinessType.UPDATE)
    @PutMapping
    public AjaxResult edit(@RequestBody ShopMemberStatisticsInfo shopMemberStatisticsInfo) {
        return toAjax(iShopMemberStatisticsInfoService.updateById(shopMemberStatisticsInfo) ? 1 : 0);
    }

    /**
     * 删除会员统计信息
     */
    @PreAuthorize("@ss.hasPermi('shop:memberStatisticsInfo:remove')" )
    @Log(title = "会员统计信息" , businessType = BusinessType.DELETE)
    @DeleteMapping("/{ids}" )
    public AjaxResult remove(@PathVariable Long[] ids) {
        return toAjax(iShopMemberStatisticsInfoService.removeByIds(Arrays.asList(ids)) ? 1 : 0);
    }

    /**
     * 会员统计信息详细
     */
    @PreAuthorize("@ss.hasPermi('shop:memberStatisticsInfo:list')" )
    @GetMapping(value = "/details/{id}" )
    public AjaxResult details(@PathVariable("id" ) Long id) {
        return AjaxResult.success(iShopMemberStatisticsInfoService.getById(id));
    }
}
