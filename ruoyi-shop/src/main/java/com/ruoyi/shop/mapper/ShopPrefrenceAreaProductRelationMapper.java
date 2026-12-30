package com.ruoyi.shop.mapper;

import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.ruoyi.shop.domain.ShopPrefrenceAreaProductRelation;
import com.ruoyi.shop.model.ShopPrefrenceAreaProductRelationExample;

/**
 * 优选专区和产品关系Mapper接口
 *
 * @author ruoyi
 * @date 2020-12-22
 */
public interface ShopPrefrenceAreaProductRelationMapper extends BaseMapper<ShopPrefrenceAreaProductRelation> {

    int deleteByExample(ShopPrefrenceAreaProductRelationExample example);

}
