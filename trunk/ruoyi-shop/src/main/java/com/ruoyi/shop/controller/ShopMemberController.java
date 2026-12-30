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
import com.ruoyi.shop.domain.ShopDistributor;
import com.ruoyi.shop.domain.ShopMember;
import com.ruoyi.shop.domain.ShopMemberLevel;
import com.ruoyi.shop.domain.ShopPromoter;
import com.ruoyi.shop.model.MemberIntegrationExport;
import com.ruoyi.shop.model.ShopMemberModel;
import com.ruoyi.shop.service.IShopDistributorService;
import com.ruoyi.shop.service.IShopMemberLevelService;
import com.ruoyi.shop.service.IShopMemberService;
import com.ruoyi.shop.service.IShopPromoterService;
import lombok.RequiredArgsConstructor;
import org.apache.commons.lang3.time.DateUtils;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.multipart.MultipartFile;

import java.io.IOException;
import java.text.DecimalFormat;
import java.util.*;

/**
 * 商城会员Controller
 *
 * @author ruoyi
 * @date 2021-03-09
 */
@RequiredArgsConstructor(onConstructor_ = @Autowired)
@RestController
@RequestMapping("/shop/member" )
public class ShopMemberController extends BaseController {

    private final IShopMemberService iShopMemberService;
    private final IShopMemberLevelService shopMemberLevelService;
    private final IShopDistributorService shopDistributorService;
    private final IShopPromoterService shopPromoterService;

    /**
     * 查询商城会员列表
     */
    @PreAuthorize("@ss.hasPermi('shop:member:list')")
    @GetMapping("/list")
    public TableDataInfo list(ShopMemberModel queryForm) {
        startPage();

        List<ShopMember> list = iShopMemberService.findListByQuery(queryForm);

        return getDataTable(list);
    }

    /**
     * 导出商城会员列表
     */
    @PreAuthorize("@ss.hasPermi('shop:member:export')" )
    @GetMapping("/export" )
    public AjaxResult export(ShopMemberModel queryForm) {
        /*LambdaQueryWrapper<ShopMember> lqw = new LambdaQueryWrapper<>();
        if (StringUtils.isNotBlank(shopMember.getUsername())) {
            lqw.like(ShopMember::getUsername, shopMember.getUsername());
        }
        if (StringUtils.isNotBlank(shopMember.getPhone())) {
            lqw.like(ShopMember::getPhone, shopMember.getPhone());
        }
        if (StringUtils.isNotBlank(shopMember.getNickname())) {
            lqw.like(ShopMember::getNickname, shopMember.getNickname());
        }
        if (StringUtils.isNotNull(shopMember.getReferralCode())) {
            lqw.eq(ShopMember::getReferralCode, shopMember.getReferralCode());
        }
        lqw.orderByDesc(ShopMember::getCreateTime);
        List<ShopMember> list = iShopMemberService.list(lqw);*/
        List<ShopMember> list = iShopMemberService.findListByQuery(queryForm);

        ExcelUtil<ShopMember> util = new ExcelUtil<ShopMember>(ShopMember. class);
        return util.exportExcel(list, "member" );
    }

    /**
     * 获取商城会员详细信息
     */
    @PreAuthorize("@ss.hasPermi('shop:member:query')" )
    @GetMapping(value = "/{id}" )
    public AjaxResult getInfo(@PathVariable("id" ) Long id) {
        ShopMember shopMember = iShopMemberService.getById(id);
        if (shopMember.getReferralCode() != null){
            LambdaQueryWrapper<ShopDistributor> lambdaQueryWrapper = new LambdaQueryWrapper<>();
            lambdaQueryWrapper.eq(ShopDistributor::getDistributorCode,shopMember.getReferralCode());
            List<ShopDistributor> shopDistributors = shopDistributorService.list(lambdaQueryWrapper);
            ShopDistributor shopDistributor = shopDistributors.get(0);
            shopMember.setDistributorName(shopDistributor.getName());
        }

        return AjaxResult.success(shopMember);
    }

