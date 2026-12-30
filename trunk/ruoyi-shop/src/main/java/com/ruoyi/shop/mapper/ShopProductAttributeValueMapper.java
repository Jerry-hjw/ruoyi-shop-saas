package com.ruoyi.shop.mapper;

import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.ruoyi.shop.domain.ShopProductAttributeValue;
import com.ruoyi.shop.model.ShopProductAttributeValueExample;
import org.apache.ibatis.annotations.Param;

import java.util.List;

/**
 * 存储产品参数信息的Mapper接口
 *
 * @author ruoyi
 * @date 2020-12-22
 */
public interface ShopProductAttributeValueMapper extends BaseMapper<ShopProductAttributeValue> {

    int deleteByExample(ShopProductAttributeValueExample example);

    List<String> getValueListByProductAttributeId(@Param("productAttributeId") Long productAttributeId);

}
