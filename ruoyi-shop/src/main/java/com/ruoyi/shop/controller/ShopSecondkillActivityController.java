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
import com.ruoyi.common.utils.poi.ExcelUtil;
import com.ruoyi.shop.domain.ShopSecondkillActivity;
import com.ruoyi.shop.domain.ShopSecondkillActivityTime;
import com.ruoyi.shop.service.IShopSecondkillActivityService;
import com.ruoyi.shop.service.IShopSecondkillActivityTimeService;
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
@RequestMapping("/shop/secondkillActivity" )
public class ShopSecondkillActivityController extends BaseController {

    private final IShopSecondkillActivityService iShopSecondkillActivityService;

    private final IShopSecondkillActivityTimeService shopSecondkillActivityTimeService;

    /**
     * 查询secondkillActivity列表
     */
    @PreAuthorize("@ss.hasPermi('shop:seckillActivity:list')")
    @GetMapping("/list")
    public TableDataInfo list(ShopSecondkillActivity shopSecondkillActivity)
    {
        startPage();
        LambdaQueryWrapper<ShopSecondkillActivity> lqw = new LambdaQueryWrapper<>();
        if (StringUtils.isNotNull(shopSecondkillActivity.getStatus())){
            lqw.eq(ShopSecondkillActivity::getStatus,shopSecondkillActivity.getStatus());
        }
        if (StringUtils.isNotNull(shopSecondkillActivity.getBeginDate())){
            lqw.eq(ShopSecondkillActivity::getBeginDate, DateUtils.dateTime(shopSecondkillActivity.getBeginDate()));
        }
        if (StringUtils.isNotNull(shopSecondkillActivity.getEndDate())){
            lqw.eq(ShopSecondkillActivity::getEndDate,DateUtils.dateTime(shopSecondkillActivity.getEndDate()));
        }
        if (StringUtils.isNotNull(shopSecondkillActivity.getTitle())){
            lqw.like(ShopSecondkillActivity::getTitle,shopSecondkillActivity.getTitle());
        }
        if (StringUtils.isNotNull(shopSecondkillActivity.getSort())){
            lqw.eq(ShopSecondkillActivity::getSort,shopSecondkillActivity.getSort());
        }
        lqw.orderBy(true,false,ShopSecondkillActivity::getCreateTime);
        List<ShopSecondkillActivity> list = iShopSecondkillActivityService.list(lqw);
        return getDataTable(list);
    }

    /**
     * 导出secondkillActivity列表
     */
    @PreAuthorize("@ss.hasPermi('shop:seckillActivity:export')" )
    @Log(title = "導出秒殺活動" , businessType = BusinessType.EXPORT)
    @GetMapping("/export" )
    public AjaxResult export(ShopSecondkillActivity shopSecondkillActivity) {
        LambdaQueryWrapper<ShopSecondkillActivity> lqw = new LambdaQueryWrapper<>(shopSecondkillActivity);
        List<ShopSecondkillActivity> list = iShopSecondkillActivityService.list(lqw);
        ExcelUtil<ShopSecondkillActivity> util = new ExcelUtil<>(ShopSecondkillActivity.class);
        return util.exportExcel(list, "secondkillActivity" );
    }

    /**
     * 获取secondkillActivity详细信息
     */
    @PreAuthorize("@ss.hasPermi('shop:seckillActivity:query')" )
    @GetMapping(value = "/{id}" )
    public AjaxResult getInfo(@PathVariable("id" ) Long id) {
        return AjaxResult.success(iShopSecondkillActivityService.getById(id));
    }

