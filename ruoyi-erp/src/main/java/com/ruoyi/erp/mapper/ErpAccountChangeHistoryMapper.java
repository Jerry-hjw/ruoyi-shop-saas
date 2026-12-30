package com.ruoyi.erp.mapper;

import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.ruoyi.model.domain.ErpAccountChangeHistory;
import com.ruoyi.model.AllianceProfitDetailModel;
import com.ruoyi.model.DistributorProfitDetailModel;
import com.ruoyi.model.DistributorProfitHistoryModel;
import com.ruoyi.model.ErpAccountChangeHistoryModel;
import org.apache.ibatis.annotations.Param;

import java.util.List;

/**
 * 账户流水Mapper接口
 *
 * @author ruoyi
 * @date 2021-04-15
 */
public interface ErpAccountChangeHistoryMapper extends BaseMapper<ErpAccountChangeHistory> {

    List<ErpAccountChangeHistory> selectErpAccountChangeHistoryList(ErpAccountChangeHistory erpAccountChangeHistory);

    List<DistributorProfitHistoryModel> selectMemberProfitHistoryModelList(@Param("memberId") Long memberId, @Param("status") Integer status, @Param("start") String start, @Param("end") String end);

    DistributorProfitDetailModel selectDistributorProfitDetailModel(@Param("id") Long id);

    DistributorProfitDetailModel selectDistributorWithdrawProfitDetailModel(@Param("id") Long id);

    List<ErpAccountChangeHistoryModel> selectErpAccountChangeHistoryModelList(ErpAccountChangeHistory erpAccountChangeHistory);

    AllianceProfitDetailModel selectAllianceProfitDetailModel(@Param("id") Long id);

}
