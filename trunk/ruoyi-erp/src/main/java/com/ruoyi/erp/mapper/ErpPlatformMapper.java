package com.ruoyi.erp.mapper;

import com.ruoyi.model.domain.ErpPlatform;
import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.ruoyi.model.PlatformListModel;
import org.apache.ibatis.annotations.Param;

import java.util.List;

/**
 * 平台Mapper接口
 *
 * @author ruoyi
 * @date 2023-04-21
 */
public interface ErpPlatformMapper extends BaseMapper<ErpPlatform> {

    List<PlatformListModel> getList(@Param("current") String current);

}
