package com.ruoyi.shop.controller;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.ruoyi.common.annotation.Log;
import com.ruoyi.common.core.controller.BaseController;
import com.ruoyi.common.core.domain.AjaxResult;
import com.ruoyi.common.core.page.TableDataInfo;
import com.ruoyi.common.enums.BusinessType;
import com.ruoyi.common.utils.DateUtils;
import com.ruoyi.common.utils.StringUtils;
import com.ruoyi.common.utils.poi.ExcelUtil;
import com.ruoyi.shop.common.enums.CouponTypeEnum;
import com.ruoyi.shop.domain.ShopCoupon;
import com.ruoyi.shop.domain.ShopCouponHistory;
import com.ruoyi.shop.service.*;
import lombok.RequiredArgsConstructor;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;

import java.util.HashMap;
import java.util.List;
import java.util.Map;

/**
 * 優惠券Controller
 *
 * @author ruoyi
 * @date 2020-12-22
 */
@RequiredArgsConstructor(onConstructor_ = @Autowired)
@RestController
@RequestMapping("/shop/coupon")
public class ShopCouponController extends BaseController {

    private final IShopCouponService shopCouponService;
    private final IShopCouponProductCategoryRelationService shopCouponProductCategoryRelationService;
    private final IShopCouponBrandRelationService shopCouponBrandRelationService;
    private final IShopCouponProductRelationService shopCouponProductRelationService;
    private final IShopCouponHistoryService shopCouponHistoryService;

    /**
     * 查询優惠券列表
     */
    @PreAuthorize("@ss.hasPermi('shop:coupon:list')")
    @GetMapping("/list")
    public TableDataInfo list(ShopCoupon shopCoupon) {
        startPage();

        LambdaQueryWrapper<ShopCoupon> lqw = new LambdaQueryWrapper<>();
        //优惠券名称
        if (StringUtils.isNotBlank(shopCoupon.getName())) {
            lqw.like(ShopCoupon::getName, shopCoupon.getName());
        }
        //优惠券类型
        if (shopCoupon.getType() != null) {
            lqw.eq(ShopCoupon::getType, shopCoupon.getType());
        }
        /*
         * 优惠券获取类型；0->全场赠券；1->会员赠券；2->购物赠券；3->注册赠券 （1 2暂不用 20210415）
         */
        if (shopCoupon.getGainType() != null) {
            lqw.eq(ShopCoupon::getGainType, shopCoupon.getGainType());
        }
        /*
         * 优惠类型：0->固定面值满减；1->满件折 2->满额折
         */
        if (shopCoupon.getDiscountType() != null) {
            lqw.eq(ShopCoupon::getDiscountType, shopCoupon.getDiscountType());
            lqw.eq(ShopCoupon::getType, CouponTypeEnum.NORMAL.getCode());
        }
        //审核状态
        if (shopCoupon.getAuditStatus() != null) {
            lqw.eq(ShopCoupon::getAuditStatus, shopCoupon.getAuditStatus());
        }
        //0停用 1启用
        if (shopCoupon.getStatus() != null) {
            lqw.eq(ShopCoupon::getStatus, shopCoupon.getStatus());
        }
        if (shopCoupon.getDueTimeStatus() != null) {
            String yesterday = DateUtils.getYesterday();
            if (shopCoupon.getDueTimeStatus() == 0) {
                lqw.apply(" end_time > '" + yesterday + "'");
            } else {
                lqw.apply(" end_time < '" + yesterday + "'");
            }
        }
        lqw.orderByDesc(ShopCoupon::getCreateTime);

        List<ShopCoupon> list = shopCouponService.list(lqw);
        return getDataTable(list);
    }

    /**
     * 导出優惠券列表
     */
    @PreAuthorize("@ss.hasPermi('shop:coupon:export')")
    @Log(title = "優惠券", businessType = BusinessType.EXPORT)
    @GetMapping("/export")
    public AjaxResult export(ShopCoupon shopCoupon) {
        LambdaQueryWrapper<ShopCoupon> lqw = new LambdaQueryWrapper<>(shopCoupon);
        List<ShopCoupon> list = shopCouponService.list(lqw);
        ExcelUtil<ShopCoupon> util = new ExcelUtil<>(ShopCoupon.class);
        return util.exportExcel(list, "coupon");
    }

