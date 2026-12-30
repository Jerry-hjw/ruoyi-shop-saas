package com.ruoyi.shop.api.controller;

import com.alibaba.fastjson.JSON;
import com.ruoyi.common.core.domain.model.LoginUser;
import com.ruoyi.common.utils.StringUtils;
import com.ruoyi.model.api.v1.Head;
import com.ruoyi.model.api.v1.request.ApiRequest;
import com.ruoyi.model.api.v1.response.ApiResponse;
import com.ruoyi.model.exception.ApiException;
import com.ruoyi.shop.domain.*;
import com.ruoyi.shop.model.CommentModel;
import com.ruoyi.shop.model.api.request.body.GetCommentsListRequestBody;
import com.ruoyi.shop.model.api.request.body.SaveCommentsRequestBody;
import com.ruoyi.shop.model.api.response.body.*;
import com.ruoyi.shop.service.IShopMemberCommentService;
import com.ruoyi.shop.service.IShopOrderService;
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
import java.util.ArrayList;
import java.util.Date;
import java.util.List;
import java.util.Map;

@RequiredArgsConstructor(onConstructor_ = @Autowired)
@RestController
@RequestMapping("/comment")
public class CommentController extends BaseController {

    private final Logger logger = LoggerFactory.getLogger(this.getClass());

    private final IShopMemberCommentService iShopMemberCommentService;

    private final IShopOrderService iShopOrderService;

    @RequestMapping(value = "/saveComments",method = RequestMethod.POST)
    public synchronized ApiResponse<SaveCommentsResponseBody> saveComment(@RequestBody ApiRequest<SaveCommentsRequestBody> apiRequest, HttpServletRequest request) {
        ApiResponse<SaveCommentsResponseBody> apiResponse = new ApiResponse<>();
        try {
            logger.info("---------------CommentController saveComment Begin---------------");
            logger.info("---------------request parameter:" + JSON.toJSONString(apiRequest));

            SaveCommentsResponseBody responseBody = new SaveCommentsResponseBody();
            boolean b = false;

            // 1. 检查参数合法性
            this.checkParams(apiRequest);

            LoginUser loginUser = this.tokenService.getLoginUser(request);
            if (loginUser == null) {
                apiResponse.setHead(Head.buildTokenFailResponseHead(apiRequest.getHead().getRequestId()));
                apiResponse.setBody(responseBody);
                return apiResponse;
            }

            List<CommentsModel> comments = apiRequest.getBody().getComments();
            if (comments != null && comments.size() > 0){
                Long id = comments.get(0).getId();
                List<ShopMemberComment> shopMemberComments = new ArrayList<>();
                for (CommentsModel commentsModel :comments){
                    ShopMemberComment shopMemberComment = new ShopMemberComment();
                    shopMemberComment.setCommentContent(commentsModel.getCommentContent());
                    shopMemberComment.setProductId(commentsModel.getProductId());
                    shopMemberComment.setCommentStar(commentsModel.getCommentStar());
                    shopMemberComment.setWarehouseType(commentsModel.getWarehouseType());
                    shopMemberComment.setCreateTime(new Date());
                    shopMemberComment.setMemberId(loginUser.getShopMemberModel().getId());
                    shopMemberComments.add(shopMemberComment);
                }
                b = iShopMemberCommentService.saveBatch(shopMemberComments);
                if (b){
                    ShopOrder shopOrder = new ShopOrder();
                    shopOrder.setId(id);
                    shopOrder.setCommentStatus(1);
                    b = iShopOrderService.updateById(shopOrder);
                }
            }
            responseBody.setSuccess(b);
            // 设置客户端响应信息
            apiResponse.setHead(Head.buildSuccessResponseHead(apiRequest.getHead().getRequestId()));
            apiResponse.setBody(responseBody);
        } catch (ApiException e) {
            logger.error(ExceptionUtils.getStackTrace(e));
            apiResponse.setHead(Head.buildResponseHead(apiRequest.getHead().getRequestId(), e.getCode(), e.getMessage()));
            apiResponse.setBody(new SaveCommentsResponseBody());
            return apiResponse;
        } catch (Exception e) {
            logger.error(ExceptionUtils.getStackTrace(e));
            apiResponse.setHead(Head.buildSystemErrorResponseHead(apiRequest.getHead().getRequestId()));
            apiResponse.setBody(new SaveCommentsResponseBody());
            return apiResponse;
        } finally {
            logger.info("---------------response parameter:" + JSON.toJSONString(apiResponse));
            logger.info("---------------CommentController saveComment End---------------");
        }
        return apiResponse;
    }

