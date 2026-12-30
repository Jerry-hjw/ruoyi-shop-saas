package com.ruoyi.shop.controller;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.ruoyi.common.annotation.Log;
import com.ruoyi.common.config.RuoYiConfig;
import com.ruoyi.common.core.controller.BaseController;
import com.ruoyi.common.core.domain.AjaxResult;
import com.ruoyi.common.core.page.TableDataInfo;
import com.ruoyi.common.enums.BusinessType;
import com.ruoyi.common.utils.StringUtils;
import com.ruoyi.common.utils.file.FileUploadUtils;
import com.ruoyi.common.utils.poi.ExcelUtil;
import com.ruoyi.shop.domain.ShopBrand;
import com.ruoyi.shop.domain.ShopProduct;
import com.ruoyi.shop.service.IShopBrandService;
import com.ruoyi.shop.service.IShopHomeBrandService;
import com.ruoyi.shop.service.IShopProductService;
import lombok.RequiredArgsConstructor;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.multipart.MultipartFile;

import java.io.IOException;
import java.util.List;

/**
 * 商城產品品牌Controller
 *
 * @author ruoyi
 * @date 2020-12-11
 */
@RequiredArgsConstructor(onConstructor_ = @Autowired)
@RestController
@RequestMapping("/shop/brand" )
public class ShopBrandController extends BaseController {

    private final IShopBrandService iShopBrandService;
    private final IShopHomeBrandService iShopHomeBrandService;
    private final IShopProductService iShopProductService;
//    private final IShopProductCategoryService productCategoryService;

    /**
     * 查询商城產品品牌列表
     */
//    @PreAuthorize("@ss.hasPermi('shop:brand:list')")
    @GetMapping("/list")
    public TableDataInfo list(ShopBrand shopBrand, Boolean sortByFirstLetter) {
        startPage();
        LambdaQueryWrapper<ShopBrand> lqw = new LambdaQueryWrapper<>();
        if (StringUtils.isNotBlank(shopBrand.getName())) {
            lqw.like(ShopBrand::getName, shopBrand.getName());
        }
        if (StringUtils.isNotBlank(shopBrand.getFirstLetter())) {
            lqw.like(ShopBrand::getFirstLetter, shopBrand.getFirstLetter());
        }
        if (StringUtils.isNotNull(shopBrand.getSort())) {
            lqw.like(ShopBrand::getSort, shopBrand.getSort());
        }
        if (StringUtils.isNotBlank(shopBrand.getShowStatus())) {
            lqw.like(ShopBrand::getShowStatus, shopBrand.getShowStatus());
        }
        if (StringUtils.isNotBlank(shopBrand.getFactoryStatus())) {
            lqw.like(ShopBrand::getFactoryStatus, shopBrand.getFactoryStatus());
        }

        if (sortByFirstLetter != null && sortByFirstLetter) {
            lqw.orderByAsc(ShopBrand::getFirstLetter);
        } else {
            lqw.orderByAsc(ShopBrand::getSort);
        }

        List<ShopBrand> list = iShopBrandService.list(lqw);
        return getDataTable(list);
    }

    /**
     * 查询品牌List
     */
    @GetMapping("/listByCategoryId")
    public AjaxResult listBrandByCategoryId(Long categoryId) {
        Long[] categoryIdArray = new Long[1];
        categoryIdArray[0] = categoryId;
        return AjaxResult.success(this.iShopBrandService.getProductCategoryBrandModelList(categoryIdArray));
    }

    /**
     * 品牌推荐添加
     * @param shopBrand
     * @return
     */
    @PreAuthorize("@ss.hasPermi('shop:brand:list')")
    @GetMapping("/recommend")
    public TableDataInfo recommendlist(ShopBrand shopBrand)
    {
        startPage();
        List<Long> brandIdList=iShopHomeBrandService.getHomeByBrandId();
        LambdaQueryWrapper<ShopBrand> lqw = new LambdaQueryWrapper<>();
        if (StringUtils.isNotBlank(shopBrand.getName())){
            lqw.like(ShopBrand::getName ,shopBrand.getName());
        }
        if (StringUtils.isNotBlank(shopBrand.getFirstLetter())){
            lqw.like(ShopBrand::getFirstLetter ,shopBrand.getFirstLetter());
        }
        if (StringUtils.isNotNull(shopBrand.getSort())){
            lqw.like(ShopBrand::getSort ,shopBrand.getSort());
        }
        if (StringUtils.isNotBlank(shopBrand.getShowStatus())){
            lqw.like(ShopBrand::getShowStatus ,shopBrand.getShowStatus());
        }
        if (StringUtils.isNotBlank(shopBrand.getFactoryStatus())){
            lqw.like(ShopBrand::getFactoryStatus ,shopBrand.getFactoryStatus());
        }
        if (!brandIdList.isEmpty()){
            lqw.notIn(ShopBrand::getId,brandIdList);
        }
        List<ShopBrand> list = iShopBrandService.list(lqw);
        return getDataTable(list);
    }

