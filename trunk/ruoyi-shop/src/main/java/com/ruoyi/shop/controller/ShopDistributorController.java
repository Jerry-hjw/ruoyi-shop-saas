package com.ruoyi.shop.controller;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.ruoyi.common.annotation.Log;
import com.ruoyi.common.config.RuoYiConfig;
import com.ruoyi.common.constant.Constants;
import com.ruoyi.common.core.controller.BaseController;
import com.ruoyi.common.core.domain.AjaxResult;
import com.ruoyi.common.core.page.TableDataInfo;
import com.ruoyi.common.enums.BusinessType;
import com.ruoyi.common.enums.CommonStatus;
import com.ruoyi.common.enums.DistributorStatus;
import com.ruoyi.common.enums.ForeignSyncTypeEnum;
import com.ruoyi.common.utils.SecurityUtils;
import com.ruoyi.common.utils.StringUtils;
import com.ruoyi.common.utils.VerifyCodeUtils;
import com.ruoyi.common.utils.file.FileUploadUtils;
import com.ruoyi.common.utils.poi.ExcelUtil;
import com.ruoyi.model.domain.ErpAccount;
import com.ruoyi.erp.service.IErpAccountService;
import com.ruoyi.erp.service.IErpSyncDataService;
import com.ruoyi.shop.common.enums.PromoterStatusEnum;
import com.ruoyi.shop.domain.ShopBankAccount;
import com.ruoyi.shop.domain.ShopDistributor;
import com.ruoyi.shop.domain.ShopMember;
import com.ruoyi.shop.domain.ShopMemberLevel;
import com.ruoyi.shop.form.ShopDistributorForm;
import com.ruoyi.shop.handler.AsyncHandler;
import com.ruoyi.shop.service.*;
import lombok.RequiredArgsConstructor;
import org.springframework.beans.BeanUtils;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.multipart.MultipartFile;

import java.io.IOException;
import java.math.BigDecimal;
import java.util.Arrays;
import java.util.Date;
import java.util.List;
import java.util.Random;

/**
 * 分销商Controller
 *
 * @author ruoyi
 * @date 2021-04-06
 */
@RequiredArgsConstructor(onConstructor_ = @Autowired)
@RestController
@RequestMapping("/shop/distributor" )
public class ShopDistributorController extends BaseController {

    private final IShopDistributorService iShopDistributorService;

    private final IShopMemberService iShopMemberService;

    private final IShopMemberLevelService iShopMemberLevelService;

    private final IErpAccountService iErpAccountService;

    private final IShopMemberService shopMemberService;

    private final IShopPromoterService promoterService;

    private final IErpSyncDataService erpSyncDataService;
    private final AsyncHandler asyncHandler;
    private final IShopBankAccountService iShopBankAccountService;
    /**
     * 查询分销商列表
     */
    @PreAuthorize("@ss.hasPermi('shop:distributor:list')")
    @GetMapping("/list")
    public TableDataInfo list(ShopDistributor shopDistributor)
    {
        startPage();
        List<ShopDistributor> list = iShopDistributorService.getShopDistributors(shopDistributor);
        return getDataTable(list);
    }

    /**
     * 获取分销商下拉框列表
     */
    @PreAuthorize("@ss.hasPermi('shop:distributor:getSelectList')")
    @GetMapping("/getSelectList")
    public AjaxResult getSelectList(){
        return AjaxResult.success(iShopDistributorService.getDistributorList());
    }

    /**
     * 导出分销商列表
     */
    @PreAuthorize("@ss.hasPermi('shop:distributor:export')" )
    @Log(title = "分销商" , businessType = BusinessType.EXPORT)
    @GetMapping("/export" )
    public AjaxResult export(ShopDistributor shopDistributor) {
//        LambdaQueryWrapper<ShopDistributor> lqw = new LambdaQueryWrapper<ShopDistributor>(shopDistributor);
        List<ShopDistributor> list = iShopDistributorService.getShopDistributors(shopDistributor);
        ExcelUtil<ShopDistributor> util = new ExcelUtil<>(ShopDistributor.class);
        return util.exportExcel(list, "distributor" );
    }

