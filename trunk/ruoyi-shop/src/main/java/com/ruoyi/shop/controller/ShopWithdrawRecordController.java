package com.ruoyi.shop.controller;

import com.ruoyi.common.annotation.Log;
import com.ruoyi.common.config.RuoYiConfig;
import com.ruoyi.common.core.controller.BaseController;
import com.ruoyi.common.core.domain.AjaxResult;
import com.ruoyi.common.core.page.TableDataInfo;
import com.ruoyi.common.enums.BusinessType;
import com.ruoyi.common.enums.MessageTypeEnum;
import com.ruoyi.common.utils.file.FileUploadUtils;
import com.ruoyi.common.utils.poi.ExcelUtil;
import com.ruoyi.model.domain.ErpAccount;
import com.ruoyi.erp.service.IErpAccountService;
import com.ruoyi.shop.common.enums.WithdrawRecordStatus;
import com.ruoyi.shop.domain.ShopWithdrawRecord;
import com.ruoyi.shop.handler.AccountChangeHandler;
import com.ruoyi.shop.service.IShopWithdrawRecordService;
import com.ruoyi.shop.tools.NotifyMessageTools;
import lombok.RequiredArgsConstructor;
import org.apache.commons.lang3.StringUtils;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.multipart.MultipartFile;

import java.io.IOException;
import java.util.Arrays;
import java.util.List;

/**
 * 商城提现Controller
 *
 * @author ruoyi
 * @date 2021-04-19
 */
@RequiredArgsConstructor(onConstructor_ = @Autowired)
@RestController
@RequestMapping("/shop/withdrawRecord" )
public class ShopWithdrawRecordController extends BaseController {

    private final IShopWithdrawRecordService iShopWithdrawRecordService;
    private final AccountChangeHandler accountChangeHandler;
    private final IErpAccountService iErpAccountService;

    private final NotifyMessageTools messageTools;

    /**
     * 查询商城提现列表
     */
    @PreAuthorize("@ss.hasPermi('shop:withdrawRecord:list')")
    @GetMapping("/list")
    public TableDataInfo list(ShopWithdrawRecord shopWithdrawRecord)
    {
        startPage();
//        LambdaQueryWrapper<ShopWithdrawRecord> lqw = new LambdaQueryWrapper<ShopWithdrawRecord>();
//        List<ShopWithdrawRecord> list = iShopWithdrawRecordService.list(lqw);
        List<ShopWithdrawRecord> list = iShopWithdrawRecordService.getShopWithdrawRecords(shopWithdrawRecord);
        return getDataTable(list);
    }

    /**
     * 导出商城提现列表
     */
    @PreAuthorize("@ss.hasPermi('shop:withdrawRecord:export')" )
    @Log(title = "商城提现" , businessType = BusinessType.EXPORT)
    @GetMapping("/export" )
    public AjaxResult export(ShopWithdrawRecord shopWithdrawRecord) {
//        LambdaQueryWrapper<ShopWithdrawRecord> lqw = new LambdaQueryWrapper<ShopWithdrawRecord>(shopWithdrawRecord);
        List<ShopWithdrawRecord> list = iShopWithdrawRecordService.getShopWithdrawRecords(shopWithdrawRecord);
        list.forEach(withdrawRecord -> {
            if (StringUtils.isEmpty(withdrawRecord.getAccountName())) {
                withdrawRecord.setAccountName(withdrawRecord.getDistributorName());
            }
        });
        ExcelUtil<ShopWithdrawRecord> util = new ExcelUtil<>(ShopWithdrawRecord.class);
        return util.exportExcel(list, "withdrawRecord" );
    }

    /**
     * 获取商城提现详细信息
     */
    @PreAuthorize("@ss.hasPermi('shop:withdrawRecord:query')" )
    @GetMapping(value = "/{id}" )
    public AjaxResult getInfo(@PathVariable("id" ) Long id) {
        return AjaxResult.success(iShopWithdrawRecordService.getById(id));
    }

    /**
     * 新增商城提现
     */
    @PreAuthorize("@ss.hasPermi('shop:withdrawRecord:add')" )
    @Log(title = "商城提现" , businessType = BusinessType.INSERT)
    @PostMapping
    public AjaxResult add(@RequestBody ShopWithdrawRecord shopWithdrawRecord) {
        return toAjax(iShopWithdrawRecordService.save(shopWithdrawRecord) ? 1 : 0);
    }

