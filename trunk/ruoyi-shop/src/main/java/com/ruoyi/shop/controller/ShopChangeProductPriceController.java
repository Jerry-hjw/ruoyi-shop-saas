package com.ruoyi.shop.controller;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.ruoyi.common.core.controller.BaseController;
import com.ruoyi.common.core.domain.AjaxResult;
import com.ruoyi.common.core.domain.model.LoginUser;
import com.ruoyi.common.core.page.TableDataInfo;
import com.ruoyi.common.utils.poi.ExcelUtil;
import com.ruoyi.framework.web.service.TokenService;
import com.ruoyi.shop.domain.ShopChangeProductPrice;
import com.ruoyi.shop.form.ShopChangeProductPriceForm;
import com.ruoyi.shop.model.ShopProductChangePriceDetailExport;
import com.ruoyi.shop.service.IShopChangeProductPriceDetailService;
import com.ruoyi.shop.service.IShopChangeProductPriceService;
import lombok.RequiredArgsConstructor;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.multipart.MultipartFile;

import javax.servlet.http.HttpServletRequest;
import java.util.List;

/**
 * 调价单Controller
 *
 * @author ruoyi
 * @date 2022-02-14
 */
@RequiredArgsConstructor(onConstructor_ = @Autowired)
@RestController
@RequestMapping("/shop/changeProductPrice")
public class ShopChangeProductPriceController extends BaseController {

    private final IShopChangeProductPriceService changeProductPriceService;
    private final IShopChangeProductPriceDetailService changeProductPriceDetailService;
    private final TokenService tokenService;

    /**
     * 查询调价单列表
     */
    @PreAuthorize("@ss.hasPermi('shop:changeProductPrice:list')")
    @GetMapping("/list")
    public TableDataInfo list(ShopChangeProductPriceForm queryForm) {
        startPage();
        return getDataTable(this.changeProductPriceService.getModelListByForm(queryForm));
    }

    /**
     * 导出调价单列表
     */
    @PreAuthorize("@ss.hasPermi('shop:changeProductPrice:export')")
    @GetMapping("/export")
    public AjaxResult export(ShopChangeProductPrice shopChangeProductPrice) {
        LambdaQueryWrapper<ShopChangeProductPrice> lqw = new LambdaQueryWrapper<>(shopChangeProductPrice);
        List<ShopChangeProductPrice> list = this.changeProductPriceService.list(lqw);
        ExcelUtil<ShopChangeProductPrice> util = new ExcelUtil<>(ShopChangeProductPrice.class);
        return util.exportExcel(list, "changeProductPrice");
    }

    /**
     * 导出调价单商品列表
     */
    @PreAuthorize("@ss.hasPermi('shop:changeProductPriceDetail:export')")
    @GetMapping("/exportChangeProductPriceDetail/{id}")
    public AjaxResult exportChangeProductPriceDetail(@PathVariable Long id) {
        List<ShopProductChangePriceDetailExport> list = this.changeProductPriceService.getExportChangeProductPrice(id);
        ExcelUtil<ShopProductChangePriceDetailExport> util = new ExcelUtil<>(ShopProductChangePriceDetailExport.class);
        return util.exportExcel(list, "changeProductPriceDetail");
    }

    /**
     * 获取调价单详细信息
     */
    @PreAuthorize("@ss.hasPermi('shop:changeProductPrice:query')")
    @GetMapping(value = "/{id}")
    public AjaxResult getInfo(@PathVariable("id") Long id) {
        return AjaxResult.success(this.changeProductPriceDetailService.getDetailListById(id));
    }


    /**
     * 新增调价单
     */
    @PostMapping
    @Transactional(rollbackFor = Exception.class)
    public AjaxResult add(@RequestBody ShopChangeProductPriceForm form, HttpServletRequest request) {
        LoginUser loginUser = this.tokenService.getLoginUser(request);
        return AjaxResult.success(this.changeProductPriceService.createChangeProductPrice(form, loginUser.getUser().getId()));
    }

    /**
     * 调价单详细
     */
    @GetMapping(value = "/details/{id}")
    public AjaxResult details(@PathVariable("id") Long id) {
        return AjaxResult.success(this.changeProductPriceService.getById(id));
    }

    /**
     * 【审批】调价单
     */
    @GetMapping("/check")
    public AjaxResult check(ShopChangeProductPriceForm form, HttpServletRequest request) {
        LoginUser loginUser = this.tokenService.getLoginUser(request);
        return AjaxResult.success(this.changeProductPriceService.checkChangeProductPrice(form, loginUser));
    }

    /**
     * 【导入】调价商品
     */
    @RequestMapping("/import")
    public AjaxResult importItemNo(MultipartFile file, Integer warehouseType) {
        return AjaxResult.success(this.changeProductPriceService.importProductPriceExcel(file, warehouseType));
    }

    /**
     * 【修改】调价单
     */
    @PutMapping
    public AjaxResult edit(@RequestBody ShopChangeProductPriceForm form) {
        return toAjax(this.changeProductPriceService.updateChangeProductPrice(form));
    }

    /**
     * 获取改价单第三层数据
     */
    @GetMapping(value = "/changePriceDetails")
    public AjaxResult getChangePriceFormData(ShopChangeProductPriceForm queryForm) {
        return AjaxResult.success(this.changeProductPriceService.getChangePriceFormData(queryForm));
    }

    /*
     * 查询调价单
     *
     */
/*    @GetMapping("/query")
    public AjaxResult queryPriceObj(ShopChangeProductPriceForm query){
        return AjaxResult.success(this.changeProductPriceService.getDetailModelByQuery(query));
    }*/

    /*
     * 更新改价单
     */

    /*@PutMapping("/update")
    public AjaxResult update(@RequestBody ShopChangeProductPriceForm form){
        return toAjax(this.changeProductPriceService.(form));
    }*/

    /**
     * 调价记录
     */
    @GetMapping("/findAll")
    public TableDataInfo queryList(ShopChangeProductPriceForm queryForm) {
        startPage();
        return getDataTable(this.changeProductPriceService.getDataByQuery(queryForm));
    }

    /**
     * 获取商品成本价
     */
    /*@GetMapping("/getUnitCost")
    public AjaxResult getUnitCost(ShopChangeProductPriceForm queryForm){
        return AjaxResult.success(this.changeProductPriceService.getUnitCost(queryForm));
    }*/

}
