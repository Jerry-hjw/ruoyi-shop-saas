package com.ruoyi.shop.controller;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.ruoyi.common.annotation.Log;
import com.ruoyi.common.core.controller.BaseController;
import com.ruoyi.common.core.domain.AjaxResult;
import com.ruoyi.common.core.page.TableDataInfo;
import com.ruoyi.common.enums.BusinessType;
import com.ruoyi.common.utils.poi.ExcelUtil;
import com.ruoyi.shop.domain.ShopMemberLevel;
import com.ruoyi.shop.handler.AsyncHandler;
import com.ruoyi.shop.service.IShopMemberLevelService;
import lombok.RequiredArgsConstructor;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;

import java.util.Arrays;
import java.util.Date;
import java.util.List;

/**
 * 会员等级Controller
 *
 * @author ruoyi
 * @date 2020-12-22
 */
@RequiredArgsConstructor(onConstructor_ = @Autowired)
@RestController
@RequestMapping("/shop/level")
public class ShopMemberLevelController extends BaseController {

    private final IShopMemberLevelService iShopMemberLevelService;

    private final AsyncHandler asyncHandler;

    /**
     * 查询会员等级列表
     */
    @PreAuthorize("@ss.hasPermi('shop:level:list')")
    @GetMapping("/list")
    public TableDataInfo list(ShopMemberLevel shopMemberLevel) {
        startPage();
        LambdaQueryWrapper<ShopMemberLevel> lqw = new LambdaQueryWrapper<>();
        if (shopMemberLevel.getName() != null) {
            lqw.like(ShopMemberLevel::getName, shopMemberLevel.getName());
        }
        lqw.orderByAsc(ShopMemberLevel::getGrowthPoint);
        List<ShopMemberLevel> list = iShopMemberLevelService.list(lqw);
        return getDataTable(list);
    }

    @GetMapping("/list/all")
    public AjaxResult listAll() {
        LambdaQueryWrapper<ShopMemberLevel> lqw = new LambdaQueryWrapper<>();
        lqw.orderByAsc(ShopMemberLevel::getGrowthPoint);
        return AjaxResult.success(this.iShopMemberLevelService.list(lqw));
    }

    /**
     * 导出会员等级列表
     */
    @PreAuthorize("@ss.hasPermi('shop:level:export')")
    @GetMapping("/export")
    public AjaxResult export(ShopMemberLevel shopMemberLevel) {
        LambdaQueryWrapper<ShopMemberLevel> lqw = new LambdaQueryWrapper<>(shopMemberLevel);
        List<ShopMemberLevel> list = iShopMemberLevelService.list(lqw);
        ExcelUtil<ShopMemberLevel> util = new ExcelUtil<>(ShopMemberLevel.class);
        return util.exportExcel(list, "level");
    }

    /**
     * 获取会员等级详细信息
     */
    @PreAuthorize("@ss.hasPermi('shop:level:query')")
    @GetMapping(value = "/{id}")
    public AjaxResult getInfo(@PathVariable("id") Long id) {
        return AjaxResult.success(iShopMemberLevelService.getById(id));
    }

    /**
     * 新增会员等级
     */
    @PreAuthorize("@ss.hasPermi('shop:level:add')")
    @PostMapping
    public AjaxResult add(@RequestBody ShopMemberLevel shopMemberLevel) {
        shopMemberLevel.setCreateTime(new Date());
        int status = iShopMemberLevelService.save(shopMemberLevel) ? 1 : 0;
        //更新会员等级
        asyncHandler.updateMemberLevel();
        return toAjax(status);
    }

    /**
     * 修改会员等级
     */
    @PreAuthorize("@ss.hasPermi('shop:level:edit')")
    @PutMapping
    public AjaxResult edit(@RequestBody ShopMemberLevel shopMemberLevel) {
        int status = iShopMemberLevelService.updateById(shopMemberLevel) ? 1 : 0;
        //更新会员等级
        asyncHandler.updateMemberLevel();
        return toAjax(status);
    }

    /**
     * 删除会员等级
     */
    @PreAuthorize("@ss.hasPermi('shop:level:remove')")
    @DeleteMapping("/{ids}")
    public AjaxResult remove(@PathVariable Long[] ids) {
        return toAjax(iShopMemberLevelService.removeByIds(Arrays.asList(ids)) ? 1 : 0);
    }

    /**
     * 会员等级详细
     */
//    @PreAuthorize("@ss.hasPermi('shop:level:list')" )
    @GetMapping(value = "/details/{id}")
    public AjaxResult details(@PathVariable("id") Long id) {
        return AjaxResult.success(iShopMemberLevelService.getById(id));
    }
}
