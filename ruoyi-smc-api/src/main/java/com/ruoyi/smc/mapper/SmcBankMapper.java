package com.ruoyi.smc.mapper;

import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.ruoyi.shop.domain.ShopBankAccount;
import com.ruoyi.shop.domain.ShopOrder;
import com.ruoyi.smc.model.SmcBankListModel;
import com.ruoyi.smc.model.SmcOrderDetailModel;
import com.ruoyi.smc.model.SmcOrderListModel;
import org.apache.ibatis.annotations.Param;
import org.springframework.stereotype.Repository;

import java.math.BigDecimal;
import java.util.Date;
import java.util.List;

@Repository
public interface SmcBankMapper extends BaseMapper<ShopBankAccount> {

    List<SmcBankListModel> getBankList(@Param("memberId") Long memberId);
}