    /**
     * 获取分销商详细信息
     */
    @PreAuthorize("@ss.hasPermi('shop:distributor:query')" )
    @GetMapping(value = "/{id}" )
    public AjaxResult getInfo(@PathVariable("id" ) Long id) {
        ShopDistributor shopDistributor = iShopDistributorService.getById(id);
        shopDistributor.setSecDistributor(iShopDistributorService.getByMemberIdCode(shopDistributor.getMemberId()));
        AjaxResult result = AjaxResult.success(shopDistributor);
        result.put("userId", shopDistributor.getMemberId());
        return result;
    }

    /**
     * 新增分销商
     */
    @PreAuthorize("@ss.hasPermi('shop:distributor:add')" )
    @Log(title = "分销商" , businessType = BusinessType.INSERT)
    @PostMapping
    public AjaxResult add(ShopDistributorForm shopDistributorForm,MultipartFile certificatesPicFile,MultipartFile identityPicPositiveFile,MultipartFile identityPicNegativeFile) throws Exception {

        if (StringUtils.isNotNull(shopDistributorForm.getShopMemberId())){
            ShopMember shopMember = iShopMemberService.getById(shopDistributorForm.getShopMemberId());
            if (shopMember.getDistributorId() != null && shopMember.getStatus() == 1) {
                return AjaxResult.error("此会员己绑定了分销商信息");
            }
        }

        shopDistributorForm.setCreateTime(new Date());
        shopDistributorForm.setCreateBy(SecurityUtils.getUsername());
        shopDistributorForm.setAuditStatus(0);
        ShopDistributor shopDistributor = new ShopDistributor();
        BeanUtils.copyProperties(shopDistributorForm, shopDistributor);
        if (StringUtils.isNotNull(certificatesPicFile)){
            String certificatesPic = FileUploadUtils.upload(RuoYiConfig.getProfile(), certificatesPicFile).replace("//","/");
            shopDistributor.setCertificatesPic(certificatesPic);
        }
        if (StringUtils.isNotNull(identityPicPositiveFile)){
            String identityPicPositive = FileUploadUtils.upload(RuoYiConfig.getProfile(), identityPicPositiveFile).replace("//","/");
            shopDistributor.setIdentityPicPositive(identityPicPositive);
        }
        if (StringUtils.isNotNull(identityPicNegativeFile)){
            String identityPicNegativePic = FileUploadUtils.upload(RuoYiConfig.getProfile(), identityPicNegativeFile).replace("//","/");
            shopDistributor.setIdentityPicNegative(identityPicNegativePic);
        }
        return toAjax(iShopDistributorService.save(shopDistributor));
    }


