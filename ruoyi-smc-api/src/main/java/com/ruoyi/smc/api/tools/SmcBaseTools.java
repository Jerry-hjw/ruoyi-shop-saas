package com.ruoyi.smc.api.tools;

import com.ruoyi.common.core.cache.SystemCacheManager;
import com.ruoyi.common.core.domain.model.LoginUser;
import com.ruoyi.common.core.domain.model.SmcUserModel;
import com.ruoyi.common.enums.DistributorStatus;
import com.ruoyi.framework.web.service.TokenService;
import com.ruoyi.model.exception.ApiErrorCode;
import com.ruoyi.model.exception.ApiException;
import com.ruoyi.model.exception.SmcApiErrorCode;
import com.ruoyi.shop.common.enums.DeleteStatus;
import com.ruoyi.shop.common.enums.FranchiseeAuditStatusEnum;
import com.ruoyi.shop.domain.ShopDistributor;
import com.ruoyi.shop.domain.ShopFranchisee;
import com.ruoyi.shop.domain.ShopMember;
import com.ruoyi.shop.domain.ShopPromoter;
import com.ruoyi.shop.utils.StringUtil;
import com.ruoyi.smc.model.SmcRealUserModel;
import com.ruoyi.smc.service.ISmcDistributorService;
import com.ruoyi.smc.service.ISmcFranchiseeService;
import com.ruoyi.smc.service.ISmcPromoterService;
import com.ruoyi.smc.service.ISmcUserService;
import com.ruoyi.system.service.ISysConfigService;
import org.apache.commons.lang3.time.DateFormatUtils;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Component;

import javax.servlet.http.HttpServletRequest;

/**
 * @author zhengyu
 */
@Component
public class SmcBaseTools {

	protected final Logger logger = LoggerFactory.getLogger(this.getClass());
	@Autowired
	protected TokenService tokenService;
	@Autowired
	protected ISmcUserService smcMemberService;
	@Autowired
	protected ISysConfigService sysConfigService;
	@Autowired
	protected SystemCacheManager systemCacheManager;
	@Autowired
	protected ISmcFranchiseeService smcFranchiseeService;
	@Autowired
	protected ISmcDistributorService smcDistributorService;
	@Autowired
	protected ISmcPromoterService smcPromoterService;

	protected SmcUserModel smcUserModel;

	public LoginUser getLoginUser(HttpServletRequest request){
		LoginUser loginUser = this.tokenService.getSmcLoginUser(request);
		if (loginUser == null || loginUser.getSmcMemberModel() == null) {
			throw new ApiException(ApiErrorCode.CODE_401.getCode(),ApiErrorCode.CODE_401.getMessage());
		}
		this.smcUserModel = loginUser.getSmcMemberModel();
		return loginUser;
	}

	private boolean checkFranchiseeAndDistributor(Long distributorId, SmcRealUserModel realUser){
		boolean result = false;
		if(distributorId != null){
			ShopDistributor shopDistributor= smcDistributorService.getById(distributorId);
			if(shopDistributor != null) {
				if (DistributorStatus.APPROVED.getCode().equals(shopDistributor.getAuditStatus())) {
					if (shopDistributor.getStatus().equals("1")) {
						realUser.setDistributorId(shopDistributor.getId());
						realUser.setDistributorName(shopDistributor.getName());
						realUser.setShareRatio(shopDistributor.getShareRatio());
						realUser.setDistributorCode(shopDistributor.getDistributorCode());
						result = true;
					}
				}

				ShopFranchisee shopFranchisee = smcFranchiseeService.getByMemberId(shopDistributor.getMemberId());
				if (shopFranchisee != null && DeleteStatus.N.getCode().equals(shopFranchisee.getDeleteStatus())) {
					if (FranchiseeAuditStatusEnum.EXAMINATION_PASSED.getCode().equals(shopFranchisee.getAuditStatus())) {
						if (shopFranchisee.getStatus().equals(1)) {
							realUser.setFranchiseeId(shopFranchisee.getId());
							realUser.setFranchiseeName(shopFranchisee.getName());
							realUser.setFranchiseeType(shopFranchisee.getType());
						}
					}
				}
			}
		}
		return result;
	}

	/**检查是否为分销商、加盟商
	 * isPromoterInto  是否包含销售员
	 * */
	public SmcRealUserModel checkIdentityInfo(boolean isPromoterInto){
		boolean result = false;
		SmcRealUserModel realUser = new SmcRealUserModel();
		if(smcUserModel != null){
			ShopMember member= smcMemberService.getMember(smcUserModel.getAreaCode(), smcUserModel.getPhone());
			if(member != null){
				realUser.setUserName(member.getUsername());
				if(member.getBirthday() != null){
					realUser.setBirthday(DateFormatUtils.format(member.getBirthday(), "yyyy-MM-dd"));
				}
				realUser.setGender(member.getGender());
				realUser.setIcon(member.getIcon());
				realUser.setId(member.getId());
				result = checkFranchiseeAndDistributor(member.getDistributorId(), realUser);
				if (isPromoterInto && !result && StringUtil.isNotEmpty(member.getPromoterId())){
					ShopPromoter promoter= smcPromoterService.getById(member.getPromoterId());
					if(promoter != null && promoter.getStatus().equals(1)){
						realUser.setPromoterId(promoter.getId());
						result = checkFranchiseeAndDistributor(promoter.getDistributorId(), realUser);
					}
				}
			}
		}
		if(!result){
			throw new ApiException(SmcApiErrorCode.CODE_0001.getCode(), SmcApiErrorCode.CODE_0001.getMessage());
		}
		return realUser;
	}


	public SmcRealUserModel checkIsFranchisee(){
		boolean result = false;
		SmcRealUserModel realUser = new SmcRealUserModel();
		if(smcUserModel != null){
			ShopMember member = smcMemberService.getMember(smcUserModel.getAreaCode(), smcUserModel.getPhone());
			if(member != null){
				realUser.setUserName(member.getUsername());
				if(member.getBirthday() != null){
					realUser.setBirthday(DateFormatUtils.format(member.getBirthday(), "yyyy-MM-dd"));
				}
				realUser.setGender(member.getGender());
				realUser.setIcon(member.getIcon());
				realUser.setId(member.getId());
				ShopFranchisee shopFranchisee = smcFranchiseeService.getByMemberId(member.getId());
				if (shopFranchisee != null && DeleteStatus.N.getCode().equals(shopFranchisee.getDeleteStatus())) {
					if (FranchiseeAuditStatusEnum.EXAMINATION_PASSED.getCode().equals(shopFranchisee.getAuditStatus())) {
						if (shopFranchisee.getStatus().equals(1)) {
							realUser.setFranchiseeId(shopFranchisee.getId());
							realUser.setFranchiseeName(shopFranchisee.getName());
							realUser.setFranchiseeType(shopFranchisee.getType());
							result = true;
						}
					}
				}
			}
		}
		if(!result){
			throw new ApiException(SmcApiErrorCode.CODE_0001.getCode(), SmcApiErrorCode.CODE_0001.getMessage());
		}
		return realUser;
	}
}
