package com.ruoyi.shop.controller;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.ruoyi.common.annotation.Log;
import com.ruoyi.common.core.controller.BaseController;
import com.ruoyi.common.core.domain.AjaxResult;
import com.ruoyi.common.core.page.TableDataInfo;
import com.ruoyi.common.enums.ActivityAuditStatusEnums;
import com.ruoyi.common.enums.BusinessType;
import com.ruoyi.common.utils.poi.ExcelUtil;
import com.ruoyi.shop.domain.ShopMemberComment;
import com.ruoyi.shop.service.IShopIntegrationChangeHistoryService;
import com.ruoyi.shop.service.IShopMemberCommentService;
import lombok.RequiredArgsConstructor;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;

import java.util.Arrays;
import java.util.List;

/**
 * 商品评论Controller
 *
 * @author ruoyi
 * @date 2021-06-02
 */
@RequiredArgsConstructor(onConstructor_ = @Autowired)
@RestController
@RequestMapping("/shop/comment" )
public class ShopMemberCommentController extends BaseController {

    private final IShopMemberCommentService iShopMemberCommentService;

    private final IShopIntegrationChangeHistoryService shopIntegrationChangeHistoryService;

    /**
     * 查询商品评论列表
     */
    @PreAuthorize("@ss.hasPermi('shop:comment:list')")
    @GetMapping("/list")
    public TableDataInfo list(ShopMemberComment shopMemberComment)
    {
        startPage();
//        LambdaQueryWrapper<ShopMemberComment> lqw = new LambdaQueryWrapper<ShopMemberComment>();
        List<ShopMemberComment> list = iShopMemberCommentService.getShopMemberComment(shopMemberComment);
        return getDataTable(list);
    }

    /**
     * 导出商品评论列表
     */
    @PreAuthorize("@ss.hasPermi('shop:comment:export')" )
    @Log(title = "商品评论" , businessType = BusinessType.EXPORT)
    @GetMapping("/export" )
    public AjaxResult export(ShopMemberComment shopMemberComment) {
        LambdaQueryWrapper<ShopMemberComment> lqw = new LambdaQueryWrapper<>(shopMemberComment);
        List<ShopMemberComment> list = iShopMemberCommentService.list(lqw);
        ExcelUtil<ShopMemberComment> util = new ExcelUtil<>(ShopMemberComment.class);
        return util.exportExcel(list, "comment" );
    }

    /**
     * 获取商品评论详细信息
     */
    @PreAuthorize("@ss.hasPermi('shop:comment:query')" )
    @GetMapping(value = "/{id}" )
    public AjaxResult getInfo(@PathVariable("id" ) Long id) {
        ShopMemberComment shopMemberComment = new ShopMemberComment();
        shopMemberComment.setId(id);
        return AjaxResult.success(iShopMemberCommentService.getShopMemberComment(shopMemberComment));
    }

    /**
     * 新增商品评论
     */
    @PreAuthorize("@ss.hasPermi('shop:comment:add')" )
    @Log(title = "商品评论" , businessType = BusinessType.INSERT)
    @PostMapping
    public AjaxResult add(@RequestBody ShopMemberComment shopMemberComment) {
        return toAjax(iShopMemberCommentService.save(shopMemberComment) ? 1 : 0);
    }

    /**
     * 修改商品评论
     */
    @PreAuthorize("@ss.hasPermi('shop:comment:edit')" )
    @Log(title = "商品评论" , businessType = BusinessType.UPDATE)
    @PutMapping
    public AjaxResult edit(@RequestBody ShopMemberComment shopMemberComment) {
        if(ActivityAuditStatusEnums.approved.getCode().equals(shopMemberComment.getAuditStatus())){
            shopIntegrationChangeHistoryService.getIntegrationByComment(shopMemberComment.getMemberId());
        }
        return toAjax(iShopMemberCommentService.updateById(shopMemberComment) ? 1 : 0);
    }

    /**
     * 删除商品评论
     */
    @PreAuthorize("@ss.hasPermi('shop:comment:remove')" )
    @Log(title = "商品评论" , businessType = BusinessType.DELETE)
    @DeleteMapping("/{ids}" )
    public AjaxResult remove(@PathVariable Long[] ids) {
        return toAjax(iShopMemberCommentService.removeByIds(Arrays.asList(ids)) ? 1 : 0);
    }

    /**
     * 商品评论详细
     */
    @PreAuthorize("@ss.hasPermi('shop:comment:list')" )
    @GetMapping(value = "/details/{id}" )
    public AjaxResult details(@PathVariable("id" ) Long id) {
        return AjaxResult.success(iShopMemberCommentService.getById(id));
    }
}
