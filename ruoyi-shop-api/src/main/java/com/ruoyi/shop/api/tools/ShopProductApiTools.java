package com.ruoyi.shop.api.tools;

import com.alibaba.fastjson.JSON;
import com.ruoyi.common.constant.Constants;
import com.ruoyi.common.core.domain.model.LoginUser;
import com.ruoyi.common.core.domain.model.ShopMemberModel;
import com.ruoyi.common.core.page.TableDataInfo;
import com.ruoyi.common.enums.CommonIsStatus;
import com.ruoyi.common.utils.ServletUtils;
import com.ruoyi.shop.common.enums.*;
import com.ruoyi.shop.domain.*;
import com.ruoyi.shop.form.H5ProductQueryForm;
import com.ruoyi.shop.model.ShopCateProductDetailModel;
import com.ruoyi.shop.model.ShopProductAttributeAndValueModel;
import com.ruoyi.shop.model.ShopProductDetailModel;
import com.ruoyi.shop.model.api.request.body.GetDynamicQueryObjectRequestBody;
import com.ruoyi.shop.model.api.request.body.GetWarehouseProductRequestBody;
import com.ruoyi.shop.model.api.request.body.product.GetCateProductByHomeRequestBody;
import com.ruoyi.shop.model.api.request.body.product.GetHotKeywordRequestBody;
import com.ruoyi.shop.model.api.request.body.product.GetProductDetailRequestBody;
import com.ruoyi.shop.model.api.response.body.product.*;
import com.ruoyi.shop.model.common.DynamicSearchModel;
import com.ruoyi.shop.utils.CommonUtils;
import com.ruoyi.shop.utils.TaxUtil;
import org.apache.commons.lang3.StringUtils;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.stereotype.Component;

import javax.servlet.http.HttpServletRequest;
import java.util.ArrayList;
import java.util.List;

@Component
public class ShopProductApiTools extends ShopBaseTools {

    private final Logger logger = LoggerFactory.getLogger(this.getClass());

    /**
     * 搜索商品列表
     */
    public void handleGetSearchProduct(GetProductListResponseBody responseBody, GetWarehouseProductRequestBody requestBody, HttpServletRequest request) throws Exception {
        //1. 校验数据是否正确
        this.checkGetSearchProduct(requestBody);
        //2. 处理返回数据
        this.setGetProductListResponseBody(responseBody,requestBody);
    }

    public void checkGetSearchProduct(GetWarehouseProductRequestBody requestBody) {

    }

    public void setGetProductListResponseBody(GetProductListResponseBody responseBody, GetWarehouseProductRequestBody requestBody) throws Exception {
        // 1. 初始化查询条件FORM
        H5ProductQueryForm queryForm = this.initQueryForm(requestBody);

        // 2. 查询并设置 responseBody
        this.setResponseProductDetailList(responseBody, queryForm);

        // 3. 将查询商品添加到HotKeyword表中
        if (requestBody.getClickSearch() != null && requestBody.getClickSearch()) {
            shopHotKewordsService.handleHotKeywords(requestBody.getSearchValue());
        }
    }

