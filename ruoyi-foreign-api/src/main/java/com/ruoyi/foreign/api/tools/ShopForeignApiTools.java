package com.ruoyi.foreign.api.tools;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.ruoyi.common.constant.Constants;
import com.ruoyi.common.core.domain.AjaxResult;
import com.ruoyi.common.core.domain.entity.SysDictData;
import com.ruoyi.common.core.redis.CacheUtil;
import com.ruoyi.common.enums.CommonStatus;
import com.ruoyi.common.enums.DistributorStatus;
import com.ruoyi.common.enums.ForeignSyncTypeEnum;
import com.ruoyi.common.enums.OrderSettingEnums;
import com.ruoyi.common.utils.DateUtils;
import com.ruoyi.common.utils.SignatureUtil;
import com.ruoyi.common.utils.StringUtils;
import com.ruoyi.common.utils.bean.BeanUtils;
import com.ruoyi.erp.common.constant.CacheKeyConstant;
import com.ruoyi.erp.common.enums.*;
import com.ruoyi.erp.service.*;
import com.ruoyi.model.*;
import com.ruoyi.model.api.v1.request.ApiAuthForeignRequest;
import com.ruoyi.model.api.v1.request.body.foreign.*;
import com.ruoyi.model.api.v1.response.body.foreign.*;
import com.ruoyi.model.domain.*;
import com.ruoyi.model.exception.ApiErrorCode;
import com.ruoyi.model.exception.ApiException;
import com.ruoyi.shop.common.enums.DeleteStatus;
import com.ruoyi.shop.common.enums.FranchiseeAuditStatusEnum;
import com.ruoyi.shop.common.enums.SpecTypeEnum;
import com.ruoyi.shop.domain.*;
import com.ruoyi.shop.handler.AsyncHandler;
import com.ruoyi.shop.service.*;
import com.ruoyi.system.service.ISysConfigService;
import com.ruoyi.system.service.ISysDictTypeService;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Component;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.math.RoundingMode;
import java.util.*;

@Component
public class ShopForeignApiTools {

    private final Logger logger = LoggerFactory.getLogger(this.getClass());

    @Value("${common.platformType:HK}")
    private String platformType;
    @Autowired
    private IShopMemberService shopMemberService;
    @Autowired
    private IShopBankAccountService iShopBankAccountService;
    @Autowired
    private IErpB2bOrderService erpB2bOrderService;
    @Autowired
    private IErpB2bOrderDetailService erpB2bOrderDetailService;
    @Autowired
    private IErpWarehouseService erpWarehouseService;
    @Autowired
    private IShopDistributorService shopDistributorService;
    @Autowired
    private IErpPlatformService erpPlatformService;
    @Autowired
    private IErpSyncDataService erpSyncDataService;
    @Autowired
    private IShopCodeOriginWineryService shopCodeOriginWineryService;
    @Autowired
    private ISysDictTypeService dictTypeService;
    @Autowired
    private AsyncHandler asyncHandler;
    @Autowired
    private IErpAccountService erpAccountService;
    @Autowired
    private ISysConfigService sysConfigService;
    @Autowired
    private IShopPromoterService promoterService;
    @Autowired
    private IShopFranchiseeService shopFranchiseeService;
    @Autowired
    private IErpB2bPurchaseOrderService erpB2bPurchaseOrderService;
    @Autowired
    private IShopProductService shopProductService;
    @Autowired
    private IErpB2bPurchaseOrderDetailService erpB2bPurchaseOrderDetailService;
    @Autowired
    private IShopSkuStockService shopSkuStockService;

    public void checkSignature(ApiAuthForeignRequest request){
        String sign;
        try {
            ErpPlatform currentPlatform = erpPlatformService.getByTips(platformType);
            Map<String, String> map = SignatureUtil.getSignatureMap(request.getHead());
            Map<String, String> bodyMap = SignatureUtil.getSignatureMap(request.getBody());
            map.putAll(bodyMap);
            sign = SignatureUtil.generateSignature(map, currentPlatform.getApiKey());
        }catch (Exception e){
            throw new ApiException(ApiErrorCode.CODE_402.getCode(), ApiErrorCode.CODE_402.getMessage());
        }
        if(!sign.equals(request.getHead().getSign())){
            throw new ApiException(ApiErrorCode.CODE_402.getCode(), ApiErrorCode.CODE_402.getMessage());
        }
    }


    /**
     * 同步会员信息
     */
    public void register(ApiAuthForeignRequest request) {
        ForeignRegisterRequestBody requestBody = (ForeignRegisterRequestBody)request.getBody();

        shopMemberService.register(requestBody.getUsername(),
                requestBody.getPhone(),
                requestBody.getPassword(),
                requestBody.getInvitationCode(),
                requestBody.getAreaCode(),
                requestBody.getTakeDeliveryPassword(),
                false);

        //当前为中心时   -->  新增条目到临时表
        if(Objects.equals(this.platformType, Constants.CENTER_ABBREVIATION)){
            ShopMember member = this.shopMemberService.login(requestBody.getPhone(), requestBody.getAreaCode());
            //插入中心数据库
            List<ErpPlatform> list = erpPlatformService.list();
            for(int i = 0; i <= list.size() - 1; i++){
                ErpPlatform platform = list.get(i);
                if(!platform.getAbbreviation().equals(Constants.CENTER_ABBREVIATION) && !Objects.equals(request.getHead().getPlatformId(), platform.getId())){
                    ErpSyncData erpSyncData = new ErpSyncData();
                    erpSyncData.setChangeTime(new Date());
                    erpSyncData.setSyncType(ForeignSyncTypeEnum.REGISTER_MEMBER.getCode());
                    erpSyncData.setPlatformId(platform.getId());
                    erpSyncData.setStatus(0);
                    erpSyncData.setSyncDataId(member.getId());
                    erpSyncDataService.save(erpSyncData);
                }
            }
        }
    }

