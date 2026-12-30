package com.ruoyi.shop.service.impl;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.ruoyi.common.constant.Constants;
import com.ruoyi.shop.domain.ShopProduct;
import com.ruoyi.shop.domain.ShopProductCombin;
import com.ruoyi.shop.mapper.ShopProductCombinMapper;
import com.ruoyi.shop.model.CombinProductModel;
import com.ruoyi.shop.model.CombinToCombin;
import com.ruoyi.shop.service.IShopProductCombinService;
import com.ruoyi.shop.service.IShopProductService;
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
 * @date 2021-03-25
 */
@Service
public class ShopProductCombinServiceImpl extends ServiceImpl<ShopProductCombinMapper, ShopProductCombin> implements IShopProductCombinService {
    @Autowired
    private ISysConfigService sysConfigService;

    @Autowired
    private IShopProductService shopProductService;

    @Override
    public boolean create(List<CombinProductModel> combinProductList, Long productId) {
        List<ShopProductCombin> shopProductCombinList = new ArrayList<>();
        ShopProductCombin shopProductCombin;
        for (CombinProductModel combinProductModel : combinProductList) {
            shopProductCombin = new ShopProductCombin();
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
    public List<CombinProductModel> getCombinProductModel(Long productId) {
        String projectName = sysConfigService.getConfigValueByConfigKey("file.server.project.name");
        ShopProduct shopProduct = shopProductService.getById(productId);
        List<CombinProductModel> combinProductModels = baseMapper.getCombinProductModels(productId);
        for (CombinProductModel combinProductModel : combinProductModels) {
            if (combinProductModel.getPrice() == null) {
                combinProductModel.setPrice(shopProductService.getShopSuperWarehouse(combinProductModel.getId(), shopProduct.getWarehouseType()).getPrice());
            }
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
    public List<CombinToCombin> getCombinToCombin(Long productId) {
        return baseMapper.getCombinToCombin(productId);
    }

    @Override
    public boolean delete(Long productId) {
        return this.remove(new LambdaQueryWrapper<ShopProductCombin>().eq(ShopProductCombin::getProductMainId, productId));
    }

    @Override
    public boolean insertCombinToCombins(List<CombinToCombin> combinToCombinList, Long productId) {
        return baseMapper.insertCombinToCombins(combinToCombinList, productId) > 0;
    }

    @Override
    public boolean deleteCombinToCombins(Long productId) {
        return baseMapper.deleteCombinToCombins(productId) > 0;
    }

    @Override
    public ShopProductCombin getOneBySingleDetail(Long mainId, Long singleId, Long skuId) {
        LambdaQueryWrapper<ShopProductCombin> queryWrapper = new LambdaQueryWrapper<>();
        queryWrapper.eq(ShopProductCombin::getProductMainId, mainId);
        queryWrapper.eq(ShopProductCombin::getProductCombinId, singleId);
        if (skuId != null) {
            queryWrapper.eq(ShopProductCombin::getProductCombinSkuId, skuId);
        }
        return this.getOne(queryWrapper);
    }
}
