package com.ruoyi.quartz.task;

import com.ruoyi.shop.domain.ShopBrand;
import com.ruoyi.shop.mapper.ShopBrandMapper;
import com.ruoyi.shop.service.IShopBrandService;
import lombok.RequiredArgsConstructor;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Component;

import java.util.ArrayList;
import java.util.List;

/**
 * 品牌商品数量定时任务
 */
@Component("ShopProductCountTask")
@RequiredArgsConstructor(onConstructor_ = @Autowired)
public class ShopProductCountTask {

    private static final Logger LOGGER = LoggerFactory.getLogger(ShopProductCountTask.class);

    private final IShopBrandService brandService;

    public void monitorShopProductCountTask() {

        LOGGER.info("====================monitorShopProductCountTask begin==========================");

        List<ShopBrand> updateList = new ArrayList<>();

        List<ShopBrand> brandList = this.brandService.list();
        for (ShopBrand brand : brandList) {
            Long brandProductQuantity = this.brandService.getBrandProductCountById(brand.getId());
            brand.setProductCount(brandProductQuantity);
            updateList.add(brand);
        }
        this.brandService.updateBatchById(updateList);

        LOGGER.info("====================monitorShopProductCountTask end==========================");
    }
}