    /**
     * 审批分销商
     */
    @PreAuthorize("@ss.hasPermi('shop:distributor:edit')" )
    @Log(title = "分销商" , businessType = BusinessType.UPDATE)
    @PutMapping("/approval")
    @Transactional(rollbackFor = Exception.class)
    public AjaxResult approval(ShopDistributorForm shopDistributorForm) {

        ShopMember shopMember = iShopMemberService.getById(shopDistributorForm.getShopMemberId());
        if(shopMember == null || shopMember.getStatus().equals(CommonStatus.DISABLE.getCode())){
            return AjaxResult.error("会员不存在或已被禁用");
        }
        if (shopMember.getPromoterId() != null &&
                PromoterStatusEnum.APPROVED.getCode().equals(promoterService.getById(shopMember.getPromoterId()).getStatus())) {
            return AjaxResult.error("此会员是推销员，不能申请成为分销商。");
        }
        if (shopMember.getStatus() == 1
                && shopMember.getDistributorId() !=null
                && shopMember.getDistributorId().compareTo(shopDistributorForm.getId()) != 0) {
            return AjaxResult.error("此会员己绑定了分销商信息");
        }

        ShopDistributor shopDistributor = new ShopDistributor();
        BeanUtils.copyProperties(shopDistributorForm, shopDistributor);
        shopDistributor.setApprovedBy(SecurityUtils.getLoginUser().getUser().getId());
        shopDistributor.setAuditTime(new Date());
        shopDistributor.setUpdateBy(SecurityUtils.getUsername());
        shopDistributor.setUpdateTime(new Date());
        if(shopDistributor.getAuditStatus().equals(DistributorStatus.APPROVED.getCode())){
            // 生成随机字串
            String verifyCode = VerifyCodeUtils.generateVerifyCode(6);
            shopDistributor.setDistributorCode(verifyCode);
            ErpAccount erpAccount = this.iErpAccountService.getByMemberId(shopMember.getId());
            if (erpAccount != null) {
                erpAccount.setDistributorId(shopDistributor.getId());
                iErpAccountService.updateById(erpAccount);
            } else {
                erpAccount = new ErpAccount();
                erpAccount.setName(shopDistributor.getName());
                erpAccount.setAvailableBalance(new BigDecimal("0.00"));
                erpAccount.setType(1);
                Random random = new Random();
                StringBuilder result = new StringBuilder();
                for (int i = 0; i < 6; i++) {
                    result.append(random.nextInt(10));
                }
                erpAccount.setAccountNo(result.toString());
                erpAccount.setFrozenBalance(new BigDecimal("0.00"));
                erpAccount.setCreateTime(new Date());
                erpAccount.setDistributorId(shopDistributor.getId());
                erpAccount.setMemberId(shopDistributorForm.getMemberId());
                iErpAccountService.save(erpAccount);
                shopDistributor.setStatus("1");
            }
            //会员身份
            shopMemberService.updateDistributorId(shopMember.getId(), shopDistributor.getId());
            //价格变更
            asyncHandler.updateCartItemByShopDistributor(shopDistributorForm.getShopMemberId(), shopDistributor.getType());
        }else {
            shopMemberService.updateDistributorId(shopMember.getId(), null);
            LambdaQueryWrapper<ShopBankAccount> lqw = new LambdaQueryWrapper<>();
            lqw.eq(ShopBankAccount::getDistributorId, shopDistributor.getId());
            iShopBankAccountService.remove(lqw);
        }

        boolean re = iShopDistributorService.updateById(shopDistributor);

        if (Constants.CENTER_ABBREVIATION.equals(super.platformType)) {
            erpSyncDataService.insertSyncDataRecode(
                    ForeignSyncTypeEnum.APPROVE_DISTRIBUTOR.getCode(),
                    shopDistributor.getId(),
                    -1L);
        }else{
            String suffixUrl = "/shop-foreign/distributor/approve";
            iShopDistributorService.approveDistributorPlatforms(shopDistributor, shopMemberService.getById(shopDistributorForm.getShopMemberId()), suffixUrl);
        }
        return toAjax(re);
    }


