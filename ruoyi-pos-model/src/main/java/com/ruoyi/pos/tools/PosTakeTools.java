package com.ruoyi.pos.tools;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.ruoyi.common.constant.SystemConfigConstant;
import com.ruoyi.common.core.cache.SystemCacheManager;
import com.ruoyi.common.core.domain.model.LoginUser;
import com.ruoyi.common.core.domain.model.ShopTakeDeliveryOperatorModel;
import com.ruoyi.common.enums.CommonStatus;
import com.ruoyi.common.enums.DistributorStatus;
import com.ruoyi.common.utils.bean.BeanUtils;
import com.ruoyi.model.domain.ErpTakeAreaChild;
import com.ruoyi.model.domain.ErpWarehouse;
import com.ruoyi.model.domain.ErpWarehouseSub;
import com.ruoyi.erp.service.IErpTakeAreaChildService;
import com.ruoyi.erp.service.IErpWarehouseService;
import com.ruoyi.erp.service.IErpWarehouseSubService;
import com.ruoyi.model.exception.ApiErrorCode;
import com.ruoyi.model.exception.ApiException;
import com.ruoyi.pos.model.request.GetMemberProfileByPosRequestBody;
import com.ruoyi.pos.model.request.GetTerminalInformationRequestBody;
import com.ruoyi.pos.model.request.InitPOSRequestBody;
import com.ruoyi.pos.model.request.LoginRequestBody;
import com.ruoyi.pos.model.response.GetMemberProfileByPosResponseBody;
import com.ruoyi.pos.model.response.GetTerminalInformationResponseBody;
import com.ruoyi.pos.model.response.InitPOSResponseBody;
import com.ruoyi.pos.model.response.LoginResponseBody;
import com.ruoyi.shop.common.enums.DeleteStatus;
import com.ruoyi.shop.common.enums.SendSmsCodeType;
import com.ruoyi.shop.common.enums.WarehouseTypeEnum;
import com.ruoyi.shop.domain.*;
import com.ruoyi.shop.model.common.SmsCodeModel;
import com.ruoyi.shop.service.*;
import com.ruoyi.system.service.ISysConfigService;
import org.apache.commons.lang3.StringUtils;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Component;

import javax.servlet.http.HttpServletRequest;
import java.math.BigDecimal;
import java.text.SimpleDateFormat;
import java.util.Collection;
import java.util.List;

/**
 * @author ruoyi
 */
@Component
public class PosTakeTools extends PosBaseTools {

    private final Logger logger = LoggerFactory.getLogger(this.getClass());

    private static final SimpleDateFormat sdf = new SimpleDateFormat("yyyy-MM-dd HH:mm:ss");

    @Autowired
	private IShopTakeDeliveryAreaPosService shopTakeDeliveryAreaPosService;
	@Autowired
	private ISysConfigService sysConfigService;
	@Autowired
	private IShopTakeDeliveryPosService shopTakeDeliveryPosService;
	@Autowired
	private IShopTakeDeliveryOperatorService shopTakeDeliveryOperatorService;
	@Autowired
	private IShopTakeDeliveryPosOperatorService shopTakeDeliveryPosOperatorService;
	@Autowired
	private IErpTakeAreaChildService erpTakeAreaChildService;
	@Autowired
	private IShopTakeDeliverySalespointService iShopTakeDeliverySalespointService;
	@Autowired
	private IErpWarehouseService erpWarehouseService;
	@Autowired
	private IErpWarehouseSubService erpWarehouseSubService;
	@Autowired
	private SystemCacheManager systemCacheManager;
	@Autowired
	private IShopMemberService shopMemberService;
	@Autowired
	private IShopMemberLevelService shopMemberLevelService;
	@Autowired
	private IShopDistributorService shopDistributorService;
	@Autowired
	private IShopFranchiseeService shopFranchiseeService;

	private ShopTakeDeliveryOperator operator = null;

