package com.ruoyi.erp.mapper;

import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.ruoyi.model.domain.ErpSyncData;
import com.ruoyi.model.ErpSyncDataModel;

import java.util.List;

/**
 * 多平台数据同步Mapper接口
 *
 * @author ruoyi
 * @date 2023-04-21
 */
public interface ErpSyncDataMapper extends BaseMapper<ErpSyncData> {

    List<ErpSyncDataModel> getErpSyncDataList(ErpSyncDataModel model);
}
