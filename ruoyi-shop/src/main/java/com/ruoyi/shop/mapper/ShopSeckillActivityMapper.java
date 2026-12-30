package com.ruoyi.shop.mapper;

import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.ruoyi.shop.domain.ShopSeckillActivity;
import org.apache.ibatis.annotations.Param;

import java.util.List;

/**
 * seckillActivityMapper接口
 *
 * @author ruoyi
 * @date 2020-12-14
 */
public interface ShopSeckillActivityMapper extends BaseMapper<ShopSeckillActivity> {

    List<ShopSeckillActivity> getCurrentList(@Param("pageSize") Integer pageSize,@Param("currentPage") Integer currentPage);

}
