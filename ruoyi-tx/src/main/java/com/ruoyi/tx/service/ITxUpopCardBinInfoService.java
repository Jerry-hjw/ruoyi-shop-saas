package com.ruoyi.tx.service;

import com.ruoyi.tx.domain.TxUpopCardBinInfo;
import com.baomidou.mybatisplus.extension.service.IService;

/**
 * 卡binService接口
 *
 * @author ruoyi
 * @date 2021-07-06
 */
public interface ITxUpopCardBinInfoService extends IService<TxUpopCardBinInfo> {

    TxUpopCardBinInfo getTxUpopCardBinInfo(String cardNo);

}
