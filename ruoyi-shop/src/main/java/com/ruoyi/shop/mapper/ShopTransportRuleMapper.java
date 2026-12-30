package com.ruoyi.shop.mapper;

import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.ruoyi.shop.domain.ShopTransportRule;
import org.apache.ibatis.annotations.Param;

import java.math.BigDecimal;
import java.util.List;

/**
 * 商城运费规则Mapper接口
 *
 * @author ruoyi
 * @date 2021-03-19
 */
public interface ShopTransportRuleMapper extends BaseMapper<ShopTransportRule> {

    List<ShopTransportRule> getByTemId(@Param("templateId") Long templateId,@Param("name") String name,@Param("price") BigDecimal price);

    List<ShopTransportRule> getCountryByTemId(@Param("templateId") Long templateId,@Param("price") BigDecimal price);

}
