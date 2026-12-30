package com.ruoyi.shop.service.impl;

import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.ruoyi.shop.domain.ShopChangeProductPriceDetail;
import com.ruoyi.shop.mapper.ShopChangeProductPriceDetailMapper;
import com.ruoyi.shop.model.ShopProductChangePriceDetailModel;
import com.ruoyi.shop.service.IShopChangeProductPriceDetailService;
import com.ruoyi.shop.utils.CommonUtils;
import org.springframework.stereotype.Service;

/**
 * 改价单详情Service业务层处理
 *
 * @author ruoyi
 * @date 2022-02-17
 */
@Service
public class ShopChangeProductPriceDetailServiceImpl extends ServiceImpl<ShopChangeProductPriceDetailMapper, ShopChangeProductPriceDetail> implements IShopChangeProductPriceDetailService {

    @Override
    public ShopProductChangePriceDetailModel getDetailListById(Long changeProductPriceId) {
        ShopProductChangePriceDetailModel model = this.baseMapper.getDetailListById(changeProductPriceId);
        model.setWarehouseType(model.getDetailList().get(0).getWarehouseType());
        model.getDetailList().forEach(item -> item.setSkuName(CommonUtils.getSpecName(item.getSpData())));
        return model;
    }
}
