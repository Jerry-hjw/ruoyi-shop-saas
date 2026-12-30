package com.ruoyi.shop.service;

import com.baomidou.mybatisplus.extension.service.IService;
import com.ruoyi.shop.domain.ShopProduct;
import com.ruoyi.shop.domain.ShopProductCombinRemovable;
import com.ruoyi.shop.model.CombinProductModel;
import com.ruoyi.shop.model.ShopProductCombinRemovableModel;
import org.springframework.transaction.annotation.Isolation;
import org.springframework.transaction.annotation.Propagation;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

/**
 * 组合商品Service接口
 *
 * @author ruoyi
 * @date 2021-12-07
 */
public interface IShopProductCombinRemovableService extends IService<ShopProductCombinRemovable> {

    /**
     * 创建组合商品
     */
    @Transactional(isolation = Isolation.DEFAULT,propagation = Propagation.REQUIRED)
    boolean create(List<CombinProductModel> combinProductList, Long productId);

    ShopProductCombinRemovable getByMainProduct(Long productId);

    /**
     * 通过套装商品Id获取其对应单品信息
     */
    List<CombinProductModel> getCombinProductModel(Long productId);

    List<ShopProductCombinRemovableModel> getModelListByProductCombinId(Long productCombinId);

    List<ShopProduct> getShopProductCombinRemovableList(Long productCombinId);

}
