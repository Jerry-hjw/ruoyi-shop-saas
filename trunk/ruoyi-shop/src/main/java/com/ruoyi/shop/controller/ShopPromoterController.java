package com.ruoyi.shop.controller;

import com.ruoyi.common.core.controller.BaseController;
import com.ruoyi.common.core.page.TableDataInfo;
import com.ruoyi.shop.model.ShopPromoterModel;
import com.ruoyi.shop.service.IShopPromoterService;
import lombok.RequiredArgsConstructor;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;

@RequiredArgsConstructor(onConstructor_ = @Autowired)
@RestController
@RequestMapping("/shop/shopPromoter" )
public class ShopPromoterController extends BaseController {

    private final IShopPromoterService iShopPromoterService;

    @GetMapping("/findAll")
    public TableDataInfo findAll() {
        List<ShopPromoterModel> list = iShopPromoterService.findAll();
        return getDataTable(list);
    }
}
