package com.ruoyi.shop.controller;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.core.conditions.update.LambdaUpdateWrapper;
import com.ruoyi.common.annotation.Log;
import com.ruoyi.common.config.RuoYiConfig;
import com.ruoyi.common.core.controller.BaseController;
import com.ruoyi.common.core.domain.AjaxResult;
import com.ruoyi.common.core.page.TableDataInfo;
import com.ruoyi.common.enums.*;
import com.ruoyi.common.utils.SecurityUtils;
import com.ruoyi.common.utils.StringUtils;
import com.ruoyi.common.utils.file.FileUploadUtils;
import com.ruoyi.common.utils.poi.ExcelUtil;
import com.ruoyi.model.domain.ErpAccount;
import com.ruoyi.model.domain.ErpArea;
import com.ruoyi.model.AreaModel;
import com.ruoyi.erp.service.IErpAccountService;
import com.ruoyi.erp.service.IErpAreaService;
import com.ruoyi.shop.common.enums.AllianceRebateMonthlySettleStatusEnum;
import com.ruoyi.shop.common.enums.FranchiseeAuditStatusEnum;
import com.ruoyi.shop.common.enums.FranchiseeTypeEnum;
import com.ruoyi.shop.domain.*;
import com.ruoyi.shop.service.*;
import lombok.RequiredArgsConstructor;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.multipart.MultipartFile;

import java.io.IOException;
import java.math.BigDecimal;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.Date;
import java.util.List;

/**
 * 【加盟商】Controller
 *
 * @author ruoyi
 * @date 2021-12-24
 */
@RequiredArgsConstructor(onConstructor_ = @Autowired)
@RestController
@RequestMapping("/shop/franchisee")
public class ShopFranchiseeController extends BaseController {

    private final IShopFranchiseeService iShopFranchiseeService;
    private final IErpAreaService erpAreaService;
    private final IShopBankAccountService shopBankAccountService;
    private final IShopMemberService shopMemberService;
    private final IShopDistributorService shopDistributorService;
    private final IErpAccountService erpAccountService;
    private final IShopAllianceRebateMonthlySettleTotalService shopAllianceRebateMonthlySettleTotalService;
    private final IShopAllianceRebateMonthlySettleService shopAllianceRebateMonthlySettleService;

    /**
     * 查询【加盟商】列表
     */
    @PreAuthorize("@ss.hasPermi('shop:franchisee:list')")
    @GetMapping("/list")
    public TableDataInfo list(ShopFranchisee shopFranchisee) {
        startPage();
        List<ShopFranchisee> list = iShopFranchiseeService.getList(shopFranchisee);
        return getDataTable(list);
    }

    /**
     * 获取所有加盟商
     */
    @GetMapping("/allList")
    public AjaxResult getAllList() {
        ShopFranchisee queryForm = new ShopFranchisee();
        queryForm.setAuditStatus(FranchiseeAuditStatusEnum.EXAMINATION_PASSED.getCode());
        return AjaxResult.success(iShopFranchiseeService.getList(queryForm));
    }

    /**
     * 导出【加盟商】列表
     */
    @PreAuthorize("@ss.hasPermi('shop:franchisee:export')")
    @Log(title = "【导出加盟商列表】", businessType = BusinessType.EXPORT)
    @GetMapping("/export")
    public AjaxResult export(ShopFranchisee shopFranchisee) {
        List<ShopFranchisee> list = iShopFranchiseeService.getList(shopFranchisee);
        list.forEach(shopFranchisee1 -> {
            if (StringUtils.isEmpty(shopFranchisee1.getProvince())) {
                shopFranchisee1.setProvince(shopFranchisee1.getCityName());
            }
        });
        ExcelUtil<ShopFranchisee> util = new ExcelUtil<>(ShopFranchisee.class);
        return util.exportExcel(list, "franchisee");
    }

    /**
     * 获取【加盟商】详细信息
     */
    @PreAuthorize("@ss.hasPermi('shop:franchisee:query')")
    @GetMapping(value = "/{id}")
    public AjaxResult getInfo(@PathVariable("id") Long id) {
        ShopFranchisee shopFranchisee = iShopFranchiseeService.getFranchiseeById(id);
        return AjaxResult.success(shopFranchisee);
    }

