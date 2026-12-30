package com.ruoyi.erp.mapper;

import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.ruoyi.model.domain.ErpStockCheck;
import com.ruoyi.erp.form.ErpStockCheckForm;
import com.ruoyi.model.CheckModel;
import com.ruoyi.model.ErpCheckDetailModel;
import com.ruoyi.model.ErpCheckRfidModel;
import com.ruoyi.model.ErpStockCheckModel;
import org.apache.ibatis.annotations.Param;

import java.math.BigDecimal;
import java.util.Date;
import java.util.List;

/**
 * 盘点单Mapper接口
 *
 * @author ruoyi
 * @date 2021-04-14
 */
public interface ErpStockCheckMapper extends BaseMapper<ErpStockCheck> {

    List<ErpStockCheckModel> selectModelList(ErpStockCheckForm queryForm);

    List<ErpStockCheck> getCheckByWarehouseId(Long id);

    List<CheckModel> selectModelListByForm(ErpStockCheckForm form);

    List<ErpCheckDetailModel> selectErpStockCheckModel(ErpStockCheckForm queryForm);

    Integer countCheckQuantity(@Param("checkId") Long checkId, @Param("checkStatus") Integer checkStatus);

    List<ErpCheckRfidModel> selectCheckRfidModelList(@Param("checkId") Long checkId, @Param("checkStatus") Integer checkStatus, @Param("updateTime") Date updateTime);

    BigDecimal getPrice(@Param("productId")Long productId,@Param("warehouseType")Integer warehouseType, @Param("skuStockId") Long skuStockId);
}
