package com.ruoyi.shop.service;

import com.baomidou.mybatisplus.extension.service.IService;
import com.ruoyi.common.core.page.TableDataInfo;
import com.ruoyi.shop.domain.ShopBrand;
import com.ruoyi.shop.domain.ShopProduct;
import com.ruoyi.shop.model.ShopProductCategoryBrandModel;
import org.springframework.data.annotation.Transient;

import java.util.List;

/**
 * 商城產品品牌Service接口
 *
 * @author ruoyi
 * @date 2020-12-11
 */
public interface IShopBrandService extends IService<ShopBrand> {

    List<ShopProductCategoryBrandModel> getProductCategoryBrandModelList(Long[] categoryIdArray);

    List<ShopProductCategoryBrandModel> getProductCategoryBrandModelList(List<Long> brandIdList, boolean isGetAllBrand);

    TableDataInfo getBrandList(String firstLetter, String name, Integer pageSize, Integer currentPage);

    List<ShopProduct> getBrandDetail(String id, Integer pageSize, Integer currentPage);

    List<ShopBrand> getBrandByProductCategoryId(Long productCategoryId);

    @Transient
    void deleteByIds(Long[] ids);

    /**
     * 修改品牌管理和品牌推荐名称
     *
     * @param shopBrand
     * @return
     */
    @Transient
    boolean updateBrandAndHomeBrand(ShopBrand shopBrand);

    ShopBrand getShopBrandById(Long id);

    ShopBrand getByName(String name);

    Long getBrandProductCountById(Long brandId);

}