    /**
     * 新增【加盟商】
     */
    @PreAuthorize("@ss.hasPermi('shop:franchisee:add')")
    @Log(title = "【新增加盟商】", businessType = BusinessType.INSERT)
    @PostMapping
    public AjaxResult add(ShopFranchisee shopFranchisee, MultipartFile identityPicPositiveFile, MultipartFile identityPicNegativeFile) throws IOException {
        int flag;
        if (shopFranchisee.getIsDirectlyUnder() == null) {
            shopFranchisee.setIsDirectlyUnder(0);
        }
        if (shopFranchisee.getType().equals(FranchiseeTypeEnum.REGIONAL_FRANCHISEE.getCode())) {
            List<ShopFranchisee> franchiseeList = iShopFranchiseeService.list(new LambdaQueryWrapper<ShopFranchisee>()
                    .eq(ShopFranchisee::getAuditStatus, FranchiseeAuditStatusEnum.EXAMINATION_PASSED.getCode())
                    .eq(ShopFranchisee::getType, FranchiseeTypeEnum.REGIONAL_FRANCHISEE)
                    .eq(ShopFranchisee::getUrbanDistrictId, shopFranchisee.getUrbanDistrictId())
                    .eq(ShopFranchisee::getDeleteStatus, DeleteStatus.NOT_DELETE.getCode()));
            if (franchiseeList != null && franchiseeList.size() > 0) {
                return AjaxResult.error("该区域加盟商所选的市区已有加盟商，请核对后再新增");
            }
        }
        if (shopFranchisee.getType().equals(FranchiseeTypeEnum.PROVINCIAL_FRANCHISEE.getCode())) {
            List<ShopFranchisee> franchiseeList = iShopFranchiseeService.list(new LambdaQueryWrapper<ShopFranchisee>()
                    .eq(ShopFranchisee::getAuditStatus, FranchiseeAuditStatusEnum.EXAMINATION_PASSED.getCode())
                    .eq(ShopFranchisee::getType, FranchiseeTypeEnum.PROVINCIAL_FRANCHISEE.getCode())
                    .eq(ShopFranchisee::getProvinceId, shopFranchisee.getProvinceId())
                    .eq(ShopFranchisee::getDeleteStatus, DeleteStatus.NOT_DELETE.getCode()));
            if (franchiseeList != null && franchiseeList.size() > 0) {
                return AjaxResult.error("该省级加盟商所选的省份已有加盟商，请核对后再新增");
            }
        }
        if (StringUtils.isNotNull(identityPicPositiveFile)) {
            String picture = FileUploadUtils.upload(RuoYiConfig.getProfile(), identityPicPositiveFile).replace("//", "/");
            shopFranchisee.setIdentityPicPositive(picture);
        }
        if (StringUtils.isNotNull(identityPicNegativeFile)) {
            String picture = FileUploadUtils.upload(RuoYiConfig.getProfile(), identityPicNegativeFile).replace("//", "/");
            shopFranchisee.setIdentityPicNegative(picture);
        }
        shopFranchisee.setCreateTime(new Date());
        shopFranchisee.setCreator(SecurityUtils.getLoginUser().getUser().getId());
        shopFranchisee.setStatus(CommonStatus.DISABLE.getCode());
        shopFranchisee.setAuditStatus(FranchiseeAuditStatusEnum.UNREVIEWED.getCode());
        shopFranchisee.setDeleteStatus(DeleteStatus.NOT_DELETE.getCode());
        flag = iShopFranchiseeService.save(shopFranchisee) ? 1 : 0;
        List<ShopBankAccount> shopBankAccountList = shopBankAccountService.list(new LambdaQueryWrapper<ShopBankAccount>()
                .eq(ShopBankAccount::getMemberId, shopFranchisee.getMemberId())
                .eq(ShopBankAccount::getIsDefault, CommonStatus.OK.getCode()));
        if (flag == 1) {
            ShopBankAccount shopBankAccount = new ShopBankAccount();
            shopBankAccount.setAccountName(shopFranchisee.getCardName());
            shopBankAccount.setBankName(shopFranchisee.getBankName());
            shopBankAccount.setAccountNo(shopFranchisee.getCardNumber());
            shopBankAccount.setCreateTime(new Date());

            if (shopBankAccountList != null && shopBankAccountList.size() > 0) {
                shopBankAccount.setIsDefault(CommonStatus.DISABLE.getCode());
            }else {
                shopBankAccount.setIsDefault(CommonStatus.OK.getCode());
            }
            shopBankAccount.setMemberId(shopFranchisee.getMemberId());
            shopBankAccount.setFranchiseeId(shopFranchisee.getId());
            shopBankAccountService.save(shopBankAccount);

            ErpAccount account = erpAccountService.getByMemberId(shopFranchisee.getMemberId());
            if (account == null) {
                ErpAccount erpAccount = new ErpAccount();
                ShopMember member = shopMemberService.getById(shopFranchisee.getMemberId());
                erpAccount.setName(member.getUsername());
                erpAccount.setAccountNo(String.valueOf((int) ((Math.random() * 9 + 1) * 100000)));
                erpAccount.setType(AccountTypeEnum.DISTRIBUTOR.getCode());
                erpAccount.setAvailableBalance(BigDecimal.ZERO);
                erpAccount.setFrozenBalance(BigDecimal.ZERO);
                erpAccount.setFranchiseeId(shopFranchisee.getId());
                erpAccount.setMemberId(member.getId());
                erpAccount.setCreateTime(new Date());
                erpAccountService.save(erpAccount);
            } else {
                account.setFranchiseeId(shopFranchisee.getId());
                erpAccountService.updateById(account);
            }
        }
        return toAjax(flag);
    }

