package com.ruoyi.shop.service.impl;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.ruoyi.common.annotation.DataSource;
import com.ruoyi.common.constant.Constants;
import com.ruoyi.common.constant.SystemConfigConstant;
import com.ruoyi.common.core.domain.entity.SysDictData;
import com.ruoyi.common.enums.CommonStatus;
import com.ruoyi.common.enums.DataSourceType;
import com.ruoyi.common.enums.MessageTypeEnum;
import com.ruoyi.model.exception.ApiErrorCode;
import com.ruoyi.model.exception.ApiException;
import com.ruoyi.shop.common.enums.IntegrationChangeType;
import com.ruoyi.shop.common.exception.IntegrationException;
import com.ruoyi.shop.domain.ShopDistributor;
import com.ruoyi.shop.domain.ShopMember;
import com.ruoyi.shop.domain.ShopMemberLevel;
import com.ruoyi.shop.domain.ShopPromoter;
import com.ruoyi.shop.mapper.ShopMemberMapper;
import com.ruoyi.shop.model.NotifyTokenModel;
import com.ruoyi.shop.model.ShopMemberModel;
import com.ruoyi.shop.service.*;
import com.ruoyi.shop.thread.SendAppNoticeThread;
import com.ruoyi.system.service.ISysConfigService;
import org.apache.commons.collections.CollectionUtils;
import org.apache.commons.lang3.StringUtils;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;

import java.math.BigDecimal;
import java.math.RoundingMode;
import java.util.*;

/**
 * 商城会员Service业务层处理
 *
 * @author ruoyi
 * @date 2021-03-09
 */
@Service
public class ShopMemberServiceImpl extends ServiceImpl<ShopMemberMapper, ShopMember> implements IShopMemberService {
    private final Logger logger = LoggerFactory.getLogger(this.getClass());

    @Autowired
    private ISysConfigService sysConfigService;

    @Autowired
    private IShopIntegrationChangeHistoryService shopIntegrationChangeHistoryService;

    @Autowired
    private IShopMemberLevelService shopMemberLevelService;

    @Autowired
    private IShopDistributorService shopDistributorService;

    @Autowired
    private IShopBankAccountService shopBankAccountService;

    @Autowired
    private IShopPromoterService shopPromoterService;

    @Value("${common.platformType:HK}")
    private String platformType;

    @Override
    public List<SysDictData> getMemberLevel() {
        List<Map<String, Object>> memberLevel = baseMapper.getMemberLevel();
        List<SysDictData> sysDictDataList = new ArrayList<>();
        for (Map<String, Object> map : memberLevel) {
            Long dictValue = (Long) map.get("id");
            String dictLabel = (String) map.get("name");
            SysDictData sysDictData = new SysDictData();
            sysDictData.setDictLabel(dictLabel);
            sysDictData.setDictValue(String.valueOf(dictValue));
            sysDictDataList.add(sysDictData);
        }
        return sysDictDataList;
    }

    @Override
    public List<NotifyTokenModel> getIdAndDeviceToken(List<Long> userList) {
        List<NotifyTokenModel> userMap = new ArrayList<>();
        if (userList == null) {
            return userMap;
        }
        for (Long userId : userList) {
            ShopMember shopMember = this.getOne(new LambdaQueryWrapper<ShopMember>()
                    .eq(ShopMember::getStatus, 1)
                    .eq(ShopMember::getId, userId));
            if (shopMember == null || StringUtils.isBlank(shopMember.getDeviceToken())) {
                continue;
            }
            NotifyTokenModel model = new NotifyTokenModel();
            model.setId(userId);
            model.setDeviceToken(shopMember.getDeviceToken());
            model.setDeviceType(shopMember.getDeviceType());
            userMap.add(model);
        }
        return userMap;
    }

    @Override
    public boolean checkExistByPhone(String phone) {
        LambdaQueryWrapper<ShopMember> queryWrapper = new LambdaQueryWrapper<>();
        queryWrapper.eq(ShopMember::getPhone, phone);
        int count = this.count(queryWrapper);
        return count > 0;
    }

    @Override
    public boolean checkExistByUsername(String username) {
        LambdaQueryWrapper<ShopMember> queryWrapper = new LambdaQueryWrapper<>();
        queryWrapper.eq(ShopMember::getUsername, username);
        int count = this.count(queryWrapper);
        return count > 0;
    }

