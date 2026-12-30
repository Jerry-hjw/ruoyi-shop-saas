package com.ruoyi.shop.mapper;

import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.ruoyi.shop.domain.ShopHomeBrand;
import org.apache.ibatis.annotations.Param;

import java.util.List;

/**
 * 首页推荐品牌Mapper接口
 *
 * @author ruoyi
 * @date 2020-12-30
 */
public interface ShopHomeBrandMapper extends BaseMapper<ShopHomeBrand> {
    List<Long> getHomeByBrandId();

    void deleteByBrandId(@Param("brandId") Long id);

    List<ShopHomeBrand> getHomeBrandBybrandId(@Param("brandId") Long id);
}