    /**
     * 修改用户信息
     */
    public void handleModifyMemberInfo(ApiAuthForeignRequest request) throws Exception {
        ForeignModifyMemberRequestBody requestBody = (ForeignModifyMemberRequestBody) request.getBody();

        //验证该手机号是否已被注册
        ShopMember shopMember = shopMemberService.login(requestBody.getPhone(), requestBody.getAreaCode());
        if(shopMember == null) {
            throw new ApiException(ApiErrorCode.CODE_02.getCode(), "会员不存在");
        } else {
            //修改密码、忘记密码
            if (StringUtils.isNotEmpty(requestBody.getPassword())){
                shopMember.setPassword(requestBody.getPassword());
            }

            //修改提货密码选项
            if (requestBody.getIsTakePasswordByDelivery() != null) {
                shopMember.setIsTakePasswordByDelivery(requestBody.getIsTakePasswordByDelivery());
            }
            if (requestBody.getIsTakePasswordByQrcode() != null) {
                shopMember.setIsTakePasswordByQrcode(requestBody.getIsTakePasswordByQrcode());
            }

            //提货密码
            if (StringUtils.isNotEmpty(requestBody.getTakePassword())) {
                shopMember.setTakeDeliveryPassword(requestBody.getTakePassword());
            }

            //将个人信息更新到数据库
            if (StringUtils.isNotEmpty(requestBody.getUsername())){
                shopMember.setUsername(requestBody.getUsername());
            }
            if (StringUtils.isNotEmpty(requestBody.getBirthday())){
                shopMember.setBirthday(DateUtils.parseDate(requestBody.getBirthday(),"yyyy-MM-dd"));
            }
            if (requestBody.getGender() != null){
                shopMember.setGender(requestBody.getGender());
            }
//            if (StringUtils.isNotEmpty(requestBody.getIcon())) {
//                shopMember.setIcon(requestBody.getIcon());
//            }
            shopMemberService.updateById(shopMember);

            //当前为中心时   -->  新增条目到临时表
            if(Objects.equals(this.platformType, Constants.CENTER_ABBREVIATION)){
                //插入中心数据库
                List<ErpPlatform> list = erpPlatformService.list();
                for(int i = 0; i <= list.size() - 1; i++){
                    ErpPlatform platform = list.get(i);
                    if(!platform.getAbbreviation().equals(Constants.CENTER_ABBREVIATION) && !Objects.equals(request.getHead().getPlatformId(), platform.getId())){
                        ErpSyncData erpSyncData = new ErpSyncData();
                        erpSyncData.setChangeTime(new Date());
                        erpSyncData.setSyncType(ForeignSyncTypeEnum.EDIT_MEMBER.getCode());
                        erpSyncData.setPlatformId(platform.getId());
                        erpSyncData.setStatus(0);
                        erpSyncData.setSyncDataId(shopMember.getId());
                        erpSyncDataService.save(erpSyncData);
                    }
                }
            }
        }
    }

    /**
     * 新增分销商
     * @param request
     */
    public void handleSaveDistributor(ApiAuthForeignRequest request){
        ForeignSaveDistributorRequestBody requestBody = (ForeignSaveDistributorRequestBody) request.getBody();

        //验证该手机号是否已被注册
        ShopMember shopMember = shopMemberService.login(requestBody.getPhone(), requestBody.getAreaCode());
        if(shopMember == null) {
            throw new ApiException(ApiErrorCode.CODE_02.getCode(), "会员不存在");
        }
        ShopDistributor localDistributor = shopDistributorService.getByMemberAndNotRejected(shopMember.getId());
        if (localDistributor != null) {
            throw new ApiException(ApiErrorCode.CODE_02.getCode(), "此会员己申请或绑定了分销商");
        }

        ShopDistributor shopDistributor = new ShopDistributor();
        shopDistributor.setName(requestBody.getName());
        shopDistributor.setDistributorType(requestBody.getDistributorType());
        shopDistributor.setCompanyType(requestBody.getCompanyType());
        shopDistributor.setCertificatesType(requestBody.getCertificatesType());
        shopDistributor.setCertificatesPic(requestBody.getCertificatesPic());
        shopDistributor.setCertificatesNo(requestBody.getCertificatesNo());
        shopDistributor.setContactsPerson(requestBody.getContactsPerson());
        shopDistributor.setContactsPhone(requestBody.getContactsPhone());
        shopDistributor.setEmail(requestBody.getEmail());
        shopDistributor.setIdentityPicNegative(requestBody.getIdentityPicNegative());
        shopDistributor.setIdentityPicPositive(requestBody.getIdentityPicPositive());
        shopDistributor.setCreateTime(requestBody.getCreateTime());
        shopDistributor.setMemberId(shopMember.getId());
        shopDistributor.setCreateTime(requestBody.getCreateTime());
        shopDistributor.setAuditStatus(DistributorStatus.PENDING.getCode());
        boolean result = shopDistributorService.save(shopDistributor);

        if (result) {
            //已拒绝的不理银行卡
            if(!requestBody.getAuditStatus().equals(DistributorStatus.REJECTED.getCode())){
                ShopBankAccount shopBankAccount = new ShopBankAccount();
                List<ShopBankAccount> shopBankAccountList = iShopBankAccountService.list(new LambdaQueryWrapper<ShopBankAccount>()
                        .eq(ShopBankAccount::getMemberId, shopMember.getId())
                        .eq(ShopBankAccount::getIsDefault, CommonStatus.OK.getCode()));
                if (shopBankAccountList != null && shopBankAccountList.size() > 0) {
                    shopBankAccount.setIsDefault(CommonStatus.DISABLE.getCode());
                } else {
                    shopBankAccount.setIsDefault(CommonStatus.OK.getCode());
                }
                shopBankAccount.setDistributorId(shopDistributor.getId());
                shopBankAccount.setAccountName(requestBody.getAccountName());
                shopBankAccount.setAccountNo(requestBody.getAccountNo());
                shopBankAccount.setBankName(requestBody.getBankName());
                shopBankAccount.setMemberId(shopMember.getId());
                iShopBankAccountService.save(shopBankAccount);
            }

            //当前为中心时   -->  新增条目到临时表
            if(Objects.equals(this.platformType, Constants.CENTER_ABBREVIATION)){
                //插入中心数据库
                List<ErpPlatform> list = erpPlatformService.list();
                for(int i = 0; i <= list.size() - 1; i++){
                    ErpPlatform platform = list.get(i);
                    if(!platform.getAbbreviation().equals(Constants.CENTER_ABBREVIATION) && !Objects.equals(request.getHead().getPlatformId(), platform.getId())){
                        ErpSyncData erpSyncData = new ErpSyncData();
                        erpSyncData.setChangeTime(new Date());
                        erpSyncData.setSyncType(ForeignSyncTypeEnum.SAVE_DISTRIBUTOR.getCode());
                        erpSyncData.setPlatformId(platform.getId());
                        erpSyncData.setStatus(0);
                        erpSyncData.setSyncDataId(shopDistributor.getId());
                        erpSyncDataService.save(erpSyncData);
                    }
                }
            }
        }
    }

