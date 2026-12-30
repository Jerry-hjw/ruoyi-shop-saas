package com.ruoyi.shop.mapper;

import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.ruoyi.shop.domain.ShopWithdrawRecord;

import java.util.List;

/**
 * 商城提现Mapper接口
 *
 * @author ruoyi
 * @date 2021-04-19
 */
public interface ShopWithdrawRecordMapper extends BaseMapper<ShopWithdrawRecord> {

    List<ShopWithdrawRecord> selectShopWithdrawRecords(ShopWithdrawRecord shopWithdrawRecord);
}