    /**
     * 导出商城產品品牌列表
     */
    @PreAuthorize("@ss.hasPermi('shop:brand:export')" )
    @Log(title = "導出商城產品品牌" , businessType = BusinessType.EXPORT)
    @GetMapping("/export" )
    public AjaxResult export(ShopBrand shopBrand) {
        LambdaQueryWrapper<ShopBrand> lqw = new LambdaQueryWrapper<>(shopBrand);
        List<ShopBrand> list = iShopBrandService.list(lqw);
        ExcelUtil<ShopBrand> util = new ExcelUtil<>(ShopBrand.class);
        return util.exportExcel(list, "brand" );
    }

    /**
     * 获取商城產品品牌详细信息
     */
    @PreAuthorize("@ss.hasPermi('shop:brand:query')" )
    @GetMapping(value = "/{id}" )
    public AjaxResult getInfo(@PathVariable("id" ) Long id) {
        return AjaxResult.success(iShopBrandService.getById(id));
    }

    /**
     * 新增商城產品品牌
     */
    @PreAuthorize("@ss.hasPermi('shop:brand:add')")
    @Log(title = "新增商城產品品牌", businessType = BusinessType.INSERT)
    @PostMapping
    public AjaxResult add(ShopBrand shopBrand, MultipartFile logoFiles, MultipartFile bigPicFiles, MultipartFile pcBigPicFiles) throws IOException {
        if (StringUtils.isNotNull(logoFiles)) {
            String logo = FileUploadUtils.upload(RuoYiConfig.getProfile(), logoFiles).replace("//", "/");
            shopBrand.setLogo(logo);
        }
        if (StringUtils.isNotNull(bigPicFiles)) {
            String bigPic = FileUploadUtils.upload(RuoYiConfig.getProfile(), bigPicFiles).replace("//", "/");
            shopBrand.setBigPic(bigPic);
        }
        if (StringUtils.isNotNull(pcBigPicFiles)) {
            String bigPic = FileUploadUtils.upload(RuoYiConfig.getProfile(), pcBigPicFiles).replace("//", "/");
            shopBrand.setPcBigPic(bigPic);
        }
        return toAjax(iShopBrandService.save(shopBrand) ? 1 : 0);
    }

    /**
     * 修改商城產品品牌
     */
    @PreAuthorize("@ss.hasPermi('shop:brand:edit')")
    @Log(title = "修改商城產品品牌", businessType = BusinessType.UPDATE)
    @PutMapping
    public AjaxResult edit(ShopBrand shopBrand, MultipartFile logoFiles, MultipartFile bigPicFiles, MultipartFile pcBigPicFiles) throws IOException {
        if (StringUtils.isNotNull(logoFiles)) {
            String logo = FileUploadUtils.upload(RuoYiConfig.getProfile(), logoFiles).replace("//", "/");
            shopBrand.setLogo(logo);
        }
        if (StringUtils.isNotNull(bigPicFiles)) {
            String bigPic = FileUploadUtils.upload(RuoYiConfig.getProfile(), bigPicFiles).replace("//", "/");
            shopBrand.setBigPic(bigPic);
        }
        if (StringUtils.isNotNull(pcBigPicFiles)) {
            String bigPic = FileUploadUtils.upload(RuoYiConfig.getProfile(), pcBigPicFiles).replace("//", "/");
            shopBrand.setPcBigPic(bigPic);
        }
        return toAjax(iShopBrandService.updateBrandAndHomeBrand(shopBrand) ? 1 : 0);
    }

    /**
     * 删除商城產品品牌
     */
    @PreAuthorize("@ss.hasPermi('shop:brand:remove')" )
    @Log(title = "刪除商城產品品牌" , businessType = BusinessType.DELETE)
    @DeleteMapping("/{ids}" )
    public AjaxResult remove(@PathVariable Long[] ids) {
        try {
            LambdaQueryWrapper<ShopProduct> lqw = new LambdaQueryWrapper<>();
            lqw.eq(ShopProduct::getBrandId,ids[0]);
            List<ShopProduct> shopProducts = iShopProductService.list(lqw);
            if (shopProducts.size() > 0){
                return AjaxResult.error("有商品引用了品牌，不可删除！");
            }
            iShopBrandService.deleteByIds(ids);
            return AjaxResult.success();
        }catch (Exception e){
            return AjaxResult.error();
        }
    }

    /**
     * 商城產品品牌详细
     */
    @GetMapping(value = "/details/{id}" )
    public AjaxResult details(@PathVariable("id" ) Long id) {
        return AjaxResult.success(iShopBrandService.getById(id));
    }
}
