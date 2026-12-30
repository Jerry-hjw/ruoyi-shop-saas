package com.ruoyi.shop.controller;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.ruoyi.common.annotation.Log;
import com.ruoyi.common.core.controller.BaseController;
import com.ruoyi.common.core.domain.AjaxResult;
import com.ruoyi.common.core.page.TableDataInfo;
import com.ruoyi.common.enums.BusinessType;
import com.ruoyi.common.enums.DeleteStatus;
import com.ruoyi.common.utils.StringUtils;
import com.ruoyi.common.utils.poi.ExcelUtil;
import com.ruoyi.shop.common.enums.SpecTypeEnum;
import com.ruoyi.shop.domain.ShopProduct;
import com.ruoyi.shop.domain.ShopProductAssociation;
import com.ruoyi.shop.form.ShopProductAssociationForm;
import com.ruoyi.shop.service.IShopProductAssociationService;
import com.ruoyi.shop.service.IShopProductService;
import lombok.RequiredArgsConstructor;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;

import java.util.Arrays;
import java.util.List;

/**
 * 商品与商品关联表Controller
 *
 * @author ruoyi
 * @date 2022-02-10
 */
@RequiredArgsConstructor(onConstructor_ = @Autowired)
@RestController
@RequestMapping("/shop/productAssociation" )
public class ShopProductAssociationController extends BaseController {

    private final IShopProductAssociationService iShopProductAssociationService;

    private final IShopProductService shopProductService;

    /**
     * 查询商品与商品关联表列表
     */
    @PreAuthorize("@ss.hasPermi('shop:productAssociation:list')")
    @GetMapping("/list")
    public TableDataInfo list(ShopProductAssociation shopProductAssociation)
    {
        startPage();
        LambdaQueryWrapper<ShopProductAssociation> lqw = new LambdaQueryWrapper<>();
        List<ShopProductAssociation> list = iShopProductAssociationService.list(lqw);
        return getDataTable(list);
    }

    /**
     * 导出商品与商品关联表列表
     */
    @PreAuthorize("@ss.hasPermi('shop:productAssociation:export')" )
    @GetMapping("/export" )
    public AjaxResult export(ShopProductAssociation shopProductAssociation) {
        LambdaQueryWrapper<ShopProductAssociation> lqw = new LambdaQueryWrapper<>(shopProductAssociation);
        List<ShopProductAssociation> list = iShopProductAssociationService.list(lqw);
        ExcelUtil<ShopProductAssociation> util = new ExcelUtil<>(ShopProductAssociation.class);
        return util.exportExcel(list, "productAssociation" );
    }

    /**
     * 获取商品与商品关联表详细信息
     */
    @PreAuthorize("@ss.hasPermi('shop:productAssociation:query')" )
    @GetMapping(value = "/{productId}" )
    public AjaxResult getInfo(@PathVariable("productId" ) Long productId) {
        return AjaxResult.success(iShopProductAssociationService.getById(productId));
    }

    /**
     * 新增商品与商品关联表
     */
    @PreAuthorize("@ss.hasPermi('shop:productAssociation:add')" )
    @PostMapping
    public AjaxResult add(@RequestBody ShopProductAssociation shopProductAssociation) {
        return toAjax(iShopProductAssociationService.save(shopProductAssociation) ? 1 : 0);
    }

    /**
     * 修改商品与商品关联表
     */
    @PreAuthorize("@ss.hasPermi('shop:productAssociation:edit')" )
    @PutMapping
    public AjaxResult edit(@RequestBody ShopProductAssociation shopProductAssociation) {
        return toAjax(iShopProductAssociationService.updateById(shopProductAssociation) ? 1 : 0);
    }

    /**
     * 删除商品与商品关联表
     */
    @PreAuthorize("@ss.hasPermi('shop:productAssociation:remove')" )
    @DeleteMapping("/{productIds}" )
    public AjaxResult remove(@PathVariable Long[] productIds) {
        return toAjax(iShopProductAssociationService.removeByIds(Arrays.asList(productIds)) ? 1 : 0);
    }

    /**
     * 商品与商品关联表详细
     */
    @PreAuthorize("@ss.hasPermi('shop:productAssociation:list')" )
    @GetMapping(value = "/details/{productId}" )
    public AjaxResult details(@PathVariable("productId" ) Long productId) {
        return AjaxResult.success(iShopProductAssociationService.getById(productId));
    }

    /**
     * 商品与商品关联表详细
     */
    @GetMapping(value = "/productList" )
    public TableDataInfo productList(ShopProductAssociationForm form) {
        startPage();
        LambdaQueryWrapper<ShopProduct> queryWrapper = new LambdaQueryWrapper<>();
        queryWrapper.eq(ShopProduct::getDeleteStatus, DeleteStatus.NOT_DELETE.getCode());
        queryWrapper.eq(ShopProduct::getSpecType, SpecTypeEnum.NULL.getCode());
        if(form.getProductId() != null){
            queryWrapper.ne(ShopProduct::getId,form.getProductId());
        }
        if(StringUtils.isNotEmpty(form.getName())){
            queryWrapper.like(ShopProduct::getName,form.getName());
        }
        if(StringUtils.isNotEmpty(form.getProductSn())){
            queryWrapper.like(ShopProduct::getProductSn,form.getProductSn());
        }
        if(form.getId() != null){
            queryWrapper.like(ShopProduct::getId,form.getId());
        }
        String[] warehouseTypess = form.getWarehouseTypes().split(",");
        queryWrapper.and(warpper -> {
                    for(int i = 0;i < warehouseTypess.length;i++){
                        warpper.like(ShopProduct::getBelongWarehouse,warehouseTypess[i]);
                        if(i != warehouseTypess.length - 1){
                            warpper.or();
                        }
                    }
        }
        );

        queryWrapper.orderByDesc(ShopProduct::getCreateTime);
        List<ShopProduct> shopProductList = shopProductService.list(queryWrapper);
        return getDataTable(shopProductList);
    }
}