	/**
	 * POS机初始化
	 */
	public void handleInitPOS(InitPOSResponseBody responseBody,InitPOSRequestBody requestBody){
		//1. 校验数据是否正确
		ShopTakeDeliveryPos pos = this.checkInitPOS(requestBody);

		responseBody.setTakePointId(pos.getTakePointId());
		responseBody.setIsSupportInventory(pos.getIsSupportInventory());

		ErpTakeAreaChild erpTakeAreaChild = erpTakeAreaChildService.getById(pos.getTakePointId());
		if(erpTakeAreaChild != null){
			responseBody.setTakePointName(erpTakeAreaChild.getName());
		}

		if (pos.getSalespointId() !=null ) {
			ShopTakeDeliverySalespoint salesPoint = iShopTakeDeliverySalespointService.getById(pos.getSalespointId());
			if (salesPoint != null) {
				responseBody.setSalesPointId(salesPoint.getId());
				responseBody.setSalesPointName(salesPoint.getPointName());
				responseBody.setSalesPointType(salesPoint.getPointType());

				ErpWarehouse erpWarehouse = erpWarehouseService.getById(salesPoint.getWarehouseId());
				if (erpWarehouse != null) {
					responseBody.setWarehouseId(erpWarehouse.getId());
					responseBody.setWarehouseName(erpWarehouse.getName());
				}

				ErpWarehouseSub warehouseSub =  erpWarehouseSubService.getById(salesPoint.getSubWarehouseId());
				if (warehouseSub != null) {
					responseBody.setWarehouseSubId(warehouseSub.getId());
					responseBody.setWarehouseSubName(warehouseSub.getName());
				}
			}
		} else {
			ErpWarehouse erpWarehouse = erpWarehouseService.getById(pos.getWarehouseId());
			if (erpWarehouse != null) {
				responseBody.setWarehouseId(erpWarehouse.getId());
				responseBody.setWarehouseName(erpWarehouse.getName());
			}
		}




	}

	public ShopTakeDeliveryPos checkInitPOS(InitPOSRequestBody requestBody) {
		if (StringUtils.isEmpty(requestBody.getTerminalNumber())) {
			throw new ApiException(ApiErrorCode.CODE_02.getCode(),"POS机终端号不能为空");
		}

		if (StringUtils.isEmpty(requestBody.getPassword())) {
			throw new ApiException(ApiErrorCode.CODE_02.getCode(),"POS机密码不能为空");
		}
		ShopTakeDeliveryPos pos = shopTakeDeliveryPosService.getOne(new LambdaQueryWrapper<ShopTakeDeliveryPos>().eq(ShopTakeDeliveryPos::getTerminalNumber, requestBody.getTerminalNumber()));
		if (pos == null) {
			throw new ApiException(ApiErrorCode.CODE_02.getCode(),"该POS机终端号不存在");
		}

		if (pos.getStatus().equals(CommonStatus.DISABLE.getCode())) {
			throw new ApiException(ApiErrorCode.CODE_02.getCode(),"该POS机已禁用");
		}

		if (!requestBody.getPassword().equals(pos.getPassword())) {
			throw new ApiException(ApiErrorCode.CODE_02.getCode(),"密码错误，请重新输入");
		}
		/*ShopTakeDeliveryAreaPos takeDeliveryAreaPos = shopTakeDeliveryAreaPosService.getOne(new LambdaQueryWrapper<ShopTakeDeliveryAreaPos>()
				.eq(ShopTakeDeliveryAreaPos::getPosId, pos.getId()));
		if (takeDeliveryAreaPos == null) {
			throw new ApiException(ApiErrorCode.CODE_02.getCode(),"该POS机不属于该网点");
		}*/
		return pos;
	}

	/**
	 * 登录
	 */
	public void handleLogin(LoginResponseBody responseBody,LoginRequestBody requestBody){
		//1. 校验数据是否正确
		this.checkLogin(requestBody);
		//2. 处理数据
		this.setLoginRequestBody(responseBody,requestBody);
	}

	public void checkLogin(LoginRequestBody requestBody) {
		if (StringUtils.isEmpty(requestBody.getAccount())) {
			throw new ApiException(ApiErrorCode.CODE_02.getCode(),"用户名不能为空");
		}
		if (StringUtils.isEmpty(requestBody.getPassword())) {
			throw new ApiException(ApiErrorCode.CODE_02.getCode(),"密码不能为空");
		}
		if (StringUtils.isEmpty(requestBody.getTerminalNumber())) {
			throw new ApiException(ApiErrorCode.CODE_02.getCode(),"POS机终端号不能为空");
		}

		ShopTakeDeliveryOperator operator = shopTakeDeliveryOperatorService.getOne(new LambdaQueryWrapper<ShopTakeDeliveryOperator>()
				.eq(ShopTakeDeliveryOperator::getAccount, requestBody.getAccount()));
		if (operator == null) {
			throw new ApiException(ApiErrorCode.CODE_02.getCode(),"该用户不存在");
		}

		if (operator.getStatus().equals(CommonStatus.DISABLE.getCode())) {
			throw new ApiException(ApiErrorCode.CODE_02.getCode(),"该用户已被禁用");
		}

		if (!requestBody.getPassword().equals(operator.getPassword())) {
			throw new ApiException(ApiErrorCode.CODE_02.getCode(),"密码错误");
		}
		this.operator = operator;
	}

