package com.ruoyi.shop.service;

import com.baomidou.mybatisplus.extension.service.IService;
import com.ruoyi.shop.domain.ShopCodeOriginWinery;
import com.ruoyi.shop.model.ShopCodeOriginWineryModel;

import java.util.List;

/**
 * 生產酒莊及系列代碼Service接口
 *
 * @author ruoyi
 * @date 2021-09-27
 */
public interface IShopCodeOriginWineryService extends IService<ShopCodeOriginWinery> {

    String getCodeById(Long id);

    List<ShopCodeOriginWineryModel> getSelectList();

    Boolean ifExistsCode(ShopCodeOriginWinery shopCodeOriginWinery);

    Boolean saveShopCodeOriginWinery(ShopCodeOriginWinery shopCodeOriginWinery);

    boolean updateCodeOriginWinery(ShopCodeOriginWinery shopCodeOriginWinery);

    String generateCode();

    ShopCodeOriginWinery getByUuid(String uuid);
}
