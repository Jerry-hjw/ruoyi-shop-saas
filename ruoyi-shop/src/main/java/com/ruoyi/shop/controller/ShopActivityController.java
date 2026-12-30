package com.ruoyi.shop.controller;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.ruoyi.common.annotation.Log;
import com.ruoyi.common.config.RuoYiConfig;
import com.ruoyi.common.core.controller.BaseController;
import com.ruoyi.common.core.domain.AjaxResult;
import com.ruoyi.common.core.page.TableDataInfo;
import com.ruoyi.common.enums.ActivityAuditStatusEnums;
import com.ruoyi.common.enums.BusinessType;
import com.ruoyi.common.enums.ShopActivityStatusEnums;
import com.ruoyi.common.utils.DateUtils;
import com.ruoyi.common.utils.StringUtils;
import com.ruoyi.common.utils.file.FileUploadUtils;
import com.ruoyi.shop.domain.ShopActivity;
import com.ruoyi.shop.service.IShopActivityService;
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
 * secondkillActivityController
 *
 * @author ruoyi
 * @date 2020-12-14
 */
@RequiredArgsConstructor(onConstructor_ = @Autowired)
@RestController
@RequestMapping("/shop/activity")
public class ShopActivityController extends BaseController {

    private final IShopActivityService iShopActivityService;

    /**
     * 查询secondkillActivity列表
     */
    @PreAuthorize("@ss.hasPermi('shop:activity:list')")
    @GetMapping("/list")
    public TableDataInfo list(ShopActivity shopActivity)
    {
        startPage();
        LambdaQueryWrapper<ShopActivity> lqw = new LambdaQueryWrapper<>();
        if (StringUtils.isNotNull(shopActivity.getStatus())){
            lqw.eq(ShopActivity::getStatus,shopActivity.getStatus());
        }
        if (StringUtils.isNotNull(shopActivity.getBeginTime())){
            lqw.eq(ShopActivity::getBeginTime, DateUtils.parseDateToStr(DateUtils.YYYY_MM_DD_HH_MM_SS,shopActivity.getBeginTime()));
        }
        if (StringUtils.isNotNull(shopActivity.getEndTime())){
            lqw.eq(ShopActivity::getEndTime,DateUtils.parseDateToStr(DateUtils.YYYY_MM_DD_HH_MM_SS,shopActivity.getEndTime()));
        }
        if (StringUtils.isNotNull(shopActivity.getTitle())){
            lqw.like(ShopActivity::getTitle,shopActivity.getTitle());
        }
        if (StringUtils.isNotNull(shopActivity.getSort())){
            lqw.eq(ShopActivity::getSort,shopActivity.getSort());
        }
        lqw.orderBy(true,false,ShopActivity::getCreateTime);
        List<ShopActivity> list = iShopActivityService.list(lqw);
        return getDataTable(list);
    }

    /*
     * 导出secondkillActivity列表
     */
//    @PreAuthorize("@ss.hasPermi('shop:activity:export')" )
//    @Log(title = "導出秒殺活動" , businessType = BusinessType.EXPORT)
//    @GetMapping("/export" )
//    public AjaxResult export(ShopSecondkillActivity shopSecondkillActivity) {
//        LambdaQueryWrapper<ShopSecondkillActivity> lqw = new LambdaQueryWrapper<ShopSecondkillActivity>(shopSecondkillActivity);
//        List<ShopSecondkillActivity> list = iShopActivityService.list(lqw);
//        ExcelUtil<ShopSecondkillActivity> util = new ExcelUtil<ShopSecondkillActivity>(ShopSecondkillActivity. class);
//        return util.exportExcel(list, "secondkillActivity" );
//    }

    /**
     * 获取Activity详细信息
     */
    @PreAuthorize("@ss.hasPermi('shop:activity:query')" )
    @GetMapping(value = "/{id}" )
    public AjaxResult getInfo(@PathVariable("id" ) Long id) {
        return AjaxResult.success(iShopActivityService.getById(id));
    }

    /**
     * 新增secondkillActivity
     */
    @PreAuthorize("@ss.hasPermi('shop:activity:add')")
    @Log(title = "新增精选活动", businessType = BusinessType.INSERT)
    @PostMapping
    public AjaxResult add(ShopActivity shopActivity, MultipartFile logoFiles, MultipartFile bigPicFiles, MultipartFile pcBigPicFiles) throws IOException {
        if (StringUtils.isNotNull(logoFiles)) {
            String logo = FileUploadUtils.upload(RuoYiConfig.getProfile(), logoFiles).replace("//", "/");
            shopActivity.setLogo(logo);
        }
        if (StringUtils.isNotNull(bigPicFiles)) {
            String bigPic = FileUploadUtils.upload(RuoYiConfig.getProfile(), bigPicFiles).replace("//", "/");
            shopActivity.setBigPic(bigPic);
        }
        if (StringUtils.isNotNull(pcBigPicFiles)) {
            String bigPic = FileUploadUtils.upload(RuoYiConfig.getProfile(), pcBigPicFiles).replace("//", "/");
            shopActivity.setPcBigPic(bigPic);
        }
        shopActivity.setCreateTime(new Date());
        return toAjax(iShopActivityService.save(shopActivity) ? 1 : 0);
    }

