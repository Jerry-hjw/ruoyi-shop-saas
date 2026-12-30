package com.ruoyi.tx.service.impl;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.ruoyi.common.utils.StringUtils;
import org.springframework.stereotype.Service;
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.ruoyi.tx.mapper.TxUpopCardBinInfoMapper;
import com.ruoyi.tx.domain.TxUpopCardBinInfo;
import com.ruoyi.tx.service.ITxUpopCardBinInfoService;

import java.util.List;

/**
 * 卡binService业务层处理
 *
 * @author ruoyi
 * @date 2021-07-06
 */
@Service
public class TxUpopCardBinInfoServiceImpl extends ServiceImpl<TxUpopCardBinInfoMapper, TxUpopCardBinInfo> implements ITxUpopCardBinInfoService {

    @Override
    public TxUpopCardBinInfo getTxUpopCardBinInfo(String cardNo) {
        if (StringUtils.isEmpty(cardNo)){
            return null;
        }
        int minIndex = 6;
        int maxIndex = 12;
        if (cardNo.length() < minIndex){
            return null;
        }
        for (int i = maxIndex; i >= minIndex; i--) {
            String index = String.valueOf(i).length() == 1 ? "0" + String.valueOf(i) : String.valueOf(i);
            LambdaQueryWrapper<TxUpopCardBinInfo> lqw = new LambdaQueryWrapper<>();
            lqw.eq(TxUpopCardBinInfo::getBinLength,index);
            List<TxUpopCardBinInfo> txUpopCardBinInfos = this.list(lqw);
            if (txUpopCardBinInfos == null || txUpopCardBinInfos.size() == 0 || cardNo.length() < i){
                continue;
            }
            String subCardNo = cardNo.substring(0, i);
            for (TxUpopCardBinInfo upopCardBinInfo : txUpopCardBinInfos) {
                if (subCardNo.equals(upopCardBinInfo.getBin())) {
                    return upopCardBinInfo;
                }
            }
        }
        return null;
    }
}
