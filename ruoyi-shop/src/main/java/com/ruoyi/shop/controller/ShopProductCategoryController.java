package com.ruoyi.shop.controller;

import cn.hutool.core.date.DateTime;
import com.alibaba.fastjson.JSON;
import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.core.conditions.query.QueryWrapper;
import com.ruoyi.common.annotation.Log;
import com.ruoyi.common.config.RuoYiConfig;
import com.ruoyi.common.core.controller.BaseController;
import com.ruoyi.common.core.domain.AjaxResult;
import com.ruoyi.common.enums.BusinessType;
import com.ruoyi.common.utils.StringUtils;
import com.ruoyi.common.utils.file.FileUploadUtils;
import com.ruoyi.common.utils.poi.ExcelUtil;
import com.ruoyi.shop.domain.ShopProduct;
import com.ruoyi.shop.domain.ShopProductCategory;
import com.ruoyi.shop.domain.ShopProductTypeattribute;
import com.ruoyi.shop.model.ShopProductCategoryModel;
import com.ruoyi.shop.model.ShopProductCategoryWithChildrenItem;
import com.ruoyi.shop.model.UploadImgResultModel;
import com.ruoyi.shop.service.IShopProductCategoryService;
import com.ruoyi.shop.service.IShopProductService;
import com.ruoyi.shop.service.IShopProductTypeattributeService;
import com.ruoyi.system.service.ISysConfigService;
import lombok.RequiredArgsConstructor;
import org.springframework.beans.BeanUtils;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.multipart.MultipartFile;

import java.io.IOException;
import java.util.*;

/**
 * 商品分类Controller
 *
 * @author ruoyi
 * @date 2020-12-14
 */
@RequiredArgsConstructor(onConstructor_ = @Autowired)
@RestController
@RequestMapping("/shop/category")
public class ShopProductCategoryController extends BaseController {

    private final IShopProductCategoryService iShopProductCategoryService;
    private final IShopProductTypeattributeService iShopProductTypeattributeService;
    private final ISysConfigService sysConfigService;
    private final IShopProductService shopProductService;

    /**
     * 查询商品分类列表
     */
    @PreAuthorize("@ss.hasPermi('shop:category:list')")
    @GetMapping("/list")
    public AjaxResult list(ShopProductCategory shopProductCategory) {
//        ShopProductCategoryModel shopProductCategoryModel = new ShopProductCategoryModel();
//        if (shopProductCategory.getId()!=null){
//            shopProductCategoryModel.setId(shopProductCategory.getId());
//        }
//        if (StringUtils.isNotEmpty(shopProductCategory.getName())){
//            shopProductCategoryModel.setName(shopProductCategory.getName());
//        }
//        if (StringUtils.isNotEmpty(shopProductCategory.getShowStatus())){
//            shopProductCategoryModel.setShowStatus(shopProductCategory.getShowStatus());
//        }
        QueryWrapper<ShopProductCategory> wrapper = new QueryWrapper<>();
        if (shopProductCategory.getName() != null && !("".equals(shopProductCategory.getName()))) {
            wrapper.like("name", shopProductCategory.getName());
            if (shopProductCategory.getShowStatus() != null && !("".equals(shopProductCategory.getShowStatus()))) {
                wrapper.eq("show_status", shopProductCategory.getShowStatus());
            }
        } else {
            if ("".equals(shopProductCategory.getShowStatus())) shopProductCategory.setShowStatus(null);
//            if ("".equals(shopProductCategory.getNavStatus()))shopProductCategory.setNavStatus(null);
            wrapper.setEntity(shopProductCategory.setName(null));
        }
        wrapper.orderByAsc("sort");
        List<ShopProductCategory> list = iShopProductCategoryService.list(wrapper);
        if (shopProductCategory.getId() != null) {
            ShopProductCategoryModel shopProductCategoryModel = new ShopProductCategoryModel();
            List<ShopProductTypeattribute> shopProductTypeattributeList = iShopProductTypeattributeService.list(new QueryWrapper<ShopProductTypeattribute>().eq("name", shopProductCategory.getName()));
            BeanUtils.copyProperties(list.get(0), shopProductCategoryModel);
            return AjaxResult.success(shopProductCategoryModel.setParentAttributeId((Long[]) shopProductTypeattributeList.toArray()));
        }
        return AjaxResult.success(list);
    }

    /**
     * 导出商品分类列表
     */
    @PreAuthorize("@ss.hasPermi('shop:category:export')")
    @Log(title = "商品分类", businessType = BusinessType.EXPORT)
    @GetMapping("/export")
    public AjaxResult export(ShopProductCategory shopProductCategory) {
        LambdaQueryWrapper<ShopProductCategory> lqw = new LambdaQueryWrapper<>(shopProductCategory);
        List<ShopProductCategory> list = iShopProductCategoryService.list(lqw);
        ExcelUtil<ShopProductCategory> util = new ExcelUtil<>(ShopProductCategory.class);
        return util.exportExcel(list, "category");
    }

