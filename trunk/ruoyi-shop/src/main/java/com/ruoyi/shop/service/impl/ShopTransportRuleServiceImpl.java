package com.ruoyi.shop.service.impl;

import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.ruoyi.shop.domain.ShopMemberReceiveAddress;
import com.ruoyi.shop.domain.ShopTransportRule;
import com.ruoyi.shop.domain.ShopTransportTemplate;
import com.ruoyi.shop.mapper.ShopTransportRuleMapper;
import com.ruoyi.shop.service.IShopMemberReceiveAddressService;
import com.ruoyi.shop.service.IShopTransportRuleService;
import com.ruoyi.shop.service.IShopTransportTemplateService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.math.BigDecimal;
import java.util.List;

/**
 * 商城运费规则Service业务层处理
 *
 * @author ruoyi
 * @date 2021-03-19
 */
@Service
public class ShopTransportRuleServiceImpl extends ServiceImpl<ShopTransportRuleMapper, ShopTransportRule> implements IShopTransportRuleService {

    @Autowired
    private IShopTransportTemplateService shopTransportTemplateService;

    @Autowired
    private IShopMemberReceiveAddressService shopMemberReceiveAddressService;

    @Override
    public List<ShopTransportRule> getByTemId(Long templateId, String name, BigDecimal price) {
        return baseMapper.getByTemId(templateId, name, price);
    }

    @Override
    public BigDecimal getPrice(Long templateId, String name, BigDecimal price, Long addressId) {
        List<ShopTransportRule> shopTransportRuleList = this.getByTemId(templateId, name, price);
        if (shopTransportRuleList != null && shopTransportRuleList.size() > 0) {
            return shopTransportRuleList.get(0).getAmountFee();
        }
        //台湾省等地需要部分处理
        if (addressId != null) {
            ShopMemberReceiveAddress shopMemberReceiveAddress = shopMemberReceiveAddressService.getById(addressId);
            if (shopMemberReceiveAddress.getProvince().equals("台湾省")
                    || shopMemberReceiveAddress.getProvince().equals("香港特别行政区")
                    || shopMemberReceiveAddress.getProvince().equals("澳门特别行政区")) {
                shopTransportRuleList = this.getByTemId(templateId, shopMemberReceiveAddress.getProvince(), price);
                if (shopTransportRuleList != null && shopTransportRuleList.size() > 0) {
                    return shopTransportRuleList.get(0).getAmountFee();
                }
            }
        }
        shopTransportRuleList = baseMapper.getCountryByTemId(templateId, price);
        if (shopTransportRuleList != null && shopTransportRuleList.size() > 0) {
            return shopTransportRuleList.get(0).getAmountFee();
        }
        // 没找到运费规则就取运费模板中的默认运费
        if (templateId != null) {
            ShopTransportTemplate shopTransportTemplate = shopTransportTemplateService.getById(templateId);
            if (shopTransportTemplate != null) {
                return shopTransportTemplate.getDefaultFee();
            }
        }
        return new BigDecimal(6);
    }
}