	public void setLoginRequestBody(LoginResponseBody body,LoginRequestBody requestBody){
		ShopTakeDeliveryOperator operator = this.operator;
		ShopTakeDeliveryPos pos = shopTakeDeliveryPosService.getOne(new LambdaQueryWrapper<ShopTakeDeliveryPos>().eq(ShopTakeDeliveryPos::getTerminalNumber, requestBody.getTerminalNumber()));
		List<ShopTakeDeliveryPosOperator> posOperators = shopTakeDeliveryPosOperatorService.list(new LambdaQueryWrapper<ShopTakeDeliveryPosOperator>()
				.eq(ShopTakeDeliveryPosOperator::getPosId, pos.getId())
				.eq(ShopTakeDeliveryPosOperator::getOperatorId, operator.getId()));
		if (posOperators == null || posOperators.size() == 0) {
			throw new ApiException(ApiErrorCode.CODE_02.getCode(),"该POS机没有绑定该用户");
		}

		ErpWarehouse erpWarehouse = erpWarehouseService.getById(pos.getWarehouseId());
		ShopTakeDeliverySalespoint salespoint = iShopTakeDeliverySalespointService.getById(pos.getSalespointId());

		Collection<String> keys = systemCacheManager.keys(requestBody.getAccount());
		String token;
		if (keys.size() > 0) {
			for (String key : keys) {
				token = systemCacheManager.getCacheObject(key);
				tokenService.delLoginPos(token);
			}
		}
		body.setToken(createToken(operator, pos,erpWarehouse, salespoint));
	}

	public String createToken(ShopTakeDeliveryOperator operator,ShopTakeDeliveryPos pos, ErpWarehouse erpWarehouse, ShopTakeDeliverySalespoint salespoint) {
		LoginUser loginUser = new LoginUser();
		ShopTakeDeliveryOperatorModel model = new ShopTakeDeliveryOperatorModel();
		model.setPosId(pos.getId());
		model.setTerminalNumber(pos.getTerminalNumber());
		model.setTakePointId(pos.getTakePointId());
		if(erpWarehouse.getType() == null){
			model.setWarehouseType(WarehouseTypeEnum.OVERSEAS.getCode());
		}else{
			model.setWarehouseType(erpWarehouse.getType());
		}
		BeanUtils.copyNotNullProperties(operator, model);
		model.setWarehouseId(erpWarehouse.getId());
		model.setPosType(pos.getPosType());
		if (salespoint != null) {
			model.setSalespointId(salespoint.getId());
			model.setWarehouseSubId(salespoint.getSubWarehouseId());
			model.setSalesPointType(salespoint.getPointType());

		}
		loginUser.setOperatorModel(model);
		String token = tokenService.posCreateToken(loginUser);
		return token;
	}

	/**
	 * 获取终端配置信息
	 */
	public void handleGetTerminalInformation(GetTerminalInformationResponseBody responseBody,GetTerminalInformationRequestBody requestBody,HttpServletRequest request){
		// 1. 检查用户是否登录
		ShopTakeDeliveryOperatorModel operatorModel = super.getLoginUser(request);
		//2. 校验数据是否正确
		this.checkGetTerminalInformation(requestBody);
		//3. 处理数据
		this.setGetTerminalInformationResponseBody(responseBody, operatorModel);
	}

	public void checkGetTerminalInformation(GetTerminalInformationRequestBody requestBody) {

	}

	public void setGetTerminalInformationResponseBody(GetTerminalInformationResponseBody body, ShopTakeDeliveryOperatorModel operatorModel){
		ShopTakeDeliveryPos pos = shopTakeDeliveryPosService.getById(operatorModel.getPosId());

		ErpTakeAreaChild erpTakeAreaChild = erpTakeAreaChildService.getById(pos.getTakePointId());
		if(erpTakeAreaChild == null){
			throw new ApiException(ApiErrorCode.CODE_02.getCode(),"该POS机没有找到取货点");
		}
		ErpWarehouse erpWarehouse = erpWarehouseService.getById(pos.getWarehouseId());
		if(erpWarehouse == null){
			throw new ApiException(ApiErrorCode.CODE_02.getCode(),"该POS机没有找到仓库");
		}
		body.setTakePointId(pos.getTakePointId());
		body.setIsSupportSalesFunction(pos.getIsSupportSalesFunction());
		body.setIsSupportInventory(pos.getIsSupportInventory());
		body.setTakePointName(erpTakeAreaChild.getName());
		body.setWarehouseId(erpWarehouse.getId());
		body.setWarehouseName(erpWarehouse.getName());
	}