    /**
     * 修改【加盟商】
     */
    @PreAuthorize("@ss.hasPermi('shop:franchisee:edit')")
    @Log(title = "【修改加盟商】", businessType = BusinessType.UPDATE)
    @PutMapping
    public AjaxResult edit(ShopFranchisee shopFranchisee, MultipartFile identityPicPositiveFile, MultipartFile identityPicNegativeFile) throws IOException {
        if(shopFranchisee.getIsDirectlyUnder() == null){
            shopFranchisee.setIsDirectlyUnder(0);
        }
        if (shopFranchisee.getType().equals(FranchiseeTypeEnum.REGIONAL_FRANCHISEE.getCode())) {
            ShopFranchisee oldFranchisee = iShopFranchiseeService.getById(shopFranchisee.getId());
            if (oldFranchisee == null) {
                return AjaxResult.error("该加盟商不存在");
            }
            if (!oldFranchisee.getType().equals(FranchiseeTypeEnum.REGIONAL_FRANCHISEE.getCode())
                    || !shopFranchisee.getUrbanDistrictId().equals(oldFranchisee.getUrbanDistrictId())) {
                List<ShopFranchisee> franchiseeList = iShopFranchiseeService.list(new LambdaQueryWrapper<ShopFranchisee>()
                        .eq(ShopFranchisee::getAuditStatus, FranchiseeAuditStatusEnum.EXAMINATION_PASSED.getCode())
                        .eq(ShopFranchisee::getType, FranchiseeTypeEnum.REGIONAL_FRANCHISEE.getCode())
                        .eq(ShopFranchisee::getUrbanDistrictId, shopFranchisee.getUrbanDistrictId())
                        .eq(ShopFranchisee::getDeleteStatus, DeleteStatus.NOT_DELETE.getCode()));
                if (franchiseeList != null && franchiseeList.size() > 0) {
                    return AjaxResult.error("该区域加盟商所选的市区已有加盟商，请核对后再修改");
                }
            }
        }
        if (shopFranchisee.getType().equals(FranchiseeTypeEnum.PROVINCIAL_FRANCHISEE.getCode())) {
            ShopFranchisee oldFranchisee = iShopFranchiseeService.getById(shopFranchisee.getId());
            if (oldFranchisee == null) {
                return AjaxResult.error("该加盟商不存在");
            }
            if (!oldFranchisee.getType().equals(FranchiseeTypeEnum.PROVINCIAL_FRANCHISEE.getCode())
                    || !shopFranchisee.getProvinceId().equals(oldFranchisee.getProvinceId())) {
                List<ShopFranchisee> franchiseeList = iShopFranchiseeService.list(new LambdaQueryWrapper<ShopFranchisee>()
                        .eq(ShopFranchisee::getAuditStatus, FranchiseeAuditStatusEnum.EXAMINATION_PASSED.getCode())
                        .eq(ShopFranchisee::getType, FranchiseeTypeEnum.PROVINCIAL_FRANCHISEE.getCode())
                        .eq(ShopFranchisee::getProvinceId, shopFranchisee.getProvinceId())
                        .eq(ShopFranchisee::getDeleteStatus, DeleteStatus.NOT_DELETE.getCode()));
                if (franchiseeList != null && franchiseeList.size() > 0) {
                    return AjaxResult.error("该省级加盟商所选的省份已有加盟商，请核对后再修改");
                }
            }
        }
        if (StringUtils.isNotNull(identityPicPositiveFile)) {
            String picture = FileUploadUtils.upload(RuoYiConfig.getProfile(), identityPicPositiveFile).replace("//", "/");
            shopFranchisee.setIdentityPicPositive(picture);
        }
        if (StringUtils.isNotNull(identityPicNegativeFile)) {
            String picture = FileUploadUtils.upload(RuoYiConfig.getProfile(), identityPicNegativeFile).replace("//", "/");
            shopFranchisee.setIdentityPicNegative(picture);
        }
        ShopBankAccount shopBankAccount = shopBankAccountService.getOne(new LambdaQueryWrapper<ShopBankAccount>()
                .eq(ShopBankAccount::getFranchiseeId, shopFranchisee.getId()));
        if (shopBankAccount != null) {
            shopBankAccount.setBankName(shopFranchisee.getBankName());
            shopBankAccount.setAccountNo(shopFranchisee.getCardNumber());
            shopBankAccount.setAccountName(shopFranchisee.getCardName());
            shopBankAccountService.updateById(shopBankAccount);
        } else {
            List<ShopBankAccount> shopBankAccountList = shopBankAccountService.list(new LambdaQueryWrapper<ShopBankAccount>()
                    .eq(ShopBankAccount::getMemberId, shopFranchisee.getMemberId())
                    .eq(ShopBankAccount::getIsDefault, CommonStatus.OK.getCode()));
            ShopBankAccount newShopBankAccount = new ShopBankAccount();
            newShopBankAccount.setAccountName(shopFranchisee.getCardName());
            newShopBankAccount.setBankName(shopFranchisee.getBankName());
            newShopBankAccount.setAccountNo(shopFranchisee.getCardNumber());
            newShopBankAccount.setCreateTime(new Date());
            if (shopBankAccountList != null && shopBankAccountList.size() > 0) {
                newShopBankAccount.setIsDefault(CommonStatus.DISABLE.getCode());
            }else {
                newShopBankAccount.setIsDefault(CommonStatus.OK.getCode());
            }
            newShopBankAccount.setMemberId(shopFranchisee.getMemberId());
            newShopBankAccount.setFranchiseeId(shopFranchisee.getId());
            shopBankAccountService.save(newShopBankAccount);
        }
        return toAjax(iShopFranchiseeService.updateById(shopFranchisee) ? 1 : 0);
    }

