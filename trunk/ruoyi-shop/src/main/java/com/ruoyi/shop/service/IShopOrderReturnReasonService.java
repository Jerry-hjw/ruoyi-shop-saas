package com.ruoyi.shop.service;

import com.baomidou.mybatisplus.extension.service.IService;
import com.ruoyi.shop.domain.ShopOrderReturnReason;

/**
 * 退货原因Service接口
 *
 * @author ruoyi
 * @date 2021-02-22
 */
public interface IShopOrderReturnReasonService extends IService<ShopOrderReturnReason> {

    //检查是否已存在该退货类型
    boolean checkName(String name);

}
