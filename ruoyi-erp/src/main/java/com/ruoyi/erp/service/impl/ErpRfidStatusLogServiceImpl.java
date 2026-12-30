package com.ruoyi.erp.service.impl;

import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.ruoyi.model.domain.ErpRfidStatusLog;
import com.ruoyi.erp.mapper.ErpRfidStatusLogMapper;
import com.ruoyi.model.ShopProductErpModel;
import com.ruoyi.erp.service.IErpRfidStatusLogService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.util.Date;

/**
 * erpRfidStatusLogService业务层处理
 *
 * @author ruoyi
 * @date 2021-10-28
 */
@Service
public class ErpRfidStatusLogServiceImpl extends ServiceImpl<ErpRfidStatusLogMapper, ErpRfidStatusLog> implements IErpRfidStatusLogService {

    @Autowired
    private ErpRfidStatusLogMapper erpRfidStatusLogMapper;

    @Override
    public ShopProductErpModel getProductById(Long id) {
        return erpRfidStatusLogMapper.getProductById(id);
    }

    @Override
    public void updateShopProductTime(Long productId, Date updateTime) {
        erpRfidStatusLogMapper.updateShopProductTime(productId, updateTime);
    }
}
