package com.ruoyi.erp.service.impl;

import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.ruoyi.erp.mapper.ErpShopProductAttributeMapper;
import com.ruoyi.erp.service.IErpShopProductAttributeService;
import com.ruoyi.model.domain.ErpShopProductAttribute;
import org.springframework.stereotype.Service;

@Service
public class ErpShopProductAttributeServiceImpl extends ServiceImpl<ErpShopProductAttributeMapper, ErpShopProductAttribute> implements IErpShopProductAttributeService {

    @Override
    public ErpShopProductAttribute getByNameAndType(Long pacID, String name, Integer type) {
        return baseMapper.getByNameAndType(pacID, name, type);
    }
}
