package com.ruoyi.smc.service.impl;

import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.github.pagehelper.PageHelper;
import com.github.pagehelper.PageInfo;
import com.ruoyi.common.annotation.DataSource;
import com.ruoyi.common.core.page.TableDataInfo;
import com.ruoyi.common.enums.DataSourceType;
import com.ruoyi.shop.domain.ShopMember;
import com.ruoyi.smc.mapper.SmcMemberMapper;
import com.ruoyi.smc.model.SmcHotProductModel;
import com.ruoyi.smc.model.SmcMemberModel;
import com.ruoyi.smc.model.SmcMemberStatisticsModel;
import com.ruoyi.smc.service.ISmcMemberService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.math.BigDecimal;
import java.util.Date;
import java.util.List;

@Service
public class SmcMemberServiceImpl extends ServiceImpl<SmcMemberMapper, ShopMember> implements ISmcMemberService {

    @Autowired
    SmcMemberMapper memberMapper;

    @Override
    public Integer getExpandMemberQty(Long distributorId, Date beginDate, Date endDate){
        return memberMapper.getExpandMemberQty(distributorId, beginDate, endDate);
    }

    @Override
    public Integer getPromoterExpandMemberQty(String promoterId, Date beginDate, Date endDate) {
        return memberMapper.getPromoterExpandMemberQty(promoterId, beginDate, endDate);
    }

    @Override
    public TableDataInfo getList(Long id, String promoterId, Integer pageIndex, Integer pageSize, Date startTime, Date endTime, Integer memberType, String searchValue) {
        return getMember(id, promoterId, pageIndex, pageSize, startTime, endTime, memberType, searchValue);
    }

    @Override
    public TableDataInfo getStatisticsList(Long id, String promoterId, Integer pageIndex, Integer pageSize, Date startTime, Date endTime, Integer memberType, Boolean isSortByPriceDesc, Boolean isSortByCommissionDesc, String searchValue) {
        return getMemberStatistics(id, promoterId, pageIndex, pageSize, startTime, endTime, memberType, isSortByPriceDesc, isSortByCommissionDesc, searchValue);
    }

    //===================================private=======================================
    private TableDataInfo getMember(Long id, String promoterId, Integer pageIndex, Integer pageSize, Date startTime, Date endTime, Integer memberType, String searchValue){
        if (pageIndex != null && pageSize != null) {
            PageHelper.startPage(pageIndex, pageSize);
        }

        TableDataInfo table = new TableDataInfo();
        //如果是销售员就以销售员身份拿拓展的会员
        List<SmcMemberModel> list = memberMapper.getMemberList(id, promoterId, memberType, startTime, endTime, searchValue);
        table.setRows(list);
        table.setTotal(new PageInfo(list).getTotal());
        return table;
    }

    private TableDataInfo getMemberStatistics(Long id, String promoterId, Integer pageIndex, Integer pageSize, Date startTime, Date endTime, Integer memberType, Boolean isSortByPriceDesc, Boolean isSortByCommissionDesc, String searchValue){
        if (pageIndex != null && pageSize != null) {
            PageHelper.startPage(pageIndex, pageSize);
        }

        TableDataInfo table = new TableDataInfo();
        //如果是销售员就以销售员身份拿拓展的会员
        List<SmcMemberStatisticsModel> list = memberMapper.getMemberStatisticsList(id, promoterId, memberType, startTime, endTime, searchValue, isSortByPriceDesc, isSortByCommissionDesc);
        table.setRows(list);
        table.setTotal(new PageInfo(list).getTotal());
        return table;
    }
}