    private H5ProductQueryForm initQueryForm(GetWarehouseProductRequestBody requestBody) {
        H5ProductQueryForm queryForm = new H5ProductQueryForm();
        if (requestBody.getWarehouseType() != null && requestBody.getWarehouseType().length > 0) {
            queryForm.setWarehouseTypeArray(requestBody.getWarehouseType());
        }
        if (requestBody.getBrandId() != null && requestBody.getBrandId().length > 0) {
            queryForm.setBrandIdArray(requestBody.getBrandId());
        }
        queryForm.setPageSize(requestBody.getPageSize());
        queryForm.setCurrentPage(requestBody.getCurrentPage());

        if (requestBody.getCategoryId() != null && requestBody.getCategoryId().length > 0) {
            queryForm.setCategoryIdArray(requestBody.getCategoryId());
        }

        if (requestBody.getSortBySalesDesc() != null) {
            queryForm.setSortBySalesDesc(requestBody.getSortBySalesDesc());
        }
        if (requestBody.getSortByPriceAsc() != null) {
            queryForm.setSortByPriceAsc(requestBody.getIsSortByPriceAsc());
        }
        if (requestBody.getSortByComprehensive() != null && requestBody.getSortByComprehensive()) {
            queryForm.setSortByComprehensive(requestBody.getSortByComprehensive());
        }
        if (requestBody.getSortByCreateTimeDesc() != null) {
            queryForm.setSortByCreateTimeDesc(requestBody.getSortByCreateTimeDesc());
        }

        if (StringUtils.isNotBlank(requestBody.getSearchValue())) {
//            String searchValue = StringUtils.replace(requestBody.getSearchValue(), " ", "");
            queryForm.setSearchValue(requestBody.getSearchValue());
        }

        if (StringUtils.isNotBlank(requestBody.getMinPrice()) && StringUtils.isNotBlank(requestBody.getMaxPrice())) {
            queryForm.setMaxPrice(requestBody.getMaxPrice());
            queryForm.setMinPrice(requestBody.getMinPrice());
        }

        DynamicSearchModel one = requestBody.getDynamicSearchModelOne();
        if (one != null && one.getProductAttributeId() != null
                && one.getDynamicSearchValueArray() != null
                && one.getDynamicSearchValueArray().length > 0) {
            queryForm.setNeedSearchOne(true);
            queryForm.setDynamicSearchValueArrayOne(CommonUtils.formatSearchValueArray(one.getDynamicSearchValueArray()));
            queryForm.setProductAttributeIdOne(one.getProductAttributeId());
        } else {
            queryForm.setNeedSearchOne(false);
        }

        DynamicSearchModel two = requestBody.getDynamicSearchModelTwo();
        if (two != null && two.getProductAttributeId() != null
                && two.getDynamicSearchValueArray() != null
                && two.getDynamicSearchValueArray().length > 0) {
            queryForm.setNeedSearchTwo(true);
            queryForm.setDynamicSearchValueArrayTwo(CommonUtils.formatSearchValueArray(two.getDynamicSearchValueArray()));
            queryForm.setProductAttributeIdTwo(two.getProductAttributeId());
        } else {
            queryForm.setNeedSearchTwo(false);
        }

        DynamicSearchModel three = requestBody.getDynamicSearchModelThree();
        if (three != null && three.getProductAttributeId() != null
                && three.getDynamicSearchValueArray() != null
                && three.getDynamicSearchValueArray().length > 0) {
            queryForm.setNeedSearchThree(true);
            queryForm.setDynamicSearchValueArrayThree(CommonUtils.formatSearchValueArray(three.getDynamicSearchValueArray()));
            queryForm.setProductAttributeIdThree(three.getProductAttributeId());
        } else {
            queryForm.setNeedSearchThree(false);
        }

//        if (requestBody.getOnlyShowAvailable() != null && requestBody.getOnlyShowAvailable() == true) {
//
//        }

        return queryForm;
    }

    private void setResponseProductDetailList(GetProductListResponseBody responseBody, H5ProductQueryForm queryForm) throws Exception {
        Integer franchiseeType = CommonUtils.getFranchiseeType(this.tokenService.getLoginUser(ServletUtils.getRequest()));

        List<GetProductModel> productH5List = new ArrayList<>();
        TableDataInfo tableDataInfo = this.shopProductDetailService.getShopProductDetailTableDataInfo(queryForm);
        List<ShopProductDetailModel> productList = (List<ShopProductDetailModel>) tableDataInfo.getRows();
        GetProductModel productH5;
        for (ShopProductDetailModel product : productList) {
            productH5 = new GetProductModel();
            productH5.setPic(product.getProductPic());
            productH5.setId(product.getProductId());
            productH5.setName(product.getProductName());
            productH5.setWarehouseType(product.getWarehouseType());
            productH5.setStockQuantity(product.getSaleStock() == null ? 0 : product.getSaleStock());
            productH5.setPrice(productTools.setShopPrice(product,franchiseeType));
            productH5.setIsCollection(product.getIsCollection() == null ? 1 : product.getIsCollection());
            productH5List.add(productH5);
        }
        responseBody.setProductModelList(productH5List);
        responseBody.setTotal(tableDataInfo.getTotal());
    }

    /**
     * 获取动态查询对象
     */
    public void handleGetDynamicQueryObject(GetDynamicQueryObjectResponseBody responseBody, GetDynamicQueryObjectRequestBody requestBody, HttpServletRequest request) {
        //1. 校验数据是否正确
//        this.checkGetDynamicQueryObject(requestBody);
        //2. 处理返回数据
        this.setGetDynamicQueryObjectResponseBody(responseBody,requestBody);
    }

//    public void checkGetDynamicQueryObject(GetDynamicQueryObjectRequestBody requestBody) {
//
//    }

