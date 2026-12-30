package com.ruoyi.shop.api.controller;

import com.alibaba.fastjson.JSON;
import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.github.xiaoymin.knife4j.annotations.ApiSort;
import com.ruoyi.common.core.cache.SystemCacheManager;
import com.ruoyi.common.core.domain.model.LoginUser;
import com.ruoyi.common.core.domain.model.ShopMemberModel;
import com.ruoyi.model.api.v1.Head;
import com.ruoyi.model.api.v1.request.ApiRequest;
import com.ruoyi.model.api.v1.response.ApiResponse;
import com.ruoyi.model.enums.LanguageEnum;
import com.ruoyi.model.exception.ApiException;
import com.ruoyi.shop.domain.ShopKycInfo;
import com.ruoyi.shop.model.api.request.body.KYCinfo.*;
import com.ruoyi.shop.model.api.response.body.KYCInfoModel;
import com.ruoyi.shop.model.api.response.body.KYCinfo.*;
import com.ruoyi.shop.model.order.MemberKycModel;
import com.ruoyi.shop.model.order.PlaceOrderModel;
import com.ruoyi.shop.service.IShopKycInfoService;
import io.swagger.annotations.Api;
import io.swagger.annotations.ApiOperation;
import lombok.RequiredArgsConstructor;
import org.apache.commons.lang3.exception.ExceptionUtils;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.BeanUtils;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.MediaType;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestMethod;
import org.springframework.web.bind.annotation.RestController;

import javax.servlet.http.HttpServletRequest;
import java.text.SimpleDateFormat;
import java.util.*;
import java.util.regex.Matcher;
import java.util.regex.Pattern;

import static org.apache.commons.lang3.StringUtils.isNumeric;

@RequiredArgsConstructor(onConstructor_ = @Autowired)
@Api("实名验证接口")
@ApiSort(4)
@RestController
@RequestMapping("/member")
public class KYCInfoController extends BaseController{
    private final Logger logger = LoggerFactory.getLogger(this.getClass());

    private final IShopKycInfoService iShopKycInfoService;

    private final SystemCacheManager systemCacheManager;

    /**
     * 添加实名验证
     */
    @ApiOperation(value = "添加实名验证", notes = "通过传输real_name 和 card_number来进行实名验证", httpMethod = "POST", consumes = MediaType.APPLICATION_JSON_UTF8_VALUE, produces = MediaType.APPLICATION_JSON_UTF8_VALUE)
    @RequestMapping(value = "/addKYCInfo", method = RequestMethod.POST, consumes = MediaType.APPLICATION_JSON_UTF8_VALUE, produces = MediaType.APPLICATION_JSON_UTF8_VALUE)
    public ApiResponse<AddKYCInfoResponseBody> addKYCInfo(@RequestBody ApiRequest<AddKYCInfoRequestBody> apiRequest, HttpServletRequest request){
        ApiResponse<AddKYCInfoResponseBody> apiResponse = new ApiResponse<AddKYCInfoResponseBody>();
        try{
            logger.info("---------------KYCInfoController addKYCInfo Begin---------------");
            logger.info("---------------request parameter:" + JSON.toJSONString(apiRequest));
            AddKYCInfoResponseBody responseBody = new AddKYCInfoResponseBody();
            // 1. 检查参数合法性
            this.checkParams(apiRequest);

            // 2. 根據 type language 獲取內容
            String language = LanguageEnum.CHINESE.getCode();
            LoginUser loginUser = this.tokenService.getLoginUser(request);
            if (loginUser != null && loginUser.getShopMemberModel() != null) {
            } else {
                apiResponse.setHead(Head.buildTokenFailResponseHead(apiRequest.getHead().getRequestId()));
                apiResponse.setBody(responseBody);
                return apiResponse;
            }
            ShopMemberModel shopMemberModel = loginUser.getShopMemberModel();

            //3.保存实名验证信息
            AddKYCInfoRequestBody addKYCInfoRequestBody=apiRequest.getBody();
            ShopKycInfo shopKycInfo=getKYCInfo(addKYCInfoRequestBody);
            shopKycInfo.setMemberId(shopMemberModel.getId());

            iShopKycInfoService.addKYCInfo(shopKycInfo);

            //6.设置客户端响应信息
            apiResponse.setHead(Head.buildSuccessResponseHead(apiRequest.getHead().getRequestId()));
            apiResponse.setBody(responseBody);

        }catch (ApiException e) {
            logger.error(ExceptionUtils.getStackTrace(e));
            apiResponse.setHead(Head.buildResponseHead(apiRequest.getHead().getRequestId(), e.getCode(), e.getMessage()));
            apiResponse.setBody(new AddKYCInfoResponseBody());
            return apiResponse;
        } catch (Exception e) {
            logger.error(ExceptionUtils.getStackTrace(e));
            apiResponse.setHead(Head.buildSystemErrorResponseHead(apiRequest.getHead().getRequestId()));
            apiResponse.setBody(new AddKYCInfoResponseBody());
            return apiResponse;
        } finally {
            logger.info("---------------response parameter:" + JSON.toJSONString(apiResponse));
            logger.info("---------------KYCInfoController addKYCInfo End---------------");
        }
        return apiResponse;
    }

