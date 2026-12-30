package com.ruoyi.erp.service.impl;

import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.ruoyi.model.domain.ErpWarehouseProductsAreaItem;
import com.ruoyi.erp.form.WarehouseProductAreaQueryForm;
import com.ruoyi.erp.mapper.ErpWarehouseProductsAreaItemMapper;
import com.ruoyi.erp.service.IErpWarehouseProductsAreaItemService;
import lombok.RequiredArgsConstructor;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.util.List;

/**
 * 【仓库区域】Service业务层处理
 *
 * @author ruoyi
 * @date 2022-01-18
 */
@Service
@RequiredArgsConstructor(onConstructor_ = @Autowired)
public class ErpWarehouseProductsAreaItemServiceImpl extends ServiceImpl<ErpWarehouseProductsAreaItemMapper, ErpWarehouseProductsAreaItem> implements IErpWarehouseProductsAreaItemService {

    private static final Logger log = LoggerFactory.getLogger(ErpWarehouseProductsAreaItemServiceImpl.class);

    private final ErpWarehouseProductsAreaItemMapper erpWarehouseProductsAreaItemMapper;

    @Override
    public List<ErpWarehouseProductsAreaItem> getList(WarehouseProductAreaQueryForm queryForm) {
        int offset = (queryForm.getCurrentPage() - 1) * queryForm.getPageSize();
        queryForm.setOffset(offset);
        return erpWarehouseProductsAreaItemMapper.getList(queryForm);
    }

    @Override
    public int countList(WarehouseProductAreaQueryForm queryForm) {
        return erpWarehouseProductsAreaItemMapper.countList(queryForm);
    }
}