    public void setGetDynamicQueryObjectResponseBody(GetDynamicQueryObjectResponseBody responseBody, GetDynamicQueryObjectRequestBody requestBody) {
        // 2. 查询并设置 responseBody
        List<ShopProductAttribute> modelList = this.initShopProductAttributeList(requestBody);
        if (modelList != null && modelList.size() > 0) {
            List<GetDynamicQueryObjectModel> h5ModelList = new ArrayList<>();
            GetDynamicQueryObjectModel h5Model;
            for (ShopProductAttribute o : modelList) {
                h5Model = new GetDynamicQueryObjectModel();
                h5Model.setProductAttributeCategoryId(o.getProductAttributeCategoryId());
                h5Model.setName(o.getName());
                if (StringUtils.isNotBlank(o.getSearchList())) {
                    h5Model.setSearchList(JSON.parseArray(o.getSearchList(), String.class));
                }
                h5ModelList.add(h5Model);
            }
            responseBody.setDynamicQueryObjectModelList(h5ModelList);
        }
    }

    private List<ShopProductAttribute> initShopProductAttributeList(GetDynamicQueryObjectRequestBody requestBody) {
        if (requestBody != null) {
            Long categoryId = requestBody.getCategoryId();
            String keywords = requestBody.getKeywords();
            if (categoryId != null) {
                return this.shopProductAttributeService.getListByCategoryId(categoryId);
            } else if (StringUtils.isNotBlank(keywords)) {
                List<ShopProductCategory> productCategoryList = this.shopProductCategoryService.geyListByKeywords(keywords);
                for (ShopProductCategory productCategory : productCategoryList) {
                    List<ShopProductAttribute> attributeList = this.shopProductAttributeService.getListByCategoryId(productCategory.getId());
                    if (attributeList != null && attributeList.size() > 0) {
                        return attributeList;
                    }
                }
            }
        }
        return null;
    }

    /**
     * 获取商品详情
     */
    public void handleGetProductDetail(GetProductDetailResponseBody responseBody, GetProductDetailRequestBody requestBody, HttpServletRequest request) throws Exception {
        //1. 校验数据是否正确
        this.checkGetProductDetail(requestBody);
        //2. 处理返回数据
        this.setGetProductDetailResponseBody(responseBody,requestBody,request);
    }

    public void checkGetProductDetail(GetProductDetailRequestBody requestBody) {

    }

