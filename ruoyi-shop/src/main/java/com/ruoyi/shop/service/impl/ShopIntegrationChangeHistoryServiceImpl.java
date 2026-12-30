package com.ruoyi.shop.service.impl;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.github.pagehelper.PageHelper;
import com.github.pagehelper.PageInfo;
import com.ruoyi.common.annotation.DLock;
import com.ruoyi.common.constant.SystemConfigConstant;
import com.ruoyi.common.core.page.TableDataInfo;
import com.ruoyi.common.utils.StringUtils;
import com.ruoyi.erp.common.constant.CacheKeyConstant;
import com.ruoyi.shop.common.enums.IntegrationChangeType;
import com.ruoyi.shop.common.enums.IntegrationSourceType;
import com.ruoyi.shop.common.exception.IntegrationException;
import com.ruoyi.shop.domain.ShopIntegrationChangeHistory;
import com.ruoyi.shop.domain.ShopMember;
import com.ruoyi.shop.domain.ShopMemberLevel;
import com.ruoyi.shop.domain.ShopOrder;
import com.ruoyi.shop.mapper.ShopIntegrationChangeHistoryMapper;
import com.ruoyi.shop.model.ShopIntegrationChangeHistoryModel;
import com.ruoyi.shop.service.IShopIntegrationChangeHistoryService;
import com.ruoyi.shop.service.IShopMemberLevelService;
import com.ruoyi.system.service.ISysConfigService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.util.Date;
import java.util.List;

/**
 * 积分历史记录Service业务层处理
 *
 * @author ruoyi
 * @date 2021-03-29
 */
@Service
public class ShopIntegrationChangeHistoryServiceImpl extends ServiceImpl<ShopIntegrationChangeHistoryMapper, ShopIntegrationChangeHistory> implements IShopIntegrationChangeHistoryService {
    @Autowired
    private ShopMemberServiceImpl memberService;
    @Autowired
    private ISysConfigService sysConfigService;
    //    @Autowired
//    private IShopOrderService orderService;
    @Autowired
    private IShopMemberLevelService shopMemberLevelService;
//    @Autowired
//    private IShopOrderReturnApplyService shopOrderReturnApplyService;

    @Override
    public List<ShopIntegrationChangeHistoryModel> getIntegrationChangeHistoryList(ShopIntegrationChangeHistoryModel params) {
        return this.baseMapper.selectIntegrationChangeHistoryList(params);
    }

    @Override
    public TableDataInfo getIntegrationChangeHistoryTableDataInfo(ShopIntegrationChangeHistoryModel params, Integer pageSize, Integer currentPage) {
        if (StringUtils.isNotNull(pageSize) && StringUtils.isNotNull(currentPage)) {
            PageHelper.startPage(currentPage, pageSize);
        }
        TableDataInfo rspData = new TableDataInfo();
        List<ShopIntegrationChangeHistoryModel> list = this.getIntegrationChangeHistoryList(params);
        rspData.setRows(list);
        rspData.setTotal(new PageInfo<>(list).getTotal());
        return rspData;
    }

    @Override
    @DLock(key = "#params.memberId", use = CacheKeyConstant.MEMBER_UPDATE_POINTS)
    public void changeIntegration(ShopIntegrationChangeHistory params, Integer sourceType) throws IntegrationException {
        ShopMember shopMember = this.memberService.getById(params.getMemberId());
        if (shopMember != null) {
            // 1、更新會員積分
            long finalIntegration;
            long currentIntegration = shopMember.getIntegration();
            long historyIntegration = shopMember.getHistoryIntegration();
            long changeCount = params.getChangeCount();
            if (params.getChangeType().intValue() == IntegrationChangeType.ADD.getCode()) {
                List<ShopMemberLevel> memberLevelList = shopMemberLevelService.list(new LambdaQueryWrapper<ShopMemberLevel>().orderByAsc(ShopMemberLevel::getGrowthPoint));
                shopMember.setIntegration(currentIntegration + changeCount);
                shopMember.setHistoryIntegration(historyIntegration + changeCount);
                int index = shopMember.getHistoryIntegration().intValue() - memberLevelList.get(0).getGrowthPoint().intValue();
                int result = 0;
                Long levelId = memberLevelList.get(0).getId();
                for (ShopMemberLevel shopMemberLevel : memberLevelList) {
                    int nex = shopMember.getHistoryIntegration().intValue() - shopMemberLevel.getGrowthPoint().intValue();
                    if (nex <= index && nex >= 0) {
                        index = nex;
                        result++;
                        levelId = shopMemberLevel.getId();
                    }
                }
                if (result > 0) {
                    shopMember.setMemberLevelId(levelId);
                }
            } else {
                finalIntegration = currentIntegration - changeCount;
                if (finalIntegration < 0) {
                    throw new IntegrationException("会员积分不足 " + params.getChangeCount());
                }
                shopMember.setIntegration(finalIntegration);
            }
            this.memberService.updateById(shopMember);

            // 2、插入積分歷史
            ShopIntegrationChangeHistory newHistory = new ShopIntegrationChangeHistory();
            newHistory.setBeforeIntegration(currentIntegration);
            newHistory.setMemberId(shopMember.getId());
            newHistory.setCreateTime(new Date());
            newHistory.setChangeCount(params.getChangeCount());
            newHistory.setChangeType(params.getChangeType());
            newHistory.setOperateMan(params.getOperateMan());
            newHistory.setOperateNote(params.getOperateNote());
            newHistory.setSourceType(sourceType);
            super.save(newHistory);

        }
    }