	/**
	 * 获取会员信息
	 */
	public void handleGetMemberProfileByPos(GetMemberProfileByPosResponseBody responseBody,GetMemberProfileByPosRequestBody requestBody,HttpServletRequest request){
		// 1. 检查用户是否登录
		super.getLoginUser(request);
		//2. 校验数据是否正确
		this.checkGetMemberProfileByPos(requestBody);
		//3. 处理数据
		this.setGetMemberProfileByPosResponseBody(responseBody,requestBody);
	}

	public void checkGetMemberProfileByPos(GetMemberProfileByPosRequestBody requestBody) {
		if(StringUtils.isEmpty(requestBody.getAreaCode()) || StringUtils.isEmpty(requestBody.getPhone())){
			throw new ApiException(ApiErrorCode.CODE_02.getCode(),"手机号或者区号不能为空");
		}
		//3.验证验证码是否正确
		SmsCodeModel smsCodeModel = systemCacheManager.getCacheObject(requestBody.getAreaCode() + requestBody.getPhone());
		if(smsCodeModel ==null){
			throw new ApiException(ApiErrorCode.CODE_02.getCode(),"验证码不能为空");
		}
		if(!smsCodeModel.getSmsCode().equals(requestBody.getSmsCode())){
			throw new ApiException(ApiErrorCode.CODE_02.getCode(),"验证码不正确");
		}
		if(!smsCodeModel.getType().equals(SendSmsCodeType.POS.getCode())){
			throw new ApiException(ApiErrorCode.CODE_02.getCode(),"验证码已过期");
		}
	}

	public void setGetMemberProfileByPosResponseBody(GetMemberProfileByPosResponseBody responseBody,GetMemberProfileByPosRequestBody requestBody){
		ShopMember shopMember = shopMemberService.login(requestBody.getPhone(),requestBody.getAreaCode());
		if (shopMember == null){
			throw new ApiException(ApiErrorCode.CODE_02.getCode(),"未找到该会员");
		}
		if (shopMember.getStatus().equals(CommonStatus.DISABLE.getCode())){
			throw new ApiException(ApiErrorCode.CODE_02.getCode(),"会员已被禁用，请联系管理员");
		}

		responseBody.setIsMonthly(shopMember.getIsMonthly());
		responseBody.setMemberName(shopMember.getUsername());
		responseBody.setIntegration(shopMember.getIntegration());

		//拿积分规则
		responseBody.setDeductionPerAmount(Integer.parseInt(sysConfigService.getConfigValueByConfigKey(SystemConfigConstant.DEDUCTION_PER_AMOUNT)));
		responseBody.setMaxPercentPerOrder(Integer.parseInt(sysConfigService.getConfigValueByConfigKey(SystemConfigConstant.MAX_PERCENT_PER_ORDER)));
		responseBody.setDeductionPerUnit(Integer.parseInt(sysConfigService.getConfigValueByConfigKey(SystemConfigConstant.USE_UNIT)));
		responseBody.setCouponStatus(Integer.parseInt(sysConfigService.getConfigValueByConfigKey(SystemConfigConstant.COUPON_STATUS)));

		ShopMemberLevel shopMemberLevel = shopMemberLevelService.getById(shopMember.getMemberLevelId());
		responseBody.setMemberLevelName(shopMemberLevel.getName());
		responseBody.setMemberLevelNote(shopMemberLevel.getNote());
		responseBody.setMemberDiscountRate(shopMemberLevel.getDiscountRate().multiply(new BigDecimal(0.01)));
		if(shopMember.getFranchiseeId() != null){
			ShopFranchisee shopFranchisee = shopFranchiseeService.getById(shopMember.getFranchiseeId());
			if(DistributorStatus.APPROVED.getCode().equals(shopFranchisee.getAuditStatus())
							&& DeleteStatus.N.getCode().equals(shopFranchisee.getDeleteStatus())){
				responseBody.setDistributorLevelType(shopFranchisee.getType());
			}else{
				responseBody.setDistributorLevelType(-1);
			}
		}else{
			responseBody.setDistributorLevelType(-1);
		}
	}


}
