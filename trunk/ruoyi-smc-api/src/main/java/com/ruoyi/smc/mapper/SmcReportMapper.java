package com.ruoyi.smc.mapper;

import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.ruoyi.shop.domain.ShopAllianceRebateMonthlySettle;
import com.ruoyi.smc.model.SmcReportDetailModel;
import com.ruoyi.smc.model.SmcReportListModel;
import com.ruoyi.smc.model.SmcReportOrderModel;
import org.apache.ibatis.annotations.Param;
import org.springframework.stereotype.Repository;

import java.util.List;

@Repository
public interface SmcReportMapper extends BaseMapper<ShopAllianceRebateMonthlySettle> {

    List<SmcReportListModel> getReportList(@Param("franchiseeId")Long franchiseeId, @Param("beginTime") Integer beginTime, @Param("endTime") Integer endTime);

    SmcReportDetailModel getReportDetail(@Param("id") Long id);

    List<SmcReportOrderModel> getOrderList(@Param("id") Long id);


}