    public void handleUpdateB2bStockInStatus(ForeignUpdateStockInStatusRequestBody requestBody){
        ErpB2bOrder order = erpB2bOrderService.getOne(new LambdaQueryWrapper<ErpB2bOrder>().
                eq(ErpB2bOrder::getId, requestBody.getId()));
        if (order == null){
            throw new ApiException(ApiErrorCode.CODE_02.getCode(), "订单不存在");
        } else {
            order.setStockInStatus(requestBody.getStockInStatus());
            if (requestBody.getStockInStatus().equals(ErpB2BOrderStockInStatusEnum.STOCK_IN_COMPLETE.getCode())) {
                order.setStatus(ErpB2bOrderStatusEnum.COMPLETED.getCode());
                order.setCompleteTime(new Date());
            }
            erpB2bOrderService.updateById(order);
        }
    }

    @Transactional(rollbackFor = Exception.class)
    public void handleUpdateB2bOrderStatus(ForeignUpdateB2bStatusRequestBody requestBody){
        ErpB2bOrder order = erpB2bOrderService.getOne(new LambdaQueryWrapper<ErpB2bOrder>().
                eq(ErpB2bOrder::getId, requestBody.getId()));
        if (order == null){
            throw new ApiException(ApiErrorCode.CODE_02.getCode(), "订单不存在");
        } else {
            if(!requestBody.getStatus().equals(order.getStatus())){
                if (requestBody.getStatus().equals(ErpB2bOrderStatusEnum.CANCELED.getCode())){
                    order.setStatus(ErpB2bOrderStatusEnum.CANCELED.getCode());
                    //流水撤回
                    erpB2bOrderService.revokeB2bOrderHandle(order.getId(), order.getWarehouseId());
                }else if (requestBody.getStatus().equals(ErpB2bOrderStatusEnum.CONFIRM.getCode())){
                    order.setStatus(ErpB2bOrderStatusEnum.CONFIRM.getCode());
                }else {
                    throw new ApiException(ApiErrorCode.CODE_02.getCode(), "内部销售单状态错误");
                }
                erpB2bOrderService.updateById(order);
            }
        }
    }


    /**
     * 读取仓库列表
     * @param request
     */
    public void handleGetWarehouseList(ForeignGetWarehouseListResponseBody responseBody, ApiAuthForeignRequest request){
        LambdaQueryWrapper<ErpWarehouse> lqw = new LambdaQueryWrapper<>();
        lqw.eq(ErpWarehouse::getStatus, CommonStatus.OK.getCode());
        lqw.orderByDesc(ErpWarehouse::getCreateTime);
        List<ErpWarehouse> list = erpWarehouseService.list(lqw);

        List<ForeignErpWarehouse> erpWarehouseList = new ArrayList<>();
        ForeignErpWarehouse model = null;
        for (int j = 0; j <= list.size() - 1; j++) {
            model = new ForeignErpWarehouse();
            ErpWarehouse warehouse = list.get(j);
            model.setId(warehouse.getId());
            model.setName(warehouse.getName());
            model.setAreaId(warehouse.getAreaId());
            model.setRemark(warehouse.getRemark());
            model.setType(warehouse.getType());
            model.setStatus(warehouse.getStatus());
            model.setCreateTime(warehouse.getCreateTime());
            model.setAddress(warehouse.getAddress());
            model.setContactsName(warehouse.getContactsName());
            model.setContactsTel(warehouse.getContactsTel());
            model.setEmail(warehouse.getEmail());
            model.setCode(warehouse.getCode());
            erpWarehouseList.add(model);
        }
        responseBody.setErpWarehouseList(erpWarehouseList);
    }

