package com.ruoyi.shop.controller;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.ruoyi.common.annotation.Log;
import com.ruoyi.common.core.controller.BaseController;
import com.ruoyi.common.core.domain.AjaxResult;
import com.ruoyi.common.core.page.TableDataInfo;
import com.ruoyi.common.enums.BusinessType;
import com.ruoyi.common.utils.StringUtils;
import com.ruoyi.common.utils.poi.ExcelUtil;
import com.ruoyi.shop.common.api.CommonPage;
import com.ruoyi.shop.domain.ShopProduct;
import com.ruoyi.shop.domain.ShopProductAttribute;
import com.ruoyi.shop.domain.ShopProductAttributeValue;
import com.ruoyi.shop.model.ShopProductAttributeModel;
import com.ruoyi.shop.service.IShopProductAttributeService;
import com.ruoyi.shop.service.IShopProductAttributeValueService;
import com.ruoyi.shop.service.IShopProductService;
import lombok.RequiredArgsConstructor;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;

import java.util.HashMap;
import java.util.List;
import java.util.Map;

/**
 * 商品属性参数Controller
 *
 * @author ruoyi
 * @date 2020-12-21
 */
@RequiredArgsConstructor(onConstructor_ = @Autowired)
@RestController
@RequestMapping("/shop/attribute" )
public class ShopProductAttributeController extends BaseController {

    private final IShopProductAttributeService iShopProductAttributeService;
//    @Autowired
//    private final IShopProductAttributeTypeService iShopProductAttributeTypeService;

    private final IShopProductService iShopProductService;

    private final IShopProductAttributeValueService shopProductAttributeValueService;
    /**
     * 查询商品属性参数列表
     */
//    @PreAuthorize("@ss.hasPermi('shop:attribute:list')")
    @GetMapping("/list")
    public TableDataInfo list(ShopProductAttribute shopProductAttribute)
    {
//        startPage();
//        LambdaQueryWrapper<ShopProductAttribute> lqw = new LambdaQueryWrapper<ShopProductAttribute>();
//        if (StringUtils.isNotBlank(shopProductAttribute.getName())){
//            lqw.like(ShopProductAttribute::getName ,shopProductAttribute.getName());
//        }
//        if (StringUtils.isNotBlank(shopProductAttribute.getFilterType())){
//            lqw.eq(ShopProductAttribute::getFilterType ,shopProductAttribute.getFilterType());
//        }
//        if (StringUtils.isNotBlank(shopProductAttribute.getSearchType())){
//            lqw.eq(ShopProductAttribute::getSearchType ,shopProductAttribute.getSearchType());
//        }
        ShopProductAttributeModel shopProductAttributeModel = new ShopProductAttributeModel();
        if (shopProductAttribute.getProductAttributeCategoryId() != null){
            shopProductAttributeModel.setProductAttributeCategoryId(shopProductAttribute.getProductAttributeCategoryId());
        }
        if (StringUtils.isNotEmpty(shopProductAttribute.getName())){
            shopProductAttributeModel.setName(shopProductAttribute.getName());
        }
        if (shopProductAttribute.getFilterType() != null){
            shopProductAttributeModel.setFilterType(shopProductAttribute.getFilterType());
        }
        if (shopProductAttribute.getSearchType() != null){
            shopProductAttributeModel.setSearchType(shopProductAttribute.getSearchType());
        }
        if (shopProductAttribute.getType() != null){
            shopProductAttributeModel.setType(shopProductAttribute.getType());
        }
        List<ShopProductAttributeModel> list = iShopProductAttributeService.getList(shopProductAttributeModel);
//        ShopProductAttributeType shopProductAttributeType = new ShopProductAttributeType().setId(Long.valueOf(shopProductAttribute.getProductAttributeCategoryId()));
//        Long listLength = Long.valueOf(list.size());
//        if ("0".equals(shopProductAttribute.getType())){
//            shopProductAttributeType.setAttributeCount(listLength);
//        }else if ("1".equals(shopProductAttribute.getType())){
//            shopProductAttributeType.setParamCount(listLength);
//        }
//        iShopProductAttributeTypeService.updateById(shopProductAttributeType);

        return getDataTable(list);
    }

    /**
     * 查询规格接口，用于erp模块查询商品
     * @return
     */
    @GetMapping("/productList")
    public TableDataInfo productList(ShopProduct shopProduct){
        startPage();
        LambdaQueryWrapper<ShopProduct> lqw = new LambdaQueryWrapper<>();
        if (StringUtils.isNotBlank(shopProduct.getName())){
            lqw.like(ShopProduct::getName ,shopProduct.getName());
        }
        lqw.eq(ShopProduct::getDeleteStatus,0);
        List<ShopProduct> list = iShopProductService.list(lqw);
        return getDataTable(list);
    }

    /**
     * 查询规格接口，用于erp模块添加规格
     * @return
     */
    @GetMapping("/getErpList")
    public TableDataInfo list()
    {
        startPage();
        LambdaQueryWrapper<ShopProductAttribute> lqw = new LambdaQueryWrapper<>();
        lqw.eq(ShopProductAttribute::getType ,0);
        List<ShopProductAttribute> list = iShopProductAttributeService.list(lqw);
        return getDataTable(list);
    }

