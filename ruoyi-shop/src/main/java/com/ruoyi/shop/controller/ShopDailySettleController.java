package com.ruoyi.shop.controller;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.ruoyi.common.annotation.Log;
import com.ruoyi.common.constant.Constants;
import com.ruoyi.common.core.controller.BaseController;
import com.ruoyi.common.core.domain.AjaxResult;
import com.ruoyi.common.core.page.TableDataInfo;
import com.ruoyi.common.enums.BusinessType;
import com.ruoyi.common.utils.poi.ExcelUtil;
import com.ruoyi.shop.domain.ShopDailySettle;
import com.ruoyi.shop.domain.ShopDailySettleHK;
import com.ruoyi.shop.domain.ShopDailySettleSG;
import com.ruoyi.shop.form.ShopDailySettleForm;
import com.ruoyi.shop.service.IShopDailySettleService;
import com.ruoyi.shop.tools.CopyAttrValuesTools;
import lombok.RequiredArgsConstructor;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;

import java.util.ArrayList;
import java.util.Arrays;
import java.util.List;

/**
 * 商城日结Controller
 *
 * @author haojun.wu
 * @date 2022-01-25
 */
@RequiredArgsConstructor(onConstructor_ = @Autowired)
@RestController
@RequestMapping("/shop/dailySettle")
public class ShopDailySettleController extends BaseController {

    private final IShopDailySettleService dailySettleService;



    /**
     * 查询商城日结列表
     */
    @PreAuthorize("@ss.hasPermi('shop:dailySettle:list')")
    @GetMapping("/list")
    public TableDataInfo list(ShopDailySettleForm queryForm) {
        startPage();
        List<ShopDailySettle> list = this.dailySettleService.getListByForm(queryForm);
        return getDataTable(list);
    }

    /**
     * 导出商城日结列表
     */
    @PreAuthorize("@ss.hasPermi('shop:dailySettle:export')")
    @Log(title = "商城日结", businessType = BusinessType.EXPORT)
    @GetMapping("/export")
    public AjaxResult export(ShopDailySettle shopDailySettle) {
        AjaxResult result;
        LambdaQueryWrapper<ShopDailySettle> lqw = new LambdaQueryWrapper<>(shopDailySettle);
        List<ShopDailySettle> list = this.dailySettleService.list(lqw);
        if(this.platformType.equals("CN")) {
            ExcelUtil<ShopDailySettle> util = new ExcelUtil<>(ShopDailySettle.class);
            result= util.exportExcel(list, "dailySettle");
        } else if(this.platformType.equals("HK")){
            List<ShopDailySettleHK> listHk = new ArrayList<>();
            CopyAttrValuesTools t = new CopyAttrValuesTools();
            listHk = t.listCopyPropertiesDaily(list,listHk);
            ExcelUtil<ShopDailySettleHK> util = new ExcelUtil<>(ShopDailySettleHK.class);
            result= util.exportExcel(listHk, "dailySettle");
        } else {
            List<ShopDailySettleSG> listSg = new ArrayList<>();
            CopyAttrValuesTools t = new CopyAttrValuesTools();
            listSg = t.listCopyPropertiesDailySG(list,listSg);
            ExcelUtil<ShopDailySettleSG> util = new ExcelUtil<>(ShopDailySettleSG.class);
            result= util.exportExcel(listSg, "dailySettle");
        }
        return result;
    }


    /**
     * 获取商城日结详细信息
     */
    @PreAuthorize("@ss.hasPermi('shop:dailySettle:query')")
    @GetMapping(value = "/{id}")
    public AjaxResult getInfo(@PathVariable("id") Long id) {
        return AjaxResult.success(this.dailySettleService.getById(id));
    }

    /**
     * 新增商城日结
     */
    @PreAuthorize("@ss.hasPermi('shop:dailySettle:add')")
    @Log(title = "商城日结", businessType = BusinessType.INSERT)
    @PostMapping
    public AjaxResult add(@RequestBody ShopDailySettle shopDailySettle) {
        return toAjax(this.dailySettleService.save(shopDailySettle) ? 1 : 0);
    }

    /**
     * 修改商城日结
     */
    @PreAuthorize("@ss.hasPermi('shop:dailySettle:edit')")
    @Log(title = "商城日结", businessType = BusinessType.UPDATE)
    @PutMapping
    public AjaxResult edit(@RequestBody ShopDailySettle shopDailySettle) {
        return toAjax(this.dailySettleService.updateById(shopDailySettle) ? 1 : 0);
    }

    /**
     * 删除商城日结
     */
    @PreAuthorize("@ss.hasPermi('shop:dailySettle:remove')")
    @Log(title = "商城日结", businessType = BusinessType.DELETE)
    @DeleteMapping("/{ids}")
    public AjaxResult remove(@PathVariable Long[] ids) {
        return toAjax(this.dailySettleService.removeByIds(Arrays.asList(ids)) ? 1 : 0);
    }

    /**
     * 商城日结详细
     */
    @PreAuthorize("@ss.hasPermi('shop:dailySettle:list')")
    @GetMapping(value = "/details/{id}")
    public AjaxResult details(@PathVariable("id") Long id) {
        return AjaxResult.success(this.dailySettleService.getById(id));
    }

    /**
     * 商城日结【审批】
     */
    @GetMapping("/check")
    public AjaxResult check(ShopDailySettle shopDailySettle) {
        return toAjax(this.dailySettleService.updateById(shopDailySettle) ? 1 : 0);
    }

}
