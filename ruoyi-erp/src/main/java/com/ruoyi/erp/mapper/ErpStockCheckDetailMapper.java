package com.ruoyi.erp.mapper;

import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.ruoyi.model.domain.ErpStockCheckDetail;
import com.ruoyi.model.CheckDetailModel;
import com.ruoyi.model.CheckModel;
import org.apache.ibatis.annotations.Param;

import java.math.BigDecimal;
import java.util.List;

/**
 * 盘点单详情Mapper接口
 *
 * @author ruoyi
 * @date 2021-04-14
 */
public interface ErpStockCheckDetailMapper extends BaseMapper<ErpStockCheckDetail> {
    //盘点查询
    List<CheckDetailModel> getCheckDetailModelByCheckId(CheckModel checkModel);

    List<CheckDetailModel> getCheckDetailModelByCheckIdByPage(CheckModel checkModel);

    void deleteByCheckId(Long id);

    int updateActualQuantityById(@Param("id") Long id,
                                 @Param("actualQuantity") BigDecimal actualQuantity, @Param("differentlQuantity") BigDecimal differentlQuantity);

}
