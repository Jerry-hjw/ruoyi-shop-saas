package com.ruoyi.shop.service;

import com.baomidou.mybatisplus.extension.service.IService;
import com.ruoyi.shop.domain.ShopChangeExchange;
import com.ruoyi.shop.model.ShopChangeExchangeModel;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

/**
 * 汇率变动Service接口
 *
 * @author ruoyi
 * @date 2023-08-30
 */
public interface IShopChangeExchangeService extends IService<ShopChangeExchange> {

    @Transactional(rollbackFor = Exception.class)
    boolean saveChangeExchange(ShopChangeExchangeModel model);

    @Transactional(rollbackFor = Exception.class)
    boolean modifyChangeExchange(ShopChangeExchangeModel model);

    @Transactional(rollbackFor = Exception.class)
    boolean approvalChangeExchange(ShopChangeExchangeModel model);

    List<ShopChangeExchangeModel> getListByStatus(String platformCurrency, Integer status);

    @Transactional(rollbackFor = Exception.class)
    void updateChangeExchange(Long id, Integer code);

    ShopChangeExchangeModel getModelById(Long id);

/*    @Transactional(rollbackFor = Exception.class)
    boolean auditChangeExchange(ShopChangeExchangeModel model);*/

   /* @Transactional(rollbackFor = Exception.class)
    boolean cancelChangeExchange(ShopChangeExchangeModel model);*/
}