    /**
     *
     * @param username
     * @param phone
     * @param password
     * @param invitationCode
     * @param areaCode
     * @param takeDeliveryPassword
     * @param isAddIntegration  新注册用户，只有当前平台注册的有积分。积分不同步
     */
    @Override
    public void register(String username, String phone, String password, String invitationCode, String areaCode, String takeDeliveryPassword, Boolean isAddIntegration) {
        ShopMember shopMember = this.login(phone, areaCode);
        if (shopMember != null) {
            throw new ApiException(ApiErrorCode.CODE_02.getCode(), "该号码已被注册");
        }
        shopMember = new ShopMember();
        shopMember.setUsername(username);
        shopMember.setPhone(phone);
        shopMember.setAreaCode(areaCode);
        shopMember.setStatus(CommonStatus.OK.getCode());
        shopMember.setCreateTime(new Date());
        shopMember.setPassword(password);
        shopMember.setIntegration(0L);
        shopMember.setHistoryIntegration(0L);
        shopMember.setIsTakePasswordByQrcode(0);
        shopMember.setIsTakePasswordByDelivery(1);
        if (StringUtils.isNotEmpty(takeDeliveryPassword)) {
            shopMember.setTakeDeliveryPassword(takeDeliveryPassword);
        }
        //5.判断邀请码是否为空
        if(StringUtils.isNotEmpty(invitationCode)){
            shopMember.setReferralCode(invitationCode);
            //6.判断邀请码归属
            if (("A".equals(String.valueOf(invitationCode.charAt(0)))&&invitationCode.length()==7)){
                ShopPromoter promoterModel = shopPromoterService.findByPromoter(invitationCode);
                if (promoterModel == null) {
                    throw new ApiException(ApiErrorCode.CODE_02.getCode(),"促销员号码不存在");
                }
                //根据promoter码值查询shop_promoter表,查询属于那个促销员
                shopMember.setBelongPromoterId(promoterModel.getId());
            }else {
                ShopDistributor shopDistributor = shopDistributorService.getByInvitationCode(invitationCode);
                if (shopDistributor == null) {
                    throw new ApiException(ApiErrorCode.CODE_02.getCode(), "推荐人号码不存在");
                }
                ShopMemberLevel shopMemberLevel = shopMemberLevelService.getById(shopDistributor.getMemberLevelId());
                if (shopMemberLevel != null) {
                    shopMember.setMemberLevelId(shopMemberLevel.getId());
                    shopMember.setHistoryIntegration(shopMemberLevel.getGrowthPoint());
                }
            }
        }

        if(!this.save(shopMember)){
            throw new ApiException(ApiErrorCode.CODE_02.getCode(), "注册失败");
        }
        //isAddIntegration:true为当前平台，新增积分，false：其他平台，只同步MemberLevelId
        if(isAddIntegration) {
            shopIntegrationChangeHistoryService.getIntegrationByRegister(shopMember);
        } else {
            List<ShopMemberLevel> memberLevelList = shopMemberLevelService.list(new LambdaQueryWrapper<ShopMemberLevel>().orderByAsc(ShopMemberLevel::getGrowthPoint));
            int index = shopMember.getHistoryIntegration().intValue() - memberLevelList.get(0).getGrowthPoint().intValue();
            int result = 0;
            Long levelId = memberLevelList.get(0).getId();
            for (ShopMemberLevel shopMemberLevel : memberLevelList) {
                int nex = shopMember.getHistoryIntegration().intValue() - shopMemberLevel.getGrowthPoint().intValue();
                if (nex <= index && nex >= 0) {
                    index = nex;
                    result++;
                    levelId = shopMemberLevel.getId();
                }
            }
            if (result > 0) {
                shopMember.setMemberLevelId(levelId);
            }
            this.updateById(shopMember);
        }

        try {
            //在哪里注册，就发对应平台
            if (isAddIntegration && StringUtils.isNotEmpty(invitationCode)) {
                List<Long> userList = getMemberId(invitationCode);
                List<NotifyTokenModel> userMap = this.getIdAndDeviceToken(userList);
                String msg = sysConfigService.getByTypeKeyAndConfigKey(SystemConfigConstant.APP_NOFITY_SETTING, SystemConfigConstant.APP_NOFITY_MSG2);
                new Thread(new SendAppNoticeThread(msg, MessageTypeEnum.MEMBER_ADD.getCode(), userMap, null, null, platformType, null)).start();
            }
        } catch (Exception e) {
            logger.error(e.toString());
        }
    }

