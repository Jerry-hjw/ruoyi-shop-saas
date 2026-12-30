package com.ruoyi.shop.service.impl;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.ruoyi.shop.domain.ShopCodeOriginNation;
import com.ruoyi.shop.mapper.ShopCodeOriginNationMapper;
import com.ruoyi.shop.service.IShopCodeOriginNationService;
import org.apache.commons.lang3.StringUtils;
import org.springframework.stereotype.Service;

/**
 * 【请填写功能名称】Service业务层处理
 *
 * @author ruoyi
 * @date 2021-09-27
 */
@Service
public class ShopCodeOriginNationServiceImpl extends ServiceImpl<ShopCodeOriginNationMapper, ShopCodeOriginNation> implements IShopCodeOriginNationService {

    @Override
    public String getCodeByNationName(String name) {
        if (StringUtils.isBlank(name)) {
            return "";
        }
        ShopCodeOriginNation codeOriginNation = super.getOne(new LambdaQueryWrapper<ShopCodeOriginNation>().eq(ShopCodeOriginNation::getName, name.trim()));
        if (codeOriginNation != null) {
            return codeOriginNation.getCode();
        } else {
            return "";
        }
    }

}