    public void setGetProductDetailResponseBody(GetProductDetailResponseBody responseBody, GetProductDetailRequestBody requestBody,HttpServletRequest request) throws Exception {
        ShopMemberModel shopMemberModel = null;
        LoginUser loginUser = this.tokenService.getLoginUser(request);
        if (loginUser != null && loginUser.getShopMemberModel() != null) {
            shopMemberModel = loginUser.getShopMemberModel();
        }


        ShopProduct shopProduct = shopProductService.getById(requestBody.getId());
        //将实体类shopProduct转为responseBody
        shopProductToBody(shopProduct, responseBody,shopMemberModel,request);
        //返回商品仓库ID
        responseBody.setWarehouseType(requestBody.getWarehouseType());
        Long rateTemplateId = null;

        if (ProductType.SINGPRODUCT.getCode().equals(shopProduct.getProductType())) {
            ShopSuperWarehouse shopSuperWarehouse = shopProductService.getShopSuperWarehouse(shopProduct.getId(), requestBody.getWarehouseType());
            if (SpecTypeEnum.NOTNULL.getCode().equals(shopProduct.getSpecType())) {
                //返回商品规格
                responseBody.setGetProductDetailAttrModelList(getProductDetailAttrModelList(shopProductAttributeService.getShopProductAttributeAndValueList(shopProduct.getId(), requestBody.getWarehouseType())));
                //添加skulist
                getGetProductDetailSkuModelList(shopProduct, requestBody.getWarehouseType(), responseBody,shopMemberModel);
            }
            if (shopSuperWarehouse != null && shopSuperWarehouse.getPrice() != null) {
                if(shopMemberModel != null && shopMemberModel.getFranchiseeType() != -1){
                    responseBody.setPrice(productTools.setShopPrice(shopSuperWarehouse,shopMemberModel.getFranchiseeType()));
                    responseBody.setOriginalPrice(shopSuperWarehouse.getPrice());
                }else{
                    responseBody.setPrice(shopSuperWarehouse.getPrice());
                    responseBody.setOriginalPrice(shopSuperWarehouse.getOriginalPrice());
                }
                rateTemplateId = shopSuperWarehouse.getRateTemplateId();
                if (ProductPublishStatus.OFF_SALE.getCode().equals(shopSuperWarehouse.getStatus())) {
                    responseBody.setStatus(ProductPublishStatus.OFF_SALE.getCode());
                }
                if (shopSuperWarehouse.getSale() != null) {
                    responseBody.setSale(shopSuperWarehouse.getSale().intValue());
                }
            }
        } else {
            rateTemplateId = shopProduct.getRateTemplateId();
        }
        if (requestBody.getWarehouseType().equals(WarehouseTypeEnum.OVERSEAS.getCode())) {
            responseBody.setStock(erpInventoryService.overseasGetStock(shopProduct.getId(), requestBody.getWarehouseType()));
        } else {
            responseBody.setStock(erpInventoryService.getSaleStockByProductIdAndWarehouseType(shopProduct.getId(), requestBody.getWarehouseType()));
        }
        if (ProductPublishStatus.OFF_SALE.getCode().equals(shopProduct.getPublishStatus()) || DeleteStatus.Y.getCode().equals(shopProduct.getDeleteStatus())) {
            responseBody.setStatus(ProductPublishStatus.OFF_SALE.getCode());
        }
        //判断是否有关联商品，存在则添加
        List<ShopProduct> shopProductList = shopProductAssociationService.getProductByMainId(Long.parseLong(requestBody.getId()),requestBody.getWarehouseType());
        if(shopProductList.size() > 0){
            responseBody.setIsExistAssociation(CommonIsStatus.Y.getCode());
            List<GetProductSearchModel> getProductSearchModelList = new ArrayList<>();
            GetProductSearchModel getProductSearchModel;
            for(ShopProduct shopProduct1:shopProductList){
                ShopProductDetail shopProductDetail = shopProductDetailService.getByProductId(shopProduct1.getId(),requestBody.getWarehouseType());
                getProductSearchModel = new GetProductSearchModel();
                getProductSearchModel.setId(shopProduct1.getId());
                getProductSearchModel.setName(shopProduct1.getName());
                getProductSearchModel.setPic(shopProduct1.getPic());
                getProductSearchModel.setPrice(productTools.setShopPrice(shopProductDetail,shopMemberModel == null?-1:shopMemberModel.getFranchiseeType()));
                if (requestBody.getWarehouseType().equals(WarehouseTypeEnum.OVERSEAS.getCode())) {
                    getProductSearchModel.setStock(erpInventoryService.overseasGetStock(shopProduct1.getId(), requestBody.getWarehouseType()));
                } else {
                    getProductSearchModel.setStock(erpInventoryService.getSaleStockByProductIdAndWarehouseType(shopProduct1.getId(), requestBody.getWarehouseType()));
                }
                getProductSearchModel.setWarehouseType(requestBody.getWarehouseType());
                getProductSearchModelList.add(getProductSearchModel);
            }
            responseBody.setGetProductSearchModelList(getProductSearchModelList);
        }else{
            responseBody.setIsExistAssociation(CommonIsStatus.N.getCode());
        }
        //添加默认价格的预计税费
        TaxUtil.setShopRate(shopRateService.getByRateTemplateId(rateTemplateId));
        responseBody.setTax((TaxUtil.calcSellPrice(responseBody.getPrice(), WarehouseTypeEnum.convert(requestBody.getWarehouseType()))).subtract(responseBody.getPrice()));
    }