    /**
     * 添加实名验证
     */
    @ApiOperation(value = "修改实名验证", notes = "通过传输id、default_selected、real_name 和 card_number 来进行修改实名验证", httpMethod = "POST", consumes = MediaType.APPLICATION_JSON_UTF8_VALUE, produces = MediaType.APPLICATION_JSON_UTF8_VALUE)
    @RequestMapping(value = "/modifyKYCInfo", method = RequestMethod.POST, consumes = MediaType.APPLICATION_JSON_UTF8_VALUE, produces = MediaType.APPLICATION_JSON_UTF8_VALUE)
    public ApiResponse<ModifyKYCInfoResponseBody> modifyKYCInfo(@RequestBody ApiRequest<ModifyKYCInfoRequestBody> apiRequest, HttpServletRequest request){
        ApiResponse<ModifyKYCInfoResponseBody> apiResponse = new ApiResponse<ModifyKYCInfoResponseBody>();
        try{
            logger.info("---------------KYCInfoController modifyKYCInfo Begin---------------");
            logger.info("---------------request parameter:" + JSON.toJSONString(apiRequest));
            ModifyKYCInfoResponseBody responseBody = new ModifyKYCInfoResponseBody();{}
            // 1. 检查参数合法性
            this.checkParams(apiRequest);

            //2.验证是否已经登陆
            // 2. 根據 type language 獲取內容
            String language = LanguageEnum.CHINESE.getCode();
            LoginUser loginUser = this.tokenService.getLoginUser(request);
            if (loginUser != null && loginUser.getShopMemberModel() != null) {
            } else {
                apiResponse.setHead(Head.buildTokenFailResponseHead(apiRequest.getHead().getRequestId()));
                apiResponse.setBody(responseBody);
                return apiResponse;
            }
            ShopMemberModel shopMemberModel = loginUser.getShopMemberModel();

            //5.修改实名验证信息
            ModifyKYCInfoRequestBody modifyKYCInfoResponseBody=apiRequest.getBody();
            ShopKycInfo shopKycInfo=getKYCInfo(modifyKYCInfoResponseBody);
            shopKycInfo.setMemberId(shopMemberModel.getId());
            iShopKycInfoService.modifyKYCInfo(shopKycInfo);

            //6.设置客户端响应信息
            apiResponse.setHead(Head.buildSuccessResponseHead(apiRequest.getHead().getRequestId()));
            apiResponse.setBody(responseBody);

        }catch (ApiException e) {
            logger.error(ExceptionUtils.getStackTrace(e));
            apiResponse.setHead(Head.buildResponseHead(apiRequest.getHead().getRequestId(), e.getCode(), e.getMessage()));
            apiResponse.setBody(new ModifyKYCInfoResponseBody());
            return apiResponse;
        } catch (Exception e) {
            logger.error(ExceptionUtils.getStackTrace(e));
            apiResponse.setHead(Head.buildSystemErrorResponseHead(apiRequest.getHead().getRequestId()));
            apiResponse.setBody(new ModifyKYCInfoResponseBody());
            return apiResponse;
        } finally {
            logger.info("---------------response parameter:" + JSON.toJSONString(apiResponse));
            logger.info("---------------KYCInfoController modifyKYCInfo End---------------");
        }
        return apiResponse;
    }