    @Override
    public void shopRebate(ShopOrder shopOrder) {
        if (shopOrder.getMemberId() == null) {
            return;
        }
        // 退款成功出流水前，已重新计算可得积分，可直接使用 getGainIntegration，
        // 全额退获取积分为0，则不出积分流水
        if (shopOrder.getGainIntegration() != null && shopOrder.getGainIntegration() > 0) {
            // 生成积分流水
            ShopIntegrationChangeHistory params = new ShopIntegrationChangeHistory();
            params.setMemberId(shopOrder.getMemberId());
            params.setChangeType(IntegrationChangeType.ADD.getCode());
            params.setOperateNote("支付");
            params.setChangeCount(shopOrder.getGainIntegration());
            this.changeIntegration(params, IntegrationSourceType.PAY.getCode());
        }
    }

    @Override
    public void shopConsume(ShopOrder shopOrder, Integer integrationChangeType) {
        //如果该商品使用了积分抵扣
        if (shopOrder.getIntegration() != null && shopOrder.getIntegration() > 0L) {
            ShopIntegrationChangeHistory params;
            params = new ShopIntegrationChangeHistory();
            params.setMemberId(shopOrder.getMemberId());
            params.setChangeType(integrationChangeType);
            params.setChangeCount(shopOrder.getIntegration());
            if (IntegrationChangeType.ADD.getCode().equals(integrationChangeType)) {
                params.setOperateNote("积分抵扣返回");
            } else {
                params.setOperateNote("积分抵扣");
            }
            this.changeIntegration(params, IntegrationSourceType.CONSUME.getCode());
        }
    }

    @Override
    public void getIntegrationByLogin(ShopMember shopMember) {
        Long rule = Long.parseLong(sysConfigService.getConfigValueByConfigKey(SystemConfigConstant.LOGIN_EVERY_DAY));
        ShopIntegrationChangeHistory params;
        params = new ShopIntegrationChangeHistory();
        params.setMemberId(shopMember.getId());
        params.setChangeType(IntegrationChangeType.ADD.getCode());
        params.setChangeCount(rule);
        params.setOperateNote("每日登录");
        this.changeIntegration(params, IntegrationSourceType.LOGIN.getCode());
    }

    @Override
    public void getIntegrationByRegister(ShopMember shopMember) {
        Long rule = Long.parseLong(sysConfigService.getConfigValueByConfigKey(SystemConfigConstant.MEMBER_REGISTER));
        ShopIntegrationChangeHistory params;
        params = new ShopIntegrationChangeHistory();
        params.setMemberId(shopMember.getId());
        params.setChangeType(IntegrationChangeType.ADD.getCode());
        params.setChangeCount(rule);
        params.setOperateNote("注册");
        this.changeIntegration(params, IntegrationSourceType.REGISTER.getCode());
    }

    @Override
    public void getIntegrationByComment(Long memberId) {
        ShopMember shopMember = memberService.getById(memberId);
        Long rule = Long.parseLong(sysConfigService.getConfigValueByConfigKey(SystemConfigConstant.PRODUCT_COMMENT));
        ShopIntegrationChangeHistory params;
        params = new ShopIntegrationChangeHistory();
        params.setMemberId(shopMember.getId());
        params.setChangeType(IntegrationChangeType.ADD.getCode());
        params.setChangeCount(rule);
        params.setOperateNote("评论");
        this.changeIntegration(params, IntegrationSourceType.COMMENT.getCode());
    }

}



