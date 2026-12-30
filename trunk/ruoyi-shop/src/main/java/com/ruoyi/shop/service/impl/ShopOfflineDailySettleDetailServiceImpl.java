package com.ruoyi.shop.service.impl;

import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.ruoyi.shop.domain.ShopOfflineDailySettleDetail;
import com.ruoyi.shop.form.ShopOfflineDailySettleDetailForm;
import com.ruoyi.shop.mapper.ShopOfflineDailySettleDetailMapper;
import com.ruoyi.shop.model.ShopOfflineDailySettleDetailModel;
import com.ruoyi.shop.service.IShopOfflineDailySettleDetailService;
import com.ruoyi.shop.utils.CommonUtils;
import lombok.RequiredArgsConstructor;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.util.ArrayList;
import java.util.List;

/**
 * 线下销售及到店付款日结详情Service业务层处理
 *
 * @author haojun.wu
 * @date 2022-01-20
 */
@RequiredArgsConstructor(onConstructor_ = @Autowired)
@Service
public class ShopOfflineDailySettleDetailServiceImpl extends ServiceImpl<ShopOfflineDailySettleDetailMapper, ShopOfflineDailySettleDetail> implements IShopOfflineDailySettleDetailService {

    @Override
    public List<ShopOfflineDailySettleDetailModel> getModelListByForm(ShopOfflineDailySettleDetailForm queryForm) {
        List<ShopOfflineDailySettleDetailModel> modelList = this.baseMapper.selectModelListByForm(queryForm);
        if (modelList != null && modelList.size() > 0) {
            for (ShopOfflineDailySettleDetailModel model : modelList) {
                model.setMemberPhone(CommonUtils.mobileEncrypt(model.getMemberPhone()));
            }
            return modelList;
        } else {
            return new ArrayList<>();
        }
    }

}
