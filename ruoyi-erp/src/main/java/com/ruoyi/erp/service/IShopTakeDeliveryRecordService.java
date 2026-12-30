package com.ruoyi.erp.service;

import com.baomidou.mybatisplus.extension.service.IService;
import com.ruoyi.model.domain.ErpTakeDeliveryRecord;
import com.ruoyi.model.ErpTakeDeliveryRecordModel;

import java.util.List;

/**
 * 【请填写功能名称】Service接口
 *
 * @author ruoyi
 * @date 2021-05-29
 */
public interface IShopTakeDeliveryRecordService extends IService<ErpTakeDeliveryRecord> {

    List<ErpTakeDeliveryRecord> getList(Integer pageSize, Integer currentPage, String starTime, String endTime, Long salepointId);

    List<ErpTakeDeliveryRecord> getRecordList(ErpTakeDeliveryRecordModel shopTakeDeliveryRecord);

    List<ErpTakeDeliveryRecord> getRecordsList(ErpTakeDeliveryRecord shopTakeDeliveryRecord);

    ErpTakeDeliveryRecord getBean(Long id);

    int getTotalCount(String starTime, String endTime, Long salepointId);

    List<ErpTakeDeliveryRecord> getNewTakeDeliveryList(List<ErpTakeDeliveryRecord> list, Integer queryType);

    List<ErpTakeDeliveryRecord> getByOrderId(Long id);
}
