package com.ruoyi.shop.service;

import com.baomidou.mybatisplus.extension.service.IService;
import com.ruoyi.common.core.page.TableDataInfo;
import com.ruoyi.shop.domain.ShopHomeNewProduct;
import com.ruoyi.shop.form.H5ProductQueryForm;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

/**
 * 新鲜好物Service接口
 *
 * @author ruoyi
 * @date 2021-03-02
 */
public interface IShopHomeNewProductService extends IService<ShopHomeNewProduct> {

    /**
     * 添加首页推荐
     */
    @Transactional
    int create(List<ShopHomeNewProduct> homeNewProductList);

    /**
     * 修改推荐排序
     */
    boolean updateSort(Long id, Integer sort);

    /**
     * 更新推荐状态
     */
    int updateRecommendStatus(List<Long> ids, Integer recommendStatus);

    /**
     * 根据商品id查询新品推荐
     * @param id
     * @return
     */
    List<ShopHomeNewProduct> getNewProductByProductId(Long id);

    List<ShopHomeNewProduct> getRecommendNewProduct();

    void deleteByProductId(Long id);

    TableDataInfo getRecommendList(H5ProductQueryForm queryForm);

}
