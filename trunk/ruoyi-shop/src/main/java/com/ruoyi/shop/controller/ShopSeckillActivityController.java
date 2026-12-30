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
import com.ruoyi.shop.domain.ShopSeckillActivity;
import com.ruoyi.shop.service.IShopSeckillActivityService;
import lombok.RequiredArgsConstructor;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.multipart.MultipartFile;

import java.io.IOException;
import java.util.Arrays;
import java.util.List;

/**
 * seckillActivityController
 *
 * @author ruoyi
 * @date 2020-12-14
 */
@RequiredArgsConstructor(onConstructor_ = @Autowired)
@RestController
@RequestMapping("/shop/seckillActivity" )
public class ShopSeckillActivityController extends BaseController {

    private final IShopSeckillActivityService iShopSeckillActivityService;

    /**
     * 查询seckillActivity列表
     */
    @PreAuthorize("@ss.hasPermi('shop:seckillActivity:list')")
    @GetMapping("/list")
    public TableDataInfo list(ShopSeckillActivity shopSeckillActivity)
    {
        startPage();
        LambdaQueryWrapper<ShopSeckillActivity> lqw = new LambdaQueryWrapper<>();
        if (StringUtils.isNotNull(shopSeckillActivity.getStatus())){
            lqw.eq(ShopSeckillActivity::getStatus,shopSeckillActivity.getStatus());
        }
        if (StringUtils.isNotNull(shopSeckillActivity.getBeginTime())){
            lqw.like(ShopSeckillActivity::getBeginTime,shopSeckillActivity.getBeginTime());
        }
        if (StringUtils.isNotNull(shopSeckillActivity.getEndTime())){
            lqw.like(ShopSeckillActivity::getEndTime,shopSeckillActivity.getEndTime());
        }
        if (StringUtils.isNotNull(shopSeckillActivity.getTitle())){
            lqw.like(ShopSeckillActivity::getTitle,shopSeckillActivity.getTitle());
        }
        if (StringUtils.isNotNull(shopSeckillActivity.getSort())){
            lqw.eq(ShopSeckillActivity::getSort,shopSeckillActivity.getSort());
        }
        List<ShopSeckillActivity> list = iShopSeckillActivityService.list(lqw);
        return getDataTable(list);
    }

    /**
     * 导出seckillActivity列表
     */
    @PreAuthorize("@ss.hasPermi('shop:seckillActivity:export')" )
    @Log(title = "導出秒殺活動" , businessType = BusinessType.EXPORT)
    @GetMapping("/export" )
    public AjaxResult export(ShopSeckillActivity shopSeckillActivity) {
        LambdaQueryWrapper<ShopSeckillActivity> lqw = new LambdaQueryWrapper<>(shopSeckillActivity);
        List<ShopSeckillActivity> list = iShopSeckillActivityService.list(lqw);
        ExcelUtil<ShopSeckillActivity> util = new ExcelUtil<>(ShopSeckillActivity.class);
        return util.exportExcel(list, "seckillActivity" );
    }

    /**
     * 获取seckillActivity详细信息
     */
    @PreAuthorize("@ss.hasPermi('shop:seckillActivity:query')" )
    @GetMapping(value = "/{id}" )
    public AjaxResult getInfo(@PathVariable("id" ) Long id) {
        return AjaxResult.success(iShopSeckillActivityService.getById(id));
    }

    /**
     * 新增seckillActivity
     */
    @PreAuthorize("@ss.hasPermi('shop:seckillActivity:add')" )
    @Log(title = "新增秒殺活動" , businessType = BusinessType.INSERT)
    @PostMapping
    public AjaxResult add(ShopSeckillActivity shopSeckillActivity, MultipartFile logoFiles,MultipartFile bigPicFiles) throws IOException {

        if (StringUtils.isNotNull(logoFiles)){
            String logo = FileUploadUtils.upload(RuoYiConfig.getProfile(),logoFiles);
            shopSeckillActivity.setLogo(logo);
        }
        if (StringUtils.isNotNull(bigPicFiles)){
            String bigPic = FileUploadUtils.upload(RuoYiConfig.getProfile(),bigPicFiles);
            shopSeckillActivity.setBigPic(bigPic);
        }
        return toAjax(iShopSeckillActivityService.save(shopSeckillActivity) ? 1 : 0);
    }

    /**
     * 修改seckillActivity
     */
    @PreAuthorize("@ss.hasPermi('shop:seckillActivity:edit')" )
    @Log(title = "修改秒殺活動" , businessType = BusinessType.UPDATE)
    @PutMapping
    public AjaxResult edit(ShopSeckillActivity shopSeckillActivity, MultipartFile logoFiles,MultipartFile bigPicFiles) throws IOException {
        if (StringUtils.isNotNull(logoFiles)){
            String logo = FileUploadUtils.upload(RuoYiConfig.getProfile(),logoFiles);
            shopSeckillActivity.setLogo(logo);
        }
        if (StringUtils.isNotNull(bigPicFiles)){
            String bigPic = FileUploadUtils.upload(RuoYiConfig.getProfile(),bigPicFiles);
            shopSeckillActivity.setBigPic(bigPic);
        }
        return toAjax(iShopSeckillActivityService.updateById(shopSeckillActivity) ? 1 : 0);
    }

    /**
     * 删除seckillActivity
     */
    @PreAuthorize("@ss.hasPermi('shop:seckillActivity:remove')" )
    @Log(title = "刪除秒殺活動" , businessType = BusinessType.DELETE)
    @DeleteMapping("/{ids}" )
    public AjaxResult remove(@PathVariable Long[] ids) {
        return toAjax(iShopSeckillActivityService.removeByIds(Arrays.asList(ids)) ? 1 : 0);
    }

    /**
     * seckillActivity详细
     */
    @PreAuthorize("@ss.hasPermi('shop:seckillActivity:list')" )
    @GetMapping(value = "/details/{id}" )
    public AjaxResult details(@PathVariable("id" ) Long id) {
        return AjaxResult.success(iShopSeckillActivityService.getById(id));
    }

    @PutMapping(value = "/changeStatus")
    public AjaxResult changeStatus(@RequestBody ShopSeckillActivity shopSeckillActivity){
        return toAjax(iShopSeckillActivityService.updateById(shopSeckillActivity) ? 1:0);
    }
}