    /**
     * 通过code获取仓库，新增和修改仓库时用到，判断code是否重复
     * @param request
     */
    public void handleGetWarehouse(ForeignGetWarehouseDetailResponseBody responseBody, ApiAuthForeignRequest request){
        ForeignGetErpWarehouseRequestBody requestBody = (ForeignGetErpWarehouseRequestBody) request.getBody();

        ErpWarehouse warehouse = erpWarehouseService.getOne(new LambdaQueryWrapper<ErpWarehouse>().
                eq(ErpWarehouse::getCode, requestBody.getCode()));
        if (warehouse == null) {
            throw new ApiException(ApiErrorCode.CODE_02.getCode(), "仓库不存在");
        }

        responseBody.setId(warehouse.getId());
        responseBody.setName(warehouse.getName());
        responseBody.setAreaId(warehouse.getAreaId());
        responseBody.setRemark(warehouse.getRemark());
        responseBody.setType(warehouse.getType());
        responseBody.setStatus(warehouse.getStatus());
        responseBody.setCreateTime(warehouse.getCreateTime());
        responseBody.setAddress(warehouse.getAddress());
        responseBody.setContactsName(warehouse.getContactsName());
        responseBody.setContactsTel(warehouse.getContactsTel());
        responseBody.setEmail(warehouse.getEmail());
        responseBody.setCode(warehouse.getCode());
    }

    /**
     * 根据字典类型查询从库字典数据
     * @param request
     */
    public void handleSelectDictData(ForeignSelectDictDataResponseBody responseBody, ApiAuthForeignRequest request){
        ForeignSelectDictDataRequestBody requestBody = (ForeignSelectDictDataRequestBody) request.getBody();

        List<SysDictData> data = dictTypeService.selectSlaveDictDataByType(requestBody.getDictType());

        List<ForeignSysDictData> dataList = new ArrayList<>();
        ForeignSysDictData model = null;
        for (int j = 0; j <= data.size() - 1; j++) {
            model = new ForeignSysDictData();
            SysDictData sysDictData = data.get(j);
            model.setDictCode(sysDictData.getDictCode());
            model.setDictSort(sysDictData.getDictSort());
            model.setDictLabel(sysDictData.getDictLabel());
            model.setDictValue(sysDictData.getDictValue());
            model.setDictType(sysDictData.getDictType());
            model.setCssClass(sysDictData.getCssClass());
            model.setListClass(sysDictData.getListClass());
            model.setIsDefault(sysDictData.getIsDefault());
            model.setStatus(sysDictData.getStatus());
            dataList.add(model);
        }
        responseBody.setList(dataList);
    }

    public void handleSaveCodeOriginWinery(ApiAuthForeignRequest request) {
        ForeignCodeOriginWineryRequestBody requestBody = (ForeignCodeOriginWineryRequestBody) request.getBody();
        ShopCodeOriginWinery  codeOriginWinery = new ShopCodeOriginWinery();
        BeanUtils.copyProperties(requestBody, codeOriginWinery);
        if (requestBody.getLevel() == 2) {
            //找上一级酒庄编码
            ShopCodeOriginWinery codeOriginWineryOne = shopCodeOriginWineryService.lambdaQuery()
                    .eq(ShopCodeOriginWinery::getCodeUuid, requestBody.getParentUuid())
                    .one();
            codeOriginWinery.setParentId(codeOriginWineryOne.getId());
        }else{
            codeOriginWinery.setParentId(0L);
        }
        Boolean existsResult = shopCodeOriginWineryService.ifExistsCode(codeOriginWinery);
        if (existsResult) {
            throw new ApiException(ApiErrorCode.CODE_02.getCode(), "该酒庄编码重复");
        }
        String code = shopCodeOriginWineryService.generateCode();
        codeOriginWinery.setRfidCode(code);
        shopCodeOriginWineryService.save(codeOriginWinery);
        //当前为中心时   -->  新增条目到临时表
        if(Objects.equals(this.platformType, Constants.CENTER_ABBREVIATION)){
            this.erpSyncDataService.insertSyncDataRecode(
                    ForeignSyncTypeEnum.SAVE_CODE_ORIGIN_WINERY.getCode(),
                    codeOriginWinery.getId(),
                    request.getHead().getPlatformId());
        }

    }
    public void handleUpdateCodeOriginWinery(ApiAuthForeignRequest request) {
        ForeignCodeOriginWineryRequestBody requestBody = (ForeignCodeOriginWineryRequestBody) request.getBody();
        ShopCodeOriginWinery  codeOriginWinery = new ShopCodeOriginWinery();
        BeanUtils.copyProperties(requestBody, codeOriginWinery);
        if (requestBody.getLevel() == 2) {
            //找上一级酒庄编码
            ShopCodeOriginWinery codeOriginWineryOne = shopCodeOriginWineryService.lambdaQuery()
                    .eq(ShopCodeOriginWinery::getCodeUuid, requestBody.getParentUuid())
                    .one();
            codeOriginWinery.setParentId(codeOriginWineryOne.getId());
        }else{
            codeOriginWinery.setParentId(0L);
        }

        //找到旧酒庄编码
        ShopCodeOriginWinery oldCodeOriginWinery = shopCodeOriginWineryService.lambdaQuery()
                .eq(ShopCodeOriginWinery::getCodeUuid, requestBody.getCodeUuid())
                .one();
        if (oldCodeOriginWinery == null) {
            throw new ApiException(ApiErrorCode.CODE_02.getCode(), "该酒庄不存在");
        }
        codeOriginWinery.setId(oldCodeOriginWinery.getId());
        //判断是否重复
        Boolean existsResult = shopCodeOriginWineryService.ifExistsCode(codeOriginWinery);
        if (existsResult) {
            throw new ApiException(ApiErrorCode.CODE_02.getCode(), "该酒庄编码重复");
        }
        codeOriginWinery.setRfidCode(oldCodeOriginWinery.getRfidCode());
        shopCodeOriginWineryService.updateById(codeOriginWinery);
        //当前为中心时   -->  新增条目到临时表
        if(Objects.equals(this.platformType, Constants.CENTER_ABBREVIATION)){
            this.erpSyncDataService.insertSyncDataRecode(
                    ForeignSyncTypeEnum.EDIT_CODE_ORIGIN_WINERY.getCode(),
                    codeOriginWinery.getId(),
                    request.getHead().getPlatformId());
        }
    }


