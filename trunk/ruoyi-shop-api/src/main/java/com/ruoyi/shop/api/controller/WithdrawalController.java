package com.ruoyi.shop.api.controller;

import com.alibaba.fastjson.JSON;
import com.alibaba.fastjson.JSONArray;
import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.github.pagehelper.PageHelper;
import com.ruoyi.common.core.domain.model.LoginUser;
import com.ruoyi.model.domain.ErpAccount;
import com.ruoyi.erp.service.IErpAccountService;
import com.ruoyi.model.api.v1.Head;
import com.ruoyi.model.api.v1.request.ApiRequest;
import com.ruoyi.model.api.v1.response.ApiResponse;
import com.ruoyi.model.exception.ApiErrorCode;
import com.ruoyi.model.exception.ApiException;
import com.ruoyi.shop.domain.ShopBankAccount;
import com.ruoyi.shop.domain.ShopMember;
import com.ruoyi.shop.domain.ShopWithdrawRecord;
import com.ruoyi.shop.handler.AccountChangeHandler;
import com.ruoyi.shop.model.api.request.body.*;
import com.ruoyi.shop.model.api.response.body.*;
import com.ruoyi.shop.service.IShopBankAccountService;
import com.ruoyi.shop.service.IShopDistributorService;
import com.ruoyi.shop.service.IShopMemberService;
import com.ruoyi.shop.service.IShopWithdrawRecordService;
import com.ruoyi.shop.tools.SendEmailTools;
import lombok.RequiredArgsConstructor;
import org.apache.commons.lang3.exception.ExceptionUtils;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestMethod;
import org.springframework.web.bind.annotation.RestController;

import javax.servlet.http.HttpServletRequest;
import java.math.BigDecimal;
import java.util.*;

@RequiredArgsConstructor(onConstructor_ = @Autowired)
@RestController
@RequestMapping("/withdrawal")
public class WithdrawalController extends BaseController {

    private final Logger logger = LoggerFactory.getLogger(this.getClass());

    private final IShopMemberService shopMemberService;
    private final IShopBankAccountService iShopBankAccountService;
    private final IShopWithdrawRecordService iShopWithdrawRecordService;
    private final IErpAccountService iErpAccountService;
    private final AccountChangeHandler accountChangeHandler;
    private final SendEmailTools sendEmailTools;
    private final IShopDistributorService distributorService;
    private final IErpAccountService accountService;

    @RequestMapping(value = "/getWithdrawalData", method = RequestMethod.POST)
    public ApiResponse<GetWithdrawalDataResponseBody> getWithdrawalData(@RequestBody ApiRequest<GetWithdrawalDataRequestBody> apiRequest, HttpServletRequest request) {
        ApiResponse<GetWithdrawalDataResponseBody> apiResponse = new ApiResponse<>();
        try {
            logger.info("---------------WithdrawalController getWithdrawalData Begin---------------");
            logger.info("---------------request parameter:" + JSON.toJSONString(apiRequest));

            GetWithdrawalDataResponseBody responseBody = new GetWithdrawalDataResponseBody();

            // 1. 检查参数合法性
            this.checkParams(apiRequest);

            LoginUser loginUser = this.tokenService.getLoginUser(request);
            if (loginUser == null) {
                apiResponse.setHead(Head.buildTokenFailResponseHead(apiRequest.getHead().getRequestId()));
                apiResponse.setBody(responseBody);
                return apiResponse;
            }
            ShopBankAccount shopBankAccount;
            ShopMember member = this.shopMemberService.getById(loginUser.getShopMemberModel().getId());
            ErpAccount erpAccount = iErpAccountService.getByMemberId(member.getId());
            if (erpAccount == null) {
                throw new ApiException(ApiErrorCode.CODE_02.getCode(), "找不到账户 ErpAccount");
            }
            responseBody.setWithdrawalTotalAmount(BigDecimal.valueOf(0));
            responseBody.setWithdrawalTotalAmount(erpAccount.getAvailableBalance());

            if (apiRequest.getBody().getId() == null) {
                // 查询 如果id为空则取默认银行卡
                List<ShopBankAccount> accountList = new ArrayList<>();
                if (erpAccount.getFranchiseeId() != null) {
                    accountList = this.iShopBankAccountService.list(new LambdaQueryWrapper<ShopBankAccount>()
                            .eq(ShopBankAccount::getFranchiseeId, erpAccount.getFranchiseeId())
                            .eq(ShopBankAccount::getIsDefault, 1));
                }
                if (erpAccount.getDistributorId() != null) {
                    accountList = this.iShopBankAccountService.list(new LambdaQueryWrapper<ShopBankAccount>()
                            .eq(ShopBankAccount::getDistributorId, erpAccount.getDistributorId())
                            .eq(ShopBankAccount::getIsDefault, 1));
                }
                if (erpAccount.getMemberId() != null) {
                    accountList = this.iShopBankAccountService.list(new LambdaQueryWrapper<ShopBankAccount>()
                            .eq(ShopBankAccount::getMemberId, erpAccount.getMemberId())
                            .eq(ShopBankAccount::getIsDefault, 1));
                }
                shopBankAccount = accountList.get(0);
            } else {
                shopBankAccount = iShopBankAccountService.getById(apiRequest.getBody().getId());
            }
            responseBody.setAccount_no(shopBankAccount.getAccountNo());
            responseBody.setBankName(shopBankAccount.getBankName());
            responseBody.setId(shopBankAccount.getId());

            // 设置客户端响应信息
            apiResponse.setHead(Head.buildSuccessResponseHead(apiRequest.getHead().getRequestId()));
            apiResponse.setBody(responseBody);
        } catch (ApiException e) {
            logger.error(ExceptionUtils.getStackTrace(e));
            apiResponse.setHead(Head.buildResponseHead(apiRequest.getHead().getRequestId(), e.getCode(), e.getMessage()));
            apiResponse.setBody(new GetWithdrawalDataResponseBody());
            return apiResponse;
        } catch (Exception e) {
            logger.error(ExceptionUtils.getStackTrace(e));
            apiResponse.setHead(Head.buildSystemErrorResponseHead(apiRequest.getHead().getRequestId()));
            apiResponse.setBody(new GetWithdrawalDataResponseBody());
            return apiResponse;
        } finally {
            logger.info("---------------response parameter:" + JSON.toJSONString(apiResponse));
            logger.info("---------------WithdrawalController getWithdrawalData End---------------");
        }
        return apiResponse;
    }

