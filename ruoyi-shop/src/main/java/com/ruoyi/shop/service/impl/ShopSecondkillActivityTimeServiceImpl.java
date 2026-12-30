package com.ruoyi.shop.service.impl;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.ruoyi.common.enums.SecondkillActivityTimeStatusEnums;
import com.ruoyi.shop.common.enums.ShopSecondkillActivityStatus;
import com.ruoyi.shop.domain.ShopSecondkillActivity;
import com.ruoyi.shop.domain.ShopSecondkillActivityTime;
import com.ruoyi.shop.mapper.ShopSecondkillActivityTimeMapper;
import com.ruoyi.shop.model.ShopActivityHistoryModel;
import com.ruoyi.shop.model.seckill.SeckillTimeModel;
import com.ruoyi.shop.service.IShopSecondkillActivityService;
import com.ruoyi.shop.service.IShopSecondkillActivityTimeService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.text.SimpleDateFormat;
import java.util.Date;
import java.util.List;

/**
 * 秒殺活動時間Service业务层处理
 *
 * @author ruoyi
 * @date 2021-02-04
 */
@Service
public class ShopSecondkillActivityTimeServiceImpl extends ServiceImpl<ShopSecondkillActivityTimeMapper, ShopSecondkillActivityTime> implements IShopSecondkillActivityTimeService {

    @Autowired
    private IShopSecondkillActivityService iShopSecondkillActivityService;

    @Override
    public List<ShopActivityHistoryModel> getShopActivityHistoryModel(Long activityId) {
        return baseMapper.getShopActivityHistoryModel(activityId);
    }

    @Override
    public List<ShopSecondkillActivityTime> getShopSecondkillActivityTime() {
        return baseMapper.getShopSecondkillActivityTime();
    }

    @Override
    public boolean insert(ShopSecondkillActivityTime shopSecondkillActivityTime) {
        Date now = new Date();
        shopSecondkillActivityTime.setCreateTime(now);
        SimpleDateFormat simpleDateFormat = new SimpleDateFormat("HH:mm:ss");
        int beginTime = Integer.parseInt(simpleDateFormat.format(shopSecondkillActivityTime.getBeginTime()).replace(":", ""));
        int endTime = Integer.parseInt(simpleDateFormat.format(shopSecondkillActivityTime.getEndTime()).replace(":", ""));
        int nowTime = Integer.parseInt(simpleDateFormat.format(now).replace(":", ""));
        ShopSecondkillActivity shopSecondkillActivity = iShopSecondkillActivityService.getById(shopSecondkillActivityTime.getActivityId());
        if (ShopSecondkillActivityStatus.OVER.getCode().equals(shopSecondkillActivity.getStatus())) {
            if (nowTime > beginTime && nowTime < endTime) {
                shopSecondkillActivityTime.setStatus("0");
            }
            if (nowTime < beginTime || nowTime > endTime) {
                shopSecondkillActivityTime.setStatus("1");
            }
        } else {
            shopSecondkillActivityTime.setStatus("0");
        }
        return this.save(shopSecondkillActivityTime);
    }

    @Override
    public ShopSecondkillActivityTime getCurrentBeginTime() {
        List<ShopSecondkillActivityTime> shopSecondkillActivityTimeList = baseMapper.getCurrentBeginTimeList();
        if (shopSecondkillActivityTimeList.size() > 0) {
            return shopSecondkillActivityTimeList.get(0);
        }
        return null;
    }

    @Override
    public List<SeckillTimeModel> getTimeByAcId(Long activityId) {
        return baseMapper.getTimeByAcId(activityId);
    }

    @Override
    public boolean checkTime(ShopSecondkillActivityTime shopSecondkillActivityTime) {
        if (shopSecondkillActivityTime.getBeginTime() == null) {
            return true;
        }
        LambdaQueryWrapper<ShopSecondkillActivityTime> queryWrapper = new LambdaQueryWrapper<>();
        if (shopSecondkillActivityTime.getId() != null) {
            queryWrapper.notIn(ShopSecondkillActivityTime::getId, shopSecondkillActivityTime.getId());
        }
        queryWrapper.eq(ShopSecondkillActivityTime::getActivityId, shopSecondkillActivityTime.getActivityId());
        List<ShopSecondkillActivityTime> shopSecondkillActivityTimeList = this.list(queryWrapper);
        SimpleDateFormat simpleDateFormat = new SimpleDateFormat("HH:mm:ss");
        Integer beginTime = Integer.valueOf(simpleDateFormat.format(shopSecondkillActivityTime.getBeginTime()).replace(":", ""));
        Integer endTime = Integer.valueOf(simpleDateFormat.format(shopSecondkillActivityTime.getEndTime()).replace(":", ""));
        int bTime;
        Integer eTime;
        for (ShopSecondkillActivityTime shopSecondkillActivityTime1 : shopSecondkillActivityTimeList) {
            if (shopSecondkillActivityTime1.getBeginTime() == null) {
                bTime = 0;
            } else {
                bTime = Integer.parseInt(simpleDateFormat.format(shopSecondkillActivityTime1.getBeginTime()).replace(":", ""));
            }
            eTime = Integer.valueOf(simpleDateFormat.format(shopSecondkillActivityTime1.getEndTime()).replace(":", ""));
            if (endTime.equals(eTime)) {
                return false;
            } else if (endTime.compareTo(eTime) < 0) {
                if (endTime.compareTo(bTime) > 0) {
                    return false;
                }
            } else {
                if (beginTime.compareTo(eTime) < 0) {
                    return false;
                }
            }
        }
        return true;
    }

    @Override
    public ShopSecondkillActivityTime getBySkuId(Long skuId) {
        return baseMapper.getBySkuId(skuId);
    }

    @Override
    public ShopSecondkillActivityTime getByAcProductId(Long acProductId) {
        return baseMapper.getByAcProductId(acProductId);
    }

    @Override
    public boolean updateStatusByAcId(String status, Long activityId) {
        LambdaQueryWrapper<ShopSecondkillActivityTime> queryWrapper = new LambdaQueryWrapper<>();
        queryWrapper.eq(ShopSecondkillActivityTime::getActivityId, activityId);
        if (status.equals(SecondkillActivityTimeStatusEnums.IN_PROGRESS.getCode())) {
            queryWrapper.eq(ShopSecondkillActivityTime::getStatus, SecondkillActivityTimeStatusEnums.STOP.getCode());
        } else if (status.equals(SecondkillActivityTimeStatusEnums.STOP.getCode())) {
            queryWrapper.eq(ShopSecondkillActivityTime::getStatus, SecondkillActivityTimeStatusEnums.IN_PROGRESS.getCode());
        }
        ShopSecondkillActivityTime shopSecondkillActivityTime = new ShopSecondkillActivityTime();
        shopSecondkillActivityTime.setStatus(status);
        return this.update(shopSecondkillActivityTime, queryWrapper);
    }

    @Override
    public int getProductStockIsZero(Long id) {
        return baseMapper.getProductStockIsZero(id);
    }
}
