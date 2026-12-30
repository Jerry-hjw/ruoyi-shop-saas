package com.ruoyi.shop.controller;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.ruoyi.common.annotation.Log;
import com.ruoyi.common.core.controller.BaseController;
import com.ruoyi.common.core.domain.AjaxResult;
import com.ruoyi.common.core.page.TableDataInfo;
import com.ruoyi.common.enums.BusinessType;
import com.ruoyi.common.utils.StringUtils;
import com.ruoyi.common.utils.poi.ExcelUtil;
import com.ruoyi.shop.domain.ShopKycInfo;
import com.ruoyi.shop.service.IShopKycInfoService;
import lombok.RequiredArgsConstructor;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;

import java.util.Arrays;
import java.util.List;

/**
 * 实名注册Controller
 *
 * @author ruoyi
 * @date 2021-03-16
 */
@RequiredArgsConstructor(onConstructor_ = @Autowired)
@RestController
@RequestMapping("/system/info" )
public class ShopKycInfoController extends BaseController {

    private final IShopKycInfoService iShopKycInfoService;

    /**
     * 查询实名注册列表
     */
    @PreAuthorize("@ss.hasPermi('system:info:list')")
    @GetMapping("/list")
    public TableDataInfo list(ShopKycInfo shopKycInfo)
    {
        startPage();
        LambdaQueryWrapper<ShopKycInfo> lqw = new LambdaQueryWrapper<>();
        if (StringUtils.isNotBlank(shopKycInfo.getRealName())){
            lqw.like(ShopKycInfo::getRealName ,shopKycInfo.getRealName());
        }
        if (StringUtils.isNotBlank(shopKycInfo.getCardNumber())){
            lqw.like(ShopKycInfo::getCardNumber ,shopKycInfo.getCardNumber());
        }
//        if (shopKycInfo.getAddtime() != null){
//            lqw.like(ShopKycInfo::getAddtime ,shopKycInfo.getAddtime());
//        }
        if (shopKycInfo.getDefaultSelected() != null){
            lqw.like(ShopKycInfo::getDefaultSelected ,shopKycInfo.getDefaultSelected());
        }
        if (shopKycInfo.getMemberId() != null){
            lqw.like(ShopKycInfo::getMemberId ,shopKycInfo.getMemberId());
        }
        List<ShopKycInfo> list = iShopKycInfoService.list(lqw);
        return getDataTable(list);
    }

    /**
     * 导出实名注册列表
     */
    @PreAuthorize("@ss.hasPermi('system:info:export')" )
    @Log(title = "实名注册" , businessType = BusinessType.EXPORT)
    @GetMapping("/export" )
    public AjaxResult export(ShopKycInfo shopKycInfo) {
        LambdaQueryWrapper<ShopKycInfo> lqw = new LambdaQueryWrapper<>(shopKycInfo);
        List<ShopKycInfo> list = iShopKycInfoService.list(lqw);
        ExcelUtil<ShopKycInfo> util = new ExcelUtil<>(ShopKycInfo.class);
        return util.exportExcel(list, "info" );
    }

    /**
     * 获取实名注册详细信息
     */
    @PreAuthorize("@ss.hasPermi('system:info:query')" )
    @GetMapping(value = "/{id}" )
    public AjaxResult getInfo(@PathVariable("id" ) Long id) {
        return AjaxResult.success(iShopKycInfoService.getById(id));
    }

    /**
     * 新增实名注册
     */
    @PreAuthorize("@ss.hasPermi('system:info:add')" )
    @Log(title = "实名注册" , businessType = BusinessType.INSERT)
    @PostMapping
    public AjaxResult add(@RequestBody ShopKycInfo shopKycInfo) {
        return toAjax(iShopKycInfoService.save(shopKycInfo) ? 1 : 0);
    }

    /**
     * 修改实名注册
     */
    @PreAuthorize("@ss.hasPermi('system:info:edit')" )
    @Log(title = "实名注册" , businessType = BusinessType.UPDATE)
    @PutMapping
    public AjaxResult edit(@RequestBody ShopKycInfo shopKycInfo) {
        return toAjax(iShopKycInfoService.updateById(shopKycInfo) ? 1 : 0);
    }

    /**
     * 删除实名注册
     */
    @PreAuthorize("@ss.hasPermi('system:info:remove')" )
    @Log(title = "实名注册" , businessType = BusinessType.DELETE)
    @DeleteMapping("/{ids}" )
    public AjaxResult remove(@PathVariable Long[] ids) {
        return toAjax(iShopKycInfoService.removeByIds(Arrays.asList(ids)) ? 1 : 0);
    }

    /**
     * 实名注册详细
     */
    @PreAuthorize("@ss.hasPermi('system:info:list')" )
    @GetMapping(value = "/details/{id}" )
    public AjaxResult details(@PathVariable("id" ) Long id) {
        return AjaxResult.success(iShopKycInfoService.getById(id));
    }
}