    /**
     * 修改secondkillActivity
     */
    @PreAuthorize("@ss.hasPermi('shop:activity:edit')")
    @Log(title = "修改精选活动", businessType = BusinessType.UPDATE)
    @PutMapping
    public AjaxResult edit(ShopActivity shopActivity, MultipartFile logoFiles, MultipartFile bigPicFiles, MultipartFile pcBigPicFiles) throws IOException {
        if (StringUtils.isNotNull(logoFiles)) {
            String logo = FileUploadUtils.upload(RuoYiConfig.getProfile(), logoFiles).replace("//", "/");
            shopActivity.setLogo(logo);
        }
        if (StringUtils.isNotNull(bigPicFiles)) {
            String bigPic = FileUploadUtils.upload(RuoYiConfig.getProfile(), bigPicFiles).replace("//", "/");
            shopActivity.setBigPic(bigPic);
        }
        if (StringUtils.isNotNull(pcBigPicFiles)) {
            String bigPic = FileUploadUtils.upload(RuoYiConfig.getProfile(), pcBigPicFiles).replace("//", "/");
            shopActivity.setPcBigPic(bigPic);
        }
        return toAjax(iShopActivityService.updateById(shopActivity) ? 1 : 0);
    }

    /**
     * 删除secondkillActivity
     */
    @PreAuthorize("@ss.hasPermi('shop:activity:remove')" )
    @Log(title = "刪除精选活动" , businessType = BusinessType.DELETE)
    @DeleteMapping("/{ids}" )
    public AjaxResult remove(@PathVariable Long[] ids) {
        return toAjax(iShopActivityService.removeByIds(Arrays.asList(ids)) ? 1 : 0);
    }

    /**
     * secondkillActivity详细
     */
    @PreAuthorize("@ss.hasPermi('shop:activity:list')" )
    @GetMapping(value = "/details/{id}" )
    public AjaxResult details(@PathVariable("id" ) Long id) {
        return AjaxResult.success(iShopActivityService.getById(id));
    }

    @PutMapping(value = "/changeStatus")
    public AjaxResult changeStatus(@RequestBody ShopActivity shopActivity){
        return toAjax(iShopActivityService.updateById(shopActivity) ? 1:0);
    }

    /**
     * 修改secondkillActivity
     */
    @PreAuthorize("@ss.hasPermi('shop:activity:edit')")
    @RequestMapping(value = "/audit", method = RequestMethod.PUT)
    public synchronized AjaxResult audit(ShopActivity shopActivity, MultipartFile logoFiles, MultipartFile bigPicFiles, MultipartFile pcBigPicFiles) throws IOException {




        if (StringUtils.isNotNull(logoFiles)) {
            String logo = FileUploadUtils.upload(RuoYiConfig.getProfile(), logoFiles).replace("//", "/");
            shopActivity.setLogo(logo);
        }
        if (StringUtils.isNotNull(bigPicFiles)) {
            String bigPic = FileUploadUtils.upload(RuoYiConfig.getProfile(), bigPicFiles).replace("//", "/");
            shopActivity.setBigPic(bigPic);
        }
        if (StringUtils.isNotNull(pcBigPicFiles)) {
            String bigPic = FileUploadUtils.upload(RuoYiConfig.getProfile(), pcBigPicFiles).replace("//", "/");
            shopActivity.setPcBigPic(bigPic);
        }
        ShopActivity oldShopActivity = iShopActivityService.getById(shopActivity.getId());
        if (!ActivityAuditStatusEnums.toBeReviewed.getCode().equals(oldShopActivity.getAuditStatus())) {
            return AjaxResult.error("该活动已审核，请勿重复审核");
        }
        if (ActivityAuditStatusEnums.approved.getCode().equals(shopActivity.getAuditStatus())) {
            Boolean checkResult = iShopActivityService.checkProductPublishStatus(shopActivity.getId());
            if (checkResult) {
                return AjaxResult.error("该活动存在已下架的商品，请处理后再重试");
            }
            int count = iShopActivityService.getProductStockIsZero(oldShopActivity.getId());
            if (count > 0) {
                return AjaxResult.error("该活动存在现有库存为0的商品，请处理后再重试");
            }
        }
        return toAjax(iShopActivityService.activityAudit(shopActivity) ? 1 : 0);
    }

    @PreAuthorize("@ss.hasPermi('shop:activity:edit')")
    @RequestMapping(value = "/updateActivityOffShelf", method = RequestMethod.PUT)
    public synchronized AjaxResult updateActivityOffShelf(ShopActivity shopActivity, MultipartFile logoFiles, MultipartFile bigPicFiles, MultipartFile pcBigPicFiles) throws IOException {
        if (StringUtils.isNotNull(logoFiles)) {
            String logo = FileUploadUtils.upload(RuoYiConfig.getProfile(), logoFiles).replace("//", "/");
            shopActivity.setLogo(logo);
        }
        if (StringUtils.isNotNull(bigPicFiles)) {
            String bigPic = FileUploadUtils.upload(RuoYiConfig.getProfile(), bigPicFiles).replace("//", "/");
            shopActivity.setBigPic(bigPic);
        }
        if (StringUtils.isNotNull(pcBigPicFiles)) {
            String bigPic = FileUploadUtils.upload(RuoYiConfig.getProfile(), pcBigPicFiles).replace("//", "/");
            shopActivity.setPcBigPic(bigPic);
        }
        ShopActivity oldShopActivity = iShopActivityService.getById(shopActivity.getId());
        if (ShopActivityStatusEnums.THE_END.getCode().equals(oldShopActivity.getStatus())) {
            return AjaxResult.error("该活动已结束，请勿重复下架");
        }
        return toAjax(iShopActivityService.activityOffShelf(shopActivity) ? 1 : 0);
    }


    /**
     * 复制精选活动
     */
    @PreAuthorize("@ss.hasPermi('shop:activity:copy')" )
    @GetMapping(value = "/copyActivity/{id}" )
    public AjaxResult copyActivity(@PathVariable("id" ) Long id) {
        ShopActivity activity = iShopActivityService.getById(id);
        if (activity == null) {
            return AjaxResult.error("该活动不存在");
        }
        iShopActivityService.doCopyActivity(activity);
        return AjaxResult.success();
    }
}