    /**
     * 新增商城会员
     */
    @PreAuthorize("@ss.hasPermi('shop:member:add')")
    @PostMapping
    public AjaxResult add(ShopMember shopMember, MultipartFile iconFiles) throws IOException {
        if(iShopMemberService.checkExistByPhone(shopMember.getPhone())){
            return AjaxResult.error("该手机号已被注册");
        }
        if(iShopMemberService.checkExistByUsername(shopMember.getUsername())){
            return AjaxResult.error("该用户名已被注册");
        }
        if (StringUtils.isNotNull(iconFiles)) {
            String icon = FileUploadUtils.upload(RuoYiConfig.getProfile(), iconFiles).replace("//", "/");
            shopMember.setIcon(icon);
        }
        shopMember.setCreateTime(new Date());
        ShopMemberLevel shopMemberLevel = shopMemberLevelService.getById(shopMember.getMemberLevelId());
        shopMember.setIntegration(0L);
        shopMember.setHistoryIntegration(shopMemberLevel.getGrowthPoint() == null ? 0L : shopMemberLevel.getGrowthPoint());
        return toAjax(iShopMemberService.save(shopMember) ? 1 : 0);
    }

    /**
     * 修改商城会员
     */
    @PreAuthorize("@ss.hasPermi('shop:member:edit')")
    @PutMapping
    public AjaxResult edit(ShopMember shopMember, MultipartFile iconFiles) throws IOException {
        if (StringUtils.isNotNull(iconFiles)) {
            String icon = FileUploadUtils.upload(RuoYiConfig.getProfile(), iconFiles).replace("//", "/");
            shopMember.setIcon(icon);
        }
        return toAjax(iShopMemberService.updateById(shopMember) ? 1 : 0);
    }

    /**
     * 删除商城会员
     */
    @PreAuthorize("@ss.hasPermi('shop:member:remove')" )
    @DeleteMapping("/{ids}" )
    public AjaxResult remove(@PathVariable Long[] ids) {
        return toAjax(iShopMemberService.removeByIds(Arrays.asList(ids)) ? 1 : 0);
    }

    /**
     * 商城会员详细
     */
    @PreAuthorize("@ss.hasPermi('shop:member:list')" )
    @GetMapping(value = "/details/{id}" )
    public AjaxResult details(@PathVariable("id" ) Long id) {
        ShopMember shopMember = iShopMemberService.getById(id);
       String  referralCode = shopMember.getReferralCode();
        ShopDistributor shopDistributor;
        if (referralCode != null){
            if ( referralCode.length()==6) {
                LambdaQueryWrapper<ShopDistributor> lambdaQueryWrapper = new LambdaQueryWrapper<>();
                lambdaQueryWrapper.eq(ShopDistributor::getDistributorCode, shopMember.getReferralCode());
                List<ShopDistributor> shopDistributors = shopDistributorService.list(lambdaQueryWrapper);
                shopDistributor = shopDistributors.get(0);
                shopMember.setDistributorName(shopDistributor.getName());
            }else {
                LambdaQueryWrapper<ShopPromoter> lqw = new LambdaQueryWrapper<>();
                lqw.eq(ShopPromoter::getPromotionCode, shopMember.getReferralCode());
                ShopPromoter shopPromoter = shopPromoterService.getOne(lqw);
                shopMember.setPromoterId(shopPromoter.getId());
                shopMember.setPromoterName(shopPromoter.getName());
                shopDistributor = shopDistributorService.getOne(new LambdaQueryWrapper<ShopDistributor>()
                        .eq(ShopDistributor::getId, shopPromoter.getDistributorId()));
                shopMember.setDistributorName(shopDistributor.getName());
            }

        }
        return AjaxResult.success(shopMember);
    }

    @GetMapping(value = "/getMemberLevel")
    public AjaxResult getMemberLevel(){
        return AjaxResult.success(iShopMemberService.getMemberLevel());
    }

    /**
     * 状态修改
     */
    @PreAuthorize("@ss.hasPermi('shop:member:edit')")
    @PutMapping("/changeStatus")
    public AjaxResult changeStatus(@RequestBody ShopMember shopMember)
    {
        return toAjax(iShopMemberService.updateById(shopMember) ? 1 : 0);
    }

    /**
     * 根据：用户名，手机搜索
     * @param keyword
     * @return
     */
    @RequestMapping(value = "/simpleList", method = RequestMethod.GET)
    @ResponseBody
    public AjaxResult getList(String keyword) {
        LambdaQueryWrapper<ShopMember> lqw = new LambdaQueryWrapper<>();
        lqw.like(ShopMember::getUsername, keyword);
        lqw.or();
        lqw.like(ShopMember::getPhone, keyword);
        return AjaxResult.success(this.iShopMemberService.list(lqw));
    }

