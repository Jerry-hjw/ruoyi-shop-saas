package com.ruoyi.shop.mapper;

import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.ruoyi.shop.domain.ShopActivityProduct;
import com.ruoyi.shop.model.activity.ProductDetailModel;
import org.apache.ibatis.annotations.MapKey;
import org.apache.ibatis.annotations.Param;

import java.util.List;
import java.util.Map;

/**
 * 秒杀活动产品Mapper接口
 *
 * @author ruoyi
 * @date 2021-03-10
 */
public interface ShopActivityProductMapper extends BaseMapper<ShopActivityProduct> {

    @MapKey("name")
    List<Map<String,Object>> selectActivityProduct(@Param("activityId") Long activityId);

   @MapKey("name")
   List<Map<String,Object>> selectActivityProductNoSku(@Param("activityId") Long activityId, @Param("name") String name);


    ProductDetailModel getProductDetailById(@Param("id") Long id);

}
