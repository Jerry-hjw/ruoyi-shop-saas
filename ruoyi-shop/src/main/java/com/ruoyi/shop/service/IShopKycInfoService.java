package com.ruoyi.shop.service;


import com.baomidou.mybatisplus.extension.service.IService;
import com.ruoyi.shop.domain.ShopKycInfo;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

/**
 * 实名注册Service接口
 *
 * @author ruoyi
 * @date 2021-03-16
 */
public interface IShopKycInfoService extends IService<ShopKycInfo> {
    void addKYCInfo(ShopKycInfo shopKycInfo);

    @Transactional
    void modifyKYCInfo(ShopKycInfo shopKycInfo);


    List<ShopKycInfo> getKYCInfoList(String memberId,Integer pageSize,Integer currentPage);

    /**
     * 获取默认身份认证
     * @param memberId 会员ID
     * @return
     */
    ShopKycInfo getAddressDefault(Long memberId);

    boolean updateDefault(Long id,Integer defaultSelected,Long memberId);

    /**
     * 通过memberID获取绑定的银行卡数量
     */
    Integer cardSizeByMemberId(Long memberId);

    /**
     * 根据memberId批量更新证件名称和证件号码
     */
    void updateRealNameByMemberId(Long memberId);

}
