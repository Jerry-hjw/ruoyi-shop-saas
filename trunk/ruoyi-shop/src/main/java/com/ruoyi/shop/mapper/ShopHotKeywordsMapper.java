package com.ruoyi.shop.mapper;

import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.ruoyi.shop.domain.ShopHotKeywords;
import org.apache.ibatis.annotations.Param;

import java.util.List;

/**
 * 商品搜索关键字Mapper接口
 *
 * @author ruoyi
 * @date 2021-05-08
 */
public interface ShopHotKeywordsMapper extends BaseMapper<ShopHotKeywords> {

    List<String> getKeywords(@Param("num") Integer num,@Param("orderByName") String orderByName);

}
