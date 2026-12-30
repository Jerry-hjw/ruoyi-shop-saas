package com.ruoyi.shop.controller;

import com.ruoyi.common.core.controller.BaseController;
import com.ruoyi.common.core.domain.AjaxResult;
import com.ruoyi.shop.common.enums.ProductIsRemovableEnum;
import com.ruoyi.shop.common.enums.ProductType;
import com.ruoyi.shop.model.CombinProductModel;
import com.ruoyi.shop.model.ShopProductModel;
import com.ruoyi.shop.model.ShopProductResult;
import com.ruoyi.shop.service.IShopProductService;
import lombok.RequiredArgsConstructor;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;

import java.util.ArrayList;
import java.util.List;

/**
 * 组合商品Controller
 *
 * @author ruoyi
 * @date 2021-12-07
 */
@RequiredArgsConstructor(onConstructor_ = @Autowired)
@RestController
@RequestMapping("/shop/shopProductCombinRemovable" )
public class ShopProductCombinRemovableController extends BaseController {

//    private final IShopProductCombinRemovableService iShopProductCombinRemovableService;

    private final IShopProductService iShopProductService;

    @RequestMapping(value = "/create", method = RequestMethod.POST)
    @ResponseBody
    public AjaxResult create(@RequestBody ShopProductModel model) {
        model.setIsRemovable(ProductIsRemovableEnum.Y.getCode());
        int count = iShopProductService.create(model, ProductType.SINGPRODUCT.getCode());
        if (count > 0) {
            return AjaxResult.success(count);
        }else if(count == -1){
            return AjaxResult.error("生成商品货号重复，请更改修改商品信息后重试");
        } else {
            return AjaxResult.error();
        }
    }

    @RequestMapping(value = "/update/{id}", method = RequestMethod.POST)
    @ResponseBody
    public AjaxResult update(@PathVariable Long id, @RequestBody ShopProductModel model) {
        model.setIsRemovable(ProductIsRemovableEnum.Y.getCode());
        int count = iShopProductService.updateOne(id, model,ProductType.SINGPRODUCT.getCode());
        if (count > 0) {
            return AjaxResult.success(count);
        } else {
            return AjaxResult.error();
        }
    }

    @RequestMapping(value = "/updateInfo", method = RequestMethod.GET)
    @ResponseBody
    public AjaxResult getUpdateInfo(Long id,Integer warehouseType) {
        ShopProductResult productResult = iShopProductService.getUpdateInfo(id,ProductType.SINGPRODUCT.getCode());
        productResult.setWarehouseType(warehouseType);
        productResult.setWarehouseTypes(warehouseType.toString());
        productResult.setId(id);
        List<CombinProductModel> combinProductModelList = new ArrayList<>();
        CombinProductModel combinProductModel = new CombinProductModel();
        combinProductModel.setId(productResult.getId());
        combinProductModel.setSkuId(null);
        combinProductModel.setPrice(productResult.getPrice());
        combinProductModel.setName(productResult.getName());
        combinProductModel.setCount("1");
        combinProductModel.setPic(productResult.getPic());
        combinProductModel.setEnPrimeurPrice(productResult.getEnPrimeurPrice());
        combinProductModelList.add(combinProductModel);
        productResult.setCombinProductList(combinProductModelList);
        return AjaxResult.success(productResult);
    }
}
