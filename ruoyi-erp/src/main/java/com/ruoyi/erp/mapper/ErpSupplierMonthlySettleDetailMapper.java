package com.ruoyi.erp.mapper;

import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.ruoyi.model.domain.ErpSupplierMonthlySettleDetail;
import com.ruoyi.model.ErpSupplierMonthlySettleDetailModel;
import org.apache.ibatis.annotations.Param;

import java.util.List;

/**
 * 【请填写功能名称】Mapper接口
 *
 * @author ruoyi
 * @date 2021-10-22
 */
public interface ErpSupplierMonthlySettleDetailMapper extends BaseMapper<ErpSupplierMonthlySettleDetail> {

    List<ErpSupplierMonthlySettleDetailModel> selectModelList(@Param("settleId") Long settleId, @Param("settleMonth") Integer settleMonth);

}
