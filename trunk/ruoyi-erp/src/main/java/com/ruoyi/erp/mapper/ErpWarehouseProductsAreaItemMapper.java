package com.ruoyi.erp.mapper;

import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.ruoyi.model.domain.ErpWarehouseProductsAreaItem;
import com.ruoyi.erp.form.WarehouseProductAreaQueryForm;
import org.apache.ibatis.annotations.Param;

import java.util.List;

/**
 * 【仓库区域】Mapper接口
 *
 * @author ruoyi
 * @date 2022-01-18
 */
public interface ErpWarehouseProductsAreaItemMapper extends BaseMapper<ErpWarehouseProductsAreaItem> {

    List<ErpWarehouseProductsAreaItem> getList(@Param("query") WarehouseProductAreaQueryForm queryForm);

    int countList(@Param("query") WarehouseProductAreaQueryForm queryForm);
}