    /**
     * 添加实名验证
     */
    @ApiOperation(value = "删除认证", notes = "通过传输id来删除对应的实名验证", httpMethod = "POST", consumes = MediaType.APPLICATION_JSON_UTF8_VALUE, produces = MediaType.APPLICATION_JSON_UTF8_VALUE)
    @RequestMapping(value = "/deleteKYCInfo", method = RequestMethod.POST, consumes = MediaType.APPLICATION_JSON_UTF8_VALUE, produces = MediaType.APPLICATION_JSON_UTF8_VALUE)
    public ApiResponse<DeleteKYCInfoResponseBody> deleteKYCInfo(@RequestBody ApiRequest<DeleteKYCInfoRequestBody> apiRequest, HttpServletRequest request){
        ApiResponse<DeleteKYCInfoResponseBody> apiResponse = new ApiResponse<DeleteKYCInfoResponseBody>();
        try{
            logger.info("---------------KYCInfoController deleteKYCInfo Begin---------------");
            logger.info("---------------request parameter:" + JSON.toJSONString(apiRequest));
            DeleteKYCInfoResponseBody responseBody = new DeleteKYCInfoResponseBody();{}
            // 1. 检查参数合法性
            this.checkParams(apiRequest);

            // 2. 根據 type language 獲取內容
            String language = LanguageEnum.CHINESE.getCode();
            LoginUser loginUser = this.tokenService.getLoginUser(request);
            if (loginUser != null && loginUser.getShopMemberModel() != null) {
            } else {
                apiResponse.setHead(Head.buildTokenFailResponseHead(apiRequest.getHead().getRequestId()));
                apiResponse.setBody(responseBody);
                return apiResponse;
            }
            ShopMemberModel shopMemberModel = loginUser.getShopMemberModel();

            //3.删除实名验证信息
            iShopKycInfoService.removeById(apiRequest.getBody().getId());

            //6.设置客户端响应信息
            apiResponse.setHead(Head.buildSuccessResponseHead(apiRequest.getHead().getRequestId()));
            apiResponse.setBody(responseBody);

        }catch (ApiException e) {
            logger.error(ExceptionUtils.getStackTrace(e));
            apiResponse.setHead(Head.buildResponseHead(apiRequest.getHead().getRequestId(), e.getCode(), e.getMessage()));
            apiResponse.setBody(new DeleteKYCInfoResponseBody());
            return apiResponse;
        } catch (Exception e) {
            logger.error(ExceptionUtils.getStackTrace(e));
            apiResponse.setHead(Head.buildSystemErrorResponseHead(apiRequest.getHead().getRequestId()));
            apiResponse.setBody(new DeleteKYCInfoResponseBody());
            return apiResponse;
        } finally {
            logger.info("---------------response parameter:" + JSON.toJSONString(apiResponse));
            logger.info("---------------KYCInfoController deleteKYCInfo End---------------");
        }
        return apiResponse;
    }

