package com.ruoyi.erp.service.impl;

import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.ruoyi.model.domain.ErpWarehouseSub;
import com.ruoyi.erp.mapper.ErpWarehouseSubMapper;
import com.ruoyi.model.ErpWarehouseSubModel;
import com.ruoyi.erp.service.IErpWarehouseSubService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.util.List;

/**
 * 【子仓库】Service业务层处理
 *
 * @author ruoyi
 * @date 2021-12-01
 */
@Service
public class ErpWarehouseSubServiceImpl extends ServiceImpl<ErpWarehouseSubMapper, ErpWarehouseSub> implements IErpWarehouseSubService {

    @Autowired
    private ErpWarehouseSubMapper erpWarehouseSubMapper;


    @Override
    public List<ErpWarehouseSubModel> selectModelList(ErpWarehouseSubModel erpWarehouseSubModel) {
        return erpWarehouseSubMapper.selectModelList(erpWarehouseSubModel);
    }
}
