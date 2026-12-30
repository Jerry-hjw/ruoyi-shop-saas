package com.ruoyi.shop.controller;

import com.baomidou.mybatisplus.core.conditions.query.QueryWrapper;
import com.ruoyi.common.core.controller.BaseController;
import com.ruoyi.common.core.domain.AjaxResult;
import com.ruoyi.shop.domain.ShopProductAttribute;
import com.ruoyi.shop.domain.ShopProductAttributeType;
import com.ruoyi.shop.domain.ShopProductTypeattribute;
import com.ruoyi.shop.model.ShopProductTypeattributeModel;
import com.ruoyi.shop.service.IShopProductAttributeService;
import com.ruoyi.shop.service.IShopProductAttributeTypeService;
import lombok.RequiredArgsConstructor;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.util.ArrayList;
import java.util.HashSet;
import java.util.List;
import java.util.Set;

/**
 * 产品分类与产品属性关系Controller
 *
 * @author ruoyi
 * @date 2020-12-23
 */
@RequiredArgsConstructor(onConstructor_ = @Autowired)
@RestController
@RequestMapping("/shop/typeattribute" )
public class ShopProductTypeattributeController extends BaseController {
//    @Autowired
//    private final IShopProductTypeattributeService iShopProductTypeattributeService;
    @Autowired
    private final IShopProductAttributeService iShopProductAttributeService;
    @Autowired
    private final IShopProductAttributeTypeService iShopProductAttributeTypeService;
    /**
     * 查询产品分类与产品属性关系列表
     */
//    @PreAuthorize("@ss.hasPermi('shop:typeattribute:list')")
    @GetMapping("/list")
    public AjaxResult list(ShopProductTypeattribute shopProductTypeattribute)
    {
        QueryWrapper<ShopProductTypeattribute> qw = new QueryWrapper<>();
        if (shopProductTypeattribute!=null&&shopProductTypeattribute.getId()!=null){
            qw.eq("id",shopProductTypeattribute.getId());
        }
//        List<ShopProductTypeattribute> list = iShopProductTypeattributeService.list(qw);
//        List<ShopProductAttributeModel> listModel = new ArrayList<>();
//        list.forEach(spt->{
//            ShopProductAttributeModel model = new ShopProductAttributeModel();
//            model.setId(spt.getProductAttributeId());
//            model.setProductAttributeCategoryId(spt.getProductCategoryId().toString());
//            ShopProductAttribute attribute = iShopProductAttributeService.getById(spt.getProductAttributeId());
//            if (attribute!=null) {
//                model.setName(attribute.getName());
//            }
//            ShopProductAttributeType type = iShopProductAttributeTypeService.getById(attribute.getProductAttributeCategoryId());
//            if (type!=null) {
//                model.setAttributeTypeName(type.getName());
//            }
//            listModel.add(model);
//        });
        List<ShopProductTypeattributeModel> listModel = new ArrayList<>();
//        List<Long> idList = new ArrayList<>();
//        list.forEach(type->{
//            idList.add(type.getProductAttributeId());
//        });
        Set<Long> idSet = new HashSet<>();
//        List<ShopProductAttribute> shopProductAttributeList = iShopProductAttributeService.list(new QueryWrapper<ShopProductAttribute>().in("id", idList));
        List<ShopProductAttribute> shopProductAttributeList = iShopProductAttributeService.list(new QueryWrapper<ShopProductAttribute>().in("type", "1"));
        shopProductAttributeList.forEach(shopProductAttribute->{
            if (!(shopProductAttribute.getProductAttributeCategoryId()==null||shopProductAttribute.getProductAttributeCategoryId().equals(0L))){

            listModel.add(new ShopProductTypeattributeModel().setName(shopProductAttribute.getName())
                    .setProductAttributeId(shopProductAttribute.getId())
                    .setProductCategoryId(shopProductAttribute.getProductAttributeCategoryId())
            );
            idSet.add(shopProductAttribute.getProductAttributeCategoryId());
            }
        });
        List<ShopProductAttributeType> types = iShopProductAttributeTypeService.list(new QueryWrapper<ShopProductAttributeType>().in("id", idSet.toArray()));
        if (types!=null){
            types.forEach(type-> listModel.add(new ShopProductTypeattributeModel().setName(type.getName())
                    .setProductAttributeId(type.getId())
                    .setProductCategoryId(0L)
            ));
        }

//        ShopProductAttributeModel shopProductAttributeModel = new ShopProductAttributeModel();
//
//        List<ShopProductAttributeModel> listModel = iShopProductAttributeService.getList(shopProductAttributeModel);
        return AjaxResult.success(listModel);
    }

}
