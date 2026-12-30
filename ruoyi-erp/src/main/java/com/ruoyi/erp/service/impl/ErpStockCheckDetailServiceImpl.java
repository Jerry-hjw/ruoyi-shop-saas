package com.ruoyi.erp.service.impl;

import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.ruoyi.model.domain.ErpStockCheckDetail;
import com.ruoyi.erp.mapper.ErpStockCheckDetailMapper;
import com.ruoyi.model.CheckDetailModel;
import com.ruoyi.model.CheckModel;
import com.ruoyi.erp.service.IErpStockCheckDetailService;
import lombok.RequiredArgsConstructor;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.math.BigDecimal;
import java.util.List;

/**
 * 盘点单详情Service业务层处理
 *
 * @author ruoyi
 * @date 2021-04-14
 */
@Service
@RequiredArgsConstructor(onConstructor_ = @Autowired)
public class ErpStockCheckDetailServiceImpl extends ServiceImpl<ErpStockCheckDetailMapper, ErpStockCheckDetail> implements IErpStockCheckDetailService {
    private final ErpStockCheckDetailMapper erpStockCheckDetailMapper;

    @Override
    public List<CheckDetailModel> getCheckDetailModelByCheckId(CheckModel checkModel) {
        return erpStockCheckDetailMapper.getCheckDetailModelByCheckId(checkModel);
    }

    @Override
    public void deleteByCheckId(Long id) {
        erpStockCheckDetailMapper.deleteByCheckId(id);
    }

    @Override
    public int updateActualQuantityById(Long id, BigDecimal actualQuantity, BigDecimal differentlQuantity) {
        return baseMapper.updateActualQuantityById(id, actualQuantity, differentlQuantity);
    }

    @Override
    public List<CheckDetailModel> getCheckDetailModelByCheckIdByPage(CheckModel checkModel) {
        return baseMapper.getCheckDetailModelByCheckIdByPage(checkModel);
    }
}
