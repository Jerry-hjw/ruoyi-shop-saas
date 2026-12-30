package com.ruoyi.erp.mapper;

import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.ruoyi.model.domain.ErpStockInDetail;
import com.ruoyi.model.StockInDetailModel;
import org.apache.ibatis.annotations.Param;

import java.util.List;

/**
 * 【请填写功能名称】Mapper接口
 *
 * @author ruoyi
 * @date 2021-04-09
 */
public interface ErpStockInDetailMapper extends BaseMapper<ErpStockInDetail> {

    List<ErpStockInDetail> getStockInDetailByStockInId(@Param("stockInId") Long stockInId);

    List<StockInDetailModel> getDetailInfoByStockInId(@Param("stockInId") Long stockInId);


    void deleteByStockInId(Long stockInId);

    int checkProductExistInStockIn(@Param("productId") Long productId);

    Integer getWarehouseProductCount(@Param("id") Long id, @Param("printStatus") Integer printStatus);
}
