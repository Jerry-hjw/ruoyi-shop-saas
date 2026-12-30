package com.ruoyi.shop.controller;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.ruoyi.common.annotation.Log;
import com.ruoyi.common.core.controller.BaseController;
import com.ruoyi.common.core.domain.AjaxResult;
import com.ruoyi.common.core.page.TableDataInfo;
import com.ruoyi.common.enums.BusinessType;
import com.ruoyi.common.utils.StringUtils;
import com.ruoyi.common.utils.poi.ExcelUtil;
import com.ruoyi.shop.domain.ShopMemberReceiveAddress;
import com.ruoyi.shop.service.IShopMemberReceiveAddressService;
import lombok.RequiredArgsConstructor;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;

import java.util.Arrays;
import java.util.List;

/**
 * 会员收货地址Controller
 *
 * @author ruoyi
 * @date 2021-03-09
 */
@RequiredArgsConstructor(onConstructor_ = @Autowired)
@RestController
@RequestMapping("/shop/memberReceiveAddress" )
public class ShopMemberReceiveAddressController extends BaseController {

    private final IShopMemberReceiveAddressService iShopMemberReceiveAddressService;

    /**
     * 查询会员收货地址列表
     */
    @PreAuthorize("@ss.hasPermi('shop:memberReceiveAddress:list')")
    @GetMapping("/list")
    public TableDataInfo list(ShopMemberReceiveAddress shopMemberReceiveAddress)
    {
        startPage();
        LambdaQueryWrapper<ShopMemberReceiveAddress> lqw = new LambdaQueryWrapper<>();
        if (StringUtils.isNotBlank(shopMemberReceiveAddress.getName())){
            lqw.like(ShopMemberReceiveAddress::getName ,shopMemberReceiveAddress.getName());
        }
        if (StringUtils.isNotBlank(shopMemberReceiveAddress.getPhoneNumber())){
            lqw.like(ShopMemberReceiveAddress::getPhoneNumber ,shopMemberReceiveAddress.getPhoneNumber());
        }
        if (shopMemberReceiveAddress.getDefaultStatus() != null){
            lqw.like(ShopMemberReceiveAddress::getDefaultStatus ,shopMemberReceiveAddress.getDefaultStatus());
        }
        if (StringUtils.isNotBlank(shopMemberReceiveAddress.getPostCode())){
            lqw.like(ShopMemberReceiveAddress::getPostCode ,shopMemberReceiveAddress.getPostCode());
        }
        if (StringUtils.isNotBlank(shopMemberReceiveAddress.getProvince())){
            lqw.like(ShopMemberReceiveAddress::getProvince ,shopMemberReceiveAddress.getProvince());
        }
        if (StringUtils.isNotBlank(shopMemberReceiveAddress.getCity())){
            lqw.like(ShopMemberReceiveAddress::getCity ,shopMemberReceiveAddress.getCity());
        }
        if (StringUtils.isNotBlank(shopMemberReceiveAddress.getRegion())){
            lqw.like(ShopMemberReceiveAddress::getRegion ,shopMemberReceiveAddress.getRegion());
        }
        if (StringUtils.isNotBlank(shopMemberReceiveAddress.getDetailAddress())){
            lqw.like(ShopMemberReceiveAddress::getDetailAddress ,shopMemberReceiveAddress.getDetailAddress());
        }
        List<ShopMemberReceiveAddress> list = iShopMemberReceiveAddressService.list(lqw);
        return getDataTable(list);
    }