    /**
     * 新增secondkillActivity
     */
    @PreAuthorize("@ss.hasPermi('shop:seckillActivity:add')" )
    @Log(title = "新增秒殺活動" , businessType = BusinessType.INSERT)
    @PostMapping
    public AjaxResult add(ShopSecondkillActivity shopSecondkillActivity, MultipartFile logoFiles,MultipartFile bigPicFiles) throws IOException {
        if(!iShopSecondkillActivityService.getCheckActivityTime(shopSecondkillActivity)){
            return AjaxResult.error("该活动时间不能与其他活动时间重叠");
        }
        if (StringUtils.isNotNull(logoFiles)){
            String logo = FileUploadUtils.upload(RuoYiConfig.getProfile(),logoFiles).replace("//","/");
            shopSecondkillActivity.setLogo(logo);
        }
        if (StringUtils.isNotNull(bigPicFiles)){
            String bigPic = FileUploadUtils.upload(RuoYiConfig.getProfile(),bigPicFiles).replace("//","/");
            shopSecondkillActivity.setBigPic(bigPic);
        }
        shopSecondkillActivity.setCreateTime(new Date());
        return toAjax(iShopSecondkillActivityService.save(shopSecondkillActivity) ? 1 : 0);
    }

    /**
     * 修改secondkillActivity
     */
    @PreAuthorize("@ss.hasPermi('shop:seckillActivity:edit')" )
    @Log(title = "修改秒殺活動" , businessType = BusinessType.UPDATE)
    @PutMapping
    public AjaxResult edit(ShopSecondkillActivity shopSecondkillActivity, MultipartFile logoFiles,MultipartFile bigPicFiles) throws IOException {
        if (shopSecondkillActivity.getBeginDate() != null || shopSecondkillActivity.getEndDate() != null){
            if(!iShopSecondkillActivityService.getCheckActivityTime(shopSecondkillActivity)){
                return AjaxResult.error("该活动时间不能与其他活动时间重叠");
            }
        }
        if (StringUtils.isNotNull(logoFiles)){
            String logo = FileUploadUtils.upload(RuoYiConfig.getProfile(),logoFiles).replace("//","/");
            shopSecondkillActivity.setLogo(logo);
        }
        if (StringUtils.isNotNull(bigPicFiles)){
            String bigPic = FileUploadUtils.upload(RuoYiConfig.getProfile(),bigPicFiles).replace("//","/");
            shopSecondkillActivity.setBigPic(bigPic);
        }
        //更新对应时间状态
        if(StringUtils.isNotEmpty(shopSecondkillActivity.getStatus())){
            shopSecondkillActivityTimeService.updateStatusByAcId(shopSecondkillActivity.getStatus(),shopSecondkillActivity.getId());
        }
        return toAjax(iShopSecondkillActivityService.updateById(shopSecondkillActivity) ? 1 : 0);
    }

    @PreAuthorize("@ss.hasPermi('shop:seckillActivity:edit')" )
    @Log(title = "修改秒殺活動" , businessType = BusinessType.UPDATE)
    @RequestMapping(value = "/updateActivityOffShelf",method = RequestMethod.PUT)
    public synchronized AjaxResult updateActivityOffShelf(ShopSecondkillActivity shopSecondkillActivity, MultipartFile logoFiles,MultipartFile bigPicFiles) throws IOException {
        if (StringUtils.isNotNull(logoFiles)){
            String logo = FileUploadUtils.upload(RuoYiConfig.getProfile(),logoFiles).replace("//","/");
            shopSecondkillActivity.setLogo(logo);
        }
        if (StringUtils.isNotNull(bigPicFiles)){
            String bigPic = FileUploadUtils.upload(RuoYiConfig.getProfile(),bigPicFiles).replace("//","/");
            shopSecondkillActivity.setBigPic(bigPic);
        }
        ShopSecondkillActivity oldShopActivity = iShopSecondkillActivityService.getById(shopSecondkillActivity.getId());
        if(ShopActivityStatusEnums.THE_END.getCode().equals(oldShopActivity.getStatus())){
            return AjaxResult.error("该活动已结束，请勿重复下架");
        }
        return toAjax(iShopSecondkillActivityService.activityOffShelf(shopSecondkillActivity) ? 1 : 0);
    }

