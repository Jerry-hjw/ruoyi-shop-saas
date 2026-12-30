package com.ruoyi.shop.controller;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.ruoyi.common.annotation.Log;
import com.ruoyi.common.core.controller.BaseController;
import com.ruoyi.common.core.domain.AjaxResult;
import com.ruoyi.common.core.page.TableDataInfo;
import com.ruoyi.common.enums.BusinessType;
import com.ruoyi.common.utils.StringUtils;
import com.ruoyi.common.utils.poi.ExcelUtil;
import com.ruoyi.model.domain.ErpInventory;
import com.ruoyi.erp.service.IErpInventoryService;
import com.ruoyi.shop.domain.ShopSkuStock;
import com.ruoyi.shop.model.NoSkuERPModel;
import com.ruoyi.shop.model.SkuStockERPModel;
import com.ruoyi.shop.service.IShopSkuStockService;
import com.ruoyi.system.service.ISysConfigService;
import lombok.RequiredArgsConstructor;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;

import java.util.Arrays;
import java.util.List;

/**
 * sku的库存Controller
 *
 * @author ruoyi
 * @date 2020-12-22
 */
@RequiredArgsConstructor(onConstructor_ = @Autowired)
@RestController
@RequestMapping("/shop/stock" )
public class ShopSkuStockController extends BaseController {

    private final IShopSkuStockService iShopSkuStockService;

    private final ISysConfigService iSysConfigService;

    private final IErpInventoryService erpInventoryService;

    /**
     * 查询sku的库存列表
     */
//    @PreAuthorize("@ss.hasPermi('shop:stock:list')")
    @GetMapping("/list")
    public TableDataInfo list(ShopSkuStock shopSkuStock)
    {
        startPage();
        LambdaQueryWrapper<ShopSkuStock> lqw = new LambdaQueryWrapper<>();
        List<ShopSkuStock> list = iShopSkuStockService.list(lqw);
        return getDataTable(list);
    }


    /**
     * 查询sku的库存列表
     */
//    @PreAuthorize("@ss.hasPermi('shop:stock:list')")
    @GetMapping("/getList")
    public AjaxResult getList()
    {
        LambdaQueryWrapper<ShopSkuStock> lqw = new LambdaQueryWrapper<>();
        List<ShopSkuStock> list = iShopSkuStockService.list(lqw);
        return AjaxResult.success(list);
    }

    /**
     * 查询sku的库存列表
     */
    @GetMapping("/list/{pid}")
    public TableDataInfo listByPid(@PathVariable("pid") Long pid,String keyword)
    {
        startPage();
        LambdaQueryWrapper<ShopSkuStock> lqw = new LambdaQueryWrapper<>();
        lqw.eq(ShopSkuStock::getProductId,pid);
        if(StringUtils.isNotEmpty(keyword)){
            lqw.like(ShopSkuStock::getSkuCode,keyword);
        }
        String isOpenStock = iSysConfigService.getConfigValueByConfigKey("shop.erp.stock.isOpen");
        if("true".equals(isOpenStock)){
            List<SkuStockERPModel> models = iShopSkuStockService.erpList(pid,keyword);
            return getDataTable(models);
        }
        List<ShopSkuStock> list = iShopSkuStockService.list(lqw);
        return getDataTable(list);
    }

    /**
     * 查询sku的库存列表
     */
    @GetMapping("/listNoSpecByPid/{pid}")
    public AjaxResult listNoSpecByPid(@PathVariable("pid") Long pid)
    {
        startPage();
        String isOpenStock = iSysConfigService.getConfigValueByConfigKey("shop.erp.stock.isOpen");
        if("true".equals(isOpenStock)){
            List<NoSkuERPModel> models = iShopSkuStockService.erpList(pid);
            return AjaxResult.success(models);
        }
        return AjaxResult.success();
    }

    /**
     * 导出sku的库存列表
     */
    @PreAuthorize("@ss.hasPermi('shop:stock:export')" )
    @GetMapping("/export" )
    public AjaxResult export(ShopSkuStock shopSkuStock) {
        LambdaQueryWrapper<ShopSkuStock> lqw = new LambdaQueryWrapper<>(shopSkuStock);
        List<ShopSkuStock> list = iShopSkuStockService.list(lqw);
        ExcelUtil<ShopSkuStock> util = new ExcelUtil<>(ShopSkuStock.class);
        return util.exportExcel(list, "stock" );
    }

    /**
     * 获取sku的库存详细信息
     */
    @PreAuthorize("@ss.hasPermi('shop:stock:query')" )
    @GetMapping(value = "/{id}" )
    public AjaxResult getInfo(@PathVariable("id" ) Long id) {
        return AjaxResult.success(iShopSkuStockService.getById(id));
    }

    /**
     * 新增sku的库存
     */
    @PreAuthorize("@ss.hasPermi('shop:stock:add')" )
    @PostMapping
    public AjaxResult add(@RequestBody ShopSkuStock shopSkuStock) {
        return toAjax(iShopSkuStockService.save(shopSkuStock) ? 1 : 0);
    }

    /**
     * 修改sku的库存
     */
    @PreAuthorize("@ss.hasPermi('shop:stock:edit')" )
    @PutMapping
    public AjaxResult edit(@RequestBody ShopSkuStock shopSkuStock) {
        return toAjax(iShopSkuStockService.updateById(shopSkuStock) ? 1 : 0);
    }

    /**
     * 删除sku的库存
     */
    @PreAuthorize("@ss.hasPermi('shop:stock:remove')" )
    @DeleteMapping("/{ids}" )
    public AjaxResult remove(@PathVariable Long[] ids) {
        return toAjax(iShopSkuStockService.removeByIds(Arrays.asList(ids)) ? 1 : 0);
    }

    /**
     * sku的库存详细
     */
//    @PreAuthorize("@ss.hasPermi('shop:stock:list')" )
    @GetMapping(value = "/details/{id}" )
    public AjaxResult details(@PathVariable("id" ) Long id) {
        return AjaxResult.success(iShopSkuStockService.getById(id));
    }

    @RequestMapping(value ="/updateList/{pid}",method = RequestMethod.POST)
    @ResponseBody
    public AjaxResult updateList(@PathVariable Long pid,@RequestBody List<ShopSkuStock> skuStockList){
        boolean re = iShopSkuStockService.updateList(pid,skuStockList);
        return this.toAjax(re);
    }

    @RequestMapping(value ="/updateNoSpecList/{pid}",method = RequestMethod.POST)
    @ResponseBody
    public AjaxResult updateNoSpecList(@PathVariable Long pid,@RequestBody List<NoSkuERPModel> noSkuERPModelList){
        boolean re = iShopSkuStockService.updateNoSpecList(pid,noSkuERPModelList);
        return this.toAjax(re);
    }

    @RequestMapping(value ="/checkIsWarehousing/{id}",method = RequestMethod.GET)
    @ResponseBody
    public AjaxResult checkIsWarehousing(@PathVariable Long id){
        if(id == null){
            return AjaxResult.error("未找到skuId");
        }
        ShopSkuStock shopSkuStock = iShopSkuStockService.getById(id);
        if(shopSkuStock == null){
            return AjaxResult.error("未找到sku相应记录");
        }
        List<ErpInventory> getInventoryByWarehouseType = erpInventoryService.getInventoryByWarehouseType(shopSkuStock.getWarehouseType(),shopSkuStock.getProductId(),shopSkuStock.getId());
        if(getInventoryByWarehouseType.size() > 0){
            return AjaxResult.error("当前规格已入库，不可删除");
        }
        return AjaxResult.success();
    }
}
