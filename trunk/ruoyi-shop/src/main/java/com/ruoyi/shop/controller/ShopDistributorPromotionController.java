package com.ruoyi.shop.controller;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.ruoyi.common.annotation.Log;
import com.ruoyi.common.core.controller.BaseController;
import com.ruoyi.common.core.domain.AjaxResult;
import com.ruoyi.common.core.domain.model.LoginUser;
import com.ruoyi.common.core.page.TableDataInfo;
import com.ruoyi.common.enums.BusinessType;
import com.ruoyi.common.utils.poi.ExcelUtil;
import com.ruoyi.framework.web.service.TokenService;
import com.ruoyi.shop.common.enums.DistributorPromotionApprovalStatusEnum;
import com.ruoyi.shop.common.enums.DistributorPromotionStatusEnum;
import com.ruoyi.shop.common.enums.DistributorPromotionTypeEnum;
import com.ruoyi.shop.domain.ShopDistributorPromotion;
import com.ruoyi.shop.domain.ShopProductDetail;
import com.ruoyi.shop.model.DistributorPromotionModel;
import com.ruoyi.shop.service.IShopDistributorPromotionService;
import com.ruoyi.shop.service.IShopProductDetailService;
import lombok.RequiredArgsConstructor;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;

import javax.servlet.http.HttpServletRequest;
import java.util.Arrays;
import java.util.Date;
import java.util.List;

/**
 * 【分销商促销】Controller
 *
 * @author ruoyi
 * @date 2021-11-17
 */
@RequiredArgsConstructor(onConstructor_ = @Autowired)
@RestController
@RequestMapping("/shop/distributorPromotion" )
public class ShopDistributorPromotionController extends BaseController {
    private final IShopDistributorPromotionService iShopDistributorPromotionService;
    private final IShopProductDetailService shopProductDetailService;
    private final TokenService tokenService;
    /**
     * 查询【分销商促销】列表
     */
    @PreAuthorize("@ss.hasPermi('shop:distributorPromotion:list')")
    @GetMapping("/list")
    public TableDataInfo list(DistributorPromotionModel distributorPromotionModel)
    {
        startPage();
        List<DistributorPromotionModel> list = iShopDistributorPromotionService.getList(distributorPromotionModel);
        return getDataTable(list);
    }

    /**
     * 导出【分销商促销】列表
     */
    @PreAuthorize("@ss.hasPermi('shop:distributorPromotion:export')" )
    @Log(title = "【导出分销商促销列表】" , businessType = BusinessType.EXPORT)
    @GetMapping("/export" )
    public AjaxResult export(ShopDistributorPromotion shopDistributorPromotion) {
        LambdaQueryWrapper<ShopDistributorPromotion> lqw = new LambdaQueryWrapper<>(shopDistributorPromotion);
        List<ShopDistributorPromotion> list = iShopDistributorPromotionService.list(lqw);
        ExcelUtil<ShopDistributorPromotion> util = new ExcelUtil<>(ShopDistributorPromotion. class);
        return util.exportExcel(list, "promotion" );
    }

    /**
     * 获取【分销商促销】详细信息
     */
    @PreAuthorize("@ss.hasPermi('shop:distributorPromotion:query')" )
    @GetMapping(value = "/{id}" )
    public AjaxResult getInfo(@PathVariable("id" ) Long id) {
        DistributorPromotionModel distributorPromotionModel = iShopDistributorPromotionService.getDetail(id);
        return AjaxResult.success(distributorPromotionModel);
    }