    public void shopProductToBody(ShopProduct shopProduct, GetProductDetailResponseBody responseBody,ShopMemberModel shopMemberModel,HttpServletRequest request) throws Exception {
        responseBody.setId(shopProduct.getId());
        boolean isMoblie = CommonUtils.JudgeIsMoblie();
        if(isMoblie){
            responseBody.setDetailHtml(shopProduct.getDetailMobileHtml());
        }else{
            responseBody.setDetailHtml(shopProduct.getDetailHtml());
        }
        responseBody.setName(shopProduct.getName());
        responseBody.setSubTitle(shopProduct.getSubTitle());
        responseBody.setSpecType(shopProduct.getSpecType());
        //多图
        if (StringUtils.isNotEmpty(shopProduct.getAlbumPics())) {
            responseBody.setPic(shopProduct.getPic() + "," + shopProduct.getAlbumPics());
        } else {
            responseBody.setPic(shopProduct.getPic());
        }
        responseBody.setStock(shopProduct.getStock());
        if(shopMemberModel != null  && shopMemberModel.getFranchiseeType() != -1){
            responseBody.setPrice(productTools.setShopPrice(shopProduct,shopMemberModel.getFranchiseeType()));
            responseBody.setOriginalPrice(shopProduct.getPrice());
            responseBody.setFranchiseeType(shopMemberModel.getFranchiseeType());
        }else{
            responseBody.setPrice(shopProduct.getPrice());
            responseBody.setOriginalPrice(shopProduct.getOriginalPrice());
        }
        //添加相关品牌信息
        if (shopProduct.getBrandId() != null) {
            ShopBrand shopBrand = shopBrandService.getById(shopProduct.getBrandId());
            if (shopBrand != null) {
                responseBody.setBrandId(shopBrand.getId());
                responseBody.setBrandName(shopBrand.getName());
                responseBody.setBrandPic(shopBrand.getLogo());
            }
        }
        //添加计量单位
        responseBody.setUnit(this.getUnitName(shopProduct.getErpUnitId()));

        //添加销量
        if (shopProduct.getSale() != null) {
            responseBody.setSale(shopProduct.getSale().intValue());
        }
    }

    //将ShopProductAttributeAndValueModel的集合对象转为GetProductDetailAttrModel的集合对象
    public List<GetProductDetailAttrModel> getProductDetailAttrModelList(List<ShopProductAttributeAndValueModel> modelList) {
        //GetProductDetailAttrModel的集合对象
        List<GetProductDetailAttrModel> getProductDetailAttrModelList = new ArrayList<>();
        GetProductDetailAttrModel getProductDetailAttrModel;
        List<GetProductDetailAttrValueModel> getProductDetailAttrValueModelList ;
        GetProductDetailAttrValueModel getProductDetailAttrValueModel ;
        //循环modelList将属性赋值给getProductDetailAttrModelList
        for (ShopProductAttributeAndValueModel model : modelList) {
            getProductDetailAttrModel = new GetProductDetailAttrModel();
            getProductDetailAttrModel.setName(model.getName());
            getProductDetailAttrModel.setProductAttributeId(model.getId());
            getProductDetailAttrValueModelList = new ArrayList<>();
            for (ShopProductAttributeValue shopProductAttributeValue : model.getShopProductAttributeValueList()) {
                getProductDetailAttrValueModel = new GetProductDetailAttrValueModel();
                getProductDetailAttrValueModel.setProductAttributeValueId(shopProductAttributeValue.getId());
                getProductDetailAttrValueModel.setValue(shopProductAttributeValue.getValue());
                getProductDetailAttrValueModelList.add(getProductDetailAttrValueModel);
            }
            getProductDetailAttrModel.setGetProductDetailAttrValueModelList(getProductDetailAttrValueModelList);
            getProductDetailAttrModelList.add(getProductDetailAttrModel);
        }
        return getProductDetailAttrModelList;
    }

    //
    public void getGetProductDetailSkuModelList(ShopProduct shopProduct, Integer warehouseType, GetProductDetailResponseBody responseBody, ShopMemberModel shopMemberModel) throws Exception {
        //判断如果是套装则返回
        if (ProductType.COMBINPRODUCT.getCode().equals(shopProduct.getProductType())) {
            return;
        }
        List<GetProductDetailSkuModel> getProductDetailSkuModelList = new ArrayList<>();
        GetProductDetailSkuModel getProductDetailSkuModel;
        //获取该商品的所有sku
        List<ShopSkuStock> shopSkuStockList = shopSkuStockService.getListByProductId(shopProduct.getId(), warehouseType);
        //设置默认价格
        if (SpecTypeEnum.NOTNULL.getCode().equals(shopProduct.getSpecType())) {
            responseBody.setPrice(shopSkuStockService.getShowPriceByProductId(shopProduct.getId(), warehouseType,shopMemberModel == null?-1:shopMemberModel.getFranchiseeType()));
            responseBody.setOriginalPrice(shopSkuStockService.setOriginalPrice(shopProduct.getId(), warehouseType,shopMemberModel == null?-1:shopMemberModel.getFranchiseeType()));
        }
        long totalStock = 0L;
        for (ShopSkuStock shopSkuStock : shopSkuStockList) {
            totalStock = totalStock + shopSkuStock.getStock();
            getProductDetailSkuModel = new GetProductDetailSkuModel();
            //通过判断是几级分销商获取相应的商品价格
            if(shopMemberModel!=null){
                getProductDetailSkuModel.setPrice(productTools.setShopPrice(shopSkuStock,shopMemberModel.getFranchiseeType()));
            }else{
                getProductDetailSkuModel.setPrice(shopSkuStock.getPrice());
            }
            getProductDetailSkuModel.setSkuId(shopSkuStock.getId());
            getProductDetailSkuModel.setStockNum(shopSkuStock.getStock());
            getProductDetailSkuModel.setSpdata(shopSkuStock.getSpData());
            if (StringUtils.isNotEmpty(shopSkuStock.getPic())) {
                getProductDetailSkuModel.setPic(shopSkuStock.getPic());
            } else {
                getProductDetailSkuModel.setPic(shopProduct.getPic());
            }
            getProductDetailSkuModelList.add(getProductDetailSkuModel);
        }
        responseBody.setGetProductDetailSkuModelList(getProductDetailSkuModelList);
        responseBody.setStock(totalStock);
    }

