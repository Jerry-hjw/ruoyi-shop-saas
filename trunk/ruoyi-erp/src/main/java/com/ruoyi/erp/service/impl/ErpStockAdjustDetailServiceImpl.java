package com.ruoyi.erp.service.impl;

import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.ruoyi.model.domain.ErpStockAdjustDetail;
import com.ruoyi.erp.mapper.ErpStockAdjustDetailMapper;
import com.ruoyi.model.SelectStockAdjustDetailModel;
import com.ruoyi.erp.service.IErpStockAdjustDetailService;
import lombok.RequiredArgsConstructor;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.util.List;

/**
 * 调节单详情Service业务层处理
 *
 * @author ruoyi
 * @date 2021-04-14
 */
@Service
@RequiredArgsConstructor(onConstructor_ = @Autowired)
public class ErpStockAdjustDetailServiceImpl extends ServiceImpl<ErpStockAdjustDetailMapper, ErpStockAdjustDetail> implements IErpStockAdjustDetailService {
    @Override
    public List<SelectStockAdjustDetailModel> selectErpStockAdjustList(Long id) {
        return baseMapper.selectErpStockAdjustList(id);
    }

    @Override
    public void deleteByAdjustId(Long AdjustId) {
        baseMapper.deleteByAdjustId(AdjustId);
    }

}
