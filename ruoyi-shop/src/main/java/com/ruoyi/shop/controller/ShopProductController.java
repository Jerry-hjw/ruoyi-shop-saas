package com.ruoyi.shop.controller;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.ruoyi.common.core.controller.BaseController;
import com.ruoyi.common.core.domain.AjaxResult;
import com.ruoyi.common.core.page.TableDataInfo;
import com.ruoyi.common.utils.StringUtils;
import com.ruoyi.common.utils.poi.ExcelUtil;
import com.ruoyi.model.domain.ErpInventory;
import com.ruoyi.erp.service.IErpInventoryService;
import com.ruoyi.erp.service.IErpPurchaseOrderService;
import com.ruoyi.erp.service.IErpStockInDetailService;
import com.ruoyi.shop.common.enums.ProductType;
import com.ruoyi.shop.common.enums.WarehouseTypeEnum;
import com.ruoyi.shop.domain.ShopProduct;
import com.ruoyi.shop.form.ShopProductForm;
import com.ruoyi.shop.form.SupplierCompareForm;
import com.ruoyi.shop.model.*;
import com.ruoyi.shop.service.IShopProductCategoryService;
import com.ruoyi.shop.service.IShopProductService;
import lombok.RequiredArgsConstructor;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;

import java.util.List;

/**
 * 商品信息Controller
 *
 * @author ruoyi
 * @date 2020-12-21
 */
@RequiredArgsConstructor(onConstructor_ = @Autowired)
@RestController
@RequestMapping("/shop/product" )
public class ShopProductController extends BaseController {

    private final IShopProductService iShopProductService;

    private final IErpInventoryService erpInventoryService;

    private final IErpStockInDetailService erpStockInDetailService;

    private final IShopProductCategoryService shopProductCategoryService;

//    private final ShopProductMapper shopProductMapper;

    private final IErpPurchaseOrderService erpPurchaseOrderService;


    @RequestMapping(value = "/create", method = RequestMethod.POST)
    @ResponseBody
    public AjaxResult create(@RequestBody ShopProductModel model) {
        int count = iShopProductService.create(model, ProductType.SINGPRODUCT.getCode());
        if (count > 0) {
            return AjaxResult.success(count);
        }else if(count == -1){
            return AjaxResult.error("生成商品货号重复，请更改修改商品信息后重试");
        } else {
            return AjaxResult.error();
        }
    }

    @RequestMapping(value = "/updateInfo/{id}", method = RequestMethod.GET)
    @ResponseBody
    public AjaxResult getUpdateInfo(@PathVariable Long id) {
        ShopProductResult productResult = iShopProductService.getUpdateInfo(id,ProductType.SINGPRODUCT.getCode());
        return AjaxResult.success(productResult);
    }

    @RequestMapping(value = "/update/{id}", method = RequestMethod.POST)
    @ResponseBody
    public AjaxResult update(@PathVariable Long id, @RequestBody ShopProductModel model) {
        int count = iShopProductService.updateOne(id, model,ProductType.SINGPRODUCT.getCode());
        if (count > 0) {
            return AjaxResult.success(count);
        } else {
            return AjaxResult.error();
        }
    }

