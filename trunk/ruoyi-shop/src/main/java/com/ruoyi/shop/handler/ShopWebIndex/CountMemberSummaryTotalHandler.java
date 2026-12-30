package com.ruoyi.shop.handler.ShopWebIndex;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.ruoyi.common.utils.DateUtils;
import com.ruoyi.shop.domain.ShopMember;
import com.ruoyi.shop.model.WebIndexModel;
import com.ruoyi.shop.service.IShopMemberService;
import lombok.RequiredArgsConstructor;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Component;

/**
 * 统计：用户总览
 */
@RequiredArgsConstructor(onConstructor_ = @Autowired)
@Component
public class CountMemberSummaryTotalHandler {

    private final static Logger LOGGER = LoggerFactory.getLogger(CountMemberSummaryTotalHandler.class);

    private final IShopMemberService iShopMemberService;

    public WebIndexModel run(WebIndexModel webIndexModel) {

        String today = DateUtils.dateTimeNow(DateUtils.YYYY_MM_DD);
        String yesterday = DateUtils.getYesterdayDate();
        String monthStart = DateUtils.getMonthStart();
        String monthEnd = DateUtils.getMonthEnd();
        LambdaQueryWrapper<ShopMember> lqw = new LambdaQueryWrapper<>();

        // 今日新增会员数
        lqw.ge(ShopMember::getCreateTime,today + " 00:00:00");
        lqw.le(ShopMember::getCreateTime,today + " 23:59:59");
        Integer todayNewMember = iShopMemberService.count(lqw);
        webIndexModel.setTodayNewMember(todayNewMember);

        // 昨日新增会员数
        lqw = new LambdaQueryWrapper<>();
        lqw.ge(ShopMember::getCreateTime,yesterday + " 00:00:00");
        lqw.le(ShopMember::getCreateTime,yesterday + " 23:59:59");
        Integer yesterdayNewMember = iShopMemberService.count(lqw);
        webIndexModel.setYesterdayNewMember(yesterdayNewMember);

        // 本月新增会员数
        lqw = new LambdaQueryWrapper<>();
        lqw.ge(ShopMember::getCreateTime,monthStart);
        lqw.lt(ShopMember::getCreateTime,monthEnd);
        Integer monthNewMember = iShopMemberService.count(lqw);
        webIndexModel.setMonthNewMember(monthNewMember);

        // 会员总数
        Integer allMember = iShopMemberService.count();
        webIndexModel.setAllMember(allMember);

        return webIndexModel;

    }

}