    /**
     * 新增【分销商促销】
     */
    @PreAuthorize("@ss.hasPermi('shop:distributorPromotion:add')" )
    @Log(title = "【新增分销商促销】" , businessType = BusinessType.INSERT)
    @PostMapping
    public AjaxResult add(@RequestBody ShopDistributorPromotion shopDistributorPromotion, HttpServletRequest request) {
        List<ShopDistributorPromotion> distributorPromotionList = iShopDistributorPromotionService.list(new LambdaQueryWrapper<ShopDistributorPromotion>()
                .eq(ShopDistributorPromotion::getProductId, shopDistributorPromotion.getProductId())
                .and(wrapper -> wrapper.le(ShopDistributorPromotion::getBeginTime, shopDistributorPromotion.getBeginTime())
                        .ge(ShopDistributorPromotion::getEndTime, shopDistributorPromotion.getBeginTime())
                        .or()
                        .le(ShopDistributorPromotion::getBeginTime, shopDistributorPromotion.getEndTime())
                        .ge(ShopDistributorPromotion::getEndTime, shopDistributorPromotion.getEndTime())
                        .or()
                        .gt(ShopDistributorPromotion::getBeginTime, shopDistributorPromotion.getBeginTime())
                        .lt(ShopDistributorPromotion::getBeginTime, shopDistributorPromotion.getEndTime()))
                .ne(ShopDistributorPromotion::getStatus, DistributorPromotionStatusEnum.DEACTIVATED.getCode())
                .ne(ShopDistributorPromotion::getApprovalStatus, DistributorPromotionApprovalStatusEnum.AUDIT_REJECT.getCode()));
        if (distributorPromotionList != null && distributorPromotionList.size() > 0) {
            return AjaxResult.error("该商品促销时间跟已有促销时间重叠,不能添加");
        }
        LoginUser loginUser = tokenService.getLoginUser(request);
        shopDistributorPromotion.setCreator(loginUser.getUser().getId());
        shopDistributorPromotion.setCreateTime(new Date());
        shopDistributorPromotion.setStatus(0);
        shopDistributorPromotion.setStatus(DistributorPromotionStatusEnum.NOT_STARTED.getCode());
        shopDistributorPromotion.setApprovalStatus(DistributorPromotionApprovalStatusEnum.NOT_APPROVED.getCode());
        return toAjax(iShopDistributorPromotionService.save(shopDistributorPromotion) ? 1 : 0);
    }

    /**
     * 修改【分销商促销】
     */
    @PreAuthorize("@ss.hasPermi('shop:distributorPromotion:edit')" )
    @Log(title = "【修改分销商促销】" , businessType = BusinessType.UPDATE)
    @PutMapping
    public AjaxResult edit(@RequestBody ShopDistributorPromotion shopDistributorPromotion, HttpServletRequest request) {
        List<ShopDistributorPromotion> distributorPromotionList = iShopDistributorPromotionService.list(new LambdaQueryWrapper<ShopDistributorPromotion>()
                .ne(ShopDistributorPromotion::getId, shopDistributorPromotion.getId())
                .eq(ShopDistributorPromotion::getProductId, shopDistributorPromotion.getProductId())
                .and(wrapper -> wrapper.le(ShopDistributorPromotion::getBeginTime, shopDistributorPromotion.getBeginTime())
                        .ge(ShopDistributorPromotion::getEndTime, shopDistributorPromotion.getBeginTime())
                        .or()
                        .le(ShopDistributorPromotion::getBeginTime, shopDistributorPromotion.getEndTime())
                        .ge(ShopDistributorPromotion::getEndTime, shopDistributorPromotion.getEndTime())
                        .or()
                        .gt(ShopDistributorPromotion::getBeginTime, shopDistributorPromotion.getBeginTime())
                        .lt(ShopDistributorPromotion::getBeginTime, shopDistributorPromotion.getEndTime()))
                .ne(ShopDistributorPromotion::getStatus, DistributorPromotionStatusEnum.DEACTIVATED.getCode())
                .ne(ShopDistributorPromotion::getApprovalStatus, DistributorPromotionApprovalStatusEnum.AUDIT_REJECT.getCode()));
        if (distributorPromotionList != null && distributorPromotionList.size() > 0) {
            return AjaxResult.error("该商品促销时间跟已有促销时间重叠,不能修改");
        }
        if (shopDistributorPromotion.getPromotionType().equals(DistributorPromotionTypeEnum.FIXAMOUNT.getCode())) {
            shopDistributorPromotion.setShareRatio(null);
        } else {
            shopDistributorPromotion.setShareAmount(null);
        }
        return toAjax(iShopDistributorPromotionService.updateById(shopDistributorPromotion) ? 1 : 0);
    }

