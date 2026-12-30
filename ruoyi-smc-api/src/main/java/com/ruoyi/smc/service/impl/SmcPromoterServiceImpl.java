package com.ruoyi.smc.service.impl;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.core.conditions.update.LambdaUpdateWrapper;
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.github.pagehelper.PageHelper;
import com.github.pagehelper.PageInfo;
import com.ruoyi.common.annotation.DataSource;
import com.ruoyi.common.core.page.TableDataInfo;
import com.ruoyi.common.enums.DataSourceType;
import com.ruoyi.shop.domain.ShopPromoter;
import com.ruoyi.smc.mapper.SmcPromoterMapper;
import com.ruoyi.smc.model.SmcPromoterModel;
import com.ruoyi.smc.model.SmcPromoterStatisticsModel;
import com.ruoyi.smc.service.ISmcPromoterService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.util.Date;
import java.util.List;

@Service
public class SmcPromoterServiceImpl extends ServiceImpl<SmcPromoterMapper, ShopPromoter> implements ISmcPromoterService{

    @Autowired
    private SmcPromoterMapper promoterMapper;

    @Override
    public ShopPromoter getPromoter(Long memberId, Long distributorId) {
        return selectPromoter(memberId, distributorId);
    }

    @Override
    public ShopPromoter getPromoterByCode(String code) {
        LambdaQueryWrapper<ShopPromoter> queryWrapper = new LambdaQueryWrapper<>();
        queryWrapper.eq(ShopPromoter::getPromotionCode,code);
        queryWrapper.eq(ShopPromoter::getStatus, 1);
        return this.getOne(queryWrapper);
    }



    @Override
    public ShopPromoter getEnablePromoter(Long memberId) {
        return selectEnablePromoter(memberId);
    }


    @Override
    public boolean checkIsInDistributor(Long distributorId, String code) {
        String promoterId = promoterMapper.checkIsInDistributor(distributorId, code);
        return promoterId != null;
    }

    @Override
    public boolean updateById(String id, Integer status) {
        return updatePromoter(id, status);
    }

    @Override
    public TableDataInfo getPromoterList(Long distributorId, String searchValue, Integer pageIndex, Integer pageSize) {
        return getPromoter(distributorId, searchValue, pageIndex, pageSize);
    }


    @Override
    public TableDataInfo getPromoterStatisticsList(Long distributorId, Date startTime, Date endTime, String searchValue, Boolean isSortByPriceDesc, Boolean isSortByCommissionDesc, Integer pageIndex, Integer pageSize) {
        return getPromoterStatistics(distributorId, startTime, endTime, searchValue, isSortByPriceDesc, isSortByCommissionDesc, pageIndex, pageSize);
    }


    @Override
    public boolean insertPromoter(String id, Long memberId, Long distributorId, String promotionCode, String name) {
        return insertObj(id, memberId, distributorId, promotionCode, name);
    }


    //===================================private===============================
    private ShopPromoter selectEnablePromoter(Long memberId){
        LambdaQueryWrapper<ShopPromoter> queryWrapper = new LambdaQueryWrapper<>();
        queryWrapper.eq(ShopPromoter::getMemberId,memberId);
        queryWrapper.eq(ShopPromoter::getStatus, 1);
        return this.getOne(queryWrapper);
    }

    private ShopPromoter selectPromoter(Long memberId, Long distributorId){
        LambdaQueryWrapper<ShopPromoter> queryWrapper = new LambdaQueryWrapper<>();
        queryWrapper.eq(ShopPromoter::getMemberId,memberId);
        queryWrapper.eq(ShopPromoter::getDistributorId, distributorId);
        return this.getOne(queryWrapper);
    }


    private boolean updatePromoter(String id, Integer status){
        LambdaUpdateWrapper<ShopPromoter> updateWrapper = new LambdaUpdateWrapper<>();
        updateWrapper.set(ShopPromoter::getStatus, status);
        updateWrapper.eq(ShopPromoter::getId,id);
        return this.update(updateWrapper);
    }

    private TableDataInfo getPromoter(Long distributorId, String searchValue, Integer pageIndex, Integer pageSize){
        if (pageIndex != null && pageSize != null) {
            PageHelper.startPage(pageIndex, pageSize);
        }

        TableDataInfo table = new TableDataInfo();
        List<SmcPromoterModel> list = promoterMapper.getPromoterList(distributorId, searchValue);
        table.setRows(list);
        table.setTotal(new PageInfo(list).getTotal());
        return table;
    }

    private TableDataInfo getPromoterStatistics(Long distributorId, Date startTime, Date endTime, String searchValue, Boolean isSortByPriceDesc, Boolean isSortByCommissionDesc, Integer pageIndex, Integer pageSize){
        if (pageIndex != null && pageSize != null) {
            PageHelper.startPage(pageIndex, pageSize);
        }

        TableDataInfo table = new TableDataInfo();
        List<SmcPromoterStatisticsModel> list = promoterMapper.getPromoterStatisticsList(distributorId, startTime, endTime, searchValue, isSortByPriceDesc, isSortByCommissionDesc);
        table.setRows(list);
        table.setTotal(new PageInfo(list).getTotal());
        return table;
    }

    private boolean insertObj(String id, Long memberId, Long distributorId, String promotionCode, String name) {
        ShopPromoter promoter = new ShopPromoter();
        promoter.setId(id);
        promoter.setMemberId(memberId);
        promoter.setDistributorId(distributorId);
        promoter.setPromotionCode(promotionCode);
        promoter.setStatus(1);
        promoter.setName(name);
        return  promoterMapper.insertPromoter(promoter) > 0;
    }
}
