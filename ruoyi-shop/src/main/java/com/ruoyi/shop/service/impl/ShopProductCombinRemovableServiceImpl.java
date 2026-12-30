package com.ruoyi.shop.service.impl;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.ruoyi.common.constant.Constants;
import com.ruoyi.shop.domain.ShopProduct;
import com.ruoyi.shop.domain.ShopProductCombinRemovable;
import com.ruoyi.shop.mapper.ShopProductCombinRemovableMapper;
import com.ruoyi.shop.model.CombinProductModel;
import com.ruoyi.shop.model.ShopProductCombinRemovableModel;
import com.ruoyi.shop.service.IShopProductCombinRemovableService;
import com.ruoyi.system.service.ISysConfigService;
import org.apache.commons.lang3.StringUtils;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import java.util.ArrayList;
import java.util.Date;
import java.util.List;

/**
 * 组合商品Service业务层处理
 *
 * @author ruoyi
 * @date 2021-12-07
 */
@Service
public class ShopProductCombinRemovableServiceImpl extends ServiceImpl<ShopProductCombinRemovableMapper, ShopProductCombinRemovable> implements IShopProductCombinRemovableService {


    @Autowired
    private ISysConfigService sysConfigService;


    @Override
    public boolean create(List<CombinProductModel> combinProductList, Long productId) {
        List<ShopProductCombinRemovable> shopProductCombinList = new ArrayList<>();
        ShopProductCombinRemovable shopProductCombin;
        for (CombinProductModel combinProductModel : combinProductList) {
            shopProductCombin = new ShopProductCombinRemovable();
            shopProductCombin.setCreateTime(new Date());
            shopProductCombin.setDeleteStatus(0);
            shopProductCombin.setProductCombinId(combinProductModel.getId());
            shopProductCombin.setProductCombinSkuId(combinProductModel.getSkuId());
            shopProductCombin.setProductCombinStock(Integer.parseInt(combinProductModel.getCount()));
            shopProductCombin.setProductMainId(productId);
            //TODO 好像是没用的
            shopProductCombin.setProductMainStock(0);
            shopProductCombinList.add(shopProductCombin);
        }
        return this.saveBatch(shopProductCombinList);
    }

    @Override
    public ShopProductCombinRemovable getByMainProduct(Long productId) {
        LambdaQueryWrapper<ShopProductCombinRemovable> lqw = new LambdaQueryWrapper<>();
        lqw.eq(ShopProductCombinRemovable::getProductMainId, productId);
        lqw.eq(ShopProductCombinRemovable::getDeleteStatus, 0);
        return this.getOne(lqw);
    }

    @Override
    public List<CombinProductModel> getCombinProductModel(Long productId) {
        String projectName = sysConfigService.getConfigValueByConfigKey("file.server.project.name");
//        ShopProduct shopProduct = shopProductService.getById(productId);
        List<CombinProductModel> combinProductModels = baseMapper.getCombinProductModels(productId);
        for (CombinProductModel combinProductModel : combinProductModels) {
//            if(combinProductModel.getPrice() == null){
//                combinProductModel.setPrice(shopProductService.getShopSuperWarehouse(combinProductModel.getId(),shopProduct.getWarehouseType()).getPrice());
//            }
            if (StringUtils.isEmpty(combinProductModel.getPic())) {
                if (StringUtils.isNotEmpty(combinProductModel.getOldPic())) {
                    combinProductModel.setPic(combinProductModel.getOldPic().replaceAll(Constants.RESOURCE_PREFIX, projectName + Constants.RESOURCE_PREFIX));
                }
            } else {
                combinProductModel.setPic(combinProductModel.getPic().replaceAll(Constants.RESOURCE_PREFIX, projectName + Constants.RESOURCE_PREFIX));
            }
        }
        return combinProductModels;
    }

    @Override
    public List<ShopProductCombinRemovableModel> getModelListByProductCombinId(Long productCombinId) {
        return this.baseMapper.getModelListByProductCombinId(productCombinId);
    }

    @Override
    public List<ShopProduct> getShopProductCombinRemovableList(Long productCombinId) {
        return baseMapper.getShopProductCombinRemovableList(productCombinId);
    }

}
