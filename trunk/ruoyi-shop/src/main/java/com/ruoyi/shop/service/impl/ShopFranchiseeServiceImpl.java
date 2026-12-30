package com.ruoyi.shop.service.impl;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.ruoyi.common.enums.CommonStatus;
import com.ruoyi.common.enums.DeleteStatus;
import com.ruoyi.model.domain.ErpAccount;
import com.ruoyi.model.domain.ErpArea;
import com.ruoyi.model.AreaModel;
import com.ruoyi.erp.service.IErpAccountService;
import com.ruoyi.erp.service.IErpAreaService;
import com.ruoyi.shop.common.enums.FranchiseeAuditStatusEnum;
import com.ruoyi.shop.domain.ShopBankAccount;
import com.ruoyi.shop.domain.ShopFranchisee;
import com.ruoyi.shop.domain.ShopMember;
import com.ruoyi.shop.mapper.ShopFranchiseeMapper;
import com.ruoyi.shop.service.IShopBankAccountService;
import com.ruoyi.shop.service.IShopFranchiseeService;
import com.ruoyi.shop.service.IShopMemberService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.util.List;

/**
 * 【加盟商】Service业务层处理
 *
 * @author ruoyi
 * @date 2021-12-24
 */
@Service
public class ShopFranchiseeServiceImpl extends ServiceImpl<ShopFranchiseeMapper, ShopFranchisee> implements IShopFranchiseeService {

    @Autowired
    private IErpAreaService erpAreaService;
    @Autowired
    private IShopMemberService shopMemberService;
    @Autowired
    private IShopBankAccountService shopBankAccountService;
    @Autowired
    private IErpAccountService erpAccountService;

    @Override
    public List<ShopMember> getMemberList(Integer type) {
        List<ShopMember> shopMemberList = shopMemberService.list(new LambdaQueryWrapper<ShopMember>()
                .eq(ShopMember::getStatus, CommonStatus.OK.getCode()));
        LambdaQueryWrapper<ShopFranchisee> lqw = new LambdaQueryWrapper<ShopFranchisee>().isNotNull(ShopFranchisee::getMemberId)
                .ne(ShopFranchisee::getAuditStatus, FranchiseeAuditStatusEnum.REVIEW_REJECTED.getCode())
                .ne(ShopFranchisee::getDeleteStatus, DeleteStatus.DELETED.getCode());
        if (type > 0) {
            lqw.ne(ShopFranchisee::getMemberId, type.longValue());
        }
        List<ShopFranchisee> franchiseeList = super.list(lqw);
        if (franchiseeList != null && franchiseeList.size() > 0) {
            shopMemberList.forEach(shopMember -> {
                if (shopMember.getDistributorId() != null && shopMember.getDistributorId() > 0) {
                    ErpAccount erpAccount = erpAccountService.getDistributorAccountById(shopMember.getDistributorId());
                    if (erpAccount != null) {
                        shopMember.setDistributorName(erpAccount.getName());
                        shopMember.setDistributorAvailableAmount(erpAccount.getAvailableBalance());
                    }
                }
                franchiseeList.forEach(shopFranchisee -> {
                    if (shopFranchisee.getMemberId().equals(shopMember.getId())) {
                        shopMember.setDisabled(true);
                    }
                });
            });
        }
        return shopMemberList;
    }

    @Override
    public List<ErpArea> getProvinceList(Integer type) {
        List<ErpArea> erpAreaList = erpAreaService.list(new LambdaQueryWrapper<ErpArea>().eq(ErpArea::getLevel, 1));
        LambdaQueryWrapper<ShopFranchisee> lqw = new LambdaQueryWrapper<ShopFranchisee>().isNotNull(ShopFranchisee::getProvinceId)
                .ne(ShopFranchisee::getAuditStatus, FranchiseeAuditStatusEnum.REVIEW_REJECTED.getCode())
                .ne(ShopFranchisee::getDeleteStatus, DeleteStatus.DELETED.getCode());
        if (type > 0) {
            lqw.ne(ShopFranchisee::getProvinceId, type.longValue());
        }
        List<ShopFranchisee> franchiseeList = super.list(lqw);
        erpAreaList.forEach(area -> {
            if (franchiseeList != null && franchiseeList.size() > 0) {
                franchiseeList.forEach(shopFranchisee -> {
                    if (area.getId().equals(shopFranchisee.getProvinceId())) {
                        area.setDisabled(true);
                    }
                });
            } else {
                area.setDisabled(false);
            }
        });
        return erpAreaList;
    }

    @Override
    public List<AreaModel> getCityList(Integer type) {
        List<AreaModel> areaModelList = erpAreaService.getAreaModelList();
        LambdaQueryWrapper<ShopFranchisee> lqw = new LambdaQueryWrapper<ShopFranchisee>()
                .eq(ShopFranchisee::getType, 2).isNotNull(ShopFranchisee::getUrbanDistrictId)
                .ne(ShopFranchisee::getAuditStatus, FranchiseeAuditStatusEnum.REVIEW_REJECTED.getCode())
                .ne(ShopFranchisee::getDeleteStatus, DeleteStatus.DELETED.getCode());
        if (type > 2) {
            lqw.ne(ShopFranchisee::getUrbanDistrictId, type.longValue());
        }
        List<ShopFranchisee> shopFranchiseeList = super.list(lqw);
        if (type.equals(2) || type > 2) {
            if (shopFranchiseeList != null && shopFranchiseeList.size() > 0) {
                areaModelList.forEach(areaModel -> {
                    areaModel.getCityModelList().forEach(cityModel -> {
                        shopFranchiseeList.forEach(shopFranchisee -> {
                            if (cityModel.getId().equals(shopFranchisee.getUrbanDistrictId())) {
                                cityModel.setDisabled(true);
                            }
                        });
                    });
                });
            }
        }
        return areaModelList;
    }

    @Override
    public ShopFranchisee getFranchiseeById(Long id) {
        ShopFranchisee shopFranchisee = super.getById(id);
        ShopBankAccount shopBankAccount = shopBankAccountService.list(new LambdaQueryWrapper<ShopBankAccount>()
                .eq(ShopBankAccount::getFranchiseeId, shopFranchisee.getId())).get(0);
        shopFranchisee.setCardName(shopBankAccount.getAccountName());
        shopFranchisee.setBankName(shopBankAccount.getBankName());
        shopFranchisee.setCardNumber(shopBankAccount.getAccountNo());
        return shopFranchisee;
    }

    @Override
    public List<ShopFranchisee> getList(ShopFranchisee shopFranchisee) {
        return baseMapper.getList(shopFranchisee);
    }

    @Override
    public ShopFranchisee getByMemberId(Long memberId) {
        LambdaQueryWrapper<ShopFranchisee> queryWrapper = new LambdaQueryWrapper<>();
        queryWrapper.eq(ShopFranchisee::getMemberId, memberId);
        queryWrapper.eq(ShopFranchisee::getAuditStatus, FranchiseeAuditStatusEnum.EXAMINATION_PASSED.getCode());
        queryWrapper.eq(ShopFranchisee::getDeleteStatus, DeleteStatus.NOT_DELETE.getCode());
        queryWrapper.eq(ShopFranchisee::getStatus, CommonStatus.OK.getCode());
        return this.getOne(queryWrapper);
    }
}
