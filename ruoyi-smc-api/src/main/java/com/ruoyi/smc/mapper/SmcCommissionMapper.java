package com.ruoyi.smc.mapper;

import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.ruoyi.model.domain.ErpAccountChangeHistory;
import com.ruoyi.smc.model.SmcCommissionListModel;
import com.ruoyi.smc.model.SmcCommissionModel;
import com.ruoyi.smc.model.SmcWithdrawListModel;
import org.apache.ibatis.annotations.Param;
import org.springframework.stereotype.Repository;

import java.util.List;

@Repository
public interface SmcCommissionMapper extends BaseMapper<ErpAccountChangeHistory> {

    SmcCommissionModel getCommission(@Param("memberId") Long memberId);

    List<SmcCommissionListModel> getList(@Param("status") Integer status,
                                         @Param("startTime") String startTime,
                                         @Param("endTime") String endTime,
                                         @Param("memberId") Long memberId);

    List<SmcWithdrawListModel> getWithdrawList(@Param("status") Integer status,
                                               @Param("startTime") String startTime,
                                               @Param("endTime") String endTime,
                                               @Param("memberId") Long memberId);
}
