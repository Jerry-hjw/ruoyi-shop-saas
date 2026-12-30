package com.ruoyi.shop.controller;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.ruoyi.common.annotation.Log;
import com.ruoyi.common.core.controller.BaseController;
import com.ruoyi.common.core.domain.AjaxResult;
import com.ruoyi.common.core.page.TableDataInfo;
import com.ruoyi.common.enums.BusinessType;
import com.ruoyi.shop.domain.ShopProductPricePercentage;
import com.ruoyi.shop.model.ShopProductPricePercentageModel;
import com.ruoyi.shop.service.ShopProductPricePercentageService;
import lombok.RequiredArgsConstructor;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;

import java.util.List;

/**
 * @author ligenlin
 * @create 2022-05:25-16:07
 */
@RequiredArgsConstructor(onConstructor_ =@Autowired)
@RestController
@RequestMapping("/shop/percentage")
public class ShopProductPricePercentageController extends BaseController {

    private final ShopProductPricePercentageService service;

    @GetMapping("/getOne")
    public TableDataInfo getOne() {
        LambdaQueryWrapper<ShopProductPricePercentage> lqw = new LambdaQueryWrapper<>();
        lqw.orderByDesc(ShopProductPricePercentage::getCreateTime);
        List<ShopProductPricePercentage> list = this.service.list(lqw);
        return getDataTable(list);
    }

    @PostMapping("/add")
    //@PreAuthorize("@ss.hasPermi('erp:quotation:add')")
    @Log(title = "【新增商品调价设定】", businessType = BusinessType.INSERT)
    public AjaxResult add(@RequestBody ShopProductPricePercentageModel percentage) {

        return AjaxResult.success(this.service.add(percentage));
        // boolean save = this.service.add(percentage);

    }
}