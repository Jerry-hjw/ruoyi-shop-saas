package com.ruoyi.shop.service;

import com.baomidou.mybatisplus.extension.service.IService;
import com.ruoyi.common.core.page.TableDataInfo;
import com.ruoyi.shop.common.exception.IntegrationException;
import com.ruoyi.shop.domain.ShopIntegrationChangeHistory;
import com.ruoyi.shop.domain.ShopMember;
import com.ruoyi.shop.domain.ShopOrder;
import com.ruoyi.shop.model.ShopIntegrationChangeHistoryModel;

import java.util.List;

/**
 * 积分历史记录Service接口
 *
 * @author ruoyi
 * @date 2021-03-29
 */
public interface IShopIntegrationChangeHistoryService extends IService<ShopIntegrationChangeHistory> {

    List<ShopIntegrationChangeHistoryModel> getIntegrationChangeHistoryList(ShopIntegrationChangeHistoryModel params);

    TableDataInfo getIntegrationChangeHistoryTableDataInfo(ShopIntegrationChangeHistoryModel params, Integer pageSize, Integer currentPage);

    void changeIntegration(ShopIntegrationChangeHistory params, Integer sourceType) throws IntegrationException;

    /**
     * 购物返回积分
     * @param shopOrder 订单
     */
    void shopRebate(ShopOrder shopOrder);

    /**
     * 下单或取消订单时的积分变动
     * @param shopOrder 订单
     * @param sourceType 增加或者减少
     */
    void shopConsume(ShopOrder shopOrder,Integer sourceType);

    void getIntegrationByLogin(ShopMember shopMember);

    void getIntegrationByRegister(ShopMember shopMember);

    void getIntegrationByComment(Long memberId);

}
