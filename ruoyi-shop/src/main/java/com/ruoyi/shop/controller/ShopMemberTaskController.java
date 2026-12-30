package com.ruoyi.shop.controller;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.ruoyi.common.annotation.Log;
import com.ruoyi.common.core.controller.BaseController;
import com.ruoyi.common.core.domain.AjaxResult;
import com.ruoyi.common.core.page.TableDataInfo;
import com.ruoyi.common.enums.BusinessType;
import com.ruoyi.common.utils.StringUtils;
import com.ruoyi.common.utils.poi.ExcelUtil;
import com.ruoyi.shop.domain.ShopMemberTask;
import com.ruoyi.shop.service.IShopMemberTaskService;
import lombok.RequiredArgsConstructor;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;

import java.util.Arrays;
import java.util.List;

/**
 * 会员任务Controller
 *
 * @author ruoyi
 * @date 2021-03-09
 */
@RequiredArgsConstructor(onConstructor_ = @Autowired)
@RestController
@RequestMapping("/shop/memberTask" )
public class ShopMemberTaskController extends BaseController {

    private final IShopMemberTaskService iShopMemberTaskService;

    /**
     * 查询会员任务列表
     */
    @PreAuthorize("@ss.hasPermi('shop:memberTask:list')")
    @GetMapping("/list")
    public TableDataInfo list(ShopMemberTask shopMemberTask)
    {
        startPage();
        LambdaQueryWrapper<ShopMemberTask> lqw = new LambdaQueryWrapper<>();
        if (StringUtils.isNotBlank(shopMemberTask.getName())){
            lqw.like(ShopMemberTask::getName ,shopMemberTask.getName());
        }
        if (shopMemberTask.getGrowth() != null){
            lqw.like(ShopMemberTask::getGrowth ,shopMemberTask.getGrowth());
        }
        if (shopMemberTask.getIntergration() != null){
            lqw.like(ShopMemberTask::getIntergration ,shopMemberTask.getIntergration());
        }
        if (shopMemberTask.getType() != null){
            lqw.like(ShopMemberTask::getType ,shopMemberTask.getType());
        }
        List<ShopMemberTask> list = iShopMemberTaskService.list(lqw);
        return getDataTable(list);
    }

    /**
     * 导出会员任务列表
     */
    @PreAuthorize("@ss.hasPermi('shop:memberTask:export')" )
    @Log(title = "会员任务" , businessType = BusinessType.EXPORT)
    @GetMapping("/export" )
    public AjaxResult export(ShopMemberTask shopMemberTask) {
        LambdaQueryWrapper<ShopMemberTask> lqw = new LambdaQueryWrapper<>(shopMemberTask);
        List<ShopMemberTask> list = iShopMemberTaskService.list(lqw);
        ExcelUtil<ShopMemberTask> util = new ExcelUtil<>(ShopMemberTask.class);
        return util.exportExcel(list, "memberTask" );
    }

    /**
     * 获取会员任务详细信息
     */
    @PreAuthorize("@ss.hasPermi('shop:memberTask:query')" )
    @GetMapping(value = "/{id}" )
    public AjaxResult getInfo(@PathVariable("id" ) Long id) {
        return AjaxResult.success(iShopMemberTaskService.getById(id));
    }

    /**
     * 新增会员任务
     */
    @PreAuthorize("@ss.hasPermi('shop:memberTask:add')" )
    @Log(title = "会员任务" , businessType = BusinessType.INSERT)
    @PostMapping
    public AjaxResult add(@RequestBody ShopMemberTask shopMemberTask) {
        return toAjax(iShopMemberTaskService.save(shopMemberTask) ? 1 : 0);
    }

    /**
     * 修改会员任务
     */
    @PreAuthorize("@ss.hasPermi('shop:memberTask:edit')" )
    @Log(title = "会员任务" , businessType = BusinessType.UPDATE)
    @PutMapping
    public AjaxResult edit(@RequestBody ShopMemberTask shopMemberTask) {
        return toAjax(iShopMemberTaskService.updateById(shopMemberTask) ? 1 : 0);
    }

    /**
     * 删除会员任务
     */
    @PreAuthorize("@ss.hasPermi('shop:memberTask:remove')" )
    @Log(title = "会员任务" , businessType = BusinessType.DELETE)
    @DeleteMapping("/{ids}" )
    public AjaxResult remove(@PathVariable Long[] ids) {
        return toAjax(iShopMemberTaskService.removeByIds(Arrays.asList(ids)) ? 1 : 0);
    }

    /**
     * 会员任务详细
     */
    @PreAuthorize("@ss.hasPermi('shop:memberTask:list')" )
    @GetMapping(value = "/details/{id}" )
    public AjaxResult details(@PathVariable("id" ) Long id) {
        return AjaxResult.success(iShopMemberTaskService.getById(id));
    }
}