    /**
     * 查询商品信息列表
     */
    @PreAuthorize("@ss.hasPermi('shop:product:list')")
    @GetMapping("/list")
    public TableDataInfo list(ShopProduct shopProduct)
    {
        startPage();
        LambdaQueryWrapper<ShopProduct> lqw = new LambdaQueryWrapper<>();
        lqw.eq(ShopProduct::getDeleteStatus,0);
        if (StringUtils.isNotBlank(shopProduct.getName())){
            lqw.like(ShopProduct::getName ,shopProduct.getName());
        }
        if (StringUtils.isNotBlank(shopProduct.getPic())){
            lqw.like(ShopProduct::getPic ,shopProduct.getPic());
        }
        if (StringUtils.isNotBlank(shopProduct.getProductSn())){
            lqw.like(ShopProduct::getProductSn ,shopProduct.getProductSn());
        }
        if (shopProduct.getDeleteStatus() != null){
            lqw.like(ShopProduct::getDeleteStatus ,shopProduct.getDeleteStatus());
        }
        if (shopProduct.getPublishStatus() != null){
            lqw.like(ShopProduct::getPublishStatus ,shopProduct.getPublishStatus());
        }
        if (shopProduct.getNewStatus() != null){
            lqw.like(ShopProduct::getNewStatus ,shopProduct.getNewStatus());
        }
        if (shopProduct.getRecommandStatus() != null){
            lqw.like(ShopProduct::getRecommandStatus ,shopProduct.getRecommandStatus());
        }
        if (shopProduct.getVerifyStatus() != null){
            lqw.like(ShopProduct::getVerifyStatus ,shopProduct.getVerifyStatus());
        }
        if (shopProduct.getSort() != null){
            lqw.like(ShopProduct::getSort ,shopProduct.getSort());
        }
        if (shopProduct.getSale() != null){
            lqw.like(ShopProduct::getSale ,shopProduct.getSale());
        }
        if (shopProduct.getPrice() != null){
            lqw.like(ShopProduct::getPrice ,shopProduct.getPrice());
        }
        if (shopProduct.getPromotionPrice() != null){
            lqw.like(ShopProduct::getPromotionPrice ,shopProduct.getPromotionPrice());
        }
        if (shopProduct.getGiftGrowth() != null){
            lqw.like(ShopProduct::getGiftGrowth ,shopProduct.getGiftGrowth());
        }
        if (shopProduct.getGiftPoint() != null){
            lqw.like(ShopProduct::getGiftPoint ,shopProduct.getGiftPoint());
        }
        if (shopProduct.getUsePointLimit() != null){
            lqw.like(ShopProduct::getUsePointLimit ,shopProduct.getUsePointLimit());
        }
        if (StringUtils.isNotBlank(shopProduct.getSubTitle())){
            lqw.like(ShopProduct::getSubTitle ,shopProduct.getSubTitle());
        }
        if (StringUtils.isNotBlank(shopProduct.getDescription())){
            lqw.like(ShopProduct::getDescription ,shopProduct.getDescription());
        }
        if (shopProduct.getOriginalPrice() != null){
            lqw.like(ShopProduct::getOriginalPrice ,shopProduct.getOriginalPrice());
        }
        if (shopProduct.getStock() != null){
            lqw.like(ShopProduct::getStock ,shopProduct.getStock());
        }
        if (shopProduct.getLowStock() != null){
            lqw.like(ShopProduct::getLowStock ,shopProduct.getLowStock());
        }
        if (StringUtils.isNotBlank(shopProduct.getUnit())){
            lqw.like(ShopProduct::getUnit ,shopProduct.getUnit());
        }
        if (shopProduct.getWeight() != null){
            lqw.like(ShopProduct::getWeight ,shopProduct.getWeight());
        }
        if (shopProduct.getPreviewStatus() != null){
            lqw.like(ShopProduct::getPreviewStatus ,shopProduct.getPreviewStatus());
        }
        if (StringUtils.isNotBlank(shopProduct.getServiceIds())){
            lqw.like(ShopProduct::getServiceIds ,shopProduct.getServiceIds());
        }
        if (StringUtils.isNotBlank(shopProduct.getKeywords())){
            lqw.like(ShopProduct::getKeywords ,shopProduct.getKeywords());
        }
        if (StringUtils.isNotBlank(shopProduct.getNote())){
            lqw.like(ShopProduct::getNote ,shopProduct.getNote());
        }
        if (StringUtils.isNotBlank(shopProduct.getAlbumPics())){
            lqw.like(ShopProduct::getAlbumPics ,shopProduct.getAlbumPics());
        }
        if (StringUtils.isNotBlank(shopProduct.getDetailTitle())){
            lqw.like(ShopProduct::getDetailTitle ,shopProduct.getDetailTitle());
        }
        if (StringUtils.isNotBlank(shopProduct.getDetailDesc())){
            lqw.like(ShopProduct::getDetailDesc ,shopProduct.getDetailDesc());
        }
        if (StringUtils.isNotBlank(shopProduct.getDetailHtml())){
            lqw.like(ShopProduct::getDetailHtml ,shopProduct.getDetailHtml());
        }
        if (StringUtils.isNotBlank(shopProduct.getDetailMobileHtml())){
            lqw.like(ShopProduct::getDetailMobileHtml ,shopProduct.getDetailMobileHtml());
        }
        if (shopProduct.getPromotionStartTime() != null){
            lqw.like(ShopProduct::getPromotionStartTime ,shopProduct.getPromotionStartTime());
        }
        if (shopProduct.getPromotionEndTime() != null){
            lqw.like(ShopProduct::getPromotionEndTime ,shopProduct.getPromotionEndTime());
        }
        if (shopProduct.getPromotionPerLimit() != null){
            lqw.like(ShopProduct::getPromotionPerLimit ,shopProduct.getPromotionPerLimit());
        }
        if (shopProduct.getPromotionType() != null){
            lqw.like(ShopProduct::getPromotionType ,shopProduct.getPromotionType());
        }
        if (StringUtils.isNotBlank(shopProduct.getBrandName())){
            lqw.like(ShopProduct::getBrandName ,shopProduct.getBrandName());
        }
        if (StringUtils.isNotBlank(shopProduct.getProductCategoryName())){
            lqw.like(ShopProduct::getProductCategoryName ,shopProduct.getProductCategoryName());
        }
        lqw.orderByDesc(ShopProduct::getCreateTime);
        List<ShopProduct> list = iShopProductService.list(lqw);
        return getDataTable(list);
    }

