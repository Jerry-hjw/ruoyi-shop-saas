package com.ruoyi.smc.mapper;

import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.ruoyi.shop.domain.ShopActivity;
import com.ruoyi.smc.model.SmcActivityModel;
import com.ruoyi.smc.model.SmcHotProductModel;
import org.apache.ibatis.annotations.Param;
import org.springframework.stereotype.Repository;

import java.math.BigDecimal;
import java.util.List;

@Repository
public interface SmcActivityMapper extends BaseMapper<ShopActivity> {

    List<SmcHotProductModel> getProductList(@Param("franchiseeType") Integer franchiseeType,
                                            @Param("shareRatio") BigDecimal shareRatio,
                                            @Param("id") Long id);
    List<SmcActivityModel> getActivityList();
}