    /**
     * 获取優惠券详细信息（form 回显）
     */
    @PreAuthorize("@ss.hasPermi('shop:coupon:query')")
    @GetMapping(value = "/{id}")
    public AjaxResult getInfo(@PathVariable("id") Long id) {
        Map<String, Object> resultMap = new HashMap<>();

        ShopCoupon coupon = this.shopCouponService.getById(id);
//        Date[] timeArr = new Date[2];
//        timeArr[0] = coupon.getStartTime();
//        timeArr[1] = coupon.getEndTime();
//        coupon.setTimeArr(timeArr);
        resultMap.put("coupon", coupon);

        resultMap.put("productRelationList", this.shopCouponProductRelationService.getListByCouponId(id));
        resultMap.put("productCategoryRelationList", this.shopCouponProductCategoryRelationService.getListByCouponId(id));
        resultMap.put("brandRelationList", this.shopCouponBrandRelationService.getListByCouponId(id));
        return AjaxResult.success(resultMap);
    }

    /**
     * 新增優惠券
     */
    @PreAuthorize("@ss.hasPermi('shop:coupon:add')")
    @Log(title = "優惠券", businessType = BusinessType.INSERT)
    @PostMapping
    public AjaxResult add(@RequestBody ShopCoupon shopCoupon) {
        return toAjax(shopCouponService.saveCoupon(shopCoupon) ? 1 : 0);
    }

    /**
     * 修改優惠券
     */
    @PreAuthorize("@ss.hasPermi('shop:coupon:edit')")
    @Log(title = "優惠券", businessType = BusinessType.UPDATE)
    @PutMapping
    public AjaxResult edit(@RequestBody ShopCoupon shopCoupon) {
        return toAjax(shopCouponService.updateCoupon(shopCoupon) ? 1 : 0);
    }

    /**
     * 审核優惠券
     */
    @PreAuthorize("@ss.hasPermi('shop:coupon:audit')")
    @Log(title = "優惠券", businessType = BusinessType.UPDATE)
    @RequestMapping(value = "/audit")
    public AjaxResult audit(@RequestBody ShopCoupon shopCoupon) {
        return toAjax(shopCouponService.updateById(shopCoupon) ? 1 : 0);
    }

//    /**
//     * 删除優惠券
//     */
//    @PreAuthorize("@ss.hasPermi('shop:coupon:remove')")
//    @Log(title = "優惠券", businessType = BusinessType.DELETE)
//    @DeleteMapping("/{ids}")
//    public AjaxResult remove(@PathVariable Long[] ids) {
//        return toAjax(shopCouponService.removeByIds(Arrays.asList(ids)) ? 1 : 0);
//    }

    /**
     * 删除優惠券
     */
    @PreAuthorize("@ss.hasPermi('shop:coupon:remove')")
    @Log(title = "優惠券", businessType = BusinessType.DELETE)
    @DeleteMapping("/{id}")
    public AjaxResult remove(@PathVariable("id") Long id) {
        return toAjax(shopCouponService.deleteById(id));
    }

    /**
     * 優惠券详细
     */
    @PreAuthorize("@ss.hasPermi('shop:coupon:list')")
    @GetMapping(value = "/details/{id}")
    public AjaxResult details(@PathVariable("id") Long id) {
        return AjaxResult.success(shopCouponService.getById(id));
    }

    /**
     * 获優惠券獲取歷史
     */
    @GetMapping(value = "/history")
    public TableDataInfo getCouponHistoryList(ShopCouponHistory shopCouponHistory) {
        startPage();
        List<ShopCouponHistory> couponHistoryList = this.shopCouponHistoryService.getCouponHistoryList(shopCouponHistory);
        return getDataTable(couponHistoryList);
    }

    /**
     * 修改优惠券状态
     */
    @PutMapping(value = "/changeCouponStatus")
    public AjaxResult changeCouponStatus(@RequestBody ShopCoupon form) {
        ShopCoupon coupon = this.shopCouponService.getById(form.getId());
        coupon.setStatus(form.getStatus());
        this.shopCouponService.updateById(coupon);
        return AjaxResult.success();
    }

    // 为会员发放优惠券
    @PostMapping("/grantExclusiveCoupon")
    public AjaxResult grantExclusiveCoupon(@RequestBody Map<String,Object> map){
        String couponId = (String) map.get("couponId");
        Integer number = (Integer) map.get("number");
        String phone = (String) map.get("phone");
        System.out.println(couponId);
        System.out.println(number);
        System.out.println(phone);
        return this.shopCouponHistoryService.grantExclusiveCoupon(couponId,number,phone);
    }
}
