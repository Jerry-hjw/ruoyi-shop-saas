package com.ruoyi.shop.mapper;

import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.ruoyi.shop.domain.ShopCodeOriginWinery;
import com.ruoyi.shop.model.ShopCodeOriginWineryModel;

import java.util.List;

/**
 * 生產酒莊及系列代碼Mapper接口
 *
 * @author ruoyi
 * @date 2021-09-27
 */
public interface ShopCodeOriginWineryMapper extends BaseMapper<ShopCodeOriginWinery> {

    List<ShopCodeOriginWineryModel> getSelectList();

}
