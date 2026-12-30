package com.ruoyi.shop.service;

import com.baomidou.mybatisplus.extension.service.IService;
import com.ruoyi.shop.domain.ShopProductCombin;
import com.ruoyi.shop.model.CombinProductModel;
import com.ruoyi.shop.model.CombinToCombin;
import org.springframework.transaction.annotation.Isolation;
import org.springframework.transaction.annotation.Propagation;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

/**
 * 组合商品Service接口
 *
 * @author ruoyi
 * @date 2021-03-25
 */
public interface IShopProductCombinService extends IService<ShopProductCombin> {

    /**
     * 创建组合商品
     */
    @Transactional(isolation = Isolation.DEFAULT,propagation = Propagation.REQUIRED)
    boolean create(List<CombinProductModel> combinProductList,Long productId);

    /**
     * 通过套装商品Id获取其对应单品信息
     */
    List<CombinProductModel> getCombinProductModel(Long productId);

    /**
     *
     */
    List<CombinToCombin> getCombinToCombin(Long productId);

    /**
     * 通过套装商品Id获取其对应单品信息
     */
    boolean delete(Long productId);

    boolean insertCombinToCombins(List<CombinToCombin> combinToCombinList,Long productId);

    boolean deleteCombinToCombins(Long productId);

    ShopProductCombin getOneBySingleDetail(Long mainId,Long singleId,Long skuId);

}
