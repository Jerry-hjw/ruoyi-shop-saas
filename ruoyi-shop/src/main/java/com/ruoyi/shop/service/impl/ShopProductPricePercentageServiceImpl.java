package com.ruoyi.shop.service.impl;

import cn.hutool.core.date.DateTime;
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.ruoyi.shop.domain.ShopProductPricePercentage;
import com.ruoyi.shop.mapper.ShopProductPricePercentageMapper;
import com.ruoyi.shop.model.ShopProductPricePercentageModel;
import com.ruoyi.shop.service.ShopProductPricePercentageService;
import org.springframework.stereotype.Service;

import java.math.BigDecimal;
import java.math.RoundingMode;

/**
 * @author ligenlin
 * @create 2022-05:25-16:06
 */
@Service
public class ShopProductPricePercentageServiceImpl extends ServiceImpl<ShopProductPricePercentageMapper, ShopProductPricePercentage> implements ShopProductPricePercentageService {

    @Override
    public boolean add(ShopProductPricePercentageModel percentage) {
        ShopProductPricePercentage pricePercentage = new ShopProductPricePercentage();
        BigDecimal base100 = BigDecimal.valueOf(100L);
        pricePercentage.setOtherOriginalPricePercentage(percentage.getOtherOriginalPricePercentage().divide(base100, 2, RoundingMode.HALF_UP));
        pricePercentage.setOriginalPricePercentage(percentage.getOriginalPricePercentage().divide(base100, 2, RoundingMode.HALF_UP));
        pricePercentage.setPricePercentage(percentage.getPricePercentage().divide(base100, 2, RoundingMode.HALF_UP));
        pricePercentage.setAgentPricePercentage(percentage.getAgentPricePercentage().divide(base100, 2, RoundingMode.HALF_UP));
        pricePercentage.setSecAgentPricePercentage(percentage.getSecAgentPricePercentage().divide(base100, 2, RoundingMode.HALF_UP));
        pricePercentage.setRegionalAgentPricePercentage(percentage.getRegionalAgentPricePercentage().divide(base100, 2, RoundingMode.HALF_UP));
        pricePercentage.setProvincialAgentPricePercentage(percentage.getProvincialAgentPricePercentage().divide(base100, 2, RoundingMode.HALF_UP));
        pricePercentage.setCreateTime(new DateTime());
        pricePercentage.setExchangeFloatingRatio(percentage.getExchangeFloatingRatio().divide(base100, 2, RoundingMode.HALF_UP));
        pricePercentage.setExchangeMaxFloatingRatio(percentage.getExchangeMaxFloatingRatio().divide(base100, 2, RoundingMode.HALF_UP));
        pricePercentage.setExchangeMinProfit(percentage.getExchangeMinProfit());
        int row = baseMapper.insert(pricePercentage);
        return row > 0;
    }
}