    //修改分销商
    public void handleEditDistributor(ApiAuthForeignRequest request) {
        ForeignEditDistributorRequestBody requestBody = (ForeignEditDistributorRequestBody) request.getBody();

        ShopMember member = shopMemberService.login(
                requestBody.getMemberPhone(),
                requestBody.getMemberAreaCode());
        if (member == null) {
            throw new ApiException(ApiErrorCode.CODE_02.getCode(), "会员不存在");
        }
        ShopDistributor shopDistributor = shopDistributorService.getByMemberAndNotRejected(member.getId());
        if(shopDistributor == null){
            throw new ApiException(ApiErrorCode.CODE_02.getCode(), "分销商不存在");
        }
        shopDistributor.setMemberLevelId(requestBody.getMemberLevelId());
        shopDistributor.setUpdateTime(requestBody.getUpdateTime());
        shopDistributor.setUpdateBy(requestBody.getUpdateBy());
        shopDistributorService.updateById(shopDistributor);
        //价格变更
        asyncHandler.updateCartItemByShopDistributor(member.getId(), shopDistributor.getType());
        //当前为中心时   -->  新增条目到临时表
        if(Objects.equals(this.platformType, Constants.CENTER_ABBREVIATION)){
            //插入中心数据库
            this.erpSyncDataService.insertSyncDataRecode(
                    ForeignSyncTypeEnum.EDIT_DISTRIBUTOR.getCode(),
                    shopDistributor.getId(),
                    request.getHead().getPlatformId());
        }
    }

    //审批分销商
    public void handleApproveDistributor(ApiAuthForeignRequest request) {
        ForeignApproveDistributorRequestBody requestBody = (ForeignApproveDistributorRequestBody) request.getBody();
        ShopMember member = shopMemberService.login(
                requestBody.getMemberPhone(),
                requestBody.getMemberAreaCode());
        if (member == null) {
            throw new ApiException(ApiErrorCode.CODE_02.getCode(), "会员不存在");
        }
        ShopDistributor shopDistributor = shopDistributorService.getByMemberAndNotRejected(member.getId());
        if(shopDistributor == null){
            throw new ApiException(ApiErrorCode.CODE_02.getCode(), "分销商不存在");
        }
        BeanUtils.copyProperties(requestBody, shopDistributor);

        if(shopDistributor.getAuditStatus().equals(DistributorStatus.APPROVED.getCode())){
            //会员身份
            shopMemberService.updateDistributorId(member.getId(), shopDistributor.getId());
            //价格变更
            asyncHandler.updateCartItemByShopDistributor(member.getId(), shopDistributor.getType());
            //分润比例默认值
            shopDistributor.setShareRatio(new BigDecimal(sysConfigService.getConfigValueByConfigKey(OrderSettingEnums.DISTRIBUTOR_PROFIT_DEFAULT.getCode())));
            //给分销商添加利润账号
            ErpAccount erpAccount = erpAccountService.getByMemberId(member.getId());
            if (erpAccount == null) {
                erpAccount = new ErpAccount();
                erpAccount.setName(requestBody.getName());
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
                erpAccount.setMemberId(member.getId());
                erpAccountService.save(erpAccount);
            } else {
                erpAccount.setDistributorId(shopDistributor.getId());
                erpAccountService.updateById(erpAccount);
            }
        }else{
            shopMemberService.updateDistributorId(member.getId(), null);
            LambdaQueryWrapper<ShopBankAccount> lqw = new LambdaQueryWrapper<>();
            lqw.eq(ShopBankAccount::getDistributorId, shopDistributor.getId());
            iShopBankAccountService.remove(lqw);
        }
        shopDistributorService.updateById(shopDistributor);

        //当前为中心时   -->  新增条目到临时表
        if(Objects.equals(this.platformType, Constants.CENTER_ABBREVIATION)){
            //插入中心数据库
            this.erpSyncDataService.insertSyncDataRecode(
                    ForeignSyncTypeEnum.APPROVE_DISTRIBUTOR.getCode(),
                    shopDistributor.getId(),
                    request.getHead().getPlatformId());
        }
    }

