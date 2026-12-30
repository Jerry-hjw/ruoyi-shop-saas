package com.ruoyi.erp.service.impl;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.ruoyi.model.B2bOrderDetailModel;
import com.ruoyi.model.B2bOrderDetailRfidModel;
import com.ruoyi.model.B2bOrderModel;
import com.ruoyi.model.InnerSaleProductModel;
import com.ruoyi.model.domain.ErpB2bOrderDetail;
import com.ruoyi.erp.mapper.ErpB2bOrderDetailMapper;
import com.ruoyi.erp.service.IErpB2bOrderDetailService;
import org.springframework.stereotype.Service;

import java.util.List;

/**
 * 【内部销售单详情】Service业务层处理
 *
 * @author ruoyi
 * @date 2021-09-22
 */
@Service
public class ErpB2bOrderDetailServiceImpl extends ServiceImpl<ErpB2bOrderDetailMapper, ErpB2bOrderDetail> implements IErpB2bOrderDetailService {

    @Override
    public List<B2bOrderDetailModel> getErpB2bOrderDetail(Long id) {
        return baseMapper.getErpB2bOrderDetail(id);
    }

    @Override
    public List<B2bOrderDetailRfidModel> getDetailRfidListByErpB2bOrderId(Long id) {
        return baseMapper.getDetailRfidListByErpB2bOrderId(id);
    }

    @Override
    public List<ErpB2bOrderDetail> getListById(Long orderId) {
        LambdaQueryWrapper<ErpB2bOrderDetail> lqw = new LambdaQueryWrapper<>();
        lqw.eq(ErpB2bOrderDetail::getB2bOrderId, orderId);
        return list(lqw);
    }

}
