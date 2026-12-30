package com.ruoyi.shop.service;

import com.baomidou.mybatisplus.extension.service.IService;
import com.ruoyi.shop.domain.ShopProduct;
import com.ruoyi.shop.domain.ShopProductAssociation;

import java.util.List;

/**
 * 商品与商品关联表Service接口
 *
 * @author ruoyi
 * @date 2022-02-10
 */
public interface IShopProductAssociationService extends IService<ShopProductAssociation> {

    List<ShopProduct> getProductByMainId(Long productId,Integer warehouseType);

    /**
     * 通过主商品id和仓库类型删除关联商品
     * @param productId
     * @param warehouseType
     * @return
     */
    boolean deleteByMainId(Long productId,Integer warehouseType);

}
