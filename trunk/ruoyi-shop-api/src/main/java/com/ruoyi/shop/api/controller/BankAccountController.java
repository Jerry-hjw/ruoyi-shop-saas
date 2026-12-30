package com.ruoyi.shop.api.controller;

import com.alibaba.fastjson.JSON;
import com.alibaba.fastjson.JSONArray;
import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.ruoyi.common.core.domain.model.LoginUser;
import com.ruoyi.model.domain.ErpAccount;
import com.ruoyi.erp.service.IErpAccountService;
import com.ruoyi.model.api.v1.Head;
import com.ruoyi.model.api.v1.request.ApiRequest;
import com.ruoyi.model.api.v1.response.ApiResponse;
import com.ruoyi.model.exception.ApiErrorCode;
import com.ruoyi.model.exception.ApiException;
import com.ruoyi.shop.api.tools.ShopDistributorApiTools;
import com.ruoyi.shop.domain.ShopBankAccount;
import com.ruoyi.shop.domain.ShopDistributor;
import com.ruoyi.shop.domain.ShopMember;
import com.ruoyi.shop.model.api.request.body.DeleteBankAccountRequestBody;
import com.ruoyi.shop.model.api.request.body.EditBankAccountRequestBody;
import com.ruoyi.shop.model.api.request.body.GetBankAccountListRequestBody;
import com.ruoyi.shop.model.api.request.body.SaveBankAccountRequestBody;
import com.ruoyi.shop.model.api.response.body.*;
import com.ruoyi.shop.service.IShopBankAccountService;
import com.ruoyi.shop.service.IShopDistributorService;
import com.ruoyi.shop.service.IShopMemberService;
import org.apache.commons.lang3.exception.ExceptionUtils;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.MediaType;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestMethod;
import org.springframework.web.bind.annotation.RestController;

import javax.servlet.http.HttpServletRequest;
import java.util.*;

@RestController
@RequestMapping("/bankAccount")
public class BankAccountController extends BaseController {

    private final Logger logger = LoggerFactory.getLogger(this.getClass());

    @Autowired
    private IShopMemberService shopMemberService;

    @Autowired
    private IShopBankAccountService iShopBankAccountService;

    @Autowired
    private IShopDistributorService iShopDistributorService;

    @Autowired
    private ShopDistributorApiTools shopDistributorApiTools;

    @Autowired
    private IErpAccountService erpAccountService;