    /**
     * 查询名验证
     */
    @ApiOperation(value = "获取实名认证信息列表", notes = "查询所有验证信息，如果没有默认值那么最近一次添加的验证信息修改为默认信息", httpMethod = "POST", consumes = MediaType.APPLICATION_JSON_UTF8_VALUE, produces = MediaType.APPLICATION_JSON_UTF8_VALUE)
    @RequestMapping(value = "/getKYCInfoList", method = RequestMethod.POST, consumes = MediaType.APPLICATION_JSON_UTF8_VALUE, produces = MediaType.APPLICATION_JSON_UTF8_VALUE)
    public ApiResponse<GetKYCInfoListResponseBody> getKYCInfoList(@RequestBody ApiRequest<GetKYCInfoListRequestBody> apiRequest, HttpServletRequest request){
        ApiResponse<GetKYCInfoListResponseBody> apiResponse = new ApiResponse<GetKYCInfoListResponseBody>();
        try{
            logger.info("---------------KYCInfoController getKYCInfoList Begin---------------");
            logger.info("---------------request parameter:" + JSON.toJSONString(apiRequest));
            GetKYCInfoListResponseBody responseBody = new GetKYCInfoListResponseBody();{}
            // 1. 检查参数合法性
            this.checkParams(apiRequest);

            // 2. 根據 type language 獲取內容
            String language = LanguageEnum.CHINESE.getCode();
            LoginUser loginUser = this.tokenService.getLoginUser(request);
            if (loginUser != null && loginUser.getShopMemberModel() != null) {
            } else {
                apiResponse.setHead(Head.buildTokenFailResponseHead(apiRequest.getHead().getRequestId()));
                apiResponse.setBody(responseBody);
                return apiResponse;
            }
            ShopMemberModel shopMemberModel = loginUser.getShopMemberModel();
            //5.查询实名验证信息
            List<ShopKycInfo> shopKycInfos= iShopKycInfoService.list(new LambdaQueryWrapper<ShopKycInfo>().eq(ShopKycInfo::getMemberId,shopMemberModel.getId()));
            List<KYCInfoModel> kycInfoModelList=getKYCInfo(shopKycInfos);
            responseBody.setGetKYCInfoList(kycInfoModelList);
            //6.设置客户端响应信息
            apiResponse.setHead(Head.buildSuccessResponseHead(apiRequest.getHead().getRequestId()));
            apiResponse.setBody(responseBody);

        }catch (ApiException e) {
            logger.error(ExceptionUtils.getStackTrace(e));
            apiResponse.setHead(Head.buildResponseHead(apiRequest.getHead().getRequestId(), e.getCode(), e.getMessage()));
            apiResponse.setBody(new GetKYCInfoListResponseBody());
            return apiResponse;
        } catch (Exception e) {
            logger.error(ExceptionUtils.getStackTrace(e));
            apiResponse.setHead(Head.buildSystemErrorResponseHead(apiRequest.getHead().getRequestId()));
            apiResponse.setBody(new GetKYCInfoListResponseBody());
            return apiResponse;
        } finally {
            logger.info("---------------response parameter:" + JSON.toJSONString(apiResponse));
            logger.info("---------------KYCInfoController getKYCInfoList End---------------");
        }
        return apiResponse;
    }

    /**
     * 将指定地址设置成默认
     */
    @ApiOperation(value = "将指定实名认证信息设置成默认", notes = "将指定地址设置成默认", httpMethod = "POST", consumes = MediaType.APPLICATION_JSON_UTF8_VALUE, produces = MediaType.APPLICATION_JSON_UTF8_VALUE)
    @RequestMapping(value = "/modifyKYCInfoDefaultSetting", method = RequestMethod.POST, consumes = MediaType.APPLICATION_JSON_UTF8_VALUE, produces = MediaType.APPLICATION_JSON_UTF8_VALUE)
    public ApiResponse<ModifyKYCInfoDefaultSettingResponseBody> modifyKYCInfoDefaultSetting(@RequestBody ApiRequest<ModifyKYCInfoDefaultSettingRequestBody> apiRequest, HttpServletRequest request){
        ApiResponse<ModifyKYCInfoDefaultSettingResponseBody> apiResponse = new ApiResponse<ModifyKYCInfoDefaultSettingResponseBody>();
        try{
            logger.info("---------------KYCInfoController modifyKYCInfoDefaultSetting Begin---------------");
            logger.info("---------------request parameter:" + JSON.toJSONString(apiRequest));
            ModifyKYCInfoDefaultSettingResponseBody responseBody = new ModifyKYCInfoDefaultSettingResponseBody();{}
            // 1. 检查参数合法性
            this.checkParams(apiRequest);

            // 2. 根據 type language 獲取內容
            String language = LanguageEnum.CHINESE.getCode();
            LoginUser loginUser = this.tokenService.getLoginUser(request);
            if (loginUser != null && loginUser.getShopMemberModel() != null) {
            } else {
                apiResponse.setHead(Head.buildTokenFailResponseHead(apiRequest.getHead().getRequestId()));
                apiResponse.setBody(responseBody);
                return apiResponse;
            }
            ShopMemberModel shopMemberModel = loginUser.getShopMemberModel();
            //3.保存数据库
            boolean re = iShopKycInfoService.updateDefault(apiRequest.getBody().getId(),apiRequest.getBody().getDefaultSelected(),shopMemberModel.getId());
            if(!re){
                apiResponse.setHead(Head.buildTokenFailResponseHead(apiRequest.getHead().getRequestId()));
                apiResponse.setBody(responseBody);
                return apiResponse;
            }
            //4.设置客户端响应信息
            apiResponse.setHead(Head.buildSuccessResponseHead(apiRequest.getHead().getRequestId()));
            apiResponse.setBody(responseBody);

        }catch (ApiException e) {
            logger.error(ExceptionUtils.getStackTrace(e));
            apiResponse.setHead(Head.buildResponseHead(apiRequest.getHead().getRequestId(), e.getCode(), e.getMessage()));
            apiResponse.setBody(new ModifyKYCInfoDefaultSettingResponseBody());
            return apiResponse;
        } catch (Exception e) {
            logger.error(ExceptionUtils.getStackTrace(e));
            apiResponse.setHead(Head.buildSystemErrorResponseHead(apiRequest.getHead().getRequestId()));
            apiResponse.setBody(new ModifyKYCInfoDefaultSettingResponseBody());
            return apiResponse;
        } finally {
            logger.info("---------------response parameter:" + JSON.toJSONString(apiResponse));
            logger.info("---------------KYCInfoController modifyKYCInfoDefaultSetting End---------------");
        }
        return apiResponse;
    }

