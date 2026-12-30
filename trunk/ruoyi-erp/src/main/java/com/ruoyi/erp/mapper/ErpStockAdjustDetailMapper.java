package com.ruoyi.erp.mapper;

import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.ruoyi.model.domain.ErpStockAdjustDetail;
import com.ruoyi.model.SelectStockAdjustDetailModel;
import org.apache.ibatis.annotations.Param;

import java.util.List;

/**
 * 调节单详情Mapper接口
 *
 * @author ruoyi
 * @date 2021-04-14
 */
public interface ErpStockAdjustDetailMapper extends BaseMapper<ErpStockAdjustDetail> {

    List<SelectStockAdjustDetailModel> selectErpStockAdjustList(@Param("id") Long id);

    void deleteByAdjustId(Long id);

}
