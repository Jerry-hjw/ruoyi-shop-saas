package com.ruoyi.cms.controller;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.ruoyi.cms.domain.CmsNews;
import com.ruoyi.cms.service.ICmsNewsService;
import com.ruoyi.common.annotation.Log;
import com.ruoyi.common.core.controller.BaseController;
import com.ruoyi.common.core.domain.AjaxResult;
import com.ruoyi.common.core.domain.model.LoginUser;
import com.ruoyi.common.core.page.TableDataInfo;
import com.ruoyi.common.enums.BusinessType;
import com.ruoyi.common.enums.NewsEnums;
import com.ruoyi.common.utils.ServletUtils;
import com.ruoyi.common.utils.StringUtils;
import com.ruoyi.common.utils.poi.ExcelUtil;
import com.ruoyi.framework.web.service.TokenService;
import lombok.RequiredArgsConstructor;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;

import java.util.*;

/**
 * 【街市消息】Controller
 *
 * @author ruoyi
 * @date 2020-11-05
 */
@RequiredArgsConstructor(onConstructor_ = @Autowired)
@RestController
@RequestMapping("/cms/news" )
public class CmsNewsController extends BaseController {

    private final ICmsNewsService iCmsNewsService;

    private final TokenService tokenService;

//    private final ISysDictDataService iSysDictDataService;

    /**
     * 查询【街市消息】列表
     */
    @PreAuthorize("@ss.hasPermi('cms:news:list')")
    @GetMapping("/list")
    public TableDataInfo list(CmsNews cmsNews)
    {
        startPage();
        LambdaQueryWrapper<CmsNews> lqw = new LambdaQueryWrapper<CmsNews>();
        if (StringUtils.isNotEmpty(cmsNews.getStatus())){
            lqw.eq(CmsNews::getStatus,cmsNews.getStatus());
        }
        if (StringUtils.isNotEmpty(cmsNews.getStreetId())){
            lqw.eq(CmsNews::getStreetId,cmsNews.getStreetId());
        }
        if (StringUtils.isNotEmpty(cmsNews.getTitle())){
            lqw.apply("( 1 = 1");
            lqw.like(CmsNews::getTitle,cmsNews.getTitle());
            lqw.or();
            lqw.like(CmsNews::getTitleEn,cmsNews.getTitle());
            lqw.or();
            lqw.like(CmsNews::getTitlePt,cmsNews.getTitle());
            lqw.apply(" 1 = 1)");
        }
        if (StringUtils.isNotNull(cmsNews.getBeginTime())){
            lqw.ge(CmsNews::getBeginTime,cmsNews.getBeginTime());
            lqw.le(CmsNews::getBeginTime, cmsNews.getBeginTime());
        }
        if (StringUtils.isNotNull(cmsNews.getEndTime())){
            lqw.ge(CmsNews::getEndTime,cmsNews.getEndTime());
            lqw.le(CmsNews::getEndTime, cmsNews.getEndTime());
        }
        lqw.orderByDesc(CmsNews::getCreateTime);
        List<CmsNews> list = iCmsNewsService.list(lqw);
//        for (CmsNews cmsNews1 : list){
//            String streetId = cmsNews1.getStreetId();
//            MarketStreets marketStreets = iCmsNewsService.getStreetById(streetId);
//            if (marketStreets != null){
//                cmsNews1.setStreetId(marketStreets.getNameZh());
//            }
//        }
        return getDataTable(list);
    }

    /**
     * 导出【请填写功能名称】列表
     */
    @PreAuthorize("@ss.hasPermi('cms:news:export')" )
    @Log(title = "導出街市消息列表" , businessType = BusinessType.EXPORT)
    @GetMapping("/export" )
    public AjaxResult export(CmsNews cmsNews) {
        LambdaQueryWrapper<CmsNews> lqw = new LambdaQueryWrapper<CmsNews>(cmsNews);
        List<CmsNews> list = iCmsNewsService.list(lqw);
        for (CmsNews cmsNews1 : list){
            String status = cmsNews1.getStatus();
//            String streetId = cmsNews1.getStreetId();
            if ("0".equals(status)){
                cmsNews1.setStatus("發佈");
            }
            if ("1".equals(status)){
                cmsNews1.setStatus("下架");
            }
//            MarketStreets marketStreets = iCmsNewsService.getStreetById(streetId);
//            cmsNews1.setStreetId(marketStreets.getNameZh());

        }
        ExcelUtil<CmsNews> util = new ExcelUtil<CmsNews>(CmsNews. class);
        return util.exportExcel(list, "news" );
    }