    /**
     * 删除secondkillActivity
     */
    @PreAuthorize("@ss.hasPermi('shop:seckillActivity:remove')" )
    @Log(title = "刪除秒殺活動" , businessType = BusinessType.DELETE)
    @DeleteMapping("/{ids}" )
    public AjaxResult remove(@PathVariable Long[] ids) {
        return toAjax(iShopSecondkillActivityService.removeByIds(Arrays.asList(ids)) ? 1 : 0);
    }

    /**
     * secondkillActivity详细
     */
    @PreAuthorize("@ss.hasPermi('shop:seckillActivity:list')" )
    @GetMapping(value = "/details/{id}" )
    public AjaxResult details(@PathVariable("id" ) Long id) {
        return AjaxResult.success(iShopSecondkillActivityService.getById(id));
    }

    @PutMapping(value = "/changeStatus")
    public AjaxResult changeStatus(@RequestBody ShopSecondkillActivity shopSecondkillActivity){
        return toAjax(iShopSecondkillActivityService.updateById(shopSecondkillActivity) ? 1:0);
    }

    /**
     * 修改secondkillActivity
     */
    @PreAuthorize("@ss.hasPermi('shop:seckillActivity:edit')")
    @RequestMapping(value = "/audit", method = RequestMethod.PUT)
    public synchronized AjaxResult audit(ShopSecondkillActivity shopActivity, MultipartFile logoFiles, MultipartFile bigPicFiles) throws IOException {
        if (StringUtils.isNotNull(logoFiles)) {
            String logo = FileUploadUtils.upload(RuoYiConfig.getProfile(), logoFiles).replace("//", "/");
            shopActivity.setLogo(logo);
        }
        if (StringUtils.isNotNull(bigPicFiles)) {
            String bigPic = FileUploadUtils.upload(RuoYiConfig.getProfile(), bigPicFiles).replace("//", "/");
            shopActivity.setBigPic(bigPic);
        }
        ShopSecondkillActivity oldShopActivity = iShopSecondkillActivityService.getById(shopActivity.getId());
        if (!ActivityAuditStatusEnums.toBeReviewed.getCode().equals(oldShopActivity.getAuditStatus())) {
            return AjaxResult.error("该活动已审核，请勿重复审核");
        }
        if (ActivityAuditStatusEnums.approved.getCode().equals(shopActivity.getAuditStatus())) {
            Boolean checkResult = iShopSecondkillActivityService.checkProductPublishStatus(shopActivity.getId());
            if (checkResult) {
                return AjaxResult.error("该活动存在已下架的商品，请处理后再重试");
            }
            List<ShopSecondkillActivityTime> timeList = shopSecondkillActivityTimeService.list(new LambdaQueryWrapper<ShopSecondkillActivityTime>()
                    .eq(ShopSecondkillActivityTime::getActivityId, oldShopActivity.getId()));
            if (timeList != null && timeList.size() > 0) {
                for (ShopSecondkillActivityTime time : timeList) {
                    int count = shopSecondkillActivityTimeService.getProductStockIsZero(time.getId());
                    if (count > 0) {
                        return AjaxResult.error("该活动存在现有库存为0的商品，请处理后再重试");
                    }
                }
            }
        }
        return toAjax(iShopSecondkillActivityService.activityAudit(shopActivity) ? 1 : 0);
    }

    /**
     * 复制秒杀活动
     */
    @PreAuthorize("@ss.hasPermi('shop:seckillActivity:copy')" )
    @GetMapping(value = "/copySpikeActivity/{id}" )
    public AjaxResult copyActivity(@PathVariable("id" ) Long id) {
        ShopSecondkillActivity secondkillActivity = iShopSecondkillActivityService.getById(id);
        if (secondkillActivity == null) {
            return AjaxResult.error("该秒杀活动不存在");
        }
        iShopSecondkillActivityService.copySpikeActivity(secondkillActivity);
        return AjaxResult.success();
    }
}