    private void updateParentId(ShopFranchisee franchisee, boolean isDelete) {
        // 如果是省 更新所有区的 ParentId 为省
        if (franchisee.getType() == FranchiseeTypeEnum.PROVINCIAL_FRANCHISEE.getCode().intValue()) {
            ErpArea currentArea = this.erpAreaService.getOne(new LambdaQueryWrapper<ErpArea>().eq(ErpArea::getId, franchisee.getProvinceId()));
            List<ErpArea> currentAreaKidList = this.erpAreaService.list(new LambdaQueryWrapper<ErpArea>()
                    .eq(ErpArea::getParentId, currentArea.getId()));
            List<Long> areaIdList = new ArrayList<>();
            if (currentAreaKidList != null && currentAreaKidList.size() > 0) {
                for (ErpArea kid : currentAreaKidList) {
                    areaIdList.add(kid.getId());
                }
            }
            if (areaIdList.size() > 0) {
                List<ShopFranchisee> kidFranchiseeList = this.iShopFranchiseeService.list(new LambdaQueryWrapper<ShopFranchisee>()
                        .in(ShopFranchisee::getUrbanDistrictId, areaIdList));
                if (kidFranchiseeList != null && kidFranchiseeList.size() > 0) {
                    for (ShopFranchisee kidFranchisee : kidFranchiseeList) {
                        if (isDelete) {
                            LambdaUpdateWrapper<ShopFranchisee> updateWrapper = new LambdaUpdateWrapper<>();
                            updateWrapper.eq(ShopFranchisee::getId, kidFranchisee.getId());
                            updateWrapper.set(ShopFranchisee::getParentId, null);
                            this.iShopFranchiseeService.update(updateWrapper);
                        } else {
                            kidFranchisee.setParentId(franchisee.getId());
                            this.iShopFranchiseeService.updateById(kidFranchisee);
                        }
                    }
                }
            }
        } else {
            ErpArea currentArea = this.erpAreaService.getOne(new LambdaQueryWrapper<ErpArea>().eq(ErpArea::getId, franchisee.getUrbanDistrictId()));
            ShopFranchisee pFranchisee = this.iShopFranchiseeService.getOne(new LambdaQueryWrapper<ShopFranchisee>()
                    .eq(ShopFranchisee::getAuditStatus, ActivityAuditStatusEnums.approved.getCode())
                    .eq(ShopFranchisee::getDeleteStatus, DeleteStatus.NOT_DELETE.getCode()) // 未删除
                    .eq(ShopFranchisee::getProvinceId, currentArea.getParentId())
            );
            if (pFranchisee != null) {
                if (isDelete) {
                    LambdaUpdateWrapper<ShopFranchisee> updateWrapper = new LambdaUpdateWrapper<>();
                    updateWrapper.eq(ShopFranchisee::getId, pFranchisee.getId());
                    updateWrapper.set(ShopFranchisee::getParentId, null);
                    this.iShopFranchiseeService.update(updateWrapper);
                } else {
                    franchisee.setParentId(pFranchisee.getId());
                    this.iShopFranchiseeService.updateById(franchisee);
                }
            }
        }
    }

