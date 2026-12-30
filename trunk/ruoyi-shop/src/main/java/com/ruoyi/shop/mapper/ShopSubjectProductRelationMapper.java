package com.ruoyi.shop.mapper;

import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.ruoyi.shop.domain.ShopSubjectProductRelation;
import com.ruoyi.shop.model.ShopSubjectProductRelationExample;

/**
 * 专题商品关系Mapper接口
 *
 * @author ruoyi
 * @date 2020-12-22
 */
public interface ShopSubjectProductRelationMapper extends BaseMapper<ShopSubjectProductRelation> {

    int deleteByExample(ShopSubjectProductRelationExample example);

}
