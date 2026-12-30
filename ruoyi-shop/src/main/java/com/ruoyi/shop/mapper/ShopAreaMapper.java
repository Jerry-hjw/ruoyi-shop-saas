package com.ruoyi.shop.mapper;

import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.ruoyi.shop.domain.ShopArea;
import com.ruoyi.shop.model.ShopProvinceAreaModel;

import java.util.List;

/**
 * 商城地区Mapper接口
 *
 * @author ruoyi
 * @date 2021-03-19
 */
public interface ShopAreaMapper extends BaseMapper<ShopArea> {

    List<ShopProvinceAreaModel> selectAreaLevel();

}
