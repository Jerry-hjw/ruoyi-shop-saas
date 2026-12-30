package com.ruoyi.shop.service.impl;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.ruoyi.shop.domain.ShopChangeProductPriceHistory;
import com.ruoyi.shop.mapper.ShopChangeProductPriceHistoryMapper;
import com.ruoyi.shop.service.IShopChangeProductPriceHistoryService;
import com.ruoyi.shop.utils.CommonUtils;
import org.springframework.stereotype.Service;

import java.math.BigDecimal;
import java.util.List;

/**
 * 调价单历史Service业务层处理
 *
 * @author ruoyi
 * @date 2022-02-17
 */
@Service
public class ShopChangeProductPriceHistoryServiceImpl extends ServiceImpl<ShopChangeProductPriceHistoryMapper, ShopChangeProductPriceHistory> implements IShopChangeProductPriceHistoryService {


    @Override
    public List<ShopChangeProductPriceHistory> showShopChangeProductPriceHistory(ShopChangeProductPriceHistory shopChangeProductPriceHistory) {
        List<ShopChangeProductPriceHistory> result = baseMapper.selectShopChangeProductPriceHistory(shopChangeProductPriceHistory);
        System.out.println("==========start=============");
        for (ShopChangeProductPriceHistory History : result) {
            //System.out.println(History);
            //System.out.println(History.getWarehouseType());
            Integer wareHouseType = History.getWarehouseType();
            if (wareHouseType == 0) {
                History.setWarehouseTypeName("保税仓");
            }
            if (wareHouseType == 1) {
                History.setWarehouseTypeName("国内仓");
            }
            if (wareHouseType == 2) {
                History.setWarehouseTypeName("海外仓");
            }
            History.setProductSkuName(CommonUtils.getSpecName(History.getProductSkuName()));

            if(History.getExchangeRateBefore() != null && History.getExchangeRateAfter() != null && History.getExchangeRateBefore().compareTo(BigDecimal.ZERO) > 0){
                BigDecimal ratio = (History.getExchangeRateAfter().subtract(History.getExchangeRateBefore())).divide(History.getExchangeRateBefore(), 4, BigDecimal.ROUND_HALF_UP).multiply(BigDecimal.valueOf(100));
                History.setExchangeRateRatio(String.format("%.2f", ratio) + "%");
            } else {
                History.setExchangeRateRatio("0.00%");
            }
        }
        System.out.println("==========end=============");
        return result;
    }

    @Override
    public ShopChangeProductPriceHistory getOneNewestByProduct(Long productId, Long skuId, Integer warehouseType) {
        ShopChangeProductPriceHistory result;
        LambdaQueryWrapper<ShopChangeProductPriceHistory> queryWrapper = new LambdaQueryWrapper<>();
        queryWrapper.eq(ShopChangeProductPriceHistory::getProductId, productId);
        if (skuId != null) {
            queryWrapper.eq(ShopChangeProductPriceHistory::getSkuStockId, skuId);
        }
        queryWrapper.eq(ShopChangeProductPriceHistory::getWarehouseType, warehouseType);
        queryWrapper.orderByDesc(ShopChangeProductPriceHistory::getApproveTime);
        queryWrapper.last(" limit 1");
        List<ShopChangeProductPriceHistory> shopChangeProductPriceHistoryList = this.list(queryWrapper);
        if (shopChangeProductPriceHistoryList.size() > 0) {
            result = shopChangeProductPriceHistoryList.get(0);
        } else {
            result = null;
        }
        return result;
    }

    /**
     * 判断商品是否改动过价格,并且设置的会员价不为0
     * @param productId
     * @param skuId
     * @param warehouseType
     * @return
     */
    @Override
    public Boolean getProductChangePriceWhether(Long productId, Long skuId, Integer warehouseType) {
        LambdaQueryWrapper<ShopChangeProductPriceHistory> lqw = new LambdaQueryWrapper<>();
        lqw.eq(ShopChangeProductPriceHistory::getProductId, productId);
        lqw.eq(ShopChangeProductPriceHistory::getWarehouseType, warehouseType);
        if (skuId != null) {
            lqw.eq(ShopChangeProductPriceHistory::getSkuStockId, skuId);
        }else{
            lqw.isNull(ShopChangeProductPriceHistory::getSkuStockId);
        }
        lqw.gt(ShopChangeProductPriceHistory::getPriceAfter, BigDecimal.ZERO);

        return baseMapper.selectCount(lqw) > 0;
    }

    @Override
    public List<ShopChangeProductPriceHistory> getHistoryList(Long productID) {
        return baseMapper.getHistoryList(productID);
    }
}