    /**
     * 加入购物车
     */
//    @Transactional(rollbackFor = Exception.class)
//    public void handleAddCartItem(AddCartItemResponseBody responseBody, AddCartItemRequestBody requestBody, HttpServletRequest request) {
//        try {
//            // 1. 检查用户是否登录
//            super.getLoginUser(request);
//            //2. 校验数据是否正确
//            this.checkAddCartItem(requestBody);
//            //3. 处理返回数据
//            this.setAddCartItemResponseBody(responseBody,requestBody);
//        }catch (ApiException e){
//            throw new ApiException(e.getCode(),e.getMessage());
//        }catch (Exception e){
//            logger.error(ExceptionUtils.getStackTrace(e));
//            throw new RuntimeException("回滚事务");
//        }
//
//    }

//    public void checkAddCartItem(AddCartItemRequestBody requestBody) {
//
//    }
//
//    public void setAddCartItemResponseBody(AddCartItemResponseBody responseBody, AddCartItemRequestBody requestBody) throws Exception {
//        //3.判断购物车中是否已存在该商品
//        ShopCartItem shopCartItem = shopCartItemService.getOneByMemberId(requestBody.getProductId(),
//                requestBody.getSkuId(),
//                requestBody.getWarehouseType(),
//                shopMemberModel.getId(),
//                requestBody.getActivityType(),
//                requestBody.getActivityId());
//        if (shopCartItem != null) {
//            shopCartItemService.updateQuantityById(shopCartItem.getId(), shopCartItem.getQuantity() + requestBody.getQuantity());
//            return;
//        }
//        //暂时不用
////            int count = shopCartItemService.count(new LambdaQueryWrapper<ShopCartItem>().eq(ShopCartItem::getMemberId, shopMemberModel.getId()));
////            int maxCount = Integer.parseInt(sysConfigService.getConfigValueByConfigKey(OrderSettingEnums.SHOPPING.getCode()));
////            if (count + 1 > maxCount) {
////                apiResponse.setHead(Head.buildSuccessResponseHead(apiRequest.getHead().getRequestId(), "购物车数量已达上限"));
////                apiResponse.setBody(responseBody);
////                return apiResponse;
////            }
//        //3.保存购物车信息
//        boolean re = shopCartItemService.saveCartItemBySkuId(requestBody.getSkuId(),
//                requestBody.getProductId(),
//                requestBody.getWarehouseType(),
//                shopMemberModel.getId(),
//                requestBody.getQuantity(),
//                requestBody.getActivityType(),
//                requestBody.getActivityId(),
//                shopMemberModel.getFranchiseeType());
//        if (!re) {
//            throw new ApiException(ApiErrorCode.CODE_02.getCode(),"保存购物车失败");
//        }
//    }