    /**
     * 通过ID获取实名认证信息
     */
    @ApiOperation(value = "通过ID获取实名认证信息", notes = "通过ID获取实名认证信息", httpMethod = "POST", consumes = MediaType.APPLICATION_JSON_UTF8_VALUE, produces = MediaType.APPLICATION_JSON_UTF8_VALUE)
    @RequestMapping(value = "/getKYCInfo", method = RequestMethod.POST, consumes = MediaType.APPLICATION_JSON_UTF8_VALUE, produces = MediaType.APPLICATION_JSON_UTF8_VALUE)
    public ApiResponse<GetKYCInfoResponseBody> getKYCInfo(@RequestBody ApiRequest<GetKYCInfoRequestBody> apiRequest, HttpServletRequest request){
        ApiResponse<GetKYCInfoResponseBody> apiResponse = new ApiResponse<GetKYCInfoResponseBody>();
        try{
            logger.info("---------------KYCInfoController getKYCInfo Begin---------------");
            logger.info("---------------request parameter:" + JSON.toJSONString(apiRequest));
            GetKYCInfoResponseBody responseBody = new GetKYCInfoResponseBody();
            // 1. 检查参数合法性
            this.checkParams(apiRequest);

            // 2. 根據 type language 獲取內容
            String language = LanguageEnum.CHINESE.getCode();
            LoginUser loginUser = this.tokenService.getLoginUser(request);
            if (loginUser != null && loginUser.getShopMemberModel() != null) {
            } else {
                apiResponse.setHead(Head.buildTokenFailResponseHead(apiRequest.getHead().getRequestId()));
                apiResponse.setBody(responseBody);
                return apiResponse;
            }
            ShopMemberModel shopMemberModel = loginUser.getShopMemberModel();
            //3.保存数据库
            ShopKycInfo shopKycInfo = iShopKycInfoService.getById(apiRequest.getBody().getId());
            BeanUtils.copyProperties(shopKycInfo,responseBody);
            //4.将实名认证信息存进缓存
            PlaceOrderModel placeOrderModel = systemCacheManager.getCacheObject(String.valueOf(shopMemberModel.getId()));
            if (placeOrderModel == null){
                placeOrderModel = new PlaceOrderModel();
            }
            placeOrderModel.setMemberKycModel(getKYCinfoDefault(shopKycInfo));
            systemCacheManager.setCacheObject(String.valueOf(shopMemberModel.getId()),placeOrderModel);
            //4.设置客户端响应信息
            apiResponse.setHead(Head.buildSuccessResponseHead(apiRequest.getHead().getRequestId()));
            apiResponse.setBody(responseBody);

        }catch (ApiException e) {
            logger.error(ExceptionUtils.getStackTrace(e));
            apiResponse.setHead(Head.buildResponseHead(apiRequest.getHead().getRequestId(), e.getCode(), e.getMessage()));
            apiResponse.setBody(new GetKYCInfoResponseBody());
            return apiResponse;
        } catch (Exception e) {
            logger.error(ExceptionUtils.getStackTrace(e));
            apiResponse.setHead(Head.buildSystemErrorResponseHead(apiRequest.getHead().getRequestId()));
            apiResponse.setBody(new GetKYCInfoResponseBody());
            return apiResponse;
        } finally {
            logger.info("---------------response parameter:" + JSON.toJSONString(apiResponse));
            logger.info("---------------KYCInfoController getKYCInfo End---------------");
        }
        return apiResponse;
    }

