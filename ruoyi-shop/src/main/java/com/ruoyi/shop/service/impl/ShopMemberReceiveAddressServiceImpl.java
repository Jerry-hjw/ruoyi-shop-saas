package com.ruoyi.shop.service.impl;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.ruoyi.shop.common.enums.AddressDefaultEnum;
import com.ruoyi.shop.domain.ShopMemberReceiveAddress;
import com.ruoyi.shop.mapper.ShopMemberReceiveAddressMapper;
import com.ruoyi.shop.service.IShopMemberReceiveAddressService;
import lombok.RequiredArgsConstructor;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.util.Date;
import java.util.List;

/**
 * 会员收货地址Service业务层处理
 *
 * @author ruoyi
 * @date 2021-03-09
 */
@Service
@RequiredArgsConstructor(onConstructor_ = @Autowired)
public class ShopMemberReceiveAddressServiceImpl extends ServiceImpl<ShopMemberReceiveAddressMapper, ShopMemberReceiveAddress> implements IShopMemberReceiveAddressService {

    private final ShopMemberReceiveAddressMapper shopMemberReceiveAddressMapper;

    @Override
    public void addReceiveAddress(ShopMemberReceiveAddress shopMemberReceiveAddress) {
        if (shopMemberReceiveAddress.getDefaultStatus() != null
                && shopMemberReceiveAddress.getDefaultStatus() == 1) {
            shopMemberReceiveAddressMapper.updateByDefaultSelected(0, shopMemberReceiveAddress.getMemberId());
        }
        shopMemberReceiveAddress.setCreateTime(new Date());
        shopMemberReceiveAddressMapper.insert(shopMemberReceiveAddress);
    }

    @Override
    public void modifyReceiveAddress(ShopMemberReceiveAddress shopMemberReceiveAddress) {
        if (shopMemberReceiveAddress.getDefaultStatus() != null
                && shopMemberReceiveAddress.getDefaultStatus() == 1) {
            shopMemberReceiveAddressMapper.updateByDefaultSelected(0, shopMemberReceiveAddress.getMemberId());
        }
        shopMemberReceiveAddressMapper.updateById(shopMemberReceiveAddress);
    }

    @Override
    public void deleteReceiveAddress(Long id) {
        shopMemberReceiveAddressMapper.deleteById(id);
    }

    @Override
    public List<ShopMemberReceiveAddress> getReceiveAddressList(Long memberId, Integer pageSize, Integer currentPage) {
        Integer pageSizeIn = 8;
        int currentPageIn = 0;
        if (pageSize != null) {
            pageSizeIn = pageSize;
        }
        if (currentPage != null) {
            currentPageIn = (currentPage - 1) * pageSizeIn;
        }
        Integer selected = shopMemberReceiveAddressMapper.getCountByMemberId(memberId);
        if (selected < 1) {
            List<ShopMemberReceiveAddress> list = shopMemberReceiveAddressMapper.getReceiveAddressList(memberId, 3, 1);
            if (list.size() > 0) {
                ShopMemberReceiveAddress shopMemberReceiveAddress = list.get(0);
                shopMemberReceiveAddress.setDefaultStatus(1);
                shopMemberReceiveAddressMapper.updateById(shopMemberReceiveAddress);
            }
            return shopMemberReceiveAddressMapper.getReceiveAddressList(memberId, pageSizeIn, currentPageIn);
        } else {
            return shopMemberReceiveAddressMapper.getReceiveAddressList(memberId, pageSizeIn, currentPageIn);
        }
    }

    @Override
    public ShopMemberReceiveAddress getAddressDefault(Long memberId) {
        LambdaQueryWrapper<ShopMemberReceiveAddress> queryWrapper = new LambdaQueryWrapper<>();
        queryWrapper.eq(ShopMemberReceiveAddress::getMemberId, memberId);
        queryWrapper.eq(ShopMemberReceiveAddress::getDefaultStatus, AddressDefaultEnum.TRUE.getCode());
        return this.getOne(queryWrapper);
    }

    @Override
    public boolean modifyReceiveAddressDefaultSetting(Long id, Long memberId, Integer defaultStatus) {
        //将其他的收货地址都改为为默认
        shopMemberReceiveAddressMapper.updateByDefaultSelected(0, memberId);
        //更改当前地址为默认
        return shopMemberReceiveAddressMapper.modifyReceiveAddressDefaultSetting(id, defaultStatus) > 0;
    }
}