    @RequestMapping(value = "/getBankAccountList",method = RequestMethod.POST)
    public ApiResponse<GetBankAccountListResponseBody> getBankAccountList(@RequestBody ApiRequest<GetBankAccountListRequestBody> apiRequest, HttpServletRequest request) {
        ApiResponse<GetBankAccountListResponseBody> apiResponse = new ApiResponse<>();
        try {
            logger.info("---------------BankAccountController getBankAccountList Begin---------------");
            logger.info("---------------request parameter:" + JSON.toJSONString(apiRequest));

            GetBankAccountListResponseBody responseBody = new GetBankAccountListResponseBody();

            // 1. 检查参数合法性
            this.checkParams(apiRequest);

            LoginUser loginUser = this.tokenService.getLoginUser(request);
            if (loginUser == null) {
                apiResponse.setHead(Head.buildTokenFailResponseHead(apiRequest.getHead().getRequestId()));
                apiResponse.setBody(responseBody);
                return apiResponse;
            }
            //查询
            ShopMember member = this.shopMemberService.getById(loginUser.getShopMemberModel().getId());
            ErpAccount erpAccount = this.erpAccountService.getByMemberId(member.getId());
            if (erpAccount == null) {
                throw new ApiException(ApiErrorCode.CODE_02.getCode(), "找不到账户 ErpAccount");
            }

            List<ShopBankAccount> shopBankAccountList = new ArrayList<>();
            Map<Long, ShopBankAccount> map = new HashMap<>();
            if (apiRequest.getBody().getId() != null) {
                shopBankAccountList.addAll(iShopBankAccountService.list(new LambdaQueryWrapper<ShopBankAccount>()
                        .eq(ShopBankAccount::getId, apiRequest.getBody().getId())
                        .orderByDesc(ShopBankAccount::getCreateTime)));
            } else {
                if (erpAccount.getFranchiseeId() != null) {
                    shopBankAccountList.addAll(this.iShopBankAccountService.list(new LambdaQueryWrapper<ShopBankAccount>()
                            .eq(ShopBankAccount::getFranchiseeId, erpAccount.getFranchiseeId())
                            .orderByDesc(ShopBankAccount::getCreateTime)));
                }
                if (erpAccount.getDistributorId() != null) {
                    shopBankAccountList.addAll(this.iShopBankAccountService.list(new LambdaQueryWrapper<ShopBankAccount>()
                            .eq(ShopBankAccount::getDistributorId, erpAccount.getDistributorId())
                            .orderByDesc(ShopBankAccount::getCreateTime)
                    ));
                }
                if (erpAccount.getMemberId() != null) {
                    shopBankAccountList.addAll(this.iShopBankAccountService.list(new LambdaQueryWrapper<ShopBankAccount>()
                            .eq(ShopBankAccount::getMemberId, erpAccount.getMemberId())
                            .orderByDesc(ShopBankAccount::getCreateTime)
                    ));
                }
            }

            List<ShopBankAccount> needBankAccountList = new ArrayList<>();
            if (shopBankAccountList.size() > 0) {
                for (ShopBankAccount o : shopBankAccountList) {
                    map.put(o.getId(), o);
                }
                needBankAccountList.addAll(map.values());
            }
            String shopBankAccountJSON = JSON.toJSONString(needBankAccountList);
            List<GetBankAccountListModel> getBankAccountListModels = JSONArray.parseArray(shopBankAccountJSON, GetBankAccountListModel.class);

            ShopDistributor shopDistributor = iShopDistributorService.getById(member.getDistributorId());
            if (shopDistributor != null) {
                for (GetBankAccountListModel account : getBankAccountListModels) {
                    account.setDistributorType(shopDistributor.getDistributorType());
                }
            }

            responseBody.setGetBankAccountListModels(getBankAccountListModels);

            // 设置客户端响应信息
            apiResponse.setHead(Head.buildSuccessResponseHead(apiRequest.getHead().getRequestId()));
            apiResponse.setBody(responseBody);
        } catch (ApiException e) {
            logger.error(ExceptionUtils.getStackTrace(e));
            apiResponse.setHead(Head.buildResponseHead(apiRequest.getHead().getRequestId(), e.getCode(), e.getMessage()));
            apiResponse.setBody(new GetBankAccountListResponseBody());
            return apiResponse;
        } catch (Exception e) {
            logger.error(ExceptionUtils.getStackTrace(e));
            apiResponse.setHead(Head.buildSystemErrorResponseHead(apiRequest.getHead().getRequestId()));
            apiResponse.setBody(new GetBankAccountListResponseBody());
            return apiResponse;
        } finally {
            logger.info("---------------response parameter:" + JSON.toJSONString(apiResponse));
            logger.info("---------------BankAccountController getBankAccountList End---------------");
        }
        return apiResponse;
    }

    @RequestMapping(value = "/saveBankAccount",method = RequestMethod.POST ,consumes = MediaType.APPLICATION_JSON_UTF8_VALUE, produces = MediaType.APPLICATION_JSON_UTF8_VALUE)
    public synchronized ApiResponse<SaveBankAccountResponseBody> saveBankAccount(@RequestBody ApiRequest<SaveBankAccountRequestBody> apiRequest, HttpServletRequest request){
        ApiResponse<SaveBankAccountResponseBody> apiResponse = new ApiResponse<>();
        try {
            logger.info("---------------BankAccountController saveBankAccount Begin---------------");
            logger.info("---------------request parameter:" + JSON.toJSONString(apiRequest));

            SaveBankAccountResponseBody responseBody = new SaveBankAccountResponseBody();

            // 1. 检查参数合法性
            this.checkParams(apiRequest);

            LoginUser loginUser = this.tokenService.getLoginUser(request);

            if (loginUser == null){
                apiResponse.setHead(Head.buildTokenFailResponseHead(apiRequest.getHead().getRequestId()));
                apiResponse.setBody(responseBody);
                return apiResponse;
            }
            ShopMember member = this.shopMemberService.getById(loginUser.getShopMemberModel().getId());
            //保存
            ShopBankAccount shopBankAccount = new ShopBankAccount();
            shopBankAccount.setDistributorId(member.getDistributorId());
            shopBankAccount.setMemberId(member.getId());
            shopBankAccount.setFranchiseeId(member.getFranchiseeId());
            shopBankAccount.setAccountName(apiRequest.getBody().getAccountName());
            shopBankAccount.setAccountNo(apiRequest.getBody().getAccountNo());
            shopBankAccount.setBankName(apiRequest.getBody().getBankName());
            shopBankAccount.setCreateTime(new Date());
            shopBankAccount.setIdentityCard(apiRequest.getBody().getIdentityCard());
            shopBankAccount.setIsDefault(apiRequest.getBody().getIsDefault());
            shopBankAccount.setPhone(apiRequest.getBody().getPhone());
            boolean b = iShopBankAccountService.save(shopBankAccount);
            // 设置客户端响应信息
            apiResponse.setHead(Head.buildSuccessResponseHead(apiRequest.getHead().getRequestId()));
            responseBody.setSuccess(b);
            apiResponse.setBody(responseBody);

        } catch (ApiException e) {
            logger.error(ExceptionUtils.getStackTrace(e));
            apiResponse.setHead(Head.buildResponseHead(apiRequest.getHead().getRequestId(), e.getCode(), e.getMessage()));
            apiResponse.setBody(new SaveBankAccountResponseBody());
            return apiResponse;
        } catch (Exception e) {
            logger.error(ExceptionUtils.getStackTrace(e));
            apiResponse.setHead(Head.buildSystemErrorResponseHead(apiRequest.getHead().getRequestId()));
            apiResponse.setBody(new SaveBankAccountResponseBody());
            return apiResponse;
        } finally {
            logger.info("---------------response parameter:" + JSON.toJSONString(apiResponse));
            logger.info("---------------BankAccountController saveBankAccount End---------------");
        }
        return apiResponse;
    }

