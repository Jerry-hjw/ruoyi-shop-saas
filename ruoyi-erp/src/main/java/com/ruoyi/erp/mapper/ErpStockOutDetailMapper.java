package com.ruoyi.erp.mapper;

import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.ruoyi.model.domain.ErpStockOutDetail;
import com.ruoyi.model.StockOutDetailModel;
import org.apache.ibatis.annotations.Param;

import java.util.List;

/**
 * 【请填写功能名称】Mapper接口
 *
 * @author ruoyi
 * @date 2021-04-20
 */
public interface ErpStockOutDetailMapper extends BaseMapper<ErpStockOutDetail> {

    List<StockOutDetailModel> getStockOutDetailByStockOutId(Long stockOutId);

    void deleteByStockOutId(@Param("stockOutId") Long stockOutId);

    List<StockOutDetailModel> getDetail(@Param("id") Long id);

    void deleteById(@Param("id") Long Id);

    List<StockOutDetailModel> getOvStockOutDetailByStockOutId(Long stockOutId);
}