    public MemberKycModel getKYCinfoDefault(ShopKycInfo shopKycInfo){
        MemberKycModel model = new MemberKycModel();
        model.setCardNumber(shopKycInfo.getCardNumber());
        model.setRealName(shopKycInfo.getRealName());
        return model;
    }

    /**
     * model copy 实体
     * @param obj
     * @return
     */
    public ShopKycInfo getKYCInfo(Object obj){
        ShopKycInfo shopKycInfo=new ShopKycInfo();
        BeanUtils.copyProperties(obj,shopKycInfo);
        return shopKycInfo;
    }


    /**
     * 转换集合
     * @param
     * @return
     */
    public List<KYCInfoModel> getKYCInfo(List<ShopKycInfo> shopKycInfoList){
        List<KYCInfoModel> kycInfoModelList=new ArrayList<>();
        for (ShopKycInfo shopKycInfo:shopKycInfoList){
            KYCInfoModel kycInfoModel=new KYCInfoModel();
            BeanUtils.copyProperties(shopKycInfo,kycInfoModel);
            kycInfoModelList.add(kycInfoModel);
        }
        return kycInfoModelList;
    }

    /**
     * 验证
     * @param realName
     * @return
     */
    private String checkRealName(String realName){
        String checkName="yes";
        if(null == realName || realName.trim().isEmpty()){
            checkName="真实姓名不能为空";
            return checkName;
        }
        if (realName.length()>100){
            checkName="姓名最大长度为100";
            return checkName;
        }
        return checkName;
    }

    /**
     * 验证身份证号
     * @return
     */
    private String cardNumberValidate(String cardNumber){
        String tipInfo="yes";
        String Ai = "";
        if(null == cardNumber || cardNumber.trim().isEmpty())
            return "身份证号码长度应该为15位或18位。";

        // 判断号码的长度 15位或18位
        if (cardNumber.length() != 15 && cardNumber.length() != 18) {
            tipInfo = "身份证号码长度应该为15位或18位。";
            return tipInfo;
        }
        // 18位身份证前17位位数字，如果是15位的身份证则所有号码都为数字
        if (cardNumber.length() == 18) {
            Ai = cardNumber.substring(0, 17);
        } else if (cardNumber.length() == 15) {
            Ai = cardNumber.substring(0, 6) + "19" + cardNumber.substring(6, 15);
        }
        if (isNumeric(Ai) == false) {
            tipInfo = "身份证15位号码都应为数字 ; 18位号码除最后一位外，都应为数字。";
            return tipInfo;
        }
        // 判断出生年月是否有效
        String strYear = Ai.substring(6, 10);// 年份
        String strMonth = Ai.substring(10, 12);// 月份
        String strDay = Ai.substring(12, 14);// 日期
        if (isDate(strYear + "-" + strMonth + "-" + strDay) == false) {
            tipInfo = "身份证出生日期无效。";
            return tipInfo;
        }
        GregorianCalendar gc = new GregorianCalendar();
        SimpleDateFormat s = new SimpleDateFormat("yyyy-MM-dd");
        try {
            if ((gc.get(Calendar.YEAR) - Integer.parseInt(strYear)) > 150
                    || (gc.getTime().getTime() - s.parse(strYear + "-" + strMonth + "-" + strDay).getTime()) < 0) {
                tipInfo = "身份证生日不在有效范围。";
                return tipInfo;
            }
        } catch (NumberFormatException e) {
            e.printStackTrace();
        } catch (java.text.ParseException e) {
            e.printStackTrace();
        }
        if (Integer.parseInt(strMonth) > 12 || Integer.parseInt(strMonth) == 0) {
            tipInfo = "身份证月份无效";
            return tipInfo;
        }
        if (Integer.parseInt(strDay) > 31 || Integer.parseInt(strDay) == 0) {
            tipInfo = "身份证日期无效";
            return tipInfo;
        }
        // 判断地区码是否有效
        Hashtable areacode = GetAreaCode();
        // 如果身份证前两位的地区码不在Hashtable，则地区码有误
        if (areacode.get(Ai.substring(0, 2)) == null) {
            tipInfo = "身份证地区编码错误。";
            return tipInfo;
        }
        if (isVarifyCode(Ai, cardNumber) == false) {
            tipInfo = "身份证校验码无效，不是合法的身份证号码";
            return tipInfo;
        }
        return tipInfo;
    }

