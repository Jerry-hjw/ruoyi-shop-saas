package com.ruoyi.tx.controller;

import com.ruoyi.common.core.controller.BaseController;
import com.ruoyi.common.core.page.TableDataInfo;
import com.ruoyi.tx.domain.TxBankInfo;
import com.ruoyi.tx.service.ITxBankInfoService;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;


@RestController
@RequestMapping("/tx/bankInfo")
@Slf4j
public class TxBankInfoController extends BaseController {

    @Autowired
    private ITxBankInfoService iTxBankInfoService;

    @GetMapping("/list")
    public TableDataInfo list(TxBankInfo txBankInfo) {
        startPage();
        List<TxBankInfo> list = iTxBankInfoService.queryList(txBankInfo);
        return getDataTable(list);
    }

}