    /**
     * 删除【加盟商】
     */
    @PreAuthorize("@ss.hasPermi('shop:franchisee:remove')")
    @Log(title = "【删除加盟商】", businessType = BusinessType.DELETE)
    @DeleteMapping("/{ids}")
    public AjaxResult remove(@PathVariable Long[] ids) {
        for (Long id : ids) {
            ShopFranchisee shopFranchisee = iShopFranchiseeService.getById(id);
            ShopDistributor distributor = shopDistributorService.getByMemberId(shopFranchisee.getMemberId());
            ShopMember member = shopMemberService.getById(shopFranchisee.getMemberId());

            List<ShopAllianceRebateMonthlySettleTotal> settleTotalList = shopAllianceRebateMonthlySettleTotalService.list(new LambdaQueryWrapper<ShopAllianceRebateMonthlySettleTotal>()
                    .eq(ShopAllianceRebateMonthlySettleTotal::getStatus, AllianceRebateMonthlySettleStatusEnum.WAITING_APPROVE.getCode()));
            for (ShopAllianceRebateMonthlySettleTotal settleTotal : settleTotalList) {
                List<ShopAllianceRebateMonthlySettle> monthlySettleList = shopAllianceRebateMonthlySettleService.list(new LambdaQueryWrapper<ShopAllianceRebateMonthlySettle>()
                        .eq(ShopAllianceRebateMonthlySettle::getAllianceRebateMonthlySettleTotalId, settleTotal.getId())
                        .eq(ShopAllianceRebateMonthlySettle::getFranchiseeId, shopFranchisee.getId()));
                if (monthlySettleList != null && monthlySettleList.size() > 0) {
                    return AjaxResult.error("该加盟商存在结算中的报表，不能删除");
                }
            }
            ErpAccount account1 = erpAccountService.getOne(new LambdaQueryWrapper<ErpAccount>()
                    .eq(ErpAccount::getFranchiseeId, shopFranchisee.getId()));
            if (account1 != null) {
                if (account1.getAvailableBalance().signum() > 0 || account1.getFrozenBalance().signum() > 0) {
                    return AjaxResult.error("该加盟商的账户余额或者账户冻结余额不为零，不能删除");
                }
            }
            if (distributor == null) {
                ErpAccount account = erpAccountService.getOne(new LambdaQueryWrapper<ErpAccount>()
                        .eq(ErpAccount::getFranchiseeId, shopFranchisee.getId()));
                if (account != null) {
                    if (account.getAvailableBalance().signum() > 0 || account.getFrozenBalance().signum() > 0) {
                        return AjaxResult.error("该加盟商的账户余额或者账户冻结余额不为零，不能删除");
                    } else {
                        shopFranchisee.setDeleteStatus(DeleteStatus.DELETED.getCode());
                        iShopFranchiseeService.updateById(shopFranchisee);
                        erpAccountService.removeById(account.getId());
                        shopMemberService.update(new LambdaUpdateWrapper<ShopMember>()
                                .eq(ShopMember::getId, member.getId())
                                .set(ShopMember::getFranchiseeId, null));
                        shopBankAccountService.remove(new LambdaQueryWrapper<ShopBankAccount>().eq(ShopBankAccount::getFranchiseeId, id));
                    }
                } else {
                    shopFranchisee.setDeleteStatus(DeleteStatus.DELETED.getCode());
                    iShopFranchiseeService.updateById(shopFranchisee);
                    shopMemberService.update(new LambdaUpdateWrapper<ShopMember>()
                            .eq(ShopMember::getId, member.getId())
                            .set(ShopMember::getFranchiseeId, null));
                    shopBankAccountService.remove(new LambdaQueryWrapper<ShopBankAccount>().eq(ShopBankAccount::getFranchiseeId, id));
                }

            } else {
                shopFranchisee.setDeleteStatus(DeleteStatus.DELETED.getCode());
                iShopFranchiseeService.updateById(shopFranchisee);
                shopMemberService.update(new LambdaUpdateWrapper<ShopMember>()
                        .eq(ShopMember::getId, member.getId())
                        .set(ShopMember::getFranchiseeId, null));
                shopBankAccountService.remove(new LambdaQueryWrapper<ShopBankAccount>().eq(ShopBankAccount::getFranchiseeId, id));
            }

            if (shopFranchisee.getAuditStatus() == FranchiseeAuditStatusEnum.EXAMINATION_PASSED.getCode().intValue()) {
                this.updateParentId(shopFranchisee, true);
            }
        }
        return AjaxResult.success();
    }