    @RequestMapping(value = "/editBankAccount",method = RequestMethod.POST)
    public synchronized ApiResponse<EditBankAccountResponseBody> editBankAccount(@RequestBody ApiRequest<EditBankAccountRequestBody> apiRequest, HttpServletRequest request){
        ApiResponse<EditBankAccountResponseBody> apiResponse = new ApiResponse<>();
        try {
            logger.info("---------------BankAccountController editBankAccount Begin---------------");
            logger.info("---------------request parameter:" + JSON.toJSONString(apiRequest));

            EditBankAccountResponseBody responseBody = new EditBankAccountResponseBody();

            // 1. 检查参数合法性
            this.checkParams(apiRequest);

            LoginUser loginUser = this.tokenService.getLoginUser(request);

            if (loginUser == null){
                apiResponse.setHead(Head.buildTokenFailResponseHead(apiRequest.getHead().getRequestId()));
                apiResponse.setBody(responseBody);
                return apiResponse;
            }
            ShopMember member = this.shopMemberService.getById(loginUser.getShopMemberModel().getId());
            //处理数据
            //编辑
            ShopBankAccount bankAccount = new ShopBankAccount();
            bankAccount.setIsDefault(apiRequest.getBody().getIsDefault());
            bankAccount.setPhone(apiRequest.getBody().getPhone());
            bankAccount.setIdentityCard(apiRequest.getBody().getIdentityCard());
            bankAccount.setBankName(apiRequest.getBody().getBankName());
            bankAccount.setAccountNo(apiRequest.getBody().getAccountNo());
            bankAccount.setAccountName(apiRequest.getBody().getAccountName());
            bankAccount.setDistributorId(member.getDistributorId());
            bankAccount.setId(apiRequest.getBody().getId());
            boolean b = iShopBankAccountService.updateById(bankAccount);
            responseBody.setSuccess(b);

//            //同步从库
//            iShopBankAccountService.updateToSlave(bankAccount,member);

            // 设置客户端响应信息
            apiResponse.setHead(Head.buildSuccessResponseHead(apiRequest.getHead().getRequestId()));
            apiResponse.setBody(responseBody);
        } catch (ApiException e) {
            logger.error(ExceptionUtils.getStackTrace(e));
            apiResponse.setHead(Head.buildResponseHead(apiRequest.getHead().getRequestId(), e.getCode(), e.getMessage()));
            apiResponse.setBody(new EditBankAccountResponseBody());
            return apiResponse;
        } catch (Exception e) {
            logger.error(ExceptionUtils.getStackTrace(e));
            apiResponse.setHead(Head.buildSystemErrorResponseHead(apiRequest.getHead().getRequestId()));
            apiResponse.setBody(new EditBankAccountResponseBody());
            return apiResponse;
        } finally {
            logger.info("---------------response parameter:" + JSON.toJSONString(apiResponse));
            logger.info("---------------BankAccountController editBankAccount End---------------");
        }
        return apiResponse;
    }

