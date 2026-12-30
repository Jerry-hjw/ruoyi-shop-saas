package com.ruoyi.shop.service.impl;

import com.alibaba.fastjson.JSON;
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.ruoyi.shop.domain.ShopOfflineDailySettle;
import com.ruoyi.shop.form.ShopOfflineDailySettleForm;
import com.ruoyi.shop.mapper.ShopOfflineDailySettleMapper;
import com.ruoyi.shop.model.ShopOfflineDailySettleModel;
import com.ruoyi.shop.model.ShopPayTypeModel;
import com.ruoyi.shop.service.IShopOfflineDailySettleService;
import lombok.RequiredArgsConstructor;
import org.apache.commons.lang3.StringUtils;
import org.apache.commons.lang3.time.DateUtils;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.util.Calendar;
import java.util.List;

/**
 * 线下销售及到店付款日结Service业务层处理
 *
 * @author hojun.wu
 * @date 2022-01-20
 */
@RequiredArgsConstructor(onConstructor_ = @Autowired)
@Service
public class ShopOfflineDailySettleServiceImpl extends ServiceImpl<ShopOfflineDailySettleMapper, ShopOfflineDailySettle> implements IShopOfflineDailySettleService {


    @Override
    public List<ShopOfflineDailySettleModel> getModelListByForm(ShopOfflineDailySettleForm queryForm) {
        if (queryForm.getSettleTimeBegin() != null) {
            queryForm.setSettleTimeBegin(DateUtils.truncate(queryForm.getSettleTimeBegin(), Calendar.DATE));
        }
        if (queryForm.getSettleTimeEnd() != null) {
            queryForm.setSettleTimeEnd(DateUtils.ceiling(queryForm.getSettleTimeEnd(), Calendar.DATE));
        }
        List<ShopOfflineDailySettleModel> modelList = this.baseMapper.selectModelListByForm(queryForm);
        if (modelList != null && modelList.size() > 0) {
            for (ShopOfflineDailySettleModel model : modelList) {
                if (StringUtils.isNotBlank(model.getAllPayType())) {
                    model.setPayTypeModelList(JSON.parseArray(model.getAllPayType(), ShopPayTypeModel.class));
                }
            }
        }
        return modelList;
    }

}
