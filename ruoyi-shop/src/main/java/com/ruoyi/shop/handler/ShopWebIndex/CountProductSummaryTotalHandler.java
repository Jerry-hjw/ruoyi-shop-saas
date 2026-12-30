package com.ruoyi.shop.handler.ShopWebIndex;

import com.baomidou.mybatisplus.core.conditions.query.QueryWrapper;
import com.ruoyi.shop.domain.ShopProductDetail;
import com.ruoyi.shop.mapper.ShopProductMapper;
import com.ruoyi.shop.model.WebIndexModel;
import com.ruoyi.shop.service.IShopProductDetailService;
import com.ruoyi.shop.service.IShopProductService;
import lombok.RequiredArgsConstructor;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Component;

/**
 * 统计：商品总览
 */
@RequiredArgsConstructor(onConstructor_ = @Autowired)
@Component
public class CountProductSummaryTotalHandler {

    private final static Logger LOGGER = LoggerFactory.getLogger(CountProductSummaryTotalHandler.class);

    private final IShopProductService iShopProductService;
    private final ShopProductMapper shopProductMapper;
    private final IShopProductDetailService shopProductDetailService;

    public WebIndexModel run(WebIndexModel webIndexModel) {

//        QueryWrapper<ShopProduct> lqw = new QueryWrapper<>();
        QueryWrapper<ShopProductDetail> lqw = new QueryWrapper<>();
        // 已下架商品总数
        lqw.eq("status",0);
        lqw.eq("delete_status",0);
//        Integer offShelfProduct = iShopProductService.count(lqw);
        Integer offShelfProduct = shopProductDetailService.count(lqw);
        webIndexModel.setOffShelfProduct(offShelfProduct);

        // 已上架商品总数
        lqw = new QueryWrapper<>();
        lqw.eq("status",1);
        lqw.eq("delete_status",0);
//        Integer putOnProduct = iShopProductService.count(lqw);
        Integer putOnProduct = shopProductDetailService.count(lqw);
        webIndexModel.setPutOnProduct(putOnProduct);

        // 库存紧张总数
        webIndexModel.setStockNervousProduct(this.shopProductMapper.countAllInventoryWarn());

        // 全部商品数
        lqw = new QueryWrapper<>();
        lqw.eq("delete_status",0);
        Integer allProduct = shopProductDetailService.count(lqw);
        webIndexModel.setAllProduct(allProduct);

        return webIndexModel;

    }

}
