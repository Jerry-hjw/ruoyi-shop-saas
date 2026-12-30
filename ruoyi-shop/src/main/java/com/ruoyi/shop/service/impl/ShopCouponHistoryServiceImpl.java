package com.ruoyi.shop.service.impl;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.core.conditions.query.QueryWrapper;
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.github.pagehelper.PageHelper;
import com.github.pagehelper.PageInfo;
import com.ruoyi.common.core.domain.AjaxResult;
import com.ruoyi.common.core.page.TableDataInfo;
import com.ruoyi.shop.common.enums.*;
import com.ruoyi.shop.domain.ShopCoupon;
import com.ruoyi.shop.domain.ShopCouponHistory;
import com.ruoyi.shop.domain.ShopMember;
import com.ruoyi.shop.domain.ShopOrder;
import com.ruoyi.shop.form.ShopCouponForm;
import com.ruoyi.shop.mapper.ShopCouponHistoryMapper;
import com.ruoyi.shop.model.H5ShopCouponModel;
import com.ruoyi.shop.model.coupon.PosCouponInfoModel;
import com.ruoyi.shop.model.coupon.ShopCouponHistoryModel;
import com.ruoyi.shop.model.order.PlaceOrderModel;
import com.ruoyi.shop.service.IShopCouponHistoryService;
import com.ruoyi.shop.service.IShopCouponService;
import com.ruoyi.shop.service.IShopMemberService;
import com.ruoyi.shop.utils.CommonUtils;
import org.apache.commons.lang3.StringUtils;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.Date;
import java.util.List;

/**
 * 优惠券使用、领取历史Service业务层处理
 *
 * @author ruoyi
 * @date 2021-02-26
 */
@Service
public class ShopCouponHistoryServiceImpl extends ServiceImpl<ShopCouponHistoryMapper, ShopCouponHistory> implements IShopCouponHistoryService {

    @Autowired
    private IShopMemberService shopMemberService;

    @Autowired
    private IShopCouponService shopCouponService;

    @Override
    public List<ShopCouponHistory> getCouponHistoryList(ShopCouponHistory couponHistory) {
        LambdaQueryWrapper<ShopCouponHistory> lqw = new LambdaQueryWrapper<>();
        lqw.eq(ShopCouponHistory::getCouponId, couponHistory.getCouponId());
        if (StringUtils.isNotBlank(couponHistory.getOrderSn())) {
            lqw.like(ShopCouponHistory::getOrderSn, couponHistory.getOrderSn());
        }
        if (couponHistory.getUseStatus() != null) {
            lqw.eq(ShopCouponHistory::getUseStatus, couponHistory.getUseStatus());
        }
        if (couponHistory.getFetchType() != null) {
            lqw.eq(ShopCouponHistory::getFetchType, couponHistory.getFetchType());
        }
        List<ShopCouponHistory> list = super.list(lqw);
        for (ShopCouponHistory h : list) {
            Long memberId = h.getMemberId();
            ShopMember member = shopMemberService.getById(memberId);
            String phone = member.getPhone();
            h.setPhone(phone);
        }
        return list;
    }

    @Override
    public Integer countMemberCoupon(Long memberId, Integer h5CouponStatus) {
        Integer[] platforms;
        boolean isMoblie = CommonUtils.JudgeIsMoblie();
        if (isMoblie) { //0,1
            platforms = new Integer[]{CouponPlatformEnum.ALL.getCode(), CouponPlatformEnum.APP.getCode()};
        } else { //0,2
            platforms = new Integer[]{CouponPlatformEnum.ALL.getCode(), CouponPlatformEnum.PC.getCode()};
        }
        //-1 0 1 2
        Integer couponStatus;
        if (h5CouponStatus == H5CouponStatusEnum.STOPPED.getCode().intValue()) { //-1 已停用
            couponStatus = CouponStatusEnum.STOPPED.getCode();  //0停用
        } else {
            couponStatus = CouponStatusEnum.OPENING.getCode(); //1.启用
            //已过期的优惠只能是未使用并且启用状态下
            if (h5CouponStatus == H5CouponStatusEnum.OUT_OF_DATE.getCode().intValue()) {
                h5CouponStatus = H5CouponStatusEnum.NOT_USE.getCode();
                return this.baseMapper.countCouponHistoryByCurrentTime(couponStatus, memberId, platforms, h5CouponStatus);
            }
        }
        return this.baseMapper.countCouponHistoryByStatus(couponStatus, memberId, platforms, h5CouponStatus);
    }