    /*
     * 判断第18位校验码是否正确 第18位校验码的计算方式： 1. 对前17位数字本体码加权求和 公式为：S = Sum(Ai * Wi), i =
     * 0, ... , 16 其中Ai表示第i个位置上的身份证号码数字值，Wi表示第i位置上的加权因子，其各位对应的值依次为： 7 9 10 5 8 4
     * 2 1 6 3 7 9 10 5 8 4 2 2. 用11对计算结果取模 Y = mod(S, 11) 3. 根据模的值得到对应的校验码
     * 对应关系为： Y值： 0 1 2 3 4 5 6 7 8 9 10 校验码： 1 0 X 9 8 7 6 5 4 3 2
     */
    private static boolean isVarifyCode(String Ai, String IDStr) {
        String[] VarifyCode = { "1", "0", "X", "9", "8", "7", "6", "5", "4", "3", "2" };
        String[] Wi = { "7", "9", "10", "5", "8", "4", "2", "1", "6", "3", "7", "9", "10", "5", "8", "4", "2" };
        int sum = 0;
        for (int i = 0; i < 17; i++) {
            sum = sum + Integer.parseInt(String.valueOf(Ai.charAt(i))) * Integer.parseInt(Wi[i]);
        }
        int modValue = sum % 11;
        String strVerifyCode = VarifyCode[modValue];
        Ai = Ai + strVerifyCode;
        if (IDStr.length() == 18) {
            if (Ai.equals(IDStr) == false) {
                return false;
            }
        }
        return true;
    }

    private  Hashtable GetAreaCode() {
        Hashtable hashtable = new Hashtable();
        hashtable.put("11", "北京");
        hashtable.put("12", "天津");
        hashtable.put("13", "河北");
        hashtable.put("14", "山西");
        hashtable.put("15", "内蒙古");
        hashtable.put("21", "辽宁");
        hashtable.put("22", "吉林");
        hashtable.put("23", "黑龙江");
        hashtable.put("31", "上海");
        hashtable.put("32", "江苏");
        hashtable.put("33", "浙江");
        hashtable.put("34", "安徽");
        hashtable.put("35", "福建");
        hashtable.put("36", "江西");
        hashtable.put("37", "山东");
        hashtable.put("41", "河南");
        hashtable.put("42", "湖北");
        hashtable.put("43", "湖南");
        hashtable.put("44", "广东");
        hashtable.put("45", "广西");
        hashtable.put("46", "海南");
        hashtable.put("50", "重庆");
        hashtable.put("51", "四川");
        hashtable.put("52", "贵州");
        hashtable.put("53", "云南");
        hashtable.put("54", "西藏");
        hashtable.put("61", "陕西");
        hashtable.put("62", "甘肃");
        hashtable.put("63", "青海");
        hashtable.put("64", "宁夏");
        hashtable.put("65", "新疆");
        hashtable.put("71", "台湾");
        hashtable.put("81", "香港");
        hashtable.put("82", "澳门");
        hashtable.put("91", "国外");
        return hashtable;
    }

    /**
     * 功能：判断字符串出生日期是否符合正则表达式：包括年月日，闰年、平年和每月31天、30天和闰月的28天或者29天
     *
     * @param
     * @return
     */
    public static boolean isDate(String strDate) {
        Pattern pattern = Pattern.compile(
                "^((\\d{2}(([02468][048])|([13579][26]))[\\-\\/\\s]?((((0?[13578])|(1[02]))[\\-\\/\\s]?((0?[1-9])|([1-2][0-9])|(3[01])))|(((0?[469])|(11))[\\-\\/\\s]?((0?[1-9])|([1-2][0-9])|(30)))|(0?2[\\-\\/\\s]?((0?[1-9])|([1-2][0-9])))))|(\\d{2}(([02468][1235679])|([13579][01345789]))[\\-\\/\\s]?((((0?[13578])|(1[02]))[\\-\\/\\s]?((0?[1-9])|([1-2][0-9])|(3[01])))|(((0?[469])|(11))[\\-\\/\\s]?((0?[1-9])|([1-2][0-9])|(30)))|(0?2[\\-\\/\\s]?((0?[1-9])|(1[0-9])|(2[0-8]))))))?$");
        Matcher m = pattern.matcher(strDate);
        if (m.matches()) {
            return true;
        } else {
            return false;
        }
    }

}