    /**
     * 修改商城提现
     */
    @PreAuthorize("@ss.hasPermi('shop:withdrawRecord:edit')" )
    @Log(title = "商城提现", businessType = BusinessType.UPDATE)
    @PutMapping
    public synchronized AjaxResult edit(ShopWithdrawRecord shopWithdrawRecord, MultipartFile pictureFile) throws IOException {
        ShopWithdrawRecord record = iShopWithdrawRecordService.getById(shopWithdrawRecord.getId());
        // 拒绝
        if (record.getStatus() == WithdrawRecordStatus.WAITING_APPROVE.getCode().intValue()
                && shopWithdrawRecord.getStatus() == WithdrawRecordStatus.REJECTED.getCode().intValue()) {

            ErpAccount erpAccount = iErpAccountService.getByMemberId(record.getMemberId());
            if (erpAccount == null) {
                return AjaxResult.error("找不到账户 ErpAccount");
            }
            if(erpAccount.getFrozenBalance().compareTo(record.getWithdrawAmount()) == -1){
                return AjaxResult.error("冻结金额小于提现金额");
            }
            // 生成账户提现流水记录(提现失败)
            this.accountChangeHandler.withdrawDepositFail(erpAccount, record.getWithdrawAmount(), record.getSerialNo());

            //发送通知
            messageTools.sendWithdrawMessage(MessageTypeEnum.WITHDRAWAL_REFUSE.getCode(), record.getMemberId());

        } else if (record.getStatus() == WithdrawRecordStatus.WAITING_TRANSFER_MONEY.getCode().intValue()
        && shopWithdrawRecord.getStatus() == WithdrawRecordStatus.TRANSFER_MONEY_COMPLETE.getCode().intValue()) {
            if (com.ruoyi.common.utils.StringUtils.isNotNull(pictureFile)) {
                String picture = FileUploadUtils.upload(RuoYiConfig.getProfile(), pictureFile).replace("//", "/");
                shopWithdrawRecord.setVoucherPic(picture);
            }
            ErpAccount erpAccount = iErpAccountService.getByMemberId(record.getMemberId());
            if (erpAccount == null) {
                return AjaxResult.error("找不到账户 ErpAccount");
            }
            if(erpAccount.getFrozenBalance().compareTo(record.getWithdrawAmount()) < 0){
                return AjaxResult.error("冻结金额小于提现金额");
            }
            // 生成账户提现流水记录(提现成功)
            this.accountChangeHandler.withdrawDepositSuccess(erpAccount, record.getWithdrawAmount(), record.getSerialNo());

            //发送通知
            messageTools.sendWithdrawMessage(MessageTypeEnum.WITHDRAWAL_COMPLETE.getCode(), record.getMemberId());
        }

        ShopWithdrawRecord withdrawRecord = iShopWithdrawRecordService.getById(shopWithdrawRecord.getId());
        if (shopWithdrawRecord.getStatus() == 2 && withdrawRecord.getStatus() == 1){
            shopWithdrawRecord.setArrivalAmount(withdrawRecord.getWithdrawAmount());
        }
        return toAjax(iShopWithdrawRecordService.updateById(shopWithdrawRecord) ? 1 : 0);
    }


    /**
     * 删除商城提现
     */
    @PreAuthorize("@ss.hasPermi('shop:withdrawRecord:remove')" )
    @Log(title = "商城提现" , businessType = BusinessType.DELETE)
    @DeleteMapping("/{ids}" )
    public AjaxResult remove(@PathVariable Long[] ids) {
        return toAjax(iShopWithdrawRecordService.removeByIds(Arrays.asList(ids)) ? 1 : 0);
    }

    /**
     * 商城提现详细
     */
    @PreAuthorize("@ss.hasPermi('shop:withdrawRecord:list')" )
    @GetMapping(value = "/details/{id}" )
    public AjaxResult details(@PathVariable("id" ) Long id) {
        return AjaxResult.success(iShopWithdrawRecordService.getById(id));
    }
}