    /**
     * 删除【分销商促销】
     */
    @PreAuthorize("@ss.hasPermi('shop:distributorPromotion:remove')" )
    @Log(title = "【删除分销商促销】" , businessType = BusinessType.DELETE)
    @DeleteMapping("/{ids}" )
    public AjaxResult remove(@PathVariable Long[] ids) {
        return toAjax(iShopDistributorPromotionService.removeByIds(Arrays.asList(ids)) ? 1 : 0);
    }

    /**
     * 【分销商促销】详细
     */
    @PreAuthorize("@ss.hasPermi('shop:distributorPromotion:list')" )
    @GetMapping(value = "/details/{id}" )
    public AjaxResult details(@PathVariable("id" ) Long id) {
        return AjaxResult.success(iShopDistributorPromotionService.getById(id));
    }

    /**
     * 审核【分销商促销】
     */
    @PreAuthorize("@ss.hasPermi('shop:distributorPromotion:audit')" )
    @Log(title = "【审核分销商促销】" , businessType = BusinessType.UPDATE)
    @PutMapping(value = "/audit" )
    public AjaxResult audit(@RequestBody ShopDistributorPromotion shopDistributorPromotion, HttpServletRequest request) {

//        ShopDistributorPromotion distributorPromotion = iShopDistributorPromotionService.getById(shopDistributorPromotion.getId());
//        if (distributorPromotion == null) {
//            return AjaxResult.error("该促销记录不存在");
//        }
//        if (!distributorPromotion.getApprovalStatus().equals(DistributorPromotionApprovalStatusEnum.NOT_APPROVED.getCode())) {
//            return AjaxResult.error("该分销商促销不处于待审批状态");
//        }
//        LoginUser loginUser = tokenService.getLoginUser(request);
//        distributorPromotion.setApprove(loginUser.getUser().getId());
//        distributorPromotion.setApprovalStatus(shopDistributorPromotion.getApprovalStatus());
//        distributorPromotion.setApproveTime(new Date());
//        if (shopDistributorPromotion.getApprovalStatus().equals(DistributorPromotionApprovalStatusEnum.AUDIT_REJECT.getCode())) {
//            distributorPromotion.setRejectReason(shopDistributorPromotion.getRejectReason());
//        }
//
//
//        return toAjax(iShopDistributorPromotionService.auditPromotion(shopDistributorPromotion) ? 1 : 0);
       LoginUser loginUser = tokenService.getLoginUser(request);
       return toAjax(iShopDistributorPromotionService.auditPromotion(shopDistributorPromotion.getId(),loginUser.getUser().getId(),
               shopDistributorPromotion.getApprovalStatus(),shopDistributorPromotion.getRejectReason(),false) ? 1 : 0);
    }



    /**
     * 停用【分销商促销】
     */
    @PreAuthorize("@ss.hasPermi('shop:distributorPromotion:deactivate')" )
    @Log(title = "【停用分销商促销】" , businessType = BusinessType.UPDATE)
    @GetMapping(value = "/deactivate/{id}" )
    public AjaxResult deactivate(@PathVariable("id" ) Long id) {
        ShopDistributorPromotion distributorPromotion = iShopDistributorPromotionService.getById(id);
        if (distributorPromotion == null) {
            return AjaxResult.error("该促销记录不存在");
        }
        if (!distributorPromotion.getApprovalStatus().equals(DistributorPromotionApprovalStatusEnum.APPROVED.getCode())) {
            return AjaxResult.error("该分销商促销不处于已审批状态，不能停用");
        }
        distributorPromotion.setStatus(DistributorPromotionStatusEnum.DEACTIVATED.getCode());
        return toAjax(iShopDistributorPromotionService.updateById(distributorPromotion) ? 1 : 0);
    }

    /**
     * 获取商品价格
     */
    @PreAuthorize("@ss.hasPermi('shop:distributorPromotion:getProductPrice')" )
    @GetMapping(value = "/getProductPrice" )
    public AjaxResult getProductPrice(Long productId,Integer warehouseType) {
        ShopProductDetail shopProductDetail = shopProductDetailService.getByProductId(productId,warehouseType);
        return AjaxResult.success(shopProductDetail);
    }
}
