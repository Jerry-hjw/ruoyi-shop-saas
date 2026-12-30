package com.ruoyi.erp.mapper;

import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.ruoyi.model.domain.ErpStockCheckDetailRfid;
import com.ruoyi.erp.form.ErpRfidForm;
import com.ruoyi.erp.form.ErpStockCheckDetailRfidForm;
import com.ruoyi.model.ErpStockCheckDetailRfidModel;
import com.ruoyi.model.ProductRfidModel;
import org.apache.ibatis.annotations.Param;

import java.util.List;

/**
 * @author haojun.wu
 */
public interface ErpStockCheckDetailRfidMapper extends BaseMapper<ErpStockCheckDetailRfid> {

    List<ErpStockCheckDetailRfidModel> selectListModelByCheckIdAndProductId(ErpStockCheckDetailRfidForm queryForm);

    List<ErpStockCheckDetailRfid> selectListByCheckIdAndRfidList(@Param("checkId") Long checkId, @Param("rfidList") List<String> rfidList, @Param("checkStatus") Integer checkStatus);

    List<ProductRfidModel> selectProductRfidModelList(ErpRfidForm rfidForm);

    List<ErpStockCheckDetailRfid> selectRfidListByCheckId(@Param("checkId") Long checkId);

    List<ErpStockCheckDetailRfidModel> selectCheckedListByCheckId(@Param("checkId") Long checkId);

    List<String> selectNotCheckRfidListByCheckId(@Param("checkId") Long checkId);

}