    /**
     * 查询会员收货地址列表
     */
    @PreAuthorize("@ss.hasPermi('shop:memberReceiveAddress:list')")
    @GetMapping("/applyList")
    public TableDataInfo applyList()
    {
        logger.info("---------------进入这个方法-----------------");
        startPage();
        LambdaQueryWrapper<ShopMemberReceiveAddress> lqw = new LambdaQueryWrapper<>();
//        if (StringUtils.isNotBlank(shopMemberReceiveAddress.getName())){
//            lqw.like(ShopMemberReceiveAddress::getName ,shopMemberReceiveAddress.getName());
//        }
//        if (StringUtils.isNotBlank(shopMemberReceiveAddress.getPhoneNumber())){
//            lqw.like(ShopMemberReceiveAddress::getPhoneNumber ,shopMemberReceiveAddress.getPhoneNumber());
//        }
//        if (shopMemberReceiveAddress.getDefaultStatus() != null){
//            lqw.like(ShopMemberReceiveAddress::getDefaultStatus ,shopMemberReceiveAddress.getDefaultStatus());
//        }
//        if (StringUtils.isNotBlank(shopMemberReceiveAddress.getPostCode())){
//            lqw.like(ShopMemberReceiveAddress::getPostCode ,shopMemberReceiveAddress.getPostCode());
//        }
//        if (StringUtils.isNotBlank(shopMemberReceiveAddress.getProvince())){
//            lqw.like(ShopMemberReceiveAddress::getProvince ,shopMemberReceiveAddress.getProvince());
//        }
//        if (StringUtils.isNotBlank(shopMemberReceiveAddress.getCity())){
//            lqw.like(ShopMemberReceiveAddress::getCity ,shopMemberReceiveAddress.getCity());
//        }
//        if (StringUtils.isNotBlank(shopMemberReceiveAddress.getRegion())){
//            lqw.like(ShopMemberReceiveAddress::getRegion ,shopMemberReceiveAddress.getRegion());
//        }
//        if (StringUtils.isNotBlank(shopMemberReceiveAddress.getDetailAddress())){
//            lqw.like(ShopMemberReceiveAddress::getDetailAddress ,shopMemberReceiveAddress.getDetailAddress());
//        }
        List<ShopMemberReceiveAddress> list = iShopMemberReceiveAddressService.list(lqw);
        return getDataTable(list);
    }

    /**
     * 导出会员收货地址列表
     */
    @PreAuthorize("@ss.hasPermi('shop:memberReceiveAddress:export')" )
    @GetMapping("/export" )
    public AjaxResult export(ShopMemberReceiveAddress shopMemberReceiveAddress) {
        LambdaQueryWrapper<ShopMemberReceiveAddress> lqw = new LambdaQueryWrapper<>(shopMemberReceiveAddress);
        List<ShopMemberReceiveAddress> list = iShopMemberReceiveAddressService.list(lqw);
        ExcelUtil<ShopMemberReceiveAddress> util = new ExcelUtil<>(ShopMemberReceiveAddress.class);
        return util.exportExcel(list, "memberReceiveAddress" );
    }

    /**
     * 获取会员收货地址详细信息
     */
    @PreAuthorize("@ss.hasPermi('shop:memberReceiveAddress:query')" )
    @GetMapping(value = "/{id}" )
    public AjaxResult getInfo(@PathVariable("id" ) Long id) {
        return AjaxResult.success(iShopMemberReceiveAddressService.getById(id));
    }

    /**
     * 新增会员收货地址
     */
    @PreAuthorize("@ss.hasPermi('shop:memberReceiveAddress:add')" )
    @PostMapping
    public AjaxResult add(@RequestBody ShopMemberReceiveAddress shopMemberReceiveAddress) {
        return toAjax(iShopMemberReceiveAddressService.save(shopMemberReceiveAddress) ? 1 : 0);
    }

    /**
     * 修改会员收货地址
     */
    @PreAuthorize("@ss.hasPermi('shop:memberReceiveAddress:edit')" )
    @PutMapping
    public AjaxResult edit(@RequestBody ShopMemberReceiveAddress shopMemberReceiveAddress) {
        return toAjax(iShopMemberReceiveAddressService.updateById(shopMemberReceiveAddress) ? 1 : 0);
    }

    /**
     * 删除会员收货地址
     */
    @PreAuthorize("@ss.hasPermi('shop:memberReceiveAddress:remove')" )
    @DeleteMapping("/{ids}" )
    public AjaxResult remove(@PathVariable Long[] ids) {
        return toAjax(iShopMemberReceiveAddressService.removeByIds(Arrays.asList(ids)) ? 1 : 0);
    }

    /**
     * 会员收货地址详细
     */
    @PreAuthorize("@ss.hasPermi('shop:memberReceiveAddress:list')" )
    @GetMapping(value = "/details/{id}" )
    public AjaxResult details(@PathVariable("id" ) Long id) {
        return AjaxResult.success(iShopMemberReceiveAddressService.getById(id));
    }
}
