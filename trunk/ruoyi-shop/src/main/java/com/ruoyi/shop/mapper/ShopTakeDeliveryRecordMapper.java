package com.ruoyi.shop.mapper;

import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.ruoyi.model.domain.ErpTakeDeliveryRecord;
import org.apache.ibatis.annotations.Param;

import java.util.List;

/**
 * 【请填写功能名称】Mapper接口
 *
 * @author ruoyi
 * @date 2021-05-29
 */
public interface ShopTakeDeliveryRecordMapper extends BaseMapper<ErpTakeDeliveryRecord> {

    List<ErpTakeDeliveryRecord> getList(@Param("pageSize") Integer pageSize, @Param("currentPage") Integer currentPage, @Param("starTime") String starTime,
                                        @Param("endTime") String endTime, @Param("salePointId") Long salePointId);

    List<ErpTakeDeliveryRecord> getRecordList(@Param("record") ErpTakeDeliveryRecord shopTakeDeliveryRecord);

    List<ErpTakeDeliveryRecord> getRecordsList(@Param("record") ErpTakeDeliveryRecord shopTakeDeliveryRecord);

    ErpTakeDeliveryRecord getBean(@Param("id") Long id);

    int getTotalCount(@Param("starTime") String starTime, @Param("endTime") String endTime, @Param("salePointId") Long salePointId);


    List<ErpTakeDeliveryRecord> getListByOrderId(@Param("orderId") Long orderId);
}