    @GetMapping("/getRecommendMember")
    public TableDataInfo getRecommendMember(ShopMember shopMember)
    {
        startPage();
//        LambdaQueryWrapper<ShopMember> lqw = new LambdaQueryWrapper<ShopMember>();
//        if (StringUtils.isNotBlank(shopMember.getUsername())){
//            lqw.like(ShopMember::getUsername ,shopMember.getUsername());
//        }
//        if (StringUtils.isNotBlank(shopMember.getPhone())){
//            lqw.like(ShopMember::getPhone ,shopMember.getPhone());
//        }
//        if (StringUtils.isNotBlank(shopMember.getNickname())){
//            lqw.like(ShopMember::getNickname ,shopMember.getNickname());
//        }
//        if (beginTime != null) { // 會員創建時間開始
//            lqw.ge(ShopMember::getCreateTime , DateUtils.truncate(beginTime, Calendar.DATE));
//        }
//        if (endTime != null) { // 會員創建時間結束
//            lqw.lt(ShopMember::getCreateTime , DateUtils.ceiling(endTime, Calendar.DATE));
//        }
//        if (StringUtils.isNotNull(shopMember.getReferralCode())){
//            lqw.eq(ShopMember::getReferralCode,shopMember.getReferralCode());
//        }
//        lqw.orderByDesc(true,ShopMember::getCreateTime);
        List<ShopMember> list = iShopMemberService.getRecommendMember(shopMember);
        logger.info("----------排序之后的数据------------"+list.toString());
        return getDataTable(list);
    }

    @PreAuthorize("@ss.hasPermi('shop:member:export')" )
    @GetMapping("/exportIntegration" )
    public AjaxResult exportIntegration(ShopMember shopMember, Date beginTime, Date endTime) {

        LambdaQueryWrapper<ShopMember> lqw = new LambdaQueryWrapper<>();
        if (StringUtils.isNotBlank(shopMember.getUsername())) {
            lqw.like(ShopMember::getUsername, shopMember.getUsername());
        }
        if (StringUtils.isNotBlank(shopMember.getPhone())) {
            lqw.like(ShopMember::getPhone, shopMember.getPhone());
        }
        if (StringUtils.isNotBlank(shopMember.getNickname())) {
            lqw.like(ShopMember::getNickname, shopMember.getNickname());
        }
        if (beginTime != null) { // 會員創建時間開始
            lqw.ge(ShopMember::getCreateTime , DateUtils.truncate(beginTime, Calendar.DATE));
        }
        if (endTime != null) { // 會員創建時間結束
            lqw.lt(ShopMember::getCreateTime , DateUtils.ceiling(endTime, Calendar.DATE));
        }
        if (StringUtils.isNotNull(shopMember.getReferralCode())) {
            lqw.eq(ShopMember::getReferralCode, shopMember.getReferralCode());
        }
        lqw.orderByDesc(ShopMember::getCreateTime);
        List<ShopMember> list = iShopMemberService.list(lqw);
        List<MemberIntegrationExport> memberIntegrationExports = new ArrayList<>();
        for (ShopMember member : list){
            MemberIntegrationExport memberIntegrationExport = new MemberIntegrationExport();
            DecimalFormat decimalFormat = new DecimalFormat("###,###");
            memberIntegrationExport.setCreateTime(member.getCreateTime());
            memberIntegrationExport.setHistoryIntegration(decimalFormat.format(member.getHistoryIntegration()));
            memberIntegrationExport.setIntegration(decimalFormat.format(member.getIntegration()));
            memberIntegrationExport.setPhone(member.getPhone());
            memberIntegrationExport.setUsername(member.getUsername());
            memberIntegrationExports.add(memberIntegrationExport);
        }
        ExcelUtil<MemberIntegrationExport> util = new ExcelUtil<MemberIntegrationExport>(MemberIntegrationExport. class);
        return util.exportExcel(memberIntegrationExports, "integration" );
    }

    /**
     * 手动认证修改
     */
    @PreAuthorize("@ss.hasPermi('shop:member:edit')")
    @PutMapping("/changeManualInput")
    public AjaxResult changeManualInput(@RequestBody ShopMember shopMember)
    {
        return toAjax(iShopMemberService.updateById(shopMember) ? 1 : 0);
    }
}
