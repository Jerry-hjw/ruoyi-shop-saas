package com.ruoyi.shop.controller;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.ruoyi.common.annotation.Log;
import com.ruoyi.common.core.controller.BaseController;
import com.ruoyi.common.core.domain.AjaxResult;
import com.ruoyi.common.core.page.TableDataInfo;
import com.ruoyi.common.enums.BusinessType;
import com.ruoyi.common.utils.poi.ExcelUtil;
import com.ruoyi.shop.domain.ShopCompanyAddress;
import com.ruoyi.shop.service.IShopCompanyAddressService;
import lombok.RequiredArgsConstructor;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;

import java.util.Arrays;
import java.util.List;

/**
 * 公司收发货地址Controller
 *
 * @author ruoyi
 * @date 2021-03-10
 */
@RequiredArgsConstructor(onConstructor_ = @Autowired)
@RestController
@RequestMapping("/shop/address" )
public class ShopCompanyAddressController extends BaseController {

    private final IShopCompanyAddressService iShopCompanyAddressService;

    /**
     * 查询公司收发货地址列表
     */
    @PreAuthorize("@ss.hasPermi('shop:address:list')")
    @GetMapping("/list")
    public TableDataInfo list()
    {
        startPage();
        LambdaQueryWrapper<ShopCompanyAddress> lqw = new LambdaQueryWrapper<>();
//        if (StringUtils.isNotBlank(shopCompanyAddress.getAddressName())){
//            lqw.like(ShopCompanyAddress::getAddressName ,shopCompanyAddress.getAddressName());
//        }
//        if (shopCompanyAddress.getSendStatus() != null){
//            lqw.like(ShopCompanyAddress::getSendStatus ,shopCompanyAddress.getSendStatus());
//        }
//        if (shopCompanyAddress.getReceiveStatus() != null){
//            lqw.like(ShopCompanyAddress::getReceiveStatus ,shopCompanyAddress.getReceiveStatus());
//        }
//        if (StringUtils.isNotBlank(shopCompanyAddress.getName())){
//            lqw.like(ShopCompanyAddress::getName ,shopCompanyAddress.getName());
//        }
//        if (StringUtils.isNotBlank(shopCompanyAddress.getPhone())){
//            lqw.like(ShopCompanyAddress::getPhone ,shopCompanyAddress.getPhone());
//        }
//        if (StringUtils.isNotBlank(shopCompanyAddress.getProvince())){
//            lqw.like(ShopCompanyAddress::getProvince ,shopCompanyAddress.getProvince());
//        }
//        if (StringUtils.isNotBlank(shopCompanyAddress.getCity())){
//            lqw.like(ShopCompanyAddress::getCity ,shopCompanyAddress.getCity());
//        }
//        if (StringUtils.isNotBlank(shopCompanyAddress.getRegion())){
//            lqw.like(ShopCompanyAddress::getRegion ,shopCompanyAddress.getRegion());
//        }
//        if (StringUtils.isNotBlank(shopCompanyAddress.getDetailAddress())){
//            lqw.like(ShopCompanyAddress::getDetailAddress ,shopCompanyAddress.getDetailAddress());
//        }
        List<ShopCompanyAddress> list = iShopCompanyAddressService.list(lqw);
        return getDataTable(list);
    }

    /**
     * 导出公司收发货地址列表
     */
    @PreAuthorize("@ss.hasPermi('system:address:export')" )
    @Log(title = "公司收发货地址" , businessType = BusinessType.EXPORT)
    @GetMapping("/export" )
    public AjaxResult export(ShopCompanyAddress shopCompanyAddress) {
        LambdaQueryWrapper<ShopCompanyAddress> lqw = new LambdaQueryWrapper<>(shopCompanyAddress);
        List<ShopCompanyAddress> list = iShopCompanyAddressService.list(lqw);
        ExcelUtil<ShopCompanyAddress> util = new ExcelUtil<>(ShopCompanyAddress.class);
        return util.exportExcel(list, "address" );
    }

    /**
     * 获取公司收发货地址详细信息
     */
    @PreAuthorize("@ss.hasPermi('system:address:query')" )
    @GetMapping(value = "/{id}" )
    public AjaxResult getInfo(@PathVariable("id" ) Long id) {
        return AjaxResult.success(iShopCompanyAddressService.getById(id));
    }

    /**
     * 新增公司收发货地址
     */
    @PreAuthorize("@ss.hasPermi('system:address:add')" )
    @Log(title = "公司收发货地址" , businessType = BusinessType.INSERT)
    @PostMapping
    public AjaxResult add(@RequestBody ShopCompanyAddress shopCompanyAddress) {
        return toAjax(iShopCompanyAddressService.save(shopCompanyAddress) ? 1 : 0);
    }

    /**
     * 修改公司收发货地址
     */
    @PreAuthorize("@ss.hasPermi('system:address:edit')" )
    @Log(title = "公司收发货地址" , businessType = BusinessType.UPDATE)
    @PutMapping
    public AjaxResult edit(@RequestBody ShopCompanyAddress shopCompanyAddress) {
        return toAjax(iShopCompanyAddressService.updateById(shopCompanyAddress) ? 1 : 0);
    }

    /**
     * 删除公司收发货地址
     */
    @PreAuthorize("@ss.hasPermi('system:address:remove')" )
    @Log(title = "公司收发货地址" , businessType = BusinessType.DELETE)
    @DeleteMapping("/{ids}" )
    public AjaxResult remove(@PathVariable Long[] ids) {
        return toAjax(iShopCompanyAddressService.removeByIds(Arrays.asList(ids)) ? 1 : 0);
    }

    /**
     * 公司收发货地址详细
     */
    @PreAuthorize("@ss.hasPermi('system:address:list')" )
    @GetMapping(value = "/details/{id}" )
    public AjaxResult details(@PathVariable("id" ) Long id) {
        return AjaxResult.success(iShopCompanyAddressService.getById(id));
    }
}
