package com.ruoyi.shop.service;

import com.baomidou.mybatisplus.extension.service.IService;
import com.ruoyi.shop.domain.ShopCodeOriginNation;

/**
 * 【请填写功能名称】Service接口
 *
 * @author ruoyi
 * @date 2021-09-27
 */
public interface IShopCodeOriginNationService extends IService<ShopCodeOriginNation> {

    String getCodeByNationName(String name);

}
