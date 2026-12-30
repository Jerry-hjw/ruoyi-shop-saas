package com.ruoyi.shop.tools;

import com.alibaba.fastjson.JSON;
import com.ruoyi.shop.domain.ShopProductCategory;
import com.ruoyi.shop.model.ShopProductCategoryBrandModel;
import com.ruoyi.shop.service.IShopBrandService;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Component;

import java.util.ArrayList;
import java.util.List;

@Component
public class BrandTools {

    private final Logger logger = LoggerFactory.getLogger(this.getClass());

    @Autowired
    private IShopBrandService shopBrandService;

    public List<ShopProductCategoryBrandModel> productCategoryBrandModelListFinalHandle(List<ShopProductCategoryBrandModel> productCategoryBrandModelList) {
        if (productCategoryBrandModelList == null || productCategoryBrandModelList.size() < 1) {
            return this.getAllBrandListByCategoryList();
        } else {
            return productCategoryBrandModelList;
        }
    }

    public List<ShopProductCategoryBrandModel> getAllBrandListByCategoryList() {
        return this.shopBrandService.getProductCategoryBrandModelList(null, true);
    }

    public List<ShopProductCategoryBrandModel> getBrandListByCategoryList(List<ShopProductCategory> categoryList) {
        if (categoryList == null || categoryList.size() < 1) {
            return this.getAllBrandListByCategoryList();
        }
        List<List<Long>> brandIdListCollection = new ArrayList<>();
        for (ShopProductCategory category : categoryList) {
            List<Long> brandIdList = JSON.parseArray(category.getBrandIdList(), Long.class);
            if (brandIdList != null && brandIdList.size() > 0) {
                brandIdListCollection.add(brandIdList);
            }
        }
        List<Long> needBrandIdList = this.getNeedBrandIdList(brandIdListCollection);
        return this.productCategoryBrandModelListFinalHandle(this.shopBrandService.getProductCategoryBrandModelList(needBrandIdList, false));
    }

    /**
     * brand id 去重
     * @param brandIdListCollection
     * @return
     */
    private List<Long> getNeedBrandIdList(List<List<Long>> brandIdListCollection) {
        List<Long> needBrandIdList = new ArrayList<>();
        if (brandIdListCollection != null && brandIdListCollection.size() > 0) {
            for (List<Long> idList : brandIdListCollection) {
                if (idList != null && idList.size() > 0) {
                    for (Long id : idList) {
                        if (!isBrandIdExist(needBrandIdList, id)) {
                            needBrandIdList.add(id);
                        }
                    }
                }
            }
        }
        return needBrandIdList;
    }

    private boolean isBrandIdExist(List<Long> brandIdList, Long brandId) {
        boolean isExist = false;
        for (Long id : brandIdList) {
            if (id.longValue() == brandId) {
                isExist = true;
                break;
            }
        }
        return isExist;
    }

}
