package com.ruoyi.shop.service.impl;

import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.ruoyi.shop.domain.ShopWithdrawRecord;
import com.ruoyi.shop.mapper.ShopWithdrawRecordMapper;
import com.ruoyi.shop.service.IShopWithdrawRecordService;
import lombok.RequiredArgsConstructor;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.util.List;

/**
 * 商城提现Service业务层处理
 *
 * @author ruoyi
 * @date 2021-04-19
 */
@Service
@RequiredArgsConstructor(onConstructor_ = @Autowired)
public class ShopWithdrawRecordServiceImpl extends ServiceImpl<ShopWithdrawRecordMapper, ShopWithdrawRecord> implements IShopWithdrawRecordService {


    @Override
    public List<ShopWithdrawRecord> getShopWithdrawRecords(ShopWithdrawRecord shopWithdrawRecord) {
        if (shopWithdrawRecord.getEndTime() != null) {
            shopWithdrawRecord.setEndTime(shopWithdrawRecord.getEndTime().replace("00:00:00", "23:59:59"));
        }
        return baseMapper.selectShopWithdrawRecords(shopWithdrawRecord);
    }
}
