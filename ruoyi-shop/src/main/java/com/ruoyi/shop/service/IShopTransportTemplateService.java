package com.ruoyi.shop.service;

import com.baomidou.mybatisplus.extension.service.IService;
import com.ruoyi.shop.domain.ShopTransportTemplate;
import com.ruoyi.shop.model.ShopTemplateModel;

import java.util.Map;

/**
 * 商城运费模板Service接口
 *
 * @author ruoyi
 * @date 2021-03-19
 */
public interface IShopTransportTemplateService extends IService<ShopTransportTemplate> {

    boolean saveTemplate(Map<String,Object> data);

    ShopTemplateModel getTemplateInfo(Long id);

    boolean deleteTemplate(Long id);

    boolean updateTemplate(Map<String,Object> data);

}