    public List<Long> getMemberId(String code) {
        List<Long> userList = new ArrayList<>();
        if (("A".equals(String.valueOf(code.charAt(0))) && code.length() == 7)) {
            ShopPromoter promoter = shopPromoterService.findByPromoter(code);
            if (promoter != null) {
                Long memberId = shopDistributorService.getShopDistributorById(promoter.getDistributorId()).getMemberId();
                if (memberId != null) {
                    userList.add(promoter.getMemberId());
                    userList.add(memberId);
                }
            }
        } else {
            Long memberId = shopDistributorService.getByInvitationCode(code).getMemberId();
            if (memberId != null) {
                userList.add(memberId);
            }
        }
        return userList;
    }

    @Override
    public boolean forgetPassword(ShopMember shopMember, String password) {
        shopMember.setPassword(password);
        return this.updateById(shopMember);
    }

    @Override
    public ShopMember login(String phone, String areaCode) {
        LambdaQueryWrapper<ShopMember> queryWrapper = new LambdaQueryWrapper<>();
        queryWrapper.eq(ShopMember::getPhone, phone);
        queryWrapper.eq(ShopMember::getAreaCode, areaCode);
        return this.getOne(queryWrapper);
    }

    @Override
    public ShopMember getMemberSlave(String phone, String areaCode) {
        LambdaQueryWrapper<ShopMember> queryWrapper = new LambdaQueryWrapper<>();
        queryWrapper.eq(ShopMember::getPhone, phone);
        queryWrapper.eq(ShopMember::getAreaCode, areaCode);
        return this.getOne(queryWrapper);
    }


    /**
     * 获取状态正常(status=1)的并且分销商ID为空的用户列表
     *
     * @return Map(id : userName)
     */
    @Override
    public Map<String, String> getIdAndUserNameList(ShopMember shopMember) {

        Map<String, String> userMap = new HashMap<>();

        LambdaQueryWrapper<ShopMember> queryWrapper = new LambdaQueryWrapper<>();
        if (shopMember.getStatus() != null) {
            queryWrapper.eq(ShopMember::getStatus, shopMember.getStatus());
        }

        List<ShopMember> ShopMemberList = baseMapper.selectList(queryWrapper);

        if (CollectionUtils.isEmpty(ShopMemberList)) {
            return userMap;
        }

        for (ShopMember member : ShopMemberList) {
            userMap.put(String.valueOf(member.getId()), member.getPhone() + "-" + member.getUsername());
        }

        return userMap;
    }

    @Override
    public boolean updateDistributorId(Long shopMemberId, Long distributorId) {
        return baseMapper.updateDistributorId(shopMemberId, distributorId) > 0;
    }

    @Override
    public Long selectUserIdByDistributorId(Long distributorId) {

        LambdaQueryWrapper<ShopMember> queryWrapper = new LambdaQueryWrapper<>();
        queryWrapper.eq(ShopMember::getDistributorId, distributorId)
                .select(ShopMember::getId);

        List<ShopMember> ShopMemberList = baseMapper.selectList(queryWrapper);

        if (CollectionUtils.isEmpty(ShopMemberList)) {
            return null;
        }

        for (ShopMember ShopMember : ShopMemberList) {
            return ShopMember.getId();
        }


        return null;
    }

    @Override
    public List<ShopMember> getRecommendMember(ShopMember shopMember) {
        return baseMapper.selectRecommendMember(shopMember);
    }

