package com.ruoyi.tx.service.impl;

import com.ruoyi.common.exception.CustomException;
import com.ruoyi.tx.domain.TxMcc;
import com.ruoyi.tx.mapper.TxMccMapper;
import com.ruoyi.tx.service.ITxMccService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;

import java.util.Date;
import java.util.List;

/**
 * Mcc行业代码 Service业务层处理
 *
 * @author ruoyi
 * @date 2020-08-13
 */
@Service
public class TxMccServiceImpl extends ServiceImpl<TxMccMapper, TxMcc> implements ITxMccService {

    @Autowired
    private TxMccMapper txMccMapper;

    @Override
    public List<TxMcc> list(TxMcc txMcc) {
        return this.txMccMapper.selectMccList(txMcc);
    }

    @Override
    public int insertMcc(TxMcc txMcc) {
        txMcc.setCreateTime(new Date());
        return this.txMccMapper.insert(txMcc);
    }

    @Override
    public String importMcc(List<TxMcc> mccList) {
        int successNum = 0;
        int failureNum = 0;
        StringBuilder successMsg = new StringBuilder();
        StringBuilder failureMsg = new StringBuilder();
        for (TxMcc txMcc : mccList){
            try {
                // 验证是否存在这个用户
                    txMcc.setCreateTime(new Date());
                    this.insertMcc(txMcc);
                    successNum++;
                    successMsg.append("<br/>" + successNum + "、Mcc 代码 " + txMcc.getMccCode() + " 导入成功");
            } catch (Exception e) {
                failureNum++;
                String msg = "<br/>" + failureNum + "、Mcc 代码 " + txMcc.getMccCode() + " 导入失败：";
                failureMsg.append(msg + e.getMessage());
                log.error(msg, e);
            }
        }
        if (failureNum > 0) {
            failureMsg.insert(0, "很抱歉，导入失败！共 " + failureNum + " 条数据格式不正确，错误如下：");
            throw new CustomException(failureMsg.toString());
        } else {
            successMsg.insert(0, "数据已全部导入成功！共 " + successNum + " 条，数据如下：");
        }
        return successMsg.toString();
    }
}
