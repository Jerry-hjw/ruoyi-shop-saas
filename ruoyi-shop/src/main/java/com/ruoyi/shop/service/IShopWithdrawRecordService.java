package com.ruoyi.shop.service;

import com.baomidou.mybatisplus.extension.service.IService;
import com.ruoyi.shop.domain.ShopWithdrawRecord;

import java.util.List;

/**
 * 商城提现Service接口
 *
 * @author ruoyi
 * @date 2021-04-19
 */
public interface IShopWithdrawRecordService extends IService<ShopWithdrawRecord> {

    List<ShopWithdrawRecord> getShopWithdrawRecords(ShopWithdrawRecord shopWithdrawRecord);
}
