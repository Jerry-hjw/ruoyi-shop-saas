package com.ruoyi.shop.controller;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.ruoyi.common.annotation.Log;
import com.ruoyi.common.core.controller.BaseController;
import com.ruoyi.common.core.domain.AjaxResult;
import com.ruoyi.common.core.page.TableDataInfo;
import com.ruoyi.common.enums.BusinessType;
import com.ruoyi.common.utils.poi.ExcelUtil;
import com.ruoyi.shop.domain.ShopMemberLoginLog;
import com.ruoyi.shop.service.IShopMemberLoginLogService;
import lombok.RequiredArgsConstructor;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;

import java.util.Arrays;
import java.util.List;

/**
 * 会员登录记录Controller
 *
 * @author ruoyi
 * @date 2021-03-09
 */
@RequiredArgsConstructor(onConstructor_ = @Autowired)
@RestController
@RequestMapping("/shop/memberLoginLog" )
public class ShopMemberLoginLogController extends BaseController {

    private final IShopMemberLoginLogService iShopMemberLoginLogService;

    /**
     * 查询会员登录记录列表
     */
    @PreAuthorize("@ss.hasPermi('shop:memberLoginLog:list')")
    @GetMapping("/list")
    public TableDataInfo list(ShopMemberLoginLog shopMemberLoginLog)
    {
        startPage();
        LambdaQueryWrapper<ShopMemberLoginLog> lqw = new LambdaQueryWrapper<>();
        List<ShopMemberLoginLog> list = iShopMemberLoginLogService.list(lqw);
        return getDataTable(list);
    }

    /**
     * 导出会员登录记录列表
     */
    @PreAuthorize("@ss.hasPermi('shop:memberLoginLog:export')" )
    @Log(title = "会员登录记录" , businessType = BusinessType.EXPORT)
    @GetMapping("/export" )
    public AjaxResult export(ShopMemberLoginLog shopMemberLoginLog) {
        LambdaQueryWrapper<ShopMemberLoginLog> lqw = new LambdaQueryWrapper<>(shopMemberLoginLog);
        List<ShopMemberLoginLog> list = iShopMemberLoginLogService.list(lqw);
        ExcelUtil<ShopMemberLoginLog> util = new ExcelUtil<>(ShopMemberLoginLog.class);
        return util.exportExcel(list, "memberLoginLog" );
    }

    /**
     * 获取会员登录记录详细信息
     */
    @PreAuthorize("@ss.hasPermi('shop:memberLoginLog:query')" )
    @GetMapping(value = "/{id}" )
    public AjaxResult getInfo(@PathVariable("id" ) Long id) {
        return AjaxResult.success(iShopMemberLoginLogService.getById(id));
    }

    /**
     * 新增会员登录记录
     */
    @PreAuthorize("@ss.hasPermi('shop:memberLoginLog:add')" )
    @Log(title = "会员登录记录" , businessType = BusinessType.INSERT)
    @PostMapping
    public AjaxResult add(@RequestBody ShopMemberLoginLog shopMemberLoginLog) {
        return toAjax(iShopMemberLoginLogService.save(shopMemberLoginLog) ? 1 : 0);
    }

    /**
     * 修改会员登录记录
     */
    @PreAuthorize("@ss.hasPermi('shop:memberLoginLog:edit')" )
    @Log(title = "会员登录记录" , businessType = BusinessType.UPDATE)
    @PutMapping
    public AjaxResult edit(@RequestBody ShopMemberLoginLog shopMemberLoginLog) {
        return toAjax(iShopMemberLoginLogService.updateById(shopMemberLoginLog) ? 1 : 0);
    }

    /**
     * 删除会员登录记录
     */
    @PreAuthorize("@ss.hasPermi('shop:memberLoginLog:remove')" )
    @Log(title = "会员登录记录" , businessType = BusinessType.DELETE)
    @DeleteMapping("/{ids}" )
    public AjaxResult remove(@PathVariable Long[] ids) {
        return toAjax(iShopMemberLoginLogService.removeByIds(Arrays.asList(ids)) ? 1 : 0);
    }

    /**
     * 会员登录记录详细
     */
    @PreAuthorize("@ss.hasPermi('shop:memberLoginLog:list')" )
    @GetMapping(value = "/details/{id}" )
    public AjaxResult details(@PathVariable("id" ) Long id) {
        return AjaxResult.success(iShopMemberLoginLogService.getById(id));
    }
}
