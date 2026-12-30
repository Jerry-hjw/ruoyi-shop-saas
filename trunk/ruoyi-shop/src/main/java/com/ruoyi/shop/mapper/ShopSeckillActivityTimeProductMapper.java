package com.ruoyi.shop.mapper;

import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.ruoyi.shop.domain.ShopSeckillActivityTimeProduct;
import com.ruoyi.shop.model.activity.ProductDetailModel;
import org.apache.ibatis.annotations.Param;

import java.util.List;
import java.util.Map;

/**
 * 秒杀活动产品Mapper接口
 *
 * @author ruoyi
 * @date 2021-03-10
 */
public interface ShopSeckillActivityTimeProductMapper extends BaseMapper<ShopSeckillActivityTimeProduct> {

    List<Map<String,Object>> selectActivityProductNoSku(@Param("activityId") Long activityId,@Param("name") String name);

    ProductDetailModel getProductDetailById(@Param("id") Long id);

    List<Map<String, Object>> getSeckillActivityTimeProductList(@Param("activityId") Long activityId,@Param("name") String name);
}