    /*
     * 再来一单将商品添加进购物车
     */
//    @Transactional(rollbackFor = Exception.class)
//    public void handleAddCartItemByOrder(AddCartItemByOrderResponseBody responseBody, AddCartItemByOrderRequestBody requestBody, HttpServletRequest request) throws Exception {
//        try {
//            // 1. 检查用户是否登录
//            super.getLoginUser(request);
//            //2. 校验数据是否正确
//            this.checkAddCartItemByOrder(requestBody);
//            //3. 处理返回数据
//            this.setAddCartItemByOrderResponseBody(responseBody,requestBody);
//        }catch (ApiException e){
//            throw new ApiException(e.getCode(),e.getMessage());
//        }catch (Exception e){
//            logger.error(ExceptionUtils.getStackTrace(e));
//            throw new RuntimeException("回滚事务");
//        }
//
//    }

//    public void checkAddCartItemByOrder(AddCartItemByOrderRequestBody requestBody) {
//        if(requestBody.getOrderId() == null){
//            throw new ApiException(ApiErrorCode.CODE_02.getCode(),"订单ID不能为空");
//        }
//    }

//    public void setAddCartItemByOrderResponseBody(AddCartItemByOrderResponseBody responseBody, AddCartItemByOrderRequestBody requestBody) throws Exception {
//        ShopOrder shopOrder = this.shopOrderService.getById(requestBody.getOrderId());
//        if(shopOrder == null){
//            throw new ApiException(ApiErrorCode.CODE_02.getCode(),"找不到相应的订单");
//        }
//        List<ShopOrderItem> shopOrderItemList = shopOrderItemService.getOrderItemListByOrderId(shopOrder.getId());
//        ShopCartItem shopCartItem ;
//        ShopProductDetail shopProductDetail ;
//        Long activityProductId = null;
//        Long activityProductSkuId = null;
//        List<Long> cartItemIds = new ArrayList<>();
//        for(ShopOrderItem shopOrderItem:shopOrderItemList){
//            boolean status = true;
//            if(ActivityType.ACTIVITY.getCode().equals(shopOrderItem.getActivityType())){
//                ShopActivity shopActivity = shopActivityService.getByAcProductId(shopOrderItem.getActivityProductId());
//                status = ShopActivityStatusEnums.IN_PROGRESS.getCode().equals(shopActivity.getStatus());
//                activityProductId = shopOrderItem.getActivityProductId();
//                activityProductSkuId = shopActivitySkuService.getByAcProductId(activityProductId,null,shopOrderItem.getProductSkuId()).getId();
//
//            }else if(ActivityType.SECKILL.getCode().equals(shopOrderItem.getActivityType())){
//                ShopSecondkillActivityTime shopSecondkillActivityTime = shopSecondkillActivityTimeService.getByAcProductId(shopOrderItem.getSeckillProductId());
//                status = SecondkillActivityTimeStatusEnums.IN_PROGRESS.getCode().equals(shopSecondkillActivityTime.getStatus());
//                activityProductId = shopOrderItem.getSeckillProductId();
//                activityProductSkuId = shopSeckillActivityTimeSkuService.getByAcProductId(activityProductId,null,shopOrderItem.getProductSkuId()).getId();
//            }
//            if(!status){
//                throw new ApiException(ApiErrorCode.CODE_02.getCode(),shopOrderItem.getProductName() + "商品已下架");
//            }
//            shopProductDetail = shopProductDetailService.getByProductId(shopOrderItem.getProductId(),shopOrderItem.getWarehouseType());
//            if(!ProductPublishStatus.ON_SALE.getCode().equals(shopProductDetail.getStatus())){
//                throw new ApiException(ApiErrorCode.CODE_02.getCode(),shopOrderItem.getProductName() + "商品已下架");
//            }
//            if(!DeleteStatus.N.getCode().equals(shopProductDetail.getDeleteStatus())){
//                throw new ApiException(ApiErrorCode.CODE_02.getCode(),shopOrderItem.getProductName() + "商品已下架");
//            }
//            shopCartItem = shopCartItemService.getOneByMemberId(shopOrderItem.getProductId(),
//                    activityProductSkuId,
//                    shopOrderItem.getWarehouseType(),
//                    shopMemberModel.getId(),
//                    shopOrderItem.getActivityType(),
//                    activityProductId);
//            if (shopCartItem != null) {
//                shopCartItem.setQuantity(shopOrderItem.getProductQuantity());
//                cartItemIds.add(shopCartItem.getId());
//                continue;
//            }
//            shopCartItem = shopCartItemService.getShopCartItemBuyNow(activityProductSkuId,
//                    shopOrderItem.getProductId(),
//                    shopOrderItem.getWarehouseType(),
//                    shopMemberModel.getId(),
//                    shopOrderItem.getProductQuantity(),
//                    shopOrderItem.getActivityType(),
//                    activityProductId,
//                    shopMemberModel.getFranchiseeType());
//            shopCartItemService.save(shopCartItem);
//            cartItemIds.add(shopCartItem.getId());
//        }
//        responseBody.setCartItemIds(cartItemIds);
//    }

