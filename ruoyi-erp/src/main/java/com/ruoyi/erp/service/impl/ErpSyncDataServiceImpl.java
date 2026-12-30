package com.ruoyi.erp.service.impl;

import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.ruoyi.common.constant.Constants;
import com.ruoyi.erp.common.enums.ErpSyncDataStatusEnums;
import com.ruoyi.model.domain.ErpPlatform;
import com.ruoyi.model.domain.ErpSyncData;
import com.ruoyi.erp.mapper.ErpSyncDataMapper;
import com.ruoyi.model.ErpSyncDataModel;
import com.ruoyi.erp.service.IErpPlatformService;
import com.ruoyi.erp.service.IErpSyncDataService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.ArrayList;
import java.util.Date;
import java.util.List;

/**
 * 多平台数据同步Service业务层处理
 *
 * @author ruoyi
 * @date 2023-04-21
 */
@Service
public class ErpSyncDataServiceImpl extends ServiceImpl<ErpSyncDataMapper, ErpSyncData> implements IErpSyncDataService {

    @Autowired
    private IErpPlatformService platformService;

    @Override
    @Transactional(rollbackFor = Exception.class)
    public void updateErpSyncData(Long id, Integer status) {
        this.lambdaUpdate()
                .eq(ErpSyncData::getId, id)
                .set(ErpSyncData::getStatus, status)
                .set(ErpSyncData::getSyncTime, new Date())
                .update();
    }

    @Override
    public List<ErpSyncDataModel> getErpSyncDataList(ErpSyncDataModel model) {
        return baseMapper.getErpSyncDataList(model);
    }

    /**
     * 中心平台保存多条记录
     * @param syncType  业务类型
     * @param syncDataId 业务id
     * @param ignorePlatformId 忽略同步平台id
     * @return
     */
    @Override
    @Transactional(rollbackFor = Exception.class)
    public Boolean insertSyncDataRecode(Integer syncType, Long syncDataId, Long ignorePlatformId) {
        //当前为中心，新增多条记录
        List<ErpPlatform> list = platformService.lambdaQuery()
                .ne(ErpPlatform::getId, ignorePlatformId)
                .ne(ErpPlatform::getAbbreviation, Constants.CENTER_ABBREVIATION)
                .list();
        List<ErpSyncData> batchList = new ArrayList<>();
        ErpSyncData erpSyncData ;
        for (ErpPlatform erpPlatform : list) {
            erpSyncData = new ErpSyncData();
            erpSyncData.setChangeTime(new Date());
            erpSyncData.setSyncType(syncType);
            erpSyncData.setPlatformId(erpPlatform.getId());
            erpSyncData.setStatus(ErpSyncDataStatusEnums.NOT_SYNC.getCode());
            erpSyncData.setSyncDataId(syncDataId);
            batchList.add(erpSyncData);
        }
        return this.saveBatch(batchList);
    }

}