    /**
     * 获取商品分类详细信息
     */
    @PreAuthorize("@ss.hasPermi('shop:category:query')")
    @GetMapping(value = "/{id}")
    public AjaxResult getInfo(@PathVariable("id") Long id) {
        ShopProductCategory shopProductCategory = iShopProductCategoryService.getById(id);
        List<ShopProductTypeattribute> typeList = iShopProductTypeattributeService.list(new QueryWrapper<ShopProductTypeattribute>().eq("product_category_id", id));
        if (typeList != null && typeList.size() != 0) {
            ShopProductCategoryModel model = new ShopProductCategoryModel();
            BeanUtils.copyProperties(shopProductCategory, model);
            Long[] typeIds = new Long[typeList.size()];
            for (int i = 0; i < typeList.size(); i++) {
                typeIds[i] = typeList.get(i).getProductAttributeId();
            }
            model.setParentAttributeId(typeIds);
            return AjaxResult.success(model);
        }
        return AjaxResult.success(shopProductCategory);
    }

    /**
     * 新增商品分类
     */
    @PreAuthorize("@ss.hasPermi('shop:category:add')")
    @Log(title = "商品分类", businessType = BusinessType.INSERT)
    @PostMapping
    public AjaxResult add(ShopProductCategoryModel shopProductCategory, MultipartFile iconFile, MultipartFile pcIconFile) throws IOException {
        String projectName = sysConfigService.getConfigValueByConfigKey("file.server.project.name");
        QueryWrapper<ShopProductCategory> qw = new QueryWrapper<>();
        // 检查酒类rfid_code是否重复
        if ("1".equals(shopProductCategory.getAlcoholStatus())) {
            QueryWrapper<ShopProductCategory> queryWrapper = new QueryWrapper<>();
            queryWrapper.eq("category_code", shopProductCategory.getCategoryCode());
            List<ShopProductCategory> shopProductCategoryList = iShopProductCategoryService.list(queryWrapper);
            if (StringUtils.isNotEmpty(shopProductCategory.getCategoryCode()) && shopProductCategoryList.size() >= 1) {
                return AjaxResult.error("酒类编码不能重复");
            }
        }
        qw.eq("name", shopProductCategory.getName());
        List<ShopProductCategory> shopProductCategoryList = iShopProductCategoryService.list(qw);
        if (StringUtils.isNotEmpty(shopProductCategory.getName()) && shopProductCategoryList.size() >= 1) {
            return AjaxResult.error("不能有相同类别的名称");
        }
        shopProductCategory.setCreateTime(new DateTime());
        ShopProductCategory sc;
        if (shopProductCategory.getParentId() == null || (sc = iShopProductCategoryService.getOne(new QueryWrapper<ShopProductCategory>().eq("id", shopProductCategory.getParentId()))) == null) {
            shopProductCategory.setCategoryLevel(1L);
        } else {
            shopProductCategory.setCategoryLevel(sc.getCategoryLevel() + 1L);
        }
        if (StringUtils.isNotEmpty(shopProductCategory.getIcon())) {
            shopProductCategory.setIcon(shopProductCategory.getIcon().replaceAll(projectName, ""));
        }
        if (shopProductCategory.getBrandList() != null && shopProductCategory.getBrandList().size() > 0) {
            shopProductCategory.setBrandIdList(JSON.toJSONString(shopProductCategory.getBrandList()));
        }
        if (shopProductCategory.getSort() == null) {
            shopProductCategory.setSort(0L);
        }
        if (StringUtils.isNotNull(iconFile)) {
            String picture = FileUploadUtils.upload(RuoYiConfig.getProfile(), iconFile).replace("//", "/");
            shopProductCategory.setIcon(picture);
        }
        if (StringUtils.isNotNull(pcIconFile)) {
            String picture = FileUploadUtils.upload(RuoYiConfig.getProfile(), pcIconFile).replace("//", "/");
            shopProductCategory.setPcIcon(picture);
        }
        if ("1".equals(shopProductCategory.getAlcoholStatus())) {
            qw = new QueryWrapper<>();
            qw.orderByDesc("rfid_code");
            qw.last("limit 1");
            ShopProductCategory shopProductCategoryOne = iShopProductCategoryService.getOne(qw);
            int rfid_code = Integer.parseInt(shopProductCategoryOne.getRfidCode());
            //TODO 达到99时无法继续添加酒类
            if (rfid_code == 99) {
                return AjaxResult.error("酒类rfid_code已经最大化,无法继续添加");
            }
            shopProductCategory.setRfidCode(rfid_code+1 > 10 ? rfid_code+1+"" : "0"+(rfid_code+1));
        }
        if (!iShopProductCategoryService.save(shopProductCategory)) {
            return toAjax(0);
        }

        ShopProductCategory newShopProductCategory = iShopProductCategoryService.getById(shopProductCategory.getId());
        Long shopProductCategoryId = null;
        if (newShopProductCategory != null) {
            shopProductCategoryId = newShopProductCategory.getId();
        }
        Long[] parentAttributeIds = shopProductCategory.getParentAttributeId();

        List<ShopProductTypeattribute> list = new ArrayList<>();
        for (long parentAttributeId : parentAttributeIds) {
            list.add(new ShopProductTypeattribute().setProductAttributeId(parentAttributeId).setProductCategoryId(shopProductCategoryId));
        }
        return toAjax(iShopProductTypeattributeService.saveBatch(list) ? 1 : 0);
    }