    /**
     * 【加盟商】详细
     */
    @PreAuthorize("@ss.hasPermi('shop:franchisee:list')")
    @GetMapping(value = "/details/{id}")
    public AjaxResult details(@PathVariable("id") Long id) {
        return AjaxResult.success(iShopFranchiseeService.getById(id));
    }

    @GetMapping(value = "/getMemberList/{type}")
    public AjaxResult getMemberList(@PathVariable("type") Integer type) {
        List<ShopMember> memberList = iShopFranchiseeService.getMemberList(type);
        return AjaxResult.success(memberList);
    }

    @GetMapping(value = "/getProvinceList/{type}")
    public AjaxResult getProvinceList(@PathVariable("type") Integer type) {
        List<ErpArea> areaList = iShopFranchiseeService.getProvinceList(type);
        return AjaxResult.success(areaList);
    }

    @GetMapping(value = "/getCityList/{type}")
    public AjaxResult getCityList(@PathVariable("type") Integer type) {
        List<AreaModel> areaList = iShopFranchiseeService.getCityList(type);
        return AjaxResult.success(areaList);
    }

    @GetMapping(value = "/getAreaList")
    public AjaxResult getAreaList() {
        List<ErpArea> areaList = erpAreaService.list(new LambdaQueryWrapper<ErpArea>()
                .in(ErpArea::getLevel, Arrays.asList(1, 2)));
        return AjaxResult.success(areaList);
    }

