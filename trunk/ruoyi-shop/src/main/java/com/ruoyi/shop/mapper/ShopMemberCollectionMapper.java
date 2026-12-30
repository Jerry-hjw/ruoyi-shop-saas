package com.ruoyi.shop.mapper;

import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.ruoyi.shop.domain.ShopMemberCollection;
import com.ruoyi.shop.model.ShopMemberCollectionModel;
import org.apache.ibatis.annotations.Param;

import java.util.List;

/**
 * 商品收藏Mapper接口
 *
 * @author ruoyi
 * @date 2021-03-17
 */
public interface ShopMemberCollectionMapper extends BaseMapper<ShopMemberCollection> {

    List<ShopMemberCollectionModel> selectCollectionModelList(@Param("memberId") Long memberId, @Param("type") Integer type);

    Integer countMemberAllCollection(@Param("memberId") Long memberId);

}