    public void changeDistributorStatus(ApiAuthForeignRequest request) {
        ForeignEditDistributorRequestBody requestBody = (ForeignEditDistributorRequestBody) request.getBody();
        ShopMember member = shopMemberService.login(
                requestBody.getMemberPhone(),
                requestBody.getMemberAreaCode());
        if (member == null) {
            throw new ApiException(ApiErrorCode.CODE_02.getCode(), "会员不存在");
        }

        ShopDistributor newDistributor = shopDistributorService.getByMemberAndNotRejected(member.getId());
        if (newDistributor == null) {
            throw new ApiException(ApiErrorCode.CODE_02.getCode(), "分销商不存在");
        }
        newDistributor.setStatus(requestBody.getStatus());
        newDistributor.setUpdateTime(requestBody.getUpdateTime());
        newDistributor.setUpdateBy(requestBody.getUpdateBy());
        this.shopDistributorService.updateById(newDistributor);

        //当前为中心时   -->  新增条目到临时表
        if(Objects.equals(this.platformType, Constants.CENTER_ABBREVIATION)){
            //插入中心数据库
            this.erpSyncDataService.insertSyncDataRecode(
                    ForeignSyncTypeEnum.CHANGE_DISTRIBUTOR_STATUS.getCode(),
                    newDistributor.getId(),
                    request.getHead().getPlatformId());
        }
    }

    /**
     * App用户登录同步Token信息
     * @param request
     */
    public void handleSyncDeviceToken(ApiAuthForeignRequest request){
        ForeignSyncDeviceTokenRequestBody requestBody = (ForeignSyncDeviceTokenRequestBody) request.getBody();

        //验证该手机号是否已被注册
        ShopMember shopMember = shopMemberService.login(requestBody.getPhone(), requestBody.getAreaCode());
        if(shopMember == null) {
            throw new ApiException(ApiErrorCode.CODE_02.getCode(), "会员不存在");
        }
        shopMember.setDeviceToken(requestBody.getDeviceToken());
        shopMember.setIsGooglePlay(requestBody.getIsGooglePlay());
        boolean result = shopMemberService.updateById(shopMember);

        if (result) {
            //当前为中心时   -->  新增条目到临时表
            if(Objects.equals(this.platformType, Constants.CENTER_ABBREVIATION)){
                //插入中心数据库
                List<ErpPlatform> list = erpPlatformService.list();
                for(int i = 0; i <= list.size() - 1; i++){
                    ErpPlatform platform = list.get(i);
                    if(!platform.getAbbreviation().equals(Constants.CENTER_ABBREVIATION) && !Objects.equals(request.getHead().getPlatformId(), platform.getId())){
                        ErpSyncData erpSyncData = new ErpSyncData();
                        erpSyncData.setChangeTime(new Date());
                        erpSyncData.setSyncType(ForeignSyncTypeEnum.MODIFY_DEVICE_TOKEN.getCode());
                        erpSyncData.setPlatformId(platform.getId());
                        erpSyncData.setStatus(0);
                        erpSyncData.setSyncDataId(shopMember.getId());
                        erpSyncDataService.save(erpSyncData);
                    }
                }
            }
        }
    }

    /**
     * 新增促销员
     * @param request
     */
    public void handleSavePromoter(ApiAuthForeignRequest request){
        ForeignSavePromoterRequestBody requestBody = (ForeignSavePromoterRequestBody) request.getBody();

        ShopMember promoterMember = shopMemberService.login(requestBody.getPromoterPhone(), requestBody.getPromoterAreaCode());
        if(promoterMember == null) {
            throw new ApiException(ApiErrorCode.CODE_02.getCode(), "会员不存在");
        }
        ShopMember distributorMember = shopMemberService.login(requestBody.getDistributorPhone(), requestBody.getDistributorAreaCode());
        if(distributorMember == null) {
            throw new ApiException(ApiErrorCode.CODE_02.getCode(), "会员不存在");
        }
        ShopDistributor distributor = shopDistributorService.getByMemberAndNotRejected(distributorMember.getId());
        if (distributor == null) {
            throw new ApiException(ApiErrorCode.CODE_02.getCode(), "分销商不存在");
        }

        //检查身份
        checkIsDistributor(promoterMember);
        checkIsExist(promoterMember.getId(), distributor.getId());

        if(StringUtils.isNotEmpty(promoterMember.getReferralCode())){
            if(promoterMember.getReferralCode().length() <= 6) {
                if (!promoterMember.getReferralCode().equals(distributor.getDistributorCode())) {
                    throw new ApiException(ApiErrorCode.CODE_02.getCode(),"该会员已被其他分销商绑定，请联系管理员解绑分销商或注册新会员再进行绑定");
                }
            }else{
                boolean isExist = promoterService.checkIsInDistributor(distributor.getId(), promoterMember.getReferralCode());
                if(!isExist){
                    throw new ApiException(ApiErrorCode.CODE_02.getCode(),"该会员已被其他分销商绑定，请联系管理员解绑分销商或注册新会员再进行绑定");
                }
            }
        }
        boolean result = promoterService.insertPromoter(requestBody.getUuid(), promoterMember.getId(), distributor.getId(), requestBody.getPromotionCode(), requestBody.getName());

        if (result) {
            promoterMember.setPromoterId(requestBody.getUuid());
            promoterMember.setReferralCode(distributor.getDistributorCode());
            promoterMember.setBelongPromoterId("");
            shopMemberService.updateById(promoterMember);

            //当前为中心时   -->  新增条目到临时表
            if(Objects.equals(this.platformType, Constants.CENTER_ABBREVIATION)){
                //插入中心数据库
                List<ErpPlatform> list = erpPlatformService.list();
                for(int i = 0; i <= list.size() - 1; i++){
                    ErpPlatform platform = list.get(i);
                    if(!platform.getAbbreviation().equals(Constants.CENTER_ABBREVIATION) && !Objects.equals(request.getHead().getPlatformId(), platform.getId())){
                        ErpSyncData erpSyncData = new ErpSyncData();
                        erpSyncData.setChangeTime(new Date());
                        erpSyncData.setSyncType(ForeignSyncTypeEnum.SAVE_PROMOTER.getCode());
                        erpSyncData.setPlatformId(platform.getId());
                        erpSyncData.setStatus(0);
                        erpSyncData.setSyncDataId(promoterMember.getId());
                        erpSyncDataService.save(erpSyncData);
                    }
                }
            }
        }
    }