    @Override
    public TableDataInfo getCouponTableDataInfo(Long memberId, Integer h5CouponStatus, Integer pageSize, Integer currentPage) {
        if (pageSize != null && currentPage != null) {
            PageHelper.startPage(currentPage, pageSize);
        }
        TableDataInfo rspData = new TableDataInfo();
        List<H5ShopCouponModel> list;
        ShopCouponForm shopCouponForm = new ShopCouponForm();
        shopCouponForm.setMemberId(memberId);
        boolean isMoblie = CommonUtils.JudgeIsMoblie();
        if (isMoblie) {
            shopCouponForm.setPlatform(new Integer[]{CouponPlatformEnum.ALL.getCode(), CouponPlatformEnum.APP.getCode()});
        } else {
            shopCouponForm.setPlatform(new Integer[]{CouponPlatformEnum.ALL.getCode(), CouponPlatformEnum.PC.getCode()});
        }
        //0 1 2 -1
        if (h5CouponStatus == H5CouponStatusEnum.USED.getCode().intValue()
                || h5CouponStatus == H5CouponStatusEnum.OUT_OF_DATE.getCode().intValue()
        ) { //已使用 或者已过期
            shopCouponForm.setUseStatus(h5CouponStatus);
            if (h5CouponStatus == H5CouponStatusEnum.USED.getCode().intValue()) {
                list = this.baseMapper.selectH5ShopCouponModelList(shopCouponForm);
            } else
                list = this.baseMapper.selectH5ShopCouponModelListByTime(shopCouponForm);
        } else {
            Integer couponStatus;//停用启用状态 0 ,1
            if (h5CouponStatus == H5CouponStatusEnum.STOPPED.getCode().intValue()) { //-1停用 1 启动
                couponStatus = CouponStatusEnum.STOPPED.getCode();
            } else {
                shopCouponForm.setUseStatus(h5CouponStatus);
                couponStatus = CouponStatusEnum.OPENING.getCode();
            }
            shopCouponForm.setCouponStatus(couponStatus);
            list = this.baseMapper.selectH5ShopCouponModelList(shopCouponForm);
        }

        rspData.setRows(list);
        rspData.setTotal(new PageInfo<>(list).getTotal());
        return rspData;
    }

    @Override
    public List<ShopCouponHistory> getAllShopCouponHistory() {
        return baseMapper.getAllShopCouponHistory();
    }

    @Override
    public List<ShopCouponHistoryModel> getUsedCouponHistory(Long memberId, Integer useStatus) {
        return baseMapper.getUsedCouponHistory(memberId, useStatus);
    }

    @Override
    public List<ShopCouponHistoryModel> getCouponByStatusAndType(Long memberId, Integer useStatus, Integer type) {
        return baseMapper.getCouponByStatusAndType(memberId, useStatus, type);
    }


    @Override
    public boolean saveShopCouponHistory(Long memberId, ShopCoupon shopCoupon) {
        ShopMember shopMember = shopMemberService.getById(memberId);
        ShopCouponHistory shopCouponHistory = new ShopCouponHistory();
        shopCouponHistory.setCouponId(shopCoupon.getId());
        shopCouponHistory.setCouponCode(shopCoupon.getCode());
        shopCouponHistory.setCreateTime(new Date());
        shopCouponHistory.setMemberId(shopMember.getId());
        shopCouponHistory.setMemberNickname(shopMember.getNickname());
        shopCouponHistory.setFetchType(CouponFetchTypeEnum.INITIATIVE.getCode());
        shopCouponHistory.setUseStatus(CouponUseStatus.UNUSED.getCode());
        return this.save(shopCouponHistory);
    }