    /**
     * 修改分销商
     */
    @PreAuthorize("@ss.hasPermi('shop:distributor:edit')" )
    @Log(title = "分销商" , businessType = BusinessType.UPDATE)
    @PutMapping
    @Transactional(rollbackFor = Exception.class)
    public AjaxResult edit(ShopDistributorForm shopDistributorForm,MultipartFile certificatesPicFile,MultipartFile identityPicPositiveFile,MultipartFile identityPicNegativeFile) throws IOException {

        ShopDistributor shopDistributor = iShopDistributorService.getById(shopDistributorForm.getId());
        if(shopDistributorForm.getSubmitType().equals(0)){
            if(!shopDistributor.getAuditStatus().equals(DistributorStatus.PENDING.getCode())){
                return AjaxResult.error("分销商审核状态已改变，请刷新页面稍后重试");
            }
        }
        BeanUtils.copyProperties(shopDistributorForm, shopDistributor);

        shopDistributor.setShareRatio(shopDistributorForm.getShareRatio());
        shopDistributor.setMemberLevelId(shopDistributorForm.getMemberLevelId());
        shopDistributor.setUpdateTime(new Date());
        shopDistributor.setUpdateBy(SecurityUtils.getUsername());
        iShopDistributorService.updateById(shopDistributor);
        boolean re = iShopDistributorService.updateById(shopDistributor);
        //价格变更
        asyncHandler.updateCartItemByShopDistributor(shopDistributorForm.getShopMemberId(), shopDistributor.getType());
        //同步从库数据
        if (Constants.CENTER_ABBREVIATION.equals(super.platformType)) {
            erpSyncDataService.insertSyncDataRecode(
                    ForeignSyncTypeEnum.EDIT_DISTRIBUTOR.getCode(),
                    shopDistributor.getId(),
                    -1L);
        }else{
            String suffixUrl = "/shop-foreign/distributor/edit";
            iShopDistributorService.updateDistributorPlatforms(shopDistributor, shopMemberService.getById(shopDistributorForm.getShopMemberId()), suffixUrl);
        }
          return toAjax(re);
    }

    @PreAuthorize("@ss.hasPermi('shop:distributor:edit')" )
    @PutMapping("/changeStatus")
    @Transactional(rollbackFor = Exception.class)
    public AjaxResult changeStatus(@RequestBody ShopDistributor shopDistributor) {
        boolean re = iShopDistributorService.updateById(shopDistributor);
        //同步从库数据
        if (Constants.CENTER_ABBREVIATION.equals(super.platformType)) {
            erpSyncDataService.insertSyncDataRecode(
                    ForeignSyncTypeEnum.CHANGE_DISTRIBUTOR_STATUS.getCode(),
                    shopDistributor.getId(),
                    -1L);
        }else{
            shopDistributor.setUpdateTime(new Date());
            shopDistributor.setUpdateBy(SecurityUtils.getUsername());

            String suffixUrl = "/shop-foreign/distributor/changeStatus";
            iShopDistributorService.updateDistributorPlatforms(shopDistributor, shopMemberService.getOneByDistributorId(shopDistributor.getId()), suffixUrl);
        }
        return toAjax(re);
    }



    /**
     * 删除分销商
     */
    @PreAuthorize("@ss.hasPermi('shop:distributor:remove')" )
    @Log(title = "分销商" , businessType = BusinessType.DELETE)
    @DeleteMapping("/{ids}" )
    public AjaxResult remove(@PathVariable Long[] ids) {
        return toAjax(iShopDistributorService.removeByIds(Arrays.asList(ids)) ? 1 : 0);
    }

    /**
     * 分销商详细
     */
    @PreAuthorize("@ss.hasPermi('shop:distributor:list')" )
    @GetMapping(value = "/details/{id}" )
    public AjaxResult details(@PathVariable("id" ) Long id) {
        return AjaxResult.success(iShopDistributorService.getById(id));
    }

    /**
     * 获取当前状态正常的系统用户列表
     * @return
     */
    @RequestMapping(value = "/listShopMember", method = RequestMethod.GET)
    @ResponseBody
    public AjaxResult listShopMember(ShopMember shopMember) {
        return AjaxResult.success(this.iShopMemberService.getIdAndUserNameList(shopMember));
    }

    @GetMapping(value = "/member/level")
    public AjaxResult getMemberLevelIdOptions(){
        LambdaQueryWrapper<ShopMemberLevel> lqw = new LambdaQueryWrapper<>();
        lqw.groupBy(ShopMemberLevel::getName);
        return AjaxResult.success(this.iShopMemberLevelService.list(lqw));
    }

    @RequestMapping(value = "/getAmountOfMoney",method = RequestMethod.GET)
    public AjaxResult getAmountOfMoney(){
        return AjaxResult.success(this.iShopDistributorService.getAmountOfMoney());
    }
}
