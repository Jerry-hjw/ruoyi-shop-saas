package com.ruoyi.erp.mapper;

import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.ruoyi.model.domain.ErpShopProductAttribute;
import org.apache.ibatis.annotations.Param;

public interface ErpShopProductAttributeMapper extends BaseMapper<ErpShopProductAttribute> {

    ErpShopProductAttribute getByNameAndType(@Param("pacId") Long pacId, @Param("name") String name, @Param("type") Integer type);

}