    /**
     * 修改商品分类
     */
    @PreAuthorize("@ss.hasPermi('shop:category:edit')")
    @Log(title = "商品分类", businessType = BusinessType.UPDATE)
    @PutMapping
    public AjaxResult edit(ShopProductCategoryModel shopProductCategory, MultipartFile iconFile, MultipartFile pcIconFile) throws IOException {
        String projectName = sysConfigService.getConfigValueByConfigKey("file.server.project.name");
        if (StringUtils.isNotEmpty(shopProductCategory.getIcon())) {
            shopProductCategory.setIcon(shopProductCategory.getIcon().replaceAll(projectName, ""));
        }

        List<Long> brandIdList = shopProductCategory.getBrandList() == null ? new ArrayList<>() : shopProductCategory.getBrandList();
        shopProductCategory.setBrandIdList(JSON.toJSONString(brandIdList));

//        ShopProductCategory spc = iShopProductCategoryService.getOne(new QueryWrapper<ShopProductCategory>().eq("name", shopProductCategory.getName()));
//        if (StringUtils.isNotEmpty(shopProductCategory.getName()) && spc!=null && spc.getId()!= shopProductCategory.getId()){
//            return AjaxResult.error("类别名称不能相同");
//        }

        QueryWrapper<ShopProductCategory> qw = new QueryWrapper<>();
        qw.eq("name", shopProductCategory.getName());
        qw.ne("id", shopProductCategory.getId());
        List<ShopProductCategory> shopProductCategoryList = iShopProductCategoryService.list(qw);
        if (StringUtils.isNotEmpty(shopProductCategory.getName()) && shopProductCategoryList.size() >= 1) {
            return AjaxResult.error("不能有相同类别的名称");
        }
        //注释代码解决属性无法清空的问题
//        if (StringUtils.isNotEmpty(shopProductCategory.getParentAttributeId())) {
        iShopProductTypeattributeService.remove(new QueryWrapper<ShopProductTypeattribute>().eq("product_category_id", shopProductCategory.getId()));
        List<ShopProductTypeattribute> list = new ArrayList<>();
        if (StringUtils.isNotEmpty(shopProductCategory.getParentAttributeId())) {
            for (long parentAttributeId : shopProductCategory.getParentAttributeId()) {
                list.add(new ShopProductTypeattribute().setProductAttributeId(parentAttributeId).setProductCategoryId(shopProductCategory.getId()));
            }
        }
        iShopProductTypeattributeService.saveBatch(list);
//        }

        if (StringUtils.isNotNull(iconFile)) {
            String picture = FileUploadUtils.upload(RuoYiConfig.getProfile(), iconFile).replace("//", "/");
            shopProductCategory.setIcon(picture);
        }
        if (StringUtils.isNotNull(pcIconFile)) {
            String picture = FileUploadUtils.upload(RuoYiConfig.getProfile(), pcIconFile).replace("//", "/");
            shopProductCategory.setPcIcon(picture);
        }

        return toAjax(iShopProductCategoryService.updateById(shopProductCategory) ? 1 : 0);
    }