    @RequestMapping(value = "/saveWithdrawalData",method = RequestMethod.POST)
    public synchronized ApiResponse<SaveWithdrawalDataResponseBody> saveWithdrawalData(@RequestBody ApiRequest<SaveWithdrawalDataRequestBody> apiRequest, HttpServletRequest request) {
        ApiResponse<SaveWithdrawalDataResponseBody> apiResponse = new ApiResponse<>();
        try {
            logger.info("---------------WithdrawalController saveWithdrawalData Begin---------------");
            logger.info("---------------request parameter:" + JSON.toJSONString(apiRequest));

            SaveWithdrawalDataResponseBody responseBody = new SaveWithdrawalDataResponseBody();

            // 1. 检查参数合法性
            this.checkParams(apiRequest);

            LoginUser loginUser = this.tokenService.getLoginUser(request);
            if (loginUser == null) {
                apiResponse.setHead(Head.buildTokenFailResponseHead(apiRequest.getHead().getRequestId()));
                apiResponse.setBody(responseBody);
                return apiResponse;
            }

            // 2. 校验可用餘額是否大于提现金额
            ShopMember member = this.shopMemberService.getById(loginUser.getShopMemberModel().getId());
            if (member == null) {
                throw new ApiException(ApiErrorCode.CODE_02.getCode(), "找不到member");
            }
//            ShopDistributor distributor = this.distributorService.getByMemberId(member.getId());
//            ErpAccount account = this.accountService.getDistributorAccountById(distributor.getId());
            ErpAccount account = this.accountService.getByMemberId(member.getId());
            if (account == null) {
                throw new ApiException(ApiErrorCode.CODE_02.getCode(), "找不到账户 ErpAccount");
            }
            if (account.getAvailableBalance().compareTo(apiRequest.getBody().getWithdrawalAmount()) < 0) {
                throw new ApiException(ApiErrorCode.CODE_02.getCode(), "可用余额小于提现金额");
            }

            // 3. 生成提现单
            ShopWithdrawRecord shopWithdrawRecord = new ShopWithdrawRecord();
            shopWithdrawRecord.setWithdrawAmount(apiRequest.getBody().getWithdrawalAmount());
            shopWithdrawRecord.setWithdrawTime(new Date());
            ShopBankAccount shopBankAccount = iShopBankAccountService.getById(apiRequest.getBody().getId());
            shopWithdrawRecord.setOwerCard(shopBankAccount.getIdentityCard());
            shopWithdrawRecord.setBankCard(shopBankAccount.getAccountNo());
            shopWithdrawRecord.setSerialNo(String.valueOf(System.currentTimeMillis()));
            shopWithdrawRecord.setDistributorId(member.getDistributorId());
            shopWithdrawRecord.setMemberId(member.getId());
            shopWithdrawRecord.setFranchiseeId(member.getFranchiseeId());
            shopWithdrawRecord.setBankName(shopBankAccount.getBankName());
            responseBody.setSuccess(iShopWithdrawRecordService.save(shopWithdrawRecord));

            // 4. 生成账户提现流水记录(提现处理中)
            this.accountChangeHandler.withdrawDepositProcess(account, apiRequest.getBody().getWithdrawalAmount(), shopWithdrawRecord.getSerialNo());

            // 5.发送通知邮件
            sendEmailTools.sendEmailByDistributorWithdrawalApply(shopWithdrawRecord, shopBankAccount);

            // 设置客户端响应信息
            apiResponse.setHead(Head.buildSuccessResponseHead(apiRequest.getHead().getRequestId()));
            apiResponse.setBody(responseBody);
        } catch (ApiException e) {
            logger.error(ExceptionUtils.getStackTrace(e));
            apiResponse.setHead(Head.buildResponseHead(apiRequest.getHead().getRequestId(), e.getCode(), e.getMessage()));
            apiResponse.setBody(new SaveWithdrawalDataResponseBody());
            return apiResponse;
        } catch (Exception e) {
            logger.error(ExceptionUtils.getStackTrace(e));
            apiResponse.setHead(Head.buildSystemErrorResponseHead(apiRequest.getHead().getRequestId()));
            apiResponse.setBody(new SaveWithdrawalDataResponseBody());
            return apiResponse;
        } finally {
            logger.info("---------------response parameter:" + JSON.toJSONString(apiResponse));
            logger.info("---------------WithdrawalController saveWithdrawalData End---------------");
        }
        return apiResponse;
    }

