package com.ruoyi.shop.service;

import com.baomidou.mybatisplus.extension.service.IService;
import com.ruoyi.shop.domain.ShopMemberReceiveAddress;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

/**
 * 会员收货地址Service接口
 *
 * @author ruoyi
 * @date 2021-03-09
 */
public interface IShopMemberReceiveAddressService extends IService<ShopMemberReceiveAddress> {

    /**
     * 添加收货地址
     * @param shopMemberReceiveAddress
     */
    void addReceiveAddress(ShopMemberReceiveAddress shopMemberReceiveAddress);

    /**
     * 修改收货地址
     * @param shopMemberReceiveAddress
     */
    void modifyReceiveAddress(ShopMemberReceiveAddress shopMemberReceiveAddress);

    /**
     * 删除收货地址
     * @param id
     */
    void deleteReceiveAddress(Long id);

    /**
     * 查询收货地址
     * @param memberId
     * @param pageSize
     * @param currentPage
     * @return
     */
    List<ShopMemberReceiveAddress> getReceiveAddressList(Long memberId, Integer pageSize, Integer currentPage);

    /**
     * 获取默认地址
     */
    ShopMemberReceiveAddress getAddressDefault(Long memberId);

    /**
     * 将指定地址设置成默认
     */
    @Transactional
    boolean modifyReceiveAddressDefaultSetting(Long id,Long memberId,Integer defaultStatus);

}