    /**
     * 获取【请填写功能名称】详细信息
     */
    @PreAuthorize("@ss.hasPermi('cms:news:query')" )
    @GetMapping(value = "/{id}" )
    public AjaxResult getInfo(@PathVariable("id" ) Long id) {
        CmsNews cmsNews = iCmsNewsService.getById(id);
//        String streetId = cmsNews.getStreetId();
//        MarketStreets marketStreets = iCmsNewsService.getStreetById(streetId);
//        if (marketStreets != null){
//            cmsNews.setStreetId(marketStreets.getNameZh());
//        }
        return AjaxResult.success(cmsNews);
    }

    /**
     * 新增【请填写功能名称】
     */
    @PreAuthorize("@ss.hasPermi('cms:news:add')" )
    @Log(title = "新增街市消息" , businessType = BusinessType.INSERT)
    @PostMapping
    public AjaxResult add(@RequestBody CmsNews cmsNews) {
        cmsNews.setCreateTime(new Date());
        cmsNews.setUpdateTime(new Date());
        cmsNews.setUpdateBy(tokenService.getLoginUser(ServletUtils.getRequest()).getUsername());
        return toAjax(iCmsNewsService.save(cmsNews) ? 1 : 0);
    }

    /**
     * 修改【请填写功能名称】
     */
    @PreAuthorize("@ss.hasPermi('cms:news:edit')" )
    @Log(title = "修改街市消息" , businessType = BusinessType.UPDATE)
    @PutMapping
    public AjaxResult edit(@RequestBody CmsNews cmsNews) {
        LoginUser loginUser = tokenService.getLoginUser(ServletUtils.getRequest());
        cmsNews.setUpdateTime(new Date());
        cmsNews.setUpdateBy(loginUser.getUsername());
//        String streetId = cmsNews.getStreetId();
//        MarketStreets marketStreets = iCmsNewsService.getStreetByName(streetId);
//        if (marketStreets != null){
//            cmsNews.setStreetId(marketStreets.getId());
//        }
        return toAjax(iCmsNewsService.updateById(cmsNews) ? 1 : 0);
    }

    /**
     * 刪除【请填写功能名称】
     */
    @PreAuthorize("@ss.hasPermi('cms:news:remove')" )
    @Log(title = "刪除街市消息" , businessType = BusinessType.DELETE)
    @DeleteMapping("/{ids}" )
    public AjaxResult remove(@PathVariable Long[] ids) {
        return toAjax(iCmsNewsService.removeByIds(Arrays.asList(ids)) ? 1 : 0);
    }

//    @GetMapping("/streetsNameList")
//    public AjaxResult streetsNameList()
//    {
//        List<MarketStreets> marketStreets = iMarketStreetsService.list();
//        return AjaxResult.success(marketStreets);
//    }

    @GetMapping("/getNewsEnum")
    public AjaxResult getNewsEnum()
    {
        NewsEnums[] newsEnums = NewsEnums.values();
        List<Map<String,String>> mapList = new ArrayList<>();
        Map<String,String> map;
        for(NewsEnums enums : newsEnums){
            map = new HashMap<>();
            map.put("code",enums.getCode());
            map.put("name",enums.getName());
            mapList.add(map);
        }
        return AjaxResult.success(mapList);
    }

    /**
     * 修改【修改狀態】
     */
    @PreAuthorize("@ss.hasPermi('cms:news:changeStatus')")
    @Log(title = "修改街市消息狀態", businessType = BusinessType.UPDATE)
    @PutMapping("/{id}")
    public AjaxResult changeStatus(@PathVariable Long id, @RequestBody String status) {
        CmsNews cmsNews = this.iCmsNewsService.getById(id);
        cmsNews.setStatus(status);
        return toAjax(this.iCmsNewsService.updateById(cmsNews) ? 1 : 0);
    }

    /**
     * 【请填写功能名称】详细
     */
    @PreAuthorize("@ss.hasPermi('cms:news:details')")
    @GetMapping(value = "/details/{id}" )
    public AjaxResult details(@PathVariable("id" ) Long id) {
        CmsNews cmsNews = iCmsNewsService.getById(id);
//        String streetId = cmsNews.getStreetId();
//        MarketStreets street = iCmsNewsService.getStreetById(streetId);
//        String streetName = street.getNameZh();
//        cmsNews.setStreetId(streetName);
        String status = cmsNews.getStatus();
        if ("0".equals(status)){
            cmsNews.setStatus("未開始");
        }
        if ("1".equals(status)){
            cmsNews.setStatus("已開始");
        }
        if ("2".equals(status)){
            cmsNews.setStatus("暫停");
        }
        if("3".equals(status)){
            cmsNews.setStatus("已結束");
        }
        return AjaxResult.success(cmsNews);
    }

}



