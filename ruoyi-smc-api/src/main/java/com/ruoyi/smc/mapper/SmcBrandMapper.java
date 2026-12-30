package com.ruoyi.smc.mapper;

import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.ruoyi.shop.domain.ShopBrand;
import com.ruoyi.smc.model.SmcBrandListModel;
import org.springframework.stereotype.Repository;

import java.util.List;

@Repository
public interface SmcBrandMapper extends BaseMapper<ShopBrand> {

    List<SmcBrandListModel> getBrands();
}
