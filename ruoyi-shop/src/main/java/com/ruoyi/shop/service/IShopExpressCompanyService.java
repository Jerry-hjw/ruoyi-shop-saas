package com.ruoyi.shop.service;

import com.baomidou.mybatisplus.extension.service.IService;
import com.ruoyi.shop.domain.ShopExpressCompany;

import java.util.List;

/**
 * 快递公司Service接口
 *
 * @author ruoyi
 * @date 2021-03-30
 */
public interface IShopExpressCompanyService extends IService<ShopExpressCompany> {
    List<ShopExpressCompany> getByCompanyName(String companyName);
    
    List<ShopExpressCompany> getByCompanyShortName(String companyShortName);
}