    @Override
    public void updateByPlaceOrder(ShopOrder shopOrder, PlaceOrderModel placeOrderModel) {
        if (placeOrderModel.getMemberCouponModel() != null && placeOrderModel.getMemberCouponModel().getMemberCouponId() != null) {
            this.updateByPlaceOrderId(placeOrderModel.getMemberCouponModel().getMemberCouponId(), shopOrder);
            shopCouponService.updateByCount(shopCouponService.getById(placeOrderModel.getMemberCouponModel().getCouponId()), 1L, CouponUpdateType.USE.getCode());
        }
        if (placeOrderModel.getMemberShipCouponModel() != null && placeOrderModel.getMemberShipCouponModel().getMemberCouponId() != null) {
            this.updateByPlaceOrderId(placeOrderModel.getMemberShipCouponModel().getMemberCouponId(), shopOrder);
            shopCouponService.updateByCount(shopCouponService.getById(placeOrderModel.getMemberShipCouponModel().getCouponId()), 1L, CouponUpdateType.USE.getCode());
        }
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public AjaxResult grantExclusiveCoupon(String couponId, int number, String phone) {
        ShopMember shopMember = shopMemberService.getOne(new QueryWrapper<ShopMember>().eq("phone", phone));
        if (shopMember == null) {
            return AjaxResult.error("该会员不存在");
        }
        ShopCoupon shopCoupon = shopCouponService.getById(couponId);
        if (shopCoupon == null) {
            return AjaxResult.error("优惠券不存在");
        }
        if (shopCoupon.getCount() < number) {
            return AjaxResult.error("该优惠券只剩下" + shopCoupon.getCount() + "张");
        }
        if (shopCoupon.getPerLimit() < number) {
            return AjaxResult.error("该优惠券每人限领" + shopCoupon.getPerLimit() + "张");
        }
        if (shopCoupon.getEndTime().getTime() < new Date().getTime()) {
            return AjaxResult.error("该优惠已过期,不能继续发放");
        }
        if (shopCoupon.getStatus() == 0) {
            return AjaxResult.error("该优惠券已停用,不能继续发放");
        }
        if (shopCoupon.getAuditStatus() == 0) {
            return AjaxResult.error("该优券已过期,不能继续发放");
        }
        QueryWrapper<ShopCouponHistory> shopCouponHistoryQueryWrapper = new QueryWrapper<>();
        shopCouponHistoryQueryWrapper.eq("coupon_id", couponId)
                .eq("member_id", shopMember.getId());
        List<ShopCouponHistory> usedCouponHistory = this.baseMapper.selectList(shopCouponHistoryQueryWrapper);
        if (usedCouponHistory.size() + number > shopCoupon.getPerLimit()) {
            return AjaxResult.error("该会员已经领取" + usedCouponHistory.size() + "张优惠券,不能继续发放" + number + "张优惠券!");
        }
        for (int i = 0; i < number; i++) {
            ShopCouponHistory shopCouponHistory = new ShopCouponHistory();
            shopCouponHistory.setCouponId(shopCoupon.getId())
                    .setCreateTime(new Date())
                    .setFetchType(0)
                    .setPhone(phone)
                    .setUseStatus(0)
                    .setMemberId(shopMember.getId())
                    .setMemberNickname(shopMember.getNickname());
            this.baseMapper.insert(shopCouponHistory);
        }
        shopCoupon.setCount(shopCoupon.getCount() - number)
                .setReceiveCount(shopCoupon.getReceiveCount() + number);
        this.shopCouponService.updateById(shopCoupon);
        return AjaxResult.success();
    }

    @Override
    public PosCouponInfoModel getCouponInfoByMemberIdAndHistoryId(Long memberId, Long historyId) {
        return baseMapper.getCouponInfoByMemberIdAndHistoryId(memberId, historyId);
    }

    public void updateByPlaceOrderId(Long id, ShopOrder shopOrder) {
        ShopCouponHistory shopCouponHistory = this.getById(id);
        shopCouponHistory.setUseStatus(CouponUseStatus.USED.getCode());
        shopCouponHistory.setOrderId(shopOrder.getId());
        shopCouponHistory.setOrderSn(shopOrder.getOrderSn());
        shopCouponHistory.setUseTime(new Date());
        this.updateById(shopCouponHistory);
    }
}





