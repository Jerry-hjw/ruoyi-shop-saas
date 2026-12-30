package com.ruoyi.erp.mapper;

import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.ruoyi.model.domain.ErpConstituteDetail;
import com.ruoyi.model.ProductCombinDatailModel;

import java.util.List;

/**
 * 【请填写功能名称】Mapper接口
 *
 * @author ruoyi
 * @date 2021-04-28
 */
public interface ErpConstituteDetailMapper extends BaseMapper<ErpConstituteDetail> {

    List<ProductCombinDatailModel> getConstituteDetail(Long id);
}
