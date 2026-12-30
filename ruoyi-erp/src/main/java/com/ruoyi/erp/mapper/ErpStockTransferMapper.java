package com.ruoyi.erp.mapper;

import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.ruoyi.model.domain.ErpStockTransfer;
import com.ruoyi.erp.form.ErpStockTransferFrom;
import com.ruoyi.model.StockTransferPosModel;
import com.ruoyi.model.StockTransferProductModel;
import org.apache.ibatis.annotations.Param;

import java.util.List;

/**
 * 调拨单Mapper接口
 *
 * @author ruoyi
 * @date 2021-04-14
 */
public interface ErpStockTransferMapper extends BaseMapper<ErpStockTransfer> {

    List<StockTransferPosModel> getList(@Param("query") ErpStockTransferFrom queryForm);

    StockTransferPosModel getTransferModel(@Param("id") Long id);

    List<StockTransferProductModel> getTransferProductList(@Param("id") Long id);
}
