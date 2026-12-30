package com.ruoyi.smc.mapper;

import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.ruoyi.shop.domain.ShopOrder;
import com.ruoyi.smc.model.SmcOrderDetailModel;
import com.ruoyi.smc.model.SmcOrderListModel;
import org.apache.ibatis.annotations.Param;
import org.springframework.stereotype.Repository;
import com.ruoyi.smc.model.SmcGetOrderListModel;
import java.math.BigDecimal;
import java.util.Date;
import java.util.List;

@Repository
public interface SmcOrderMapper extends BaseMapper<ShopOrder> {

    BigDecimal getCommissionByStatus(@Param("id") Long id, @Param("status") Integer[] status, @Param("beginTime") Date beginTime, @Param("endTime") Date endTime, @Param("searchText") String searchText);

    BigDecimal getPromoterCommissionByStatus(@Param("promoterId") String promoterId, @Param("status") Integer[] status, @Param("beginTime") Date beginTime, @Param("endTime") Date endTime, @Param("searchText") String searchText);

    BigDecimal getMemberCommissionByStatus(@Param("distributorId") Long distributorId,@Param("memberId") Long memberId, @Param("promoterId") String promoterId, @Param("status") Integer[] status, @Param("beginTime") Date beginTime, @Param("endTime") Date endTime, @Param("searchText") String searchText);

    BigDecimal getCompleteCommission(@Param("id") Long id, @Param("beginTime") Date beginTime, @Param("endTime") Date endTime);

    List<SmcOrderListModel> getOrderList(@Param("distributorId") Long distributorId, @Param("status") Integer[] status, @Param("startTime") String startTime, @Param("endTime") String endTime, @Param("searchValue") String searchValue);

    List<SmcOrderListModel> getOrderListByPromoter(@Param("promoterId") String promoterId, @Param("status") Integer[] status, @Param("startTime") String startTime, @Param("endTime") String endTime, @Param("searchValue") String searchValue);

    SmcOrderDetailModel getOrderDetail(@Param("orderSn") String orderSn);

    List<SmcOrderListModel> getMemberOrderList(@Param("distributorId") Long distributorId, @Param("memberId") Long memberId, @Param("promoterId") String promoterId, @Param("startTime") String startTime, @Param("endTime") String endTime, @Param("status") Integer[] status, @Param("searchValue") String searchValue);

}
