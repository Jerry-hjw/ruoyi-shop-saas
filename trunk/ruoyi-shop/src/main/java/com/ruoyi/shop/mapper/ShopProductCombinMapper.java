package com.ruoyi.shop.mapper;

import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.ruoyi.shop.domain.ShopProductCombin;
import com.ruoyi.shop.model.CombinProductModel;
import com.ruoyi.shop.model.CombinToCombin;
import org.apache.ibatis.annotations.Param;

import java.util.List;

/**
 * 组合商品Mapper接口
 *
 * @author ruoyi
 * @date 2021-03-25
 */
public interface ShopProductCombinMapper extends BaseMapper<ShopProductCombin> {

    List<CombinProductModel> getCombinProductModels(@Param("mainId") Long mainId);

    List<CombinToCombin> getCombinToCombin(@Param("mainId") Long mainId);

    Integer insertCombinToCombins(@Param("combinToCombinList") List<CombinToCombin> combinToCombinList,@Param("mainId") Long mainId);

    Integer deleteCombinToCombins(@Param("mainId") Long mainId);
}
