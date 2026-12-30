package com.ruoyi.erp.mapper;

import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.ruoyi.model.domain.ErpArea;
import com.ruoyi.model.AreaModel;
import org.apache.ibatis.annotations.Param;

import java.util.List;

/**
 * 商城地区Mapper接口
 *
 * @author ruoyi
 * @date 2021-04-13
 */
public interface ErpAreaMapper extends BaseMapper<ErpArea> {

    List<ErpArea> listUnuseArea(@Param("level") int level, @Param("warehouseType") int warehouseType);

    List<AreaModel> getAreaModelList();
}