    private void checkIsDistributor(ShopMember shopMember){
        if(shopMember.getFranchiseeId() != null) {
            ShopFranchisee shopFranchisee = shopFranchiseeService.getById(shopMember.getFranchiseeId());
            if(shopFranchisee != null && DeleteStatus.N.getCode().equals(shopFranchisee.getDeleteStatus())) {
                if(FranchiseeAuditStatusEnum.EXAMINATION_PASSED.getCode().equals(shopFranchisee.getAuditStatus()) ){
                    if (shopFranchisee.getStatus().equals(1)) {
                        throw new ApiException(ApiErrorCode.CODE_02.getCode(),"该会员为加盟商，无法添加为销售员");
                    }
                }
            }
        }

        if(shopMember.getDistributorId() != null){
            ShopDistributor shopDistributor = shopDistributorService.getById(shopMember.getDistributorId());
            if(shopDistributor != null) {
                if (DistributorStatus.APPROVED.getCode().equals(shopDistributor.getAuditStatus())) {
                    if (shopDistributor.getStatus().equals("1")) {
                        throw new ApiException(ApiErrorCode.CODE_02.getCode(),"该会员为分销商，无法添加为销售员");
                    }
                }
            }
        }
    }

    private void checkIsExist(Long memberId, Long distributorId){
        ShopPromoter promoter = promoterService.getPromoter(memberId, distributorId);
        if(promoter != null) {
            throw new ApiException(ApiErrorCode.CODE_02.getCode(),"你已添加过该销售员");
        }

        promoter = promoterService.getEnablePromoter(memberId);
        if(promoter != null){
            throw new ApiException(ApiErrorCode.CODE_02.getCode(),"该会员已成为其他分销商的销售员");
        }
    }



    //修改销售员状态
    public void changePromoterStatus(ApiAuthForeignRequest request) {
        ForeignEditPromoterRequestBody requestBody = (ForeignEditPromoterRequestBody) request.getBody();

        ShopPromoter shopPromoter = promoterService.getById(requestBody.getUuid());
        if(shopPromoter == null){
            throw new ApiException(ApiErrorCode.CODE_02.getCode(),"销售员不存在");
        }
        ShopMember shopMember = shopMemberService.getById(shopPromoter.getMemberId());
        if(shopMember == null){
            throw new ApiException(ApiErrorCode.CODE_02.getCode(),"会员不存在");
        }
        if(!shopMember.getStatus().equals(1)){
            throw new ApiException(ApiErrorCode.CODE_02.getCode(),"该会员已被禁用");
        }
        ShopDistributor distributor = shopDistributorService.getById(shopPromoter.getDistributorId());
        if (distributor == null) {
            throw new ApiException(ApiErrorCode.CODE_02.getCode(), "分销商不存在");
        }

        //同时只能存在一个启用状态的促销员
        if (requestBody.getStatus().equals(1)){
            checkIsDistributor(shopMember);

            ShopPromoter otherPromoter = promoterService.getEnablePromoter(shopMember.getId());
            if(otherPromoter != null && !otherPromoter.getDistributorId().equals(distributor.getId())){
                throw new ApiException(ApiErrorCode.CODE_02.getCode(),"该会员已成为其他分销商的销售员, 无法启用");
            }

            if(StringUtils.isNotEmpty(shopMember.getReferralCode())){
                if(shopMember.getReferralCode().length() <= 6) {
                    if (!shopMember.getReferralCode().equals(distributor.getDistributorCode())) {
                        throw new ApiException(ApiErrorCode.CODE_02.getCode(),"该会员已被其他分销商绑定，请联系管理员解绑分销商或注册新会员再进行绑定");
                    }
                }
            }
        }

        shopPromoter.setStatus(requestBody.getStatus());
        boolean result = promoterService.updateById(shopPromoter);

        if (result) {
            if (requestBody.getStatus().equals(1)) {
                shopMember.setPromoterId(shopPromoter.getId());
                shopMember.setReferralCode(distributor.getDistributorCode());
                shopMember.setBelongPromoterId("");
                shopMemberService.updateById(shopMember);
            }

            //当前为中心时   -->  新增条目到临时表
            if (Objects.equals(this.platformType, Constants.CENTER_ABBREVIATION)) {
                //插入中心数据库
                this.erpSyncDataService.insertSyncDataRecode(
                        ForeignSyncTypeEnum.CHANGE_PROMOTER_STATUS.getCode(),
                        shopMember.getId(),
                        request.getHead().getPlatformId());
            }
        }
    }