    @RequestMapping(value = "/search", method = RequestMethod.GET)
    @ResponseBody
    public TableDataInfo search(ShopProductQueryParam productQueryParam) {
        startPage();
        List<ShopProductSearchModel> productList = iShopProductService.search(productQueryParam);
        return getDataTable(productList);
    }

    /**
     * 根据貨號或名稱搜索
     * @param keyword 关键字
     * @return
     */
    @RequestMapping(value = "/simpleList", method = RequestMethod.GET)
    @ResponseBody
    public AjaxResult getList(String keyword) {
        LambdaQueryWrapper<ShopProduct> lqw = new LambdaQueryWrapper<>();
        lqw.like(ShopProduct::getName, keyword);
        lqw.or();
        lqw.like(ShopProduct::getProductSn, keyword);
        return AjaxResult.success(this.iShopProductService.list(lqw));
    }

//    @ApiOperation("批量修改审核状态")
//    @RequestMapping(value = "/update/verifyStatus", method = RequestMethod.POST)
//    @ResponseBody
//    public CommonResult updateVerifyStatus(@RequestParam("ids") List<Long> ids,
//                                           @RequestParam("verifyStatus") Integer verifyStatus,
//                                           @RequestParam("detail") String detail) {
//        int count = productService.updateVerifyStatus(ids, verifyStatus, detail);
//        if (count > 0) {
//            return CommonResult.success(count);
//        } else {
//            return CommonResult.failed();
//        }
//    }

    @RequestMapping(value = "/update/deleteStatus", method = RequestMethod.POST)
    @ResponseBody
    public AjaxResult updateDeleteStatus(@RequestParam("ids") List<Long> ids,
                                           @RequestParam("deleteStatus") Integer deleteStatus) {

        if(erpPurchaseOrderService.checkProductExist(ids.get(0)) > 0){
            return AjaxResult.error("该商品已关联了采购单，不可删除");
        }
        int count = erpInventoryService.count(new LambdaQueryWrapper<ErpInventory>().eq(ErpInventory::getProductId,ids.get(0)));
        if(count > 0){
            return AjaxResult.error("该商品已进仓，不可删除");
        }
        int stockInExists = erpStockInDetailService.checkProductExistInStockIn(ids.get(0));
		if (stockInExists > 0) {
            return AjaxResult.error("该商品已关联了进仓单，不可删除");
        }

        boolean r = iShopProductService.updateDeleteStatus(ids, deleteStatus);
        if (r) {
            return AjaxResult.success(ids.size());
        } else {
            return AjaxResult.error();
        }
    }

    /**
     * 该接口暂时未被调用
     * @param ids
     * @param publishStatus
     * @return
     */
    @RequestMapping(value = "/update/publishStatus", method = RequestMethod.POST)
    @ResponseBody
    public AjaxResult updatePublishStatus(@RequestParam("ids") List<Long> ids,
                                         @RequestParam("publishStatus") Integer publishStatus) {
        boolean r = iShopProductService.updatePublishStatus(ids, publishStatus);
        if (r) {
            return AjaxResult.success(ids.size());
        } else {
            return AjaxResult.error();
        }
    }

