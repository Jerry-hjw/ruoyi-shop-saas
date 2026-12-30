package com.ruoyi.shop.mapper;

import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.ruoyi.shop.domain.ShopPromoter;
import com.ruoyi.shop.model.ShopPromoterModel;
import org.apache.ibatis.annotations.Param;

import java.util.List;

/**
 * @author ligenlin
 * @create 2022-05:06-14:18
 */
public interface ShopPromoterMapper extends BaseMapper<ShopPromoter> {

    ShopPromoter findByPromoter(String promoter);
    ShopPromoter getValidPromoter(Long memberId);
    List<ShopPromoter> getValidPromoterList();

    List<ShopPromoterModel> findAll();
    String checkIsInDistributor(@Param("distributorId") Long distributorId,
                                @Param("code") String code);

    int insertPromoter(ShopPromoter promoter);
}