    /**
     * 审核【加盟商】
     */
    @PreAuthorize("@ss.hasPermi('shop:franchisee:audit')")
    @Log(title = "【审核加盟商】", businessType = BusinessType.UPDATE)
    @PutMapping(value = "/audit")
    public AjaxResult audit(Long id, Integer status) {
        ShopFranchisee shopFranchisee = iShopFranchiseeService.getById(id);
        if (shopFranchisee == null) {
            return AjaxResult.error("该加盟商不存在");
        }
        if (!shopFranchisee.getAuditStatus().equals(FranchiseeAuditStatusEnum.UNREVIEWED.getCode())) {
            return AjaxResult.error("该加盟商不处于待审核状态");
        }
        shopFranchisee.setAuditStatus(status);
        shopFranchisee.setApprove(SecurityUtils.getLoginUser().getUser().getId());
        shopFranchisee.setApprovedTime(new Date());
        if (status.equals(FranchiseeAuditStatusEnum.EXAMINATION_PASSED.getCode())) {
            if (shopFranchisee.getType().equals(FranchiseeTypeEnum.REGIONAL_FRANCHISEE.getCode())) {
                List<ShopFranchisee> franchiseeList = iShopFranchiseeService.list(new LambdaQueryWrapper<ShopFranchisee>()
                        .eq(ShopFranchisee::getAuditStatus, FranchiseeAuditStatusEnum.EXAMINATION_PASSED.getCode())
                        .eq(ShopFranchisee::getType, FranchiseeTypeEnum.REGIONAL_FRANCHISEE.getCode())
                        .eq(ShopFranchisee::getUrbanDistrictId, shopFranchisee.getUrbanDistrictId())
                        .ne(ShopFranchisee::getId, shopFranchisee.getId())
                        .eq(ShopFranchisee::getDeleteStatus, DeleteStatus.NOT_DELETE.getCode()));
                if (franchiseeList != null && franchiseeList.size() > 0) {
                    return AjaxResult.error("该区域加盟商所选的市区已有加盟商，请核对后再审核");
                }
            }
            if (shopFranchisee.getType().equals(FranchiseeTypeEnum.PROVINCIAL_FRANCHISEE.getCode())) {
                List<ShopFranchisee> franchiseeList = iShopFranchiseeService.list(new LambdaQueryWrapper<ShopFranchisee>()
                        .eq(ShopFranchisee::getAuditStatus, FranchiseeAuditStatusEnum.EXAMINATION_PASSED.getCode())
                        .eq(ShopFranchisee::getType, FranchiseeTypeEnum.PROVINCIAL_FRANCHISEE.getCode())
                        .eq(ShopFranchisee::getUrbanDistrictId, shopFranchisee.getProvinceId())
                        .ne(ShopFranchisee::getId, shopFranchisee.getId())
                        .eq(ShopFranchisee::getDeleteStatus, DeleteStatus.NOT_DELETE.getCode()));
                if (franchiseeList != null && franchiseeList.size() > 0) {
                    return AjaxResult.error("该省级加盟商所选的省份已有加盟商，请核对后再审核");
                }
            }
            ShopMember member = shopMemberService.getById(shopFranchisee.getMemberId());
            member.setFranchiseeId(shopFranchisee.getId());
            shopMemberService.updateById(member);
        }
        if (shopFranchisee.getAuditStatus() == FranchiseeAuditStatusEnum.EXAMINATION_PASSED.getCode().intValue()) {
            this.updateParentId(shopFranchisee, false);
        }
        return toAjax(iShopFranchiseeService.updateById(shopFranchisee) ? 1 : 0);
    }

    @PutMapping("/changeStatus")
    public AjaxResult changeStatus(Long id, Integer status) {
        ShopFranchisee shopFranchisee = iShopFranchiseeService.getById(id);
        if (shopFranchisee == null) {
            return AjaxResult.error("该加盟商不存在");
        }
        shopFranchisee.setStatus(status);
        return toAjax(iShopFranchiseeService.updateById(shopFranchisee) ? 1 : 0);
    }
}
