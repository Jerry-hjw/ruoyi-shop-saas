package com.ruoyi.smc.api.tools;

import com.ruoyi.common.core.page.TableDataInfo;
import com.ruoyi.common.utils.DateUtils;
import com.ruoyi.smc.model.SmcRealUserModel;
import com.ruoyi.smc.service.ISmcMemberService;
import org.apache.commons.lang3.StringUtils;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Component;

import java.text.ParseException;
import java.text.SimpleDateFormat;
import java.util.Date;

@Component
public class SmcMemberTools extends SmcBaseTools{

    @Autowired
    private ISmcMemberService memberService;


    public Integer getMonthlyMemberQty(Long distributorId){
        Date beginTime = DateUtils.getMonthStartDate();
        Date endTime = DateUtils.getMonthEndDate();
        return memberService.getExpandMemberQty(distributorId, beginTime, endTime);
    }

    public Integer getPromoterMonthlyMemberQty(String promoterId){
        Date beginTime = DateUtils.getMonthStartDate();
        Date endTime = DateUtils.getMonthEndDate();
        return memberService.getPromoterExpandMemberQty(promoterId, beginTime, endTime);
    }

    public TableDataInfo getMemberList(Integer pageIndex, Integer pageSize,
                                       String startTime, String endTime, Integer memberType,
                                       String searchValue, SmcRealUserModel realUser) throws ParseException {
        Date start = null;
        Date end = null;
        SimpleDateFormat sdf = new SimpleDateFormat("yyyy-MM-dd hh:mm:ss");
        if(StringUtils.isNotEmpty(startTime)){
            start = sdf.parse(startTime + " 00:00:00");
        }
        if(StringUtils.isNotEmpty(endTime)){
            end = sdf.parse(endTime + " 23:59:59");
        }
        return  memberService.getList(realUser.getDistributorId(), realUser.getPromoterId(), pageIndex, pageSize, start, end, memberType, searchValue);
    }

    public TableDataInfo getMemberStatisticsList(Integer pageIndex, Integer pageSize,
                                       String startTime, String endTime, Integer memberType,
                                       Boolean isSortByPriceDesc, Boolean isSortByCommissionDesc,
                                       String searchValue, SmcRealUserModel realUser) throws ParseException {
        Date start = null;
        Date end = null;
        SimpleDateFormat sdf = new SimpleDateFormat("yyyy-MM-dd hh:mm:ss");
        if(StringUtils.isNotEmpty(startTime)){
            start = sdf.parse(startTime + " 00:00:00");
        }
        if(StringUtils.isNotEmpty(endTime)){
            end = sdf.parse(endTime + " 23:59:59");
        }
        return  memberService.getStatisticsList(realUser.getDistributorId(), realUser.getPromoterId(), pageIndex, pageSize, start, end, memberType, isSortByPriceDesc, isSortByCommissionDesc, searchValue);
    }

    public TableDataInfo getMemberListByPromoter(Integer pageIndex, Integer pageSize,
                                       String promoterId, Boolean isSortByPriceDesc, Boolean isSortByCommissionDesc,
                                       String searchValue) throws ParseException {

        return memberService.getStatisticsList(null, promoterId, pageIndex, pageSize, null, null, null, isSortByPriceDesc, isSortByCommissionDesc, searchValue);
    }
}
