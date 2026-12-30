package com.ruoyi.shop.controller;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.ruoyi.common.annotation.Log;
import com.ruoyi.common.core.controller.BaseController;
import com.ruoyi.common.core.domain.AjaxResult;
import com.ruoyi.common.core.page.TableDataInfo;
import com.ruoyi.common.enums.BusinessType;
import com.ruoyi.common.utils.DateUtils;
import com.ruoyi.common.utils.poi.ExcelUtil;
import com.ruoyi.shop.domain.ShopMonthlySettle;
import com.ruoyi.shop.domain.ShopMonthlySettleHK;
import com.ruoyi.shop.domain.ShopMonthlySettleSG;
import com.ruoyi.shop.form.ShopMonthlySettleForm;
import com.ruoyi.shop.service.IShopMonthlySettleService;
import com.ruoyi.shop.tools.CopyAttrValuesTools;
import lombok.RequiredArgsConstructor;
import org.apache.commons.lang3.time.DateFormatUtils;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;

import java.util.ArrayList;
import java.util.Arrays;
import java.util.List;

/**
 * 商城月结Controller
 *
 * @author haojun.wu
 * @date 2022-01-26
 */
@RequiredArgsConstructor(onConstructor_ = @Autowired)
@RestController
@RequestMapping("/shop/monthlySettle")
public class ShopMonthlySettleController extends BaseController {

    private final IShopMonthlySettleService monthlySettleService;
    /**
     * 查询商城月结列表
     */
    @PreAuthorize("@ss.hasPermi('shop:monthlySettle:list')")
    @GetMapping("/list")
    public TableDataInfo list(ShopMonthlySettleForm queryForm) {
        startPage();
        List<ShopMonthlySettle> list = this.monthlySettleService.getModelListByForm(queryForm);
        return getDataTable(list);
    }

    /**
     * 导出商城月结列表
     */
    @PreAuthorize("@ss.hasPermi('shop:monthlySettle:export')")
    @Log(title = "商城月结", businessType = BusinessType.EXPORT)
    @GetMapping("/export")
    public AjaxResult export(ShopMonthlySettle shopMonthlySettle) {
        AjaxResult result;
        LambdaQueryWrapper<ShopMonthlySettle> lqw = new LambdaQueryWrapper<>(shopMonthlySettle);
        List<ShopMonthlySettle> list = this.monthlySettleService.list(lqw);
        for(ShopMonthlySettle shopMonthlySettle1 : list){
            shopMonthlySettle1.setSettleEndTime(DateUtils.addDays(shopMonthlySettle1.getSettleEndTime(),-1));
            if (shopMonthlySettle1.getSettleBeginTime() != null) {
                String beginTime = DateFormatUtils.format(shopMonthlySettle1.getSettleBeginTime(), "yyyy-MM-dd");
                String endTime = DateFormatUtils.format(shopMonthlySettle1.getSettleEndTime().getTime(), "yyyy-MM-dd");
                shopMonthlySettle1.setSettleTimeStr(beginTime + "~" + endTime);
            }
        }
        if(this.platformType.equals("CN")) {
            ExcelUtil<ShopMonthlySettle> util = new ExcelUtil<>(ShopMonthlySettle.class);
            result= util.exportExcel(list, "monthlySettle");
        }else if(this.platformType.equals("HK")){
            List<ShopMonthlySettleHK> listHkd = new ArrayList<>();
            CopyAttrValuesTools t = new CopyAttrValuesTools();
            listHkd = t.listCopyPropertiesMonth(list,listHkd);
            ExcelUtil<ShopMonthlySettleHK> util = new ExcelUtil<>(ShopMonthlySettleHK.class);
            result= util.exportExcel(listHkd, "monthlySettle");
        } else {
            List<ShopMonthlySettleSG> listSg = new ArrayList<>();
            CopyAttrValuesTools t = new CopyAttrValuesTools();
            listSg = t.listCopyPropertiesMonthSG(list, listSg);
            ExcelUtil<ShopMonthlySettleSG> util = new ExcelUtil<>(ShopMonthlySettleSG.class);
            result= util.exportExcel(listSg, "monthlySettle");
        }
        return  result;
    }

    /**
     * 获取商城月结详细信息
     */
    @PreAuthorize("@ss.hasPermi('shop:monthlySettle:query')")
    @GetMapping(value = "/{id}")
    public AjaxResult getInfo(@PathVariable("id") Long id) {
        return AjaxResult.success(this.monthlySettleService.getById(id));
    }

    /**
     * 新增商城月结
     */
    @PreAuthorize("@ss.hasPermi('shop:monthlySettle:add')")
    @Log(title = "商城月结", businessType = BusinessType.INSERT)
    @PostMapping
    public AjaxResult add(@RequestBody ShopMonthlySettle shopMonthlySettle) {
        return toAjax(this.monthlySettleService.save(shopMonthlySettle) ? 1 : 0);
    }

    /**
     * 修改商城月结
     */
    @PreAuthorize("@ss.hasPermi('shop:monthlySettle:edit')")
    @Log(title = "商城月结", businessType = BusinessType.UPDATE)
    @PutMapping
    public AjaxResult edit(@RequestBody ShopMonthlySettle shopMonthlySettle) {
        return toAjax(this.monthlySettleService.updateById(shopMonthlySettle) ? 1 : 0);
    }

    /**
     * 删除商城月结
     */
    @PreAuthorize("@ss.hasPermi('shop:monthlySettle:remove')")
    @Log(title = "商城月结", businessType = BusinessType.DELETE)
    @DeleteMapping("/{ids}")
    public AjaxResult remove(@PathVariable Long[] ids) {
        return toAjax(this.monthlySettleService.removeByIds(Arrays.asList(ids)) ? 1 : 0);
    }

    /**
     * 商城月结详细
     */
    @PreAuthorize("@ss.hasPermi('shop:monthlySettle:list')")
    @GetMapping(value = "/details/{id}")
    public AjaxResult details(@PathVariable("id") Long id) {
        return AjaxResult.success(this.monthlySettleService.getById(id));
    }

    /**
     * 商城月结【审批】
     */
    @GetMapping("/check")
    public AjaxResult check(ShopMonthlySettle shopMonthlySettle) {
        return toAjax(this.monthlySettleService.updateById(shopMonthlySettle) ? 1 : 0);
    }

}