    @RequestMapping(value = "/editBankAccountIsDefault",method = RequestMethod.POST)
    public synchronized ApiResponse<EditBankAccountResponseBody> editBankAccountIsDefault(@RequestBody ApiRequest<EditBankAccountRequestBody> apiRequest, HttpServletRequest request){
        ApiResponse<EditBankAccountResponseBody> apiResponse = new ApiResponse<>();
        try {
            logger.info("---------------BankAccountController editBankAccountIsDefault Begin---------------");
            logger.info("---------------request parameter:" + JSON.toJSONString(apiRequest));

            EditBankAccountResponseBody responseBody = new EditBankAccountResponseBody();

            // 1. 检查参数合法性
            this.checkParams(apiRequest);

            LoginUser loginUser = this.tokenService.getLoginUser(request);

            if (loginUser == null){
                apiResponse.setHead(Head.buildTokenFailResponseHead(apiRequest.getHead().getRequestId()));
                apiResponse.setBody(responseBody);
                return apiResponse;
            }
            ShopMember member = this.shopMemberService.getById(loginUser.getShopMemberModel().getId());
            //编辑
            LambdaQueryWrapper<ShopBankAccount> lqw = new LambdaQueryWrapper<>();
            lqw.eq(ShopBankAccount::getMemberId,member.getId());
            lqw.eq(ShopBankAccount::getIsDefault,1);
            ShopBankAccount shopBankAccount = iShopBankAccountService.getOne(lqw);
            if (shopBankAccount != null){
                shopBankAccount.setIsDefault(0);
                iShopBankAccountService.updateById(shopBankAccount);
            }
            ShopBankAccount bankAccount = new ShopBankAccount();
            bankAccount.setIsDefault(apiRequest.getBody().getIsDefault());
            bankAccount.setPhone(apiRequest.getBody().getPhone());
            bankAccount.setIdentityCard(apiRequest.getBody().getIdentityCard());
            bankAccount.setBankName(apiRequest.getBody().getBankName());
            bankAccount.setAccountNo(apiRequest.getBody().getAccountNo());
            bankAccount.setAccountName(apiRequest.getBody().getAccountName());
            bankAccount.setDistributorId(member.getDistributorId());
            bankAccount.setId(apiRequest.getBody().getId());
            boolean b = iShopBankAccountService.updateById(bankAccount);
            responseBody.setSuccess(b);

            // 设置客户端响应信息
            apiResponse.setHead(Head.buildSuccessResponseHead(apiRequest.getHead().getRequestId()));
        } catch (ApiException e) {
            logger.error(ExceptionUtils.getStackTrace(e));
            apiResponse.setHead(Head.buildResponseHead(apiRequest.getHead().getRequestId(), e.getCode(), e.getMessage()));
            apiResponse.setBody(new EditBankAccountResponseBody());
            return apiResponse;
        } catch (Exception e) {
            logger.error(ExceptionUtils.getStackTrace(e));
            apiResponse.setHead(Head.buildSystemErrorResponseHead(apiRequest.getHead().getRequestId()));
            apiResponse.setBody(new EditBankAccountResponseBody());
            return apiResponse;
        } finally {
            logger.info("---------------response parameter:" + JSON.toJSONString(apiResponse));
            logger.info("---------------BankAccountController editBankAccountIsDefault End---------------");
        }
        return apiResponse;
    }

    @RequestMapping(value = "/deleteBankAccount",method = RequestMethod.POST)
    public ApiResponse<DeleteBankAccountResponseBody> deleteBankAccount(@RequestBody ApiRequest<DeleteBankAccountRequestBody> apiRequest, HttpServletRequest request){
        ApiResponse<DeleteBankAccountResponseBody> apiResponse = new ApiResponse<>();
        try {
            logger.info("---------------BankAccountController deleteBankAccount Begin---------------");
            logger.info("---------------request parameter:" + JSON.toJSONString(apiRequest));

            DeleteBankAccountResponseBody responseBody = new DeleteBankAccountResponseBody();

            // 1. 检查参数合法性
            this.checkParams(apiRequest);

            LoginUser loginUser = this.tokenService.getLoginUser(request);

            if (loginUser == null){
                apiResponse.setHead(Head.buildTokenFailResponseHead(apiRequest.getHead().getRequestId()));
                apiResponse.setBody(responseBody);
                return apiResponse;
            }
//            ShopMember member = this.shopMemberService.getById(loginUser.getShopMemberModel().getId());
            //删除
            boolean b = iShopBankAccountService.removeById(apiRequest.getBody().getId());
            responseBody.setSuccess(b);
            // 设置客户端响应信息
            apiResponse.setHead(Head.buildSuccessResponseHead(apiRequest.getHead().getRequestId()));
            apiResponse.setBody(responseBody);
        } catch (ApiException e) {
            logger.error(ExceptionUtils.getStackTrace(e));
            apiResponse.setHead(Head.buildResponseHead(apiRequest.getHead().getRequestId(), e.getCode(), e.getMessage()));
            apiResponse.setBody(new DeleteBankAccountResponseBody());
            return apiResponse;
        } catch (Exception e) {
            logger.error(ExceptionUtils.getStackTrace(e));
            apiResponse.setHead(Head.buildSystemErrorResponseHead(apiRequest.getHead().getRequestId()));
            apiResponse.setBody(new DeleteBankAccountResponseBody());
            return apiResponse;
        } finally {
            logger.info("---------------response parameter:" + JSON.toJSONString(apiResponse));
            logger.info("---------------BankAccountController deleteBankAccount End---------------");
        }
        return apiResponse;
    }



}
