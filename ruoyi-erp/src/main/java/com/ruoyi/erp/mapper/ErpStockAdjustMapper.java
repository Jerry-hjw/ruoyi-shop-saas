package com.ruoyi.erp.mapper;

import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.ruoyi.model.domain.ErpStockAdjust;
import com.ruoyi.erp.form.ErpStockAdjustForm;
import com.ruoyi.model.SelectStockAdjustModel;
import com.ruoyi.model.StockAdjustModel;
import org.apache.ibatis.annotations.Param;

import java.util.List;

/**
 * 调节单Mapper接口
 *
 * @author ruoyi
 * @date 2021-04-14
 */
public interface ErpStockAdjustMapper extends BaseMapper<ErpStockAdjust> {

    List<SelectStockAdjustModel> selectErpStockAdjustList(ErpStockAdjust erpStockAdjust);

    List<StockAdjustModel> selectErpStockAdjustModelList(ErpStockAdjustForm queryForm);

    StockAdjustModel selectErpStockAdjustModel(@Param("adjustId") Long adjustId, @Param("warehouseId") Long warehouseId);

}
