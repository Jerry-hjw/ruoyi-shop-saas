package com.ruoyi.shop.service.impl;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.ruoyi.common.utils.StringUtils;
import com.ruoyi.erp.common.enums.StockInStatusEnum;
import com.ruoyi.model.domain.ErpStockIn;
import com.ruoyi.model.domain.ErpTakeDeliveryRecord;
import com.ruoyi.model.ErpTakeDeliveryRecordModel;
import com.ruoyi.erp.service.IErpStockInService;
import com.ruoyi.erp.service.IShopTakeDeliveryRecordService;
import com.ruoyi.shop.mapper.ShopTakeDeliveryRecordMapper;
import lombok.RequiredArgsConstructor;
import org.apache.commons.lang3.time.DateUtils;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.util.ArrayList;
import java.util.Calendar;
import java.util.List;

/**
 * 【请填写功能名称】Service业务层处理
 *
 * @author ruoyi
 * @date 2021-05-29
 */
@RequiredArgsConstructor(onConstructor_ = @Autowired)
@Service
public class ShopTakeDeliveryRecordServiceImpl extends ServiceImpl<ShopTakeDeliveryRecordMapper, ErpTakeDeliveryRecord> implements IShopTakeDeliveryRecordService {

    private final ShopTakeDeliveryRecordMapper shopTakeDeliveryRecordMapper;
    private final IErpStockInService erpStockInService;

    @Override
    public List<ErpTakeDeliveryRecord> getList(Integer pageSize, Integer currentPage, String starTime, String endTime, Long salepointId) {
        int pageSizeInit = 8;
        int currentPageInit = 0;
        if (pageSize != null) {
            pageSizeInit = pageSize;
        }
        if (currentPage != null) {
            currentPageInit = (currentPage - 1) * pageSizeInit;
        }
        if (StringUtils.isNotEmpty(endTime)) {
            endTime = endTime + " 23:59:59";
        }
        return shopTakeDeliveryRecordMapper.getList(pageSizeInit, currentPageInit, starTime, endTime, salepointId);
    }

    @Override
    public List<ErpTakeDeliveryRecord> getRecordList(ErpTakeDeliveryRecordModel shopTakeDeliveryRecord) {
        if (shopTakeDeliveryRecord.getBeginTime() != null) { // 時間開始
            shopTakeDeliveryRecord.setBeginTime(DateUtils.truncate(shopTakeDeliveryRecord.getBeginTime(), Calendar.DATE));
        }
        if (shopTakeDeliveryRecord.getEndTime() != null) { // 時間結束
            shopTakeDeliveryRecord.setEndTime(DateUtils.ceiling(shopTakeDeliveryRecord.getEndTime(), Calendar.DATE));
        }
        return shopTakeDeliveryRecordMapper.getRecordList(shopTakeDeliveryRecord);
    }

    @Override
    public ErpTakeDeliveryRecord getBean(Long id) {
        return shopTakeDeliveryRecordMapper.getBean(id);
    }

    @Override
    public List<ErpTakeDeliveryRecord> getRecordsList(ErpTakeDeliveryRecord shopTakeDeliveryRecord) {
        if (shopTakeDeliveryRecord.getBeginTime() != null) { // 時間開始
            shopTakeDeliveryRecord.setBeginTime(DateUtils.truncate(shopTakeDeliveryRecord.getBeginTime(), Calendar.DATE));
        }
        if (shopTakeDeliveryRecord.getEndTime() != null) { // 時間結束
            shopTakeDeliveryRecord.setEndTime(DateUtils.ceiling(shopTakeDeliveryRecord.getEndTime(), Calendar.DATE));
        }
        return shopTakeDeliveryRecordMapper.getRecordsList(shopTakeDeliveryRecord);
    }

    @Override
    public int getTotalCount(String starTime, String endTime, Long salepointId) {
        if (StringUtils.isNotEmpty(endTime)) {
            endTime = endTime + " 23:59:59";
        }
        return shopTakeDeliveryRecordMapper.getTotalCount(starTime, endTime, salepointId);
    }

    @Override
    public List<ErpTakeDeliveryRecord> getNewTakeDeliveryList(List<ErpTakeDeliveryRecord> list, Integer queryType) {
        List<ErpTakeDeliveryRecord> takeDeliveryRecordList = new ArrayList<>();
        for (ErpTakeDeliveryRecord record : list) {
            if (queryType == 0) {
                //queryType == 0 创建进出仓单用到，筛选出已审核过的自提单
               /* ErpStockOut stockOut = erpStockOutService.getOne(new LambdaQueryWrapper<ErpStockOut>()
                        .eq(ErpStockOut::getDeliveryOutBillNumber, record.getId().toString())
                        .eq(ErpStockOut::getStatus, ErpStockOutStatusEnum.APPROVED.getCode()));
                if (stockOut == null) {
                    takeDeliveryRecordList.add(record);
                }*/
                takeDeliveryRecordList.add(record);
            } else {
                ErpStockIn stockIn = erpStockInService.getOne(new LambdaQueryWrapper<ErpStockIn>()
                        .eq(ErpStockIn::getDeliveryInBillNumber, record.getId().toString())
                        .eq(ErpStockIn::getStatus, StockInStatusEnum.APPROVED.getCode()));
                if (stockIn == null) {
                    takeDeliveryRecordList.add(record);
                }
            }
        }
        return takeDeliveryRecordList;
    }

    @Override
    public List<ErpTakeDeliveryRecord> getByOrderId(Long id) {
        return baseMapper.getListByOrderId(id);
    }


}