    @RequestMapping(value = "/getCommentsList",method = RequestMethod.POST)
    public ApiResponse<GetCommentsListResponseBody> getCommentsList(@RequestBody ApiRequest<GetCommentsListRequestBody> apiRequest, HttpServletRequest request) {
        ApiResponse<GetCommentsListResponseBody> apiResponse = new ApiResponse<>();
        try {
            logger.info("---------------CommentController getCommentsList Begin---------------");
            logger.info("---------------request parameter:" + JSON.toJSONString(apiRequest));

            GetCommentsListResponseBody responseBody = new GetCommentsListResponseBody();

            // 1. 检查参数合法性
            this.checkParams(apiRequest);

//            LoginUser loginUser = this.tokenService.getLoginUser(request);
//            if (loginUser == null) {
//                apiResponse.setHead(Head.buildTokenFailResponseHead(apiRequest.getHead().getRequestId()));
//                apiResponse.setBody(responseBody);
//                return apiResponse;
//            }
//            if (apiRequest.getBody().getCurrentPage() != null && apiRequest.getBody().getPageSize() != null){
//                PageHelper.startPage(apiRequest.getBody().getCurrentPage(),apiRequest.getBody().getPageSize());
//            }
            List<CommentModel> commentModels = iShopMemberCommentService.getCommentModel(apiRequest.getBody().getProductId(),apiRequest.getBody().getWarehouseType(),apiRequest.getBody().getCurrentPage(),apiRequest.getBody().getPageSize());
            if (commentModels != null && commentModels.size() > 0){
                responseBody.setTotalComments(commentModels.get(0).getTotalComments());
                responseBody.setOneStarComments(commentModels.get(0).getOneStarComments());
                responseBody.setTwoStarComments(commentModels.get(0).getTwoStarComments());
                responseBody.setThreeStarComments(commentModels.get(0).getThreeStarComments());
                responseBody.setFourStarComments(commentModels.get(0).getFourStarComments());
                responseBody.setFiveStarComments(commentModels.get(0).getFiveStarComments());
            }
            String commentModelsJson = JSON.toJSONString(commentModels);
            List<GetCommentsListModel> commentsModels = JSON.parseArray(commentModelsJson,GetCommentsListModel.class);
            for (GetCommentsListModel getCommentsListModel : commentsModels){
                Long memberId = getCommentsListModel.getMemberId();
                Long productId = apiRequest.getBody().getProductId();
                Integer warehouseType = apiRequest.getBody().getWarehouseType();
                List<String> productArr = iShopMemberCommentService.getProductArr(productId,warehouseType,memberId);
                if (productArr != null && productArr.size() > 0){
                    getCommentsListModel.setSku(jsonFormatValue(productArr.get(0)));
                }

            }
            responseBody.setGetCommentsListModels(commentsModels);

            // 设置客户端响应信息
            apiResponse.setHead(Head.buildSuccessResponseHead(apiRequest.getHead().getRequestId()));
            apiResponse.setBody(responseBody);
        } catch (ApiException e) {
            logger.error(ExceptionUtils.getStackTrace(e));
            apiResponse.setHead(Head.buildResponseHead(apiRequest.getHead().getRequestId(), e.getCode(), e.getMessage()));
            apiResponse.setBody(new GetCommentsListResponseBody());
            return apiResponse;
        } catch (Exception e) {
            logger.error(ExceptionUtils.getStackTrace(e));
            apiResponse.setHead(Head.buildSystemErrorResponseHead(apiRequest.getHead().getRequestId()));
            apiResponse.setBody(new GetCommentsListResponseBody());
            return apiResponse;
        } finally {
            logger.info("---------------response parameter:" + JSON.toJSONString(apiResponse));
            logger.info("---------------CommentController getCommentsList End---------------");
        }
        return apiResponse;
    }

    public String jsonFormat(String json){
        List<Map<String,Object>> list = (List<Map<String, Object>>) JSON.parse(json);
        String str = "";
        if ((StringUtils.isNotNull(list))){
            for (int i = 0;i < list.size();i++){
                Map<String,Object> map = list.get(i);
                String key = String.valueOf(map.get("key"));
                String value = String.valueOf(map.get("value"));
                str += key + ":" + value;
                if (i != list.size() - 1){
                    str += ",";
                }
            }
        }
        return str;
    }

    public String jsonFormatValue(String json){
        List<Map<String,Object>> list = (List<Map<String, Object>>) JSON.parse(json);
        String str = "";
        if ((StringUtils.isNotNull(list))){
            for (int i = 0;i < list.size();i++){
                Map<String,Object> map = list.get(i);
                String value = String.valueOf(map.get("value"));
                str += value;
                if (i != list.size() - 1){
                    str += " ";
                }
            }
        }
        return str;
    }
}
