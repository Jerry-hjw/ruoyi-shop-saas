package com.ruoyi.erp.service.impl;

import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.ruoyi.model.domain.ErpStockOutDetail;
import com.ruoyi.erp.mapper.ErpStockOutDetailMapper;
import com.ruoyi.model.StockOutDetailModel;
import com.ruoyi.erp.service.IErpStockOutDetailService;
import lombok.RequiredArgsConstructor;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.util.List;


/**
 * 【请填写功能名称】Service业务层处理
 *
 * @author ruoyi
 * @date 2021-04-20
 */
@Service
@RequiredArgsConstructor(onConstructor_ = @Autowired)
public class ErpStockOutDetailServiceImpl extends ServiceImpl<ErpStockOutDetailMapper, ErpStockOutDetail> implements IErpStockOutDetailService {

    private final ErpStockOutDetailMapper erpStockOutDetailMapper;

    @Override
    public List<StockOutDetailModel> getStockOutDetailByStockOutId(Long stockOutId) {
        return erpStockOutDetailMapper.getStockOutDetailByStockOutId(stockOutId);
    }

    @Override
    public void deleteByStockInId(Long stockOutId) {
        erpStockOutDetailMapper.deleteByStockOutId(stockOutId);
    }

    @Override
    public void deleteById(Long Id) {
        erpStockOutDetailMapper.deleteById(Id);
    }
}