    @RequestMapping(value = "/getWithdrawLists",method = RequestMethod.POST)
    public ApiResponse<GetWithdrawListsResponseBody> getWithdrawLists(@RequestBody ApiRequest<GetWithdrawListsRequestBody> apiRequest, HttpServletRequest request){
        ApiResponse<GetWithdrawListsResponseBody> apiResponse = new ApiResponse<>();
        try {
            logger.info("---------------WithdrawalController getWithdrawLists Begin---------------");
            logger.info("---------------request parameter:" + JSON.toJSONString(apiRequest));

            GetWithdrawListsResponseBody responseBody = new GetWithdrawListsResponseBody();

            // 1. 检查参数合法性
            this.checkParams(apiRequest);

            LoginUser loginUser = this.tokenService.getLoginUser(request);
            if (loginUser == null){
                apiResponse.setHead(Head.buildTokenFailResponseHead(apiRequest.getHead().getRequestId()));
                apiResponse.setBody(responseBody);
                return apiResponse;
            }
            //查询
            ShopMember member = this.shopMemberService.getById(loginUser.getShopMemberModel().getId());
            LambdaQueryWrapper<ShopWithdrawRecord> lqw = new LambdaQueryWrapper<>();
            lqw.eq(ShopWithdrawRecord::getMemberId,member.getId());
            if (apiRequest.getBody().getStatus() != -1){
                lqw.eq(ShopWithdrawRecord::getStatus,apiRequest.getBody().getStatus());
            }
            if (apiRequest.getBody().getStart() != null && apiRequest.getBody().getEnd() != null){
                String start = apiRequest.getBody().getStart() + " 00:00:00";
                String end = apiRequest.getBody().getEnd() + " 23:59:59";
                lqw.ge(ShopWithdrawRecord::getWithdrawTime,start);
                lqw.le(ShopWithdrawRecord::getWithdrawTime,end);
            }
            lqw.orderByDesc(ShopWithdrawRecord::getWithdrawTime);
            Integer currentPage = apiRequest.getBody().getCurrentPage();
            Integer pageSize = apiRequest.getBody().getPageSize();
            Integer start = (currentPage - 1) * pageSize;
            Integer end = currentPage * pageSize;
            PageHelper.startPage(currentPage,pageSize);
            List<ShopWithdrawRecord> shopWithdrawRecord = iShopWithdrawRecordService.list(lqw);
            String shopWithdrawRecordJson = JSON.toJSONString(shopWithdrawRecord);
            List<GetWithdrawListsModel> getWithdrawListsModels = JSONArray.parseArray(shopWithdrawRecordJson,GetWithdrawListsModel.class);
//            List<GetWithdrawListsModel> data = getWithdrawListsModels.subList(start,end);
//            Collections.sort(data, new Comparator<GetWithdrawListsModel>() {
//                @Override
//                public int compare(GetWithdrawListsModel o1, GetWithdrawListsModel o2) {
//                    int i = 0;
//                    if (o1.getWithdrawTime().compareTo(o2.getWithdrawTime()) > 0){
//                        i = -1;
//                    }else if (o1.getWithdrawTime().compareTo(o2.getWithdrawTime()) == 0){
//                        i = 0;
//                    }else {
//                        i = 1;
//                    }
//                    return i;
//                }
//            });
            responseBody.setGetWithdrawListsModelList(getWithdrawListsModels);
            // 设置客户端响应信息
            apiResponse.setHead(Head.buildSuccessResponseHead(apiRequest.getHead().getRequestId()));
            apiResponse.setBody(responseBody);
        } catch (ApiException e) {
            logger.error(ExceptionUtils.getStackTrace(e));
            apiResponse.setHead(Head.buildResponseHead(apiRequest.getHead().getRequestId(), e.getCode(), e.getMessage()));
            apiResponse.setBody(new GetWithdrawListsResponseBody());
            return apiResponse;
        } catch (Exception e) {
            logger.error(ExceptionUtils.getStackTrace(e));
            apiResponse.setHead(Head.buildSystemErrorResponseHead(apiRequest.getHead().getRequestId()));
            apiResponse.setBody(new GetWithdrawListsResponseBody());
            return apiResponse;
        } finally {
            logger.info("---------------response parameter:" + JSON.toJSONString(apiResponse));
            logger.info("---------------WithdrawalController getWithdrawalData End---------------");
        }
        return apiResponse;
    }

}