    /**
     * 审批内部销售单时新增内部销售采购单
     * @param request
     */
    @Transactional(rollbackFor = Exception.class)
    public void handleSavePurchase(ApiAuthForeignRequest request){
        ForeignSavePurchaseRequestBody requestBody = (ForeignSavePurchaseRequestBody) request.getBody();

        boolean snExists = erpB2bPurchaseOrderService.purchaseOrderSnExists(requestBody.getB2bPurchaseOrderSn());
        if (snExists) {
            throw new ApiException(ApiErrorCode.CODE_02.getCode(), "该原始内部采购单已经录入，请勿重复创建");
        }

        BigDecimal totalAmount = BigDecimal.ZERO;
        for (ErpB2bPurchaseOrderDetailModel detailModel : requestBody.getB2bPurchaseOrderDetailList()) {
            if (StringUtils.isEmpty(detailModel.getProductSn())) {
                continue;
            }
            if (Objects.equals(detailModel.getSpecType(), SpecTypeEnum.NOTNULL.getCode())) {
                List<ShopProduct> productList = shopProductService.list(new LambdaQueryWrapper<ShopProduct>()
                        .eq(ShopProduct::getDeleteStatus, DeleteStatus.N.getCode())
                        .eq(ShopProduct::getProductSn, detailModel.getProductSn()));
                if (productList.size() == 0) {
                    throw new ApiException(ApiErrorCode.CODE_02.getCode(), "找不到多规格商品：" + detailModel.getProductName() + "【" + detailModel.getProductSn() + "】");
                } else if (productList.size() > 1) {
                    throw new ApiException(ApiErrorCode.CODE_02.getCode(), "多规格商品：" + detailModel.getProductName() + "【" + detailModel.getProductSn() + "】 有重复的SKU");
                }
            }
            List<ShopProduct> shopProductList=shopProductService.getListBySn(detailModel.getProductSn());
            if (shopProductList.size()>1){
                throw new ApiException(ApiErrorCode.CODE_02.getCode(), "系统错误，商品："+detailModel.getProductSn()+" 在系统中有多条记录！");
            } else if (shopProductList.isEmpty()) {
                //同步商品信息
                shopProductService.createB2bProduct(detailModel, requestBody.getWarehouseType(), requestBody.getFormPlatformId());
            } else {
                ShopProduct product =shopProductList.get(0);
                detailModel.setProductId(product.getId());
                detailModel.setUnitId(product.getErpUnitId());
                ShopSkuStock skuStock = shopSkuStockService.getSkuStock(product.getId(), detailModel.getSpData());
                if(skuStock != null){
                    detailModel.setProductSkuId(skuStock.getId());
                }
                //同步仓库商品信息
                shopProductService.syncShopWarehouse(product,requestBody.getWarehouseType());
            }

            BigDecimal itemPurAmount = detailModel.getPrice().multiply(new BigDecimal(detailModel.getQuantity()));
            totalAmount = totalAmount.add(itemPurAmount).setScale(2, RoundingMode.HALF_UP);
        }

        ErpB2bPurchaseOrder purchaseOrder = new ErpB2bPurchaseOrder();
        purchaseOrder.setPurchaseOrderSn(requestBody.getB2bPurchaseOrderSn());
        purchaseOrder.setCreator(requestBody.getCreator());
        purchaseOrder.setCreateTime(new Date());
        purchaseOrder.setPayStatus(ErpPurchaseOrderPayStatusEnum.WAITING_TO_PAY.getCode());
        purchaseOrder.setStatus(ErpB2bPurchaseOrderStatusEnum.CREATED.getCode());
        purchaseOrder.setCurrency(requestBody.getCurrency());
        purchaseOrder.setWarehouseType(requestBody.getWarehouseType());
        purchaseOrder.setFromPlatformId(requestBody.getFormPlatformId());
        purchaseOrder.setTotalAmount(totalAmount);
        purchaseOrder.setPayableAmount(totalAmount);
        erpB2bPurchaseOrderService.save(purchaseOrder);

        erpB2bPurchaseOrderDetailService.savePurchaseOrderDetail(purchaseOrder, requestBody.getB2bPurchaseOrderDetailList());
    }

    /**
     * 审批内部采购单时判断该内部销售单是否已出仓
     * @param request
     */
    public void handleB2bCheckStatus(ApiAuthForeignRequest request, ForeignGetB2bStockOutStatusResponseBody responseBody){
        ForeignGetB2bStockOutStatusRequestBody requestBody = (ForeignGetB2bStockOutStatusRequestBody) request.getBody();

        ErpB2bOrder order = erpB2bOrderService.getOne(new LambdaQueryWrapper<ErpB2bOrder>().
                eq(ErpB2bOrder::getId, requestBody.getId()));
        if (order == null){
            throw new ApiException(ApiErrorCode.CODE_02.getCode(), "订单不存在");
        } else {
            responseBody.setStockOutStatus(order.getIsStockOut());
        }
    }

    /**
     * 内部采购进仓时拿回内部销售出仓的RFID列表
     * @param request
     */
    public void handleGetStockOutRfids(ApiAuthForeignRequest request, ForeignGetB2bStockOutRfidResponseBody responseBody){
        ForeignGetB2bStockOutRfidRequestBody requestBody = (ForeignGetB2bStockOutRfidRequestBody) request.getBody();

        ErpB2bOrder order = erpB2bOrderService.getOne(new LambdaQueryWrapper<ErpB2bOrder>().
                eq(ErpB2bOrder::getId, requestBody.getId()));
        if (order == null){
            throw new ApiException(ApiErrorCode.CODE_02.getCode(), "内部销售单不存在");
        } else {
            List<B2bOrderDetailRfidModel> detailModelList = erpB2bOrderDetailService.getDetailRfidListByErpB2bOrderId(order.getId());
            responseBody.setDetailList(detailModelList);
        }
    }
}