    @Override
    public Map<String, Object> getIntegrationAndPrice(Long memberId, BigDecimal price) {
        Map<String, Object> map = new HashMap<>();
        //每一元需要抵扣的积分数量
        BigDecimal deductionPerAmount = new BigDecimal(sysConfigService.getConfigValueByConfigKey(SystemConfigConstant.DEDUCTION_PER_AMOUNT));
        //每笔订单最高抵用百分比
        BigDecimal maxPercentPerOrder = new BigDecimal(sysConfigService.getConfigValueByConfigKey(SystemConfigConstant.MAX_PERCENT_PER_ORDER));
        //每次使用积分最小单位
        BigDecimal useUnit = new BigDecimal(sysConfigService.getConfigValueByConfigKey(SystemConfigConstant.USE_UNIT));
        //可用最多积分
        BigDecimal multiply = price.multiply(maxPercentPerOrder).multiply(new BigDecimal("0.01"));
        BigDecimal integration = multiply.multiply(deductionPerAmount);
        //如果可用最多积分小于最小可用积分的话直接返回0
        if (integration.compareTo(useUnit) < 0) {
            map.put("integration", 0L);
            map.put("integrationPrice", BigDecimal.ZERO);
            return map;
        }
        ShopMember shopMember = this.getById(memberId);
        if (shopMember.getIntegration() <= 0) {
            map.put("integration", 0L);
            map.put("integrationPrice", BigDecimal.ZERO);
            return map;
        }
        //如果当前用户的积分大于或等于可用的最多积分的话直接返回可以最多积分
        if (integration.compareTo(new BigDecimal(shopMember.getIntegration())) < 0) {
            map.put("integration", integration.longValue());
            map.put("integrationPrice", multiply.setScale(2, RoundingMode.HALF_DOWN));
            return map;
        }
        map.put("integration", shopMember.getIntegration());
        map.put("integrationPrice", new BigDecimal(shopMember.getIntegration()).divide(deductionPerAmount, 2, RoundingMode.HALF_DOWN));

        return map;
    }

    @Override
    public void updateMemberLevel() {
        List<ShopMemberLevel> memberLevelList = shopMemberLevelService.list(new LambdaQueryWrapper<ShopMemberLevel>().orderByAsc(ShopMemberLevel::getGrowthPoint));
        List<ShopMember> shopMemberList = this.list(new LambdaQueryWrapper<ShopMember>().eq(ShopMember::getStatus, CommonStatus.OK.getCode()));
        for (ShopMember shopMember : shopMemberList) {
            int index = shopMember.getHistoryIntegration().intValue() - memberLevelList.get(0).getGrowthPoint().intValue();
            int result = 0;
            Long levelId = memberLevelList.get(0).getId();
            for (ShopMemberLevel shopMemberLevel : memberLevelList) {
                int nex = shopMember.getHistoryIntegration().intValue() - shopMemberLevel.getGrowthPoint().intValue();
                if (nex <= index && nex >= 0) {
                    index = nex;
                    result++;
                    levelId = shopMemberLevel.getId();
                }
            }
            if (result > 0) {
                shopMember.setMemberLevelId(levelId);
                this.updateById(shopMember);
            }
        }
    }

    @Override
    public ShopMember getOneByDistributorId(Long distributorId) {
        LambdaQueryWrapper<ShopMember> queryWrapper = new LambdaQueryWrapper<>();
        queryWrapper.eq(ShopMember::getDistributorId, distributorId);
        return this.getOne(queryWrapper);
    }

    @Override
    public List<ShopMember> findListByQuery(ShopMemberModel queryForm) {
        return baseMapper.findList(queryForm);
    }

    @Override
    public List<String> getEnableMemberToSendSmsNoticeByDeviceType(int deviceType) {
        List<String> deviceTokenList = new ArrayList<>();
        LambdaQueryWrapper<ShopMember> queryWrapper = new LambdaQueryWrapper<>();
        queryWrapper.select(ShopMember::getDeviceToken)
                .isNotNull(ShopMember::getDeviceToken)
                .eq(ShopMember::getStatus, CommonStatus.OK.getCode())
                .eq(ShopMember::getDeviceType, deviceType);

        List<ShopMember> list = this.list(queryWrapper);

        if (list == null || list.isEmpty()) {
            return deviceTokenList;
        }
        for (ShopMember member : list) {
            deviceTokenList.add(member.getDeviceToken());
            //System.out.println("deviceToken " + member.getDeviceToken());
        }

        return deviceTokenList;
    }

    @Override
    public int updateDistributorIdNull(Long distributorId) {
        return baseMapper.updateDistributorIdNull(distributorId);
    }

}
