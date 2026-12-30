package com.ruoyi.shop.controller;

import com.ruoyi.common.core.controller.BaseController;
import com.ruoyi.common.core.domain.AjaxResult;
import com.ruoyi.common.core.page.TableDataInfo;
import com.ruoyi.shop.model.ShopTakeDeliverySalespointModel;
import com.ruoyi.shop.service.IShopTakeDeliverySalespointService;
import lombok.RequiredArgsConstructor;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@RequiredArgsConstructor(onConstructor_ = @Autowired)
@RestController
@RequestMapping("/shop/salePoint" )
public class ShopTakeDeliverySalespointController extends BaseController {
    private final IShopTakeDeliverySalespointService shopTakeDeliverySalespointService;

    @GetMapping("/list")
    public TableDataInfo list(ShopTakeDeliverySalespointModel queryModel) {

        return null;
    }

    @GetMapping("/findAll")
    public AjaxResult findAll() {
        return AjaxResult.success(shopTakeDeliverySalespointService.findAll()) ;
    }
}
