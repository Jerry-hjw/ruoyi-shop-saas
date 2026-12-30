package com.ruoyi.shop.service;

import com.baomidou.mybatisplus.extension.service.IService;
import com.ruoyi.shop.domain.ShopPortionReturnProductRfid;

import java.util.List;

/**
 * 退货商品Service接口
 *
 * @author ruoyi
 * @date 2021-09-23
 */
public interface IShopPortionReturnProductRfidService extends IService<ShopPortionReturnProductRfid> {

    boolean saveByRfid(Long portionReturnProductId,String rfid);

    List<String> getByReturnProductId(Long returnProductId);

}