    @RequestMapping(value = "/update/newStatus", method = RequestMethod.POST)
    @ResponseBody
    public AjaxResult updateNewStatus(@RequestParam("ids") List<Long> ids,
                                          @RequestParam("newStatus") Integer newStatus) {
        boolean r = iShopProductService.updateNewStatus(ids, newStatus);
        if (r) {
            return AjaxResult.success(ids.size());
        } else {
            return AjaxResult.error();
        }
    }

    @RequestMapping(value = "/update/recommendStatus", method = RequestMethod.POST)
    @ResponseBody
    public AjaxResult updateRecommendStatus(@RequestParam("ids") List<Long> ids,
                                      @RequestParam("recommendStatus") Integer recommendStatus) {
        boolean r = iShopProductService.updateRecommendStatus(ids, recommendStatus);
        if (r) {
            return AjaxResult.success(ids.size());
        } else {
            return AjaxResult.error();
        }
    }

    @RequestMapping(value = "/getWarehouseTypeList", method = RequestMethod.GET)
    @ResponseBody
    public AjaxResult getWarehouseTypeList() {
        return AjaxResult.success(WarehouseTypeEnum.warehouseTypeEnums());
    }

    /**
     * 查询商品庫存警戒列表
     */
    @GetMapping("/inventory/warn")
    public TableDataInfo productStockWarnList(ShopProductInventoryWarnModel queryParams) {
        startPage();
        List<ShopProductInventoryWarnModel> list = this.iShopProductService.getProductInventoryWarnList(queryParams);
        return getDataTable(list);
    }

    @RequestMapping(value = "/exportProduct",method = RequestMethod.GET)
    public AjaxResult export(ShopProductQueryParam productQueryParam) {
        productQueryParam.setPageNum(null);
        productQueryParam.setPageSize(null);
        List<ProductExportModel> productExportModels = iShopProductService.getExProductModel(productQueryParam);
        ExcelUtil<ProductExportModel> util = new ExcelUtil<>(ProductExportModel. class);
        return util.exportExcel(productExportModels, "product" );
    }

    @RequestMapping(value = "/update/rebuildProductCode", method = RequestMethod.POST)
    @ResponseBody
    public AjaxResult updateProductCode(@RequestParam("id") Long id) {
        return this.iShopProductService.rebuildProductCode(id);
    }

    @RequestMapping(value = "/getProductAlcoholStatus", method = RequestMethod.GET)
    @ResponseBody
    public String getProductAlcoholStatus(@RequestParam("id") Long id) {
        ShopProduct shopProduct = this.iShopProductService.getById(id);
        return this.shopProductCategoryService.getById(shopProduct.getProductCategoryId()).getAlcoholStatus();
    }

    /**
     * 【按仓库】查询商品信息列表
     */
    @GetMapping("/warehouse/list")
    public TableDataInfo warehouseList(ShopProductForm queryForm) {
       // return this.iShopProductService.getProductListByWarehouseTypeAndForm(queryForm);
        return this.iShopProductService.getProductListByWarehouseTypeAndFormNew(queryForm);
    }

    /**
     * 【按仓库】查询商品信息列表
     */
    @GetMapping("/warehouse/productDetail")
    public AjaxResult getWarehouseList(ShopProductForm queryForm) {
        // return this.iShopProductService.getProductListByWarehouseTypeAndForm(queryForm);
        return AjaxResult.success(iShopProductService.getCombinProductList(queryForm));
    }
    /**
     * 供应商价格对比查询商品信息列表
     */
    @GetMapping("/supplier/list")
    public TableDataInfo getSupplierCompareProductList(ShopProductForm queryForm) {
        return this.iShopProductService.getSupplierCompareProductList(queryForm);
    }

    /**
     * 供应商价格对比查询商品信息
     */
    @GetMapping("/supplier/productDetail")
    public AjaxResult getSupplierCompareProductDetail(SupplierCompareForm queryForm) {
        return AjaxResult.success(iShopProductService.getSupplierCompareProductDetail(queryForm));
    }
}
