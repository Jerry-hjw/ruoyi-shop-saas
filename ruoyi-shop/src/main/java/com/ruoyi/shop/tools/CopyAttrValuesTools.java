package com.ruoyi.shop.tools;

import com.ruoyi.shop.domain.*;
import com.ruoyi.shop.model.ShopOfflineDailySettleHKModel;
import com.ruoyi.shop.model.ShopOfflineDailySettleModel;
import com.ruoyi.shop.model.ShopOfflineDailySettleSGModel;
import org.apache.commons.collections.CollectionUtils;
import org.springframework.beans.BeanUtils;

import java.util.List;

public class CopyAttrValuesTools {

    public List<ShopOfflineDailySettleHKModel> listCopyPropertiesOffline(List<ShopOfflineDailySettleModel> from,List<ShopOfflineDailySettleHKModel> to) {
        if(!CollectionUtils.isEmpty(from)) {
            for(ShopOfflineDailySettleModel f : from) {
                ShopOfflineDailySettleHKModel s = new ShopOfflineDailySettleHKModel();
                BeanUtils.copyProperties(f,s);
                to.add(s);
            }
        }
        return to;
    }

    public List<ShopOfflineDailySettleSGModel> listCopyPropertiesOfflineSg(List<ShopOfflineDailySettleModel> from,List<ShopOfflineDailySettleSGModel> to) {
        if(!CollectionUtils.isEmpty(from)) {
            for(ShopOfflineDailySettleModel f : from) {
                ShopOfflineDailySettleSGModel s = new ShopOfflineDailySettleSGModel();
                BeanUtils.copyProperties(f,s);
                to.add(s);
            }
        }
        return to;
    }

    public List<ShopDailySettleHK> listCopyPropertiesDaily(List<ShopDailySettle> from, List<ShopDailySettleHK> to) {
        if(!CollectionUtils.isEmpty(from)) {
            for(ShopDailySettle shopDailySettle : from) {
                ShopDailySettleHK s = new ShopDailySettleHK();
                BeanUtils.copyProperties(shopDailySettle,s);
                to.add(s);
            }
        }
        return to;
    }

    public List<ShopDailySettleSG> listCopyPropertiesDailySG(List<ShopDailySettle> from, List<ShopDailySettleSG> to) {
        if(!CollectionUtils.isEmpty(from)) {
            for(ShopDailySettle shopDailySettle : from) {
                ShopDailySettleSG s = new ShopDailySettleSG();
                BeanUtils.copyProperties(shopDailySettle,s);
                to.add(s);
            }
        }
        return to;
    }

    public List<ShopMonthlySettleHK> listCopyPropertiesMonth(List<ShopMonthlySettle> from, List<ShopMonthlySettleHK> to) {
        if(!CollectionUtils.isEmpty(from)) {
            for(ShopMonthlySettle t : from) {
                ShopMonthlySettleHK s = new ShopMonthlySettleHK();
                BeanUtils.copyProperties(t,s);
                to.add(s);
            }
        }
        return to;
    }

    public List<ShopMonthlySettleSG> listCopyPropertiesMonthSG(List<ShopMonthlySettle> from, List<ShopMonthlySettleSG> to) {
        if(!CollectionUtils.isEmpty(from)) {
            for(ShopMonthlySettle t : from) {
                ShopMonthlySettleSG s = new ShopMonthlySettleSG();
                BeanUtils.copyProperties(t,s);
                to.add(s);
            }
        }
        return to;
    }
}