    /**
     * 导出商品属性参数列表
     */
//    @PreAuthorize("@ss.hasPermi('shop:attribute:export')" )
    @Log(title = "商品属性参数" , businessType = BusinessType.EXPORT)
    @GetMapping("/export" )
    public AjaxResult export(ShopProductAttribute shopProductAttribute) {
        LambdaQueryWrapper<ShopProductAttribute> lqw = new LambdaQueryWrapper<>(shopProductAttribute);
        List<ShopProductAttribute> list = iShopProductAttributeService.list(lqw);
        ExcelUtil<ShopProductAttribute> util = new ExcelUtil<>(ShopProductAttribute.class);
        return util.exportExcel(list, "attribute" );
    }

    /**
     * 获取商品属性参数详细信息
     */
//    @PreAuthorize("@ss.hasPermi('shop:attribute:query')" )
    @GetMapping(value = "/{id}" )
    public AjaxResult getInfo(@PathVariable("id" ) Long id) {
        return AjaxResult.success(iShopProductAttributeService.getById(id));
    }

    /**
     * 新增商品属性参数
     */
//    @PreAuthorize("@ss.hasPermi('shop:attribute:add')" )
    @Log(title = "商品属性参数" , businessType = BusinessType.INSERT)
    @PostMapping
    public AjaxResult add(@RequestBody ShopProductAttribute shopProductAttribute) {
        if(shopProductAttribute.getType() == 0 && shopProductAttribute.getHandAddStatus() == 1){
            shopProductAttribute.setInputList("");
        }
        if(shopProductAttribute.getType() == 1 && shopProductAttribute.getInputType() == 0){
            shopProductAttribute.setInputList("");
        }
        return toAjax(iShopProductAttributeService.saveAndCate(shopProductAttribute));
    }

    /**
     * 修改商品属性参数
     */
//    @PreAuthorize("@ss.hasPermi('shop:attribute:edit')" )
    @Log(title = "商品属性参数" , businessType = BusinessType.UPDATE)
    @PutMapping
    public AjaxResult edit(@RequestBody ShopProductAttribute shopProductAttribute) {
        if(shopProductAttribute.getType() == 0 && shopProductAttribute.getHandAddStatus() == 1){
            shopProductAttribute.setInputList("");
        }
        if(shopProductAttribute.getType() == 1 && shopProductAttribute.getInputType() == 0){
            shopProductAttribute.setInputList("");
        }
        return toAjax(iShopProductAttributeService.updateById(shopProductAttribute));
    }

    /**
     * 删除商品属性参数
     */
//    @PreAuthorize("@ss.hasPermi('shop:attribute:remove')" )
    @Log(title = "商品属性参数" , businessType = BusinessType.DELETE)
    @DeleteMapping("/{ids}" )
    public AjaxResult remove(@PathVariable Long[] ids) {

        for (Long id : ids) {
            List<ShopProductAttributeValue> attributeValueList = shopProductAttributeValueService.list(new LambdaQueryWrapper<ShopProductAttributeValue>()
                    .eq(ShopProductAttributeValue :: getProductAttributeId, id));
            if (attributeValueList != null && attributeValueList.size() > 0) {
                return AjaxResult.error("参数已关联商品，不允许删除");
            }
        }
        return toAjax(iShopProductAttributeService.delete(ids));
    }

    /**
     * 商品属性参数详细
     */
//    @PreAuthorize("@ss.hasPermi('shop:attribute:list')" )
    @GetMapping(value = "/details/{id}" )
    public AjaxResult details(@PathVariable("id" ) Long id) {
        return AjaxResult.success(iShopProductAttributeService.getById(id));
    }


    @RequestMapping(value = "/list/{cid}", method = RequestMethod.GET)
    @ResponseBody
    public AjaxResult getList(@PathVariable Long cid,
                              @RequestParam(value = "type") Integer type,
                              @RequestParam(value = "pageSize", defaultValue = "5") Integer pageSize,
                              @RequestParam(value = "pageNum", defaultValue = "1") Integer pageNum) {
        List<ShopProductAttribute> productAttributeList = iShopProductAttributeService.getList(cid, type, pageSize, pageNum);
        return AjaxResult.success(CommonPage.restPage(productAttributeList));
    }

    @RequestMapping(value = "/getSpecAndParamListByCid/{cid}", method = RequestMethod.GET)
    @ResponseBody
    public AjaxResult getSpecAndParamListByCid(@PathVariable Long cid) {
        Map<String,Object> map = new HashMap<>();
        map.put("selectProductAttr",iShopProductAttributeService.getList(cid,0));
        map.put("selectProductParam",iShopProductAttributeService.getList(cid,1));
        return AjaxResult.success(map);
    }

    @RequestMapping(value = "/getSpecAndParamList/{ids}", method = RequestMethod.GET)
    @ResponseBody
    public AjaxResult getSpecAndParamList(@PathVariable Long[] ids) {
        return AjaxResult.success(iShopProductAttributeService.getList(ids));
    }
}
