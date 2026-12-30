package com.ruoyi.smc.mapper;

import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.ruoyi.shop.domain.ShopAdvertisement;
import com.ruoyi.smc.model.SmcAdvertisementModel;
import org.springframework.stereotype.Repository;

import java.util.List;

@Repository
public interface SmcAdvertisementMapper extends BaseMapper<ShopAdvertisement> {

    List<SmcAdvertisementModel> getAdvertisementList();
}
