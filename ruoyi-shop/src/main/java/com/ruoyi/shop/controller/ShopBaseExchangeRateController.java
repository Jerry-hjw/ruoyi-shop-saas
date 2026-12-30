package com.ruoyi.shop.controller;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.ruoyi.common.core.controller.BaseController;
import com.ruoyi.common.core.domain.AjaxResult;
import com.ruoyi.common.core.page.TableDataInfo;
import com.ruoyi.shop.domain.ShopBaseExchangeRate;
import com.ruoyi.shop.service.IShopBaseExchangeRateService;
import lombok.RequiredArgsConstructor;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;

/**
 * 基础汇率Controller
 *
 * @author ruoyi
 * @date 2023-09-06
 */
@RequiredArgsConstructor(onConstructor_ = @Autowired)
@RestController
@RequestMapping("/shop/ShopBaseExchangeRate" )
public class ShopBaseExchangeRateController extends BaseController {

    private final IShopBaseExchangeRateService iShopBaseExchangeRateService;

    @Value("${common.platformCurrency}")
    private String platformCurrency;

    /**
     * 查询基础汇率列表
     */
    @PreAuthorize("@ss.hasPermi('shop:ShopBaseExchangeRate:list')")
    @GetMapping("/list")
    public TableDataInfo list() {
        startPage();
        LambdaQueryWrapper<ShopBaseExchangeRate> lqw = new LambdaQueryWrapper<ShopBaseExchangeRate>();
        List<ShopBaseExchangeRate> list = iShopBaseExchangeRateService.list(lqw);
        return getDataTable(list);
    }

    @GetMapping("/getRate/{targetCurrency}")
    public AjaxResult getRate(@PathVariable String targetCurrency) {
        return AjaxResult.success(iShopBaseExchangeRateService.getOne(platformCurrency,targetCurrency));
    }
}
