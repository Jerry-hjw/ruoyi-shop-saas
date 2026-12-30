package com.ruoyi.erp.service;

import com.baomidou.mybatisplus.extension.service.IService;
import com.ruoyi.model.domain.ErpRfidStatusLog;
import com.ruoyi.model.ShopProductErpModel;

import java.util.Date;

/**
 * erpRfidStatusLogService接口
 *
 * @author ruoyi
 * @date 2021-10-28
 */
public interface IErpRfidStatusLogService extends IService<ErpRfidStatusLog> {

    ShopProductErpModel getProductById(Long id);

    void updateShopProductTime(Long productId, Date updateTime);

}
