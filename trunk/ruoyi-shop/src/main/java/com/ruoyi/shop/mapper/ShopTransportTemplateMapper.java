package com.ruoyi.shop.mapper;

import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.ruoyi.shop.domain.ShopTransportTemplate;
import com.ruoyi.shop.model.ShopTemplateModel;
import org.apache.ibatis.annotations.Param;

import java.util.List;

/**
 * 商城运费模板Mapper接口
 *
 * @author ruoyi
 * @date 2021-03-19
 */
public interface ShopTransportTemplateMapper extends BaseMapper<ShopTransportTemplate> {

    List<ShopTemplateModel> getShopTemplateModel( ShopTransportTemplate shopTransportTemplate);

    void deleteShopTransportRuleArea(@Param("transportRuleId") List<Long> transportRuleId);

}