    /**
     * 通过关键字搜索商品
     */
    public void handleGetHotKeyword(GetHotKeywordResponseBody responseBody, GetHotKeywordRequestBody requestBody, HttpServletRequest request){
        //1. 校验数据是否正确
        this.checkGetHotKeyword(requestBody);
        //2. 处理返回数据
        this.setGetHotKeywordResponseBody(responseBody,requestBody,request);
    }

    public void checkGetHotKeyword(GetHotKeywordRequestBody requestBody) {

    }

    public void setGetHotKeywordResponseBody(GetHotKeywordResponseBody responseBody, GetHotKeywordRequestBody requestBody, HttpServletRequest request) {
        //2.获取关键字
        responseBody.setKeywords(shopHotKewordsService.getKeywords(20, "total_num"));
        LoginUser loginUser = this.tokenService.getLoginUser(request);
        if (loginUser != null && loginUser.getShopMemberModel() != null) {
            responseBody.setMemberId(loginUser.getShopMemberModel().getId());
        }
    }

    /**
     * 获取首页显示的两个分类
     */
    public void handleGetCateProductByHome(GetCateProductByHomeResponseBody responseBody, GetCateProductByHomeRequestBody requestBody, HttpServletRequest request) throws Exception {
        //1. 校验数据是否正确
        this.checkGetCateProductByHome(requestBody);
        //2. 处理返回数据
        this.setGetCateProductByHomeResponseBody(responseBody,requestBody,request);
    }

    public void checkGetCateProductByHome(GetCateProductByHomeRequestBody requestBody) {

    }

    public void setGetCateProductByHomeResponseBody(GetCateProductByHomeResponseBody responseBody, GetCateProductByHomeRequestBody requestBody, HttpServletRequest request) throws Exception {
        ShopMemberModel shopMemberModel = null;
        LoginUser loginUser = this.tokenService.getLoginUser(request);
        if (loginUser != null && loginUser.getShopMemberModel() != null) {
            shopMemberModel = loginUser.getShopMemberModel();
        }

        Integer[] warehouseTypes ;
        if(this.shopType.equals(Constants.SHOP_TYPE_DOMESTIC)){
            warehouseTypes = new Integer[]{WarehouseTypeEnum.BONDED.getCode(),WarehouseTypeEnum.DOMESTIC.getCode()};
        }else{
            warehouseTypes = new Integer[]{WarehouseTypeEnum.OVERSEAS.getCode()};
        }
        List<ShopCateProductDetailModel> shopCateProductDetailModelList = shopProductDetailService.getCateProductList(warehouseTypes,2,6);
        List<GetCateProductByHomeModel> getCateProductByHomeModelList = new ArrayList<>();
        GetCateProductByHomeModel getCateProductByHomeModel ;
        for(ShopCateProductDetailModel shopCateProductDetailModel:shopCateProductDetailModelList){
            getCateProductByHomeModel = new GetCateProductByHomeModel();
            getCateProductByHomeModel.setId(shopCateProductDetailModel.getId());
            getCateProductByHomeModel.setIcon(shopCateProductDetailModel.getIcon());
            getCateProductByHomeModel.setPcIcon(shopCateProductDetailModel.getPcIcon());
            getCateProductByHomeModel.setName(shopCateProductDetailModel.getCateName());
            List<GetProductModel> productModelList = new ArrayList<>();
            for(ShopProductDetailModel shopProductDetailModel:shopCateProductDetailModel.getShopProductDetailModelList()){
                GetProductModel model = new GetProductModel();
                model.setId(shopProductDetailModel.getProductId());
                model.setIsCollection(shopProductDetailModel.getIsCollection() == null ? 1 : shopProductDetailModel.getIsCollection());
                model.setName(shopProductDetailModel.getProductName());
                model.setPic(shopProductDetailModel.getProductPic());
                model.setStockQuantity(shopProductDetailModel.getSaleStock() == null ? 0 : shopProductDetailModel.getSaleStock());
                model.setWarehouseType(shopProductDetailModel.getWarehouseType());
                model.setOriginalPrice(shopProductDetailModel.getOriginalPrice());
                if(shopMemberModel != null){
                    model.setPrice(productTools.setShopPrice(shopProductDetailModel,shopMemberModel.getFranchiseeType()));
                }else{
                    model.setPrice(shopProductDetailModel.getPrice());
                }
                productModelList.add(model);
            }
            getCateProductByHomeModel.setProductModelList(productModelList);
            getCateProductByHomeModelList.add(getCateProductByHomeModel);
        }
        responseBody.setGetCateProductByHomeModelList(getCateProductByHomeModelList);
    }

}
