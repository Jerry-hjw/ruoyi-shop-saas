package com.ruoyi.shop.controller;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.ruoyi.common.annotation.Log;
import com.ruoyi.common.core.controller.BaseController;
import com.ruoyi.common.core.domain.AjaxResult;
import com.ruoyi.common.core.page.TableDataInfo;
import com.ruoyi.common.enums.BusinessType;
import com.ruoyi.common.utils.StringUtils;
import com.ruoyi.common.utils.poi.ExcelUtil;
import com.ruoyi.shop.domain.ShopSecondkillActivityTime;
import com.ruoyi.shop.service.IShopSecondkillActivityService;
import com.ruoyi.shop.service.IShopSecondkillActivityTimeService;
import lombok.RequiredArgsConstructor;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;

import java.util.Arrays;
import java.util.List;

/**
 * 秒殺活動時間Controller
 *
 * @author ruoyi
 * @date 2021-02-04
 */
@RequiredArgsConstructor(onConstructor_ = @Autowired)
@RestController
@RequestMapping("/shop/secondkillActivityTime" )
public class ShopSecondkillActivityTimeController extends BaseController {

    private final IShopSecondkillActivityTimeService iShopSecondkillActivityTimeService;

    private final IShopSecondkillActivityService iShopSecondkillActivityService;

    /**
     * 查询秒殺活動時間列表
     */
    @PreAuthorize("@ss.hasPermi('shop:secondkillActivityTime:list')")
    @GetMapping("/list")
    public TableDataInfo list(ShopSecondkillActivityTime shopSecondkillActivityTime)
    {
        startPage();
        LambdaQueryWrapper<ShopSecondkillActivityTime> lqw = new LambdaQueryWrapper<>();
        if (StringUtils.isNotBlank(shopSecondkillActivityTime.getName())){
            lqw.like(ShopSecondkillActivityTime::getName ,shopSecondkillActivityTime.getName());
        }
        if (shopSecondkillActivityTime.getBeginTimeStr() != null){
            lqw.eq(ShopSecondkillActivityTime::getBeginTime ,shopSecondkillActivityTime.getBeginTimeStr());
        }
        if (shopSecondkillActivityTime.getEndTimeStr() != null){
            lqw.eq(ShopSecondkillActivityTime::getEndTime ,shopSecondkillActivityTime.getEndTimeStr());
        }
        if (StringUtils.isNotBlank(shopSecondkillActivityTime.getStatus())){
            lqw.eq(ShopSecondkillActivityTime::getStatus ,shopSecondkillActivityTime.getStatus());
        }
        if (shopSecondkillActivityTime.getActivityId() != null){
            lqw.like(ShopSecondkillActivityTime::getActivityId ,shopSecondkillActivityTime.getActivityId());
        }
        List<ShopSecondkillActivityTime> list = iShopSecondkillActivityTimeService.list(lqw);
        return getDataTable(list);
    }

    /**
     * 导出秒殺活動時間列表
     */
    @PreAuthorize("@ss.hasPermi('shop:secondkillActivityTime:export')" )
    @GetMapping("/export" )
    public AjaxResult export(ShopSecondkillActivityTime shopSecondkillActivityTime) {
        LambdaQueryWrapper<ShopSecondkillActivityTime> lqw = new LambdaQueryWrapper<>(shopSecondkillActivityTime);
        List<ShopSecondkillActivityTime> list = iShopSecondkillActivityTimeService.list(lqw);
        ExcelUtil<ShopSecondkillActivityTime> util = new ExcelUtil<>(ShopSecondkillActivityTime.class);
        return util.exportExcel(list, "secondkillActivityTime" );
    }

    /**
     * 获取秒殺活動時間详细信息
     */
    @PreAuthorize("@ss.hasPermi('shop:secondkillActivityTime:query')" )
    @GetMapping(value = "/{id}" )
    public AjaxResult getInfo(@PathVariable("id" ) Long id) {
        return AjaxResult.success(iShopSecondkillActivityTimeService.getById(id));
    }

    /**
     * 新增秒殺活動時間
     */
    @PreAuthorize("@ss.hasPermi('shop:secondkillActivityTime:add')" )
    @PostMapping
    public AjaxResult add(@RequestBody ShopSecondkillActivityTime shopSecondkillActivityTime) {
        if(!iShopSecondkillActivityTimeService.checkTime(shopSecondkillActivityTime)){
            return AjaxResult.error("该活动时间不能与其他活动时间重叠");
        }
        return toAjax(iShopSecondkillActivityTimeService.insert(shopSecondkillActivityTime) ? 1 : 0);
    }

    /**
     * 修改秒殺活動時間
     */
    @PreAuthorize("@ss.hasPermi('shop:secondkillActivityTime:edit')" )
    @PutMapping
    public AjaxResult edit(@RequestBody ShopSecondkillActivityTime shopSecondkillActivityTime) {
        if(!iShopSecondkillActivityTimeService.checkTime(shopSecondkillActivityTime)){
            return AjaxResult.error("该活动时间不能与其他活动时间重叠");
        }
        return toAjax(iShopSecondkillActivityTimeService.updateById(shopSecondkillActivityTime) ? 1 : 0);
    }

    /**
     * 删除秒殺活動時間
     */
    @PreAuthorize("@ss.hasPermi('shop:secondkillActivityTime:remove')" )
    @DeleteMapping("/{ids}" )
    public AjaxResult remove(@PathVariable Long[] ids) {
        return toAjax(iShopSecondkillActivityTimeService.removeByIds(Arrays.asList(ids)) ? 1 : 0);
    }

    /**
     * 秒殺活動時間详细
     */
    @PreAuthorize("@ss.hasPermi('shop:secondkillActivityTime:list')" )
    @GetMapping(value = "/details/{id}" )
    public AjaxResult details(@PathVariable("id" ) Long id) {
        return AjaxResult.success(iShopSecondkillActivityTimeService.getById(id));
    }

    /**
     * 状态修改
     */
    @PreAuthorize("@ss.hasPermi('shop:secondkillActivityTime:edit')" )
    @PutMapping("/changeStatus")
    public AjaxResult changeStatus(@RequestBody ShopSecondkillActivityTime shopSecondkillActivityTime)
    {
        return toAjax(iShopSecondkillActivityTimeService.updateById(shopSecondkillActivityTime) ? 1 : 0);
    }
}