    /**
     * 删除商品分类
     */
    @PreAuthorize("@ss.hasPermi('shop:category:remove')")
    @Log(title = "商品分类", businessType = BusinessType.DELETE)
    @DeleteMapping("/{ids}")
    public AjaxResult remove(@PathVariable Long[] ids) {
        LambdaQueryWrapper<ShopProductCategory> lambdaQueryWrapper = new LambdaQueryWrapper<>();
        lambdaQueryWrapper.eq(ShopProductCategory::getParentId, ids[0]);
        List<ShopProductCategory> shopProductTypeattributes = iShopProductCategoryService.list(lambdaQueryWrapper);
        if (shopProductTypeattributes.size() > 0) {
            return AjaxResult.error("商品分类有下级分类，不可删除！");
        }
        int count = shopProductService.count(new LambdaQueryWrapper<ShopProduct>().eq(ShopProduct::getProductCategoryId,ids[0]));
        if(count > 0){
            return AjaxResult.error("分类已经关联商品，不可删除！");
        }
        //TODO 这里的代码是有问题的,多个选择时可能会报错
        if (iShopProductTypeattributeService.list(new QueryWrapper<ShopProductTypeattribute>().eq("product_category_id", ids)).size() != 0) {
            Map map = new HashMap<String, Long>();
            for (Long id : ids) {
                map.put("product_category_id", id);
            }
            boolean remove = iShopProductTypeattributeService.remove(new QueryWrapper<ShopProductTypeattribute>().allEq(map));
            if (!remove) {
                return toAjax(0);
            }
        }
        return toAjax(iShopProductCategoryService.removeByIds(Arrays.asList(ids)) ? 1 : 0);
    }

    /**
     * 商品分类详细
     */
    @GetMapping(value = "/details/{id}")
    public AjaxResult details(@PathVariable("id") Long id) {

        return AjaxResult.success(iShopProductCategoryService.getById(id));
    }

    @PostMapping("/uploadImg")
    public UploadImgResultModel uploadImg(@RequestParam("file") MultipartFile imgFile) throws IOException {

        UploadImgResultModel result = new UploadImgResultModel();
        System.out.println(imgFile.getSize());
        if (imgFile.isEmpty()) {
            result.setErrno(1);
        } else {
            result.setErrno(0); // 0：成功
            String url = FileUploadUtils.upload(RuoYiConfig.getProfile(), imgFile).replace("//", "/");
            result.setData(url);
        }
        return result;

    }

    @RequestMapping(value = "/list/withChildren", method = RequestMethod.GET)
    @ResponseBody
    public AjaxResult listWithChildren() {
        List<ShopProductCategoryWithChildrenItem> list = iShopProductCategoryService.listWithChildren();
        return AjaxResult.success(list);
    }

    /**
     * 修改商品分类
     */
    @PreAuthorize("@ss.hasPermi('shop:category:edit')")
    @Log(title = "商品分类", businessType = BusinessType.UPDATE)
    @RequestMapping(value = "/changeStatus", method = RequestMethod.PUT)
    public AjaxResult changeStatus(@RequestBody ShopProductCategoryModel shopProductCategory) {
//        String projectName = sysConfigService.getConfigValueByConfigKey("file.server.project.name");
//        if(StringUtils.isNotEmpty(shopProductCategory.getIcon())){
//            shopProductCategory.setIcon(shopProductCategory.getIcon().replaceAll(projectName,""));
//        }
//        ShopProductCategory spc = iShopProductCategoryService.getOne(new QueryWrapper<ShopProductCategory>().eq("name", shopProductCategory.getName()));
//        if (StringUtils.isNotEmpty(shopProductCategory.getName()) && spc!=null && spc.getId()!= shopProductCategory.getId()){
//            return AjaxResult.error("类别名称不能相同");
//        }
//        QueryWrapper<ShopProductCategory> qw = new QueryWrapper<>();
//        qw.eq("name",shopProductCategory.getName());
//        qw.ne("id",shopProductCategory.getId());
//        List<ShopProductCategory> shopProductCategoryList = iShopProductCategoryService.list(qw);
//        if (StringUtils.isNotEmpty(shopProductCategory.getName()) && shopProductCategoryList.size() >= 1){
//            return AjaxResult.error("不能有相同类别的名称");
//        }
        //注释代码解决属性无法清空的问题
//        if (StringUtils.isNotEmpty(shopProductCategory.getParentAttributeId())) {
//        iShopProductTypeattributeService.remove(new QueryWrapper<ShopProductTypeattribute>().eq("product_category_id", shopProductCategory.getId()));
//        List<ShopProductTypeattribute> list = new ArrayList<>();
//        if (StringUtils.isNotEmpty(shopProductCategory.getParentAttributeId())) {
//            for (long parentAttributeId : shopProductCategory.getParentAttributeId()) {
//                list.add(new ShopProductTypeattribute().setProductAttributeId(parentAttributeId).setProductCategoryId(shopProductCategory.getId()));
//            }
//        }
//        iShopProductTypeattributeService.saveBatch(list);
//        }
        return toAjax(iShopProductCategoryService.updateById(shopProductCategory) ? 1 : 0);
    }
}
