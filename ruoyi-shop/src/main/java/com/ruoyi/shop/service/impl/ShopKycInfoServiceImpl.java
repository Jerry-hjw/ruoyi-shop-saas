package com.ruoyi.shop.service.impl;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.ruoyi.shop.common.enums.AddressDefaultEnum;
import com.ruoyi.shop.domain.ShopKycInfo;
import com.ruoyi.shop.domain.ShopMember;
import com.ruoyi.shop.mapper.ShopKycInfoMapper;
import com.ruoyi.shop.service.IShopKycInfoService;
import com.ruoyi.shop.service.IShopMemberService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.util.Date;
import java.util.List;


/**
 * 实名注册Service业务层处理
 *
 * @author ruoyi
 * @date 2021-03-16
 */
@Service
public class ShopKycInfoServiceImpl extends ServiceImpl<ShopKycInfoMapper, ShopKycInfo> implements IShopKycInfoService {

    @Autowired
    private IShopMemberService shopMemberService;

    @Override
    public void addKYCInfo(ShopKycInfo shopKycInfo) {
        shopKycInfo.setDefaultSelected(0);
        shopKycInfo.setCreateTime(new Date());
        LambdaQueryWrapper<ShopKycInfo> lqwKycInfo = new LambdaQueryWrapper<>();
        lqwKycInfo.eq(ShopKycInfo::getMemberId, shopKycInfo.getMemberId());
        List<ShopKycInfo> kycInfos = this.list(lqwKycInfo);
        if (kycInfos.size() == 0) {
            shopKycInfo.setDefaultSelected(1);
        }
        baseMapper.insert(shopKycInfo);
    }

    @Override
    public void modifyKYCInfo(ShopKycInfo shopKycInfo) {
//        if (shopKycInfo.getDefaultSelected()!=null
//                &&shopKycInfo.getDefaultSelected().equals(1)){
//            shopKycInfoMapper.updateByDefaultSelected(0,shopKycInfo.getMemberId().toString());
//        }
        baseMapper.updateAll(shopKycInfo);

    }

    @Override
    public List<ShopKycInfo> getKYCInfoList(String memberId, Integer pageSize, Integer currentPage) {
        Integer pageSizeIn = 8;
        int currentPageIn = 0;
        if (pageSize != null) {
            pageSizeIn = pageSize;
        }
        if (currentPage != null) {
            currentPageIn = (currentPage - 1) * pageSizeIn;
        }
        Integer selected = baseMapper.getKYCInfoByDefaultSelectedList(memberId);
        if (selected < 1) {
            List<ShopKycInfo> list = baseMapper.getKYCInfoList(memberId, 3, 1);
            if (list.size() > 0) {
                ShopKycInfo shopKycInfo = list.get(0);
                shopKycInfo.setDefaultSelected(1);
                baseMapper.updateAll(shopKycInfo);
            }
            return baseMapper.getKYCInfoList(memberId, pageSizeIn, currentPageIn);
        } else {
            return baseMapper.getKYCInfoList(memberId, pageSizeIn, currentPageIn);
        }
    }

    @Override
    public ShopKycInfo getAddressDefault(Long memberId) {
        LambdaQueryWrapper<ShopKycInfo> queryWrapper = new LambdaQueryWrapper<>();
        queryWrapper.eq(ShopKycInfo::getMemberId, memberId);
        queryWrapper.eq(ShopKycInfo::getDefaultSelected, AddressDefaultEnum.TRUE.getCode());
        ShopKycInfo shopKycInfo = this.getOne(queryWrapper);
        if (shopKycInfo != null) {
            return shopKycInfo;
        }
        queryWrapper = new LambdaQueryWrapper<>();
        queryWrapper.eq(ShopKycInfo::getMemberId, memberId);
        List<ShopKycInfo> shopKycInfoList = this.list(queryWrapper);
        if (shopKycInfoList.size() == 1) {
            shopKycInfo = shopKycInfoList.get(0);
        }
        return shopKycInfo;
    }

    @Override
    public boolean updateDefault(Long id, Integer defaultSelected, Long memberId) {
        baseMapper.updateByDefaultSelected(0, memberId.toString());
        return baseMapper.modifyKYCInfoDefaultSetting(id, defaultSelected) > 0;
    }

    @Override
    public Integer cardSizeByMemberId(Long memberId) {
        return this.count(new LambdaQueryWrapper<ShopKycInfo>().eq(ShopKycInfo::getMemberId, memberId));
    }

    @Override
    public void updateRealNameByMemberId(Long memberId) {
        ShopMember shopMember = shopMemberService.getById(memberId);
        baseMapper.updateRealNameByMemberId(memberId, shopMember.getRealName(), shopMember.getCardNumber());
    }
}
