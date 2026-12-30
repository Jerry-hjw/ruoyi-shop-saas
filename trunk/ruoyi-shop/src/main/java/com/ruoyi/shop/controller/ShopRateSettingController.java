package com.ruoyi.shop.controller;

import com.ruoyi.common.core.domain.AjaxResult;
import com.ruoyi.shop.service.IShopRateSettingService;
import lombok.RequiredArgsConstructor;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;

import java.util.Map;

@RequiredArgsConstructor(onConstructor_ = @Autowired)
@RestController
@RequestMapping("/shop/rateSetting")
public class ShopRateSettingController {

    private final IShopRateSettingService iShopRateSettingService;

    @GetMapping("/list")
    public AjaxResult getRateSetting(){
       return AjaxResult.success(iShopRateSettingService.getRateSetting());
    }

    @PutMapping()
    public AjaxResult updateRateSetting(@RequestBody Map<String,Object> rateSetting){
        return AjaxResult.success(iShopRateSettingService.updateRateSetting(rateSetting) ? 1:0);
    }
}
