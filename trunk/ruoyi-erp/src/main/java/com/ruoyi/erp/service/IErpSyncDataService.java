package com.ruoyi.erp.service;

import com.baomidou.mybatisplus.extension.service.IService;
import com.ruoyi.model.domain.ErpSyncData;
import com.ruoyi.model.ErpSyncDataModel;

import java.util.List;

/**
 * 多平台数据同步Service接口
 *
 * @author ruoyi
 * @date 2023-04-21
 */
public interface IErpSyncDataService extends IService<ErpSyncData> {

    void updateErpSyncData(Long id ,Integer status);


    List<ErpSyncDataModel> getErpSyncDataList(ErpSyncDataModel model);

    /**
     * 同步中心 新增多条记录到ErpSyncData表
     * @return
     */
    Boolean insertSyncDataRecode(Integer syncType , Long syncDataId ,Long ignorePlatformId);

}
