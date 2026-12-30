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
import com.ruoyi.shop.domain.ShopAdvertisement;
import com.ruoyi.shop.service.IShopAdvertisementService;
import com.ruoyi.shop.service.IShopBrandService;
import lombok.RequiredArgsConstructor;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.multipart.MultipartFile;

import java.io.IOException;
import java.util.Arrays;
import java.util.Date;
import java.util.List;

/**
 * 商城广告Controller
 *
 * @author ruoyi
 * @date 2021-02-25
 */
@RequiredArgsConstructor(onConstructor_ = @Autowired)
@RestController
@RequestMapping("/shop/advertisement")
public class ShopAdvertisementController extends BaseController {

    private final IShopAdvertisementService iShopAdvertisementService;
    private final IShopBrandService iShopBrandService;

    /**
     * 查询商城广告列表
     */
    @PreAuthorize("@ss.hasPermi('shop:advertisement:list')")
    @GetMapping("/list")
    public TableDataInfo list(ShopAdvertisement shopAdvertisement) {
        startPage();
        LambdaQueryWrapper<ShopAdvertisement> lqw = new LambdaQueryWrapper<>();
        if (StringUtils.isNotBlank(shopAdvertisement.getName())) {
            lqw.like(ShopAdvertisement::getName, shopAdvertisement.getName());
        }
        if (StringUtils.isNotBlank(shopAdvertisement.getPosition())) {
            lqw.eq(ShopAdvertisement::getPosition, shopAdvertisement.getPosition());
        }
        if (shopAdvertisement.getBeginTime() != null) {
            lqw.eq(ShopAdvertisement::getBeginTime, shopAdvertisement.getBeginTime());
        }
        if (shopAdvertisement.getEndTime() != null) {
            lqw.eq(ShopAdvertisement::getEndTime, shopAdvertisement.getEndTime());
        }
        if (StringUtils.isNotBlank(shopAdvertisement.getStatus())) {
            lqw.eq(ShopAdvertisement::getStatus, shopAdvertisement.getStatus());
        }
        if (shopAdvertisement.getSort() != null) {
            lqw.eq(ShopAdvertisement::getSort, shopAdvertisement.getSort());
        }
        if (StringUtils.isNotBlank(shopAdvertisement.getType())) {
            lqw.eq(ShopAdvertisement::getType, shopAdvertisement.getType());
        }
        if (StringUtils.isNotBlank(shopAdvertisement.getTypeContent())) {
            lqw.eq(ShopAdvertisement::getTypeContent, shopAdvertisement.getTypeContent());
        }
        List<ShopAdvertisement> list = iShopAdvertisementService.list(lqw);
        return getDataTable(list);
    }

    /**
     * 导出商城广告列表
     */
    @PreAuthorize("@ss.hasPermi('shop:advertisement:export')")
    @GetMapping("/export")
    public AjaxResult export(ShopAdvertisement shopAdvertisement) {
        LambdaQueryWrapper<ShopAdvertisement> lqw = new LambdaQueryWrapper<>(shopAdvertisement);
        List<ShopAdvertisement> list = iShopAdvertisementService.list(lqw);
        ExcelUtil<ShopAdvertisement> util = new ExcelUtil<>(ShopAdvertisement.class);
        return util.exportExcel(list, "advertisement");
    }

    /**
     * 获取商城广告详细信息
     */
    @PreAuthorize("@ss.hasPermi('shop:advertisement:query')")
    @GetMapping(value = "/{id}")
    public AjaxResult getInfo(@PathVariable("id") Long id) {
        return AjaxResult.success(iShopAdvertisementService.getById(id));
    }

    /**
     * 新增商城广告
     */
    @PreAuthorize("@ss.hasPermi('shop:advertisement:add')")
    @PostMapping
    public AjaxResult add(ShopAdvertisement shopAdvertisement, MultipartFile pictureFiles, MultipartFile pictureFilesPc) throws IOException {
        if (StringUtils.isNotNull(pictureFiles)) {
            String picture = FileUploadUtils.upload(RuoYiConfig.getProfile(), pictureFiles).replace("//", "/");
            shopAdvertisement.setPicture(picture);
        }
        if (StringUtils.isNotNull(pictureFilesPc)) {
            String picture = FileUploadUtils.upload(RuoYiConfig.getProfile(), pictureFilesPc).replace("//", "/");
            shopAdvertisement.setPcPicture(picture);
        }
        shopAdvertisement.setCreateTime(new Date());
        return toAjax(iShopAdvertisementService.save(shopAdvertisement) ? 1 : 0);
    }

    /**
     * 修改商城广告
     */
    @PreAuthorize("@ss.hasPermi('shop:advertisement:edit')")
    @PutMapping
    public AjaxResult edit(ShopAdvertisement shopAdvertisement, MultipartFile pictureFiles, MultipartFile pictureFilesPc) throws IOException {
        if (StringUtils.isNotNull(pictureFiles)) {
            String picture = FileUploadUtils.upload(RuoYiConfig.getProfile(), pictureFiles).replace("//", "/");
            shopAdvertisement.setPicture(picture);
        }
        if (StringUtils.isNotNull(pictureFilesPc)) {
            String picture = FileUploadUtils.upload(RuoYiConfig.getProfile(), pictureFilesPc).replace("//", "/");
            shopAdvertisement.setPcPicture(picture);
        }
        return toAjax(iShopAdvertisementService.updateById(shopAdvertisement) ? 1 : 0);
    }

    /**
     * 删除商城广告
     */
    @PreAuthorize("@ss.hasPermi('shop:advertisement:remove')")
    @DeleteMapping("/{ids}")
    public AjaxResult remove(@PathVariable Long[] ids) {
        return toAjax(iShopAdvertisementService.removeByIds(Arrays.asList(ids)) ? 1 : 0);
    }

    /**
     * 商城广告详细
     */
    @PreAuthorize("@ss.hasPermi('shop:advertisement:list')")
    @GetMapping(value = "/details/{id}")
    public AjaxResult details(@PathVariable("id") Long id) {
        return AjaxResult.success(iShopAdvertisementService.getById(id));
    }

    @GetMapping("/getShopBrand")
    public AjaxResult getShopBrandList() {
        return AjaxResult.success(iShopBrandService.list());
    }

    @GetMapping("/getAdvertisement")
    public AjaxResult getAdvertisementList() {
        return AjaxResult.success(iShopAdvertisementService.getShopAdvertisement());
    }

    /**
     * 人气推荐商品详细
     */
    @GetMapping(value = "/updateStatus")
    public AjaxResult updateStatus(String status, Long id) {
        return toAjax(iShopAdvertisementService.updateStatus(id, status));
    }

}
