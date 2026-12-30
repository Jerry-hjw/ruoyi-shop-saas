package com.ruoyi.shop.controller;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.ruoyi.common.core.controller.BaseController;
import com.ruoyi.common.core.domain.AjaxResult;
import com.ruoyi.shop.domain.ShopTakeDeliveryOperator;
import com.ruoyi.shop.service.IShopTakeDeliveryOperatorService;
import lombok.RequiredArgsConstructor;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;

/**
 * ShopTakeDeliveryOperatorController
 *
 * @author haojun.wu
 */
@RequiredArgsConstructor(onConstructor_ = @Autowired)
@RestController
@RequestMapping("/shop/takeDeliveryOperator")
public class ShopTakeDeliveryOperatorController extends BaseController {

    private final IShopTakeDeliveryOperatorService takeDeliveryOperatorService;

    @PreAuthorize("@ss.hasPermi('shop:rate:list')")
    @GetMapping("/list")
    public AjaxResult list() {
        List<ShopTakeDeliveryOperator> list = this.takeDeliveryOperatorService.list(new LambdaQueryWrapper<ShopTakeDeliveryOperator>()
                .eq(ShopTakeDeliveryOperator::getStatus, 1));
        return AjaxResult.success(list);
    }

}
