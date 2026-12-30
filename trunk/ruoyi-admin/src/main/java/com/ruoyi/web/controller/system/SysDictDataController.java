package com.ruoyi.web.controller.system;

import com.alibaba.fastjson.JSON;
import com.alibaba.fastjson.PropertyNamingStrategy;
import com.alibaba.fastjson.TypeReference;
import com.alibaba.fastjson.serializer.SerializeConfig;
import com.github.kevinsawicki.http.HttpRequest;
import com.ruoyi.common.annotation.Log;
import com.ruoyi.common.core.controller.BaseController;
import com.ruoyi.common.core.domain.AjaxResult;
import com.ruoyi.common.core.domain.entity.SysDictData;
import com.ruoyi.common.core.page.TableDataInfo;
import com.ruoyi.common.enums.BusinessType;
import com.ruoyi.common.utils.SecurityUtils;
import com.ruoyi.common.utils.SignatureUtil;
import com.ruoyi.common.utils.StringUtils;
import com.ruoyi.common.utils.poi.ExcelUtil;
import com.ruoyi.common.utils.uuid.IdUtils;
import com.ruoyi.erp.tools.ForeignPostTools;
import com.ruoyi.model.domain.ErpPlatform;
import com.ruoyi.erp.service.IErpPlatformService;
import com.ruoyi.model.api.v1.AuthForeignHead;
import com.ruoyi.model.api.v1.request.ApiAuthForeignRequest;
import com.ruoyi.model.api.v1.request.body.foreign.ForeignSelectDictDataRequestBody;
import com.ruoyi.model.api.v1.response.ApiResponse;
import com.ruoyi.model.api.v1.response.body.foreign.ForeignSelectDictDataResponseBody;
import com.ruoyi.model.api.v1.response.body.foreign.ForeignSysDictData;
import com.ruoyi.model.exception.ApiErrorCode;
import com.ruoyi.model.exception.ApiException;
import com.ruoyi.system.service.ISysDictDataService;
import com.ruoyi.system.service.ISysDictTypeService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.validation.annotation.Validated;
import org.springframework.web.bind.annotation.*;

import java.util.ArrayList;
import java.util.List;
import java.util.Map;
import java.util.Objects;

/**
 * 数据字典信息
 *
 * @author ruoyi
 */
@RestController
@RequestMapping("/system/dict/data")
public class SysDictDataController extends BaseController
{
    private static final int HTTP_CONNECT_TIME_OUT = 60;
    private static final int HTTP_READ_TIME_OUT = 60;

    @Autowired
    private ISysDictDataService dictDataService;

    @Autowired
    private ISysDictTypeService dictTypeService;

    @Value("${common.platformType:HK}")
    private String platformType;

    @Autowired
    private IErpPlatformService erpPlatformService;
    @Autowired
    private ForeignPostTools foreignPostTools;

    @PreAuthorize("@ss.hasPermi('system:dict:list')")
    @GetMapping("/list")
    public TableDataInfo list(SysDictData dictData)
    {
        startPage();
        List<SysDictData> list = dictDataService.selectDictDataList(dictData);
        return getDataTable(list);
    }

    @PreAuthorize("@ss.hasPermi('system:dict:export')")
    @GetMapping("/export")
    public AjaxResult export(SysDictData dictData)
    {
        List<SysDictData> list = dictDataService.selectDictDataList(dictData);
        ExcelUtil<SysDictData> util = new ExcelUtil<>(SysDictData.class);
        return util.exportExcel(list, "字典数据");
    }

    /**
     * 查询字典数据详细
     */
    @PreAuthorize("@ss.hasPermi('system:dict:query')")
    @GetMapping(value = "/{dictCode}")
    public AjaxResult getInfo(@PathVariable Long dictCode)
    {
        return AjaxResult.success(dictDataService.selectDictDataById(dictCode));
    }

    /**
     * 根据字典类型查询字典数据信息
     */
    @GetMapping(value = "/type/{dictType}")
    public AjaxResult dictType(@PathVariable String dictType)
    {
        List<SysDictData> data = dictTypeService.selectDictDataByType(dictType);
        if (StringUtils.isNull(data))
        {
            data = new ArrayList<>();
        }
        return AjaxResult.success(data);
    }

    /**
     * 新增字典类型
     */
    @PreAuthorize("@ss.hasPermi('system:dict:add')")
    @PostMapping
    public AjaxResult add(@Validated @RequestBody SysDictData dict)
    {
        dict.setCreateBy(SecurityUtils.getUsername());
        return toAjax(dictDataService.insertDictData(dict));
    }

    /**
     * 修改保存字典类型
     */
    @PreAuthorize("@ss.hasPermi('system:dict:edit')")
    @PutMapping
    public AjaxResult edit(@Validated @RequestBody SysDictData dict)
    {
        dict.setUpdateBy(SecurityUtils.getUsername());
        return toAjax(dictDataService.updateDictData(dict));
    }

    /**
     * 刪除字典类型
     */
    @PreAuthorize("@ss.hasPermi('system:dict:remove')")
    @DeleteMapping("/{dictCodes}")
    public AjaxResult remove(@PathVariable Long[] dictCodes)
    {
        return toAjax(dictDataService.deleteDictDataByIds(dictCodes));
    }

    /**
     * 根据字典类型查询从库字典数据信息
     */
    @GetMapping(value = "/getSlaveType/{dictType}")
    public AjaxResult getSlaveType(@PathVariable String dictType)
    {
        List<SysDictData> data = handleSelectDictData(dictType);
        if (StringUtils.isNull(data))
        {
            data = new ArrayList<>();
        }
        return AjaxResult.success(data);
    }

    ////调用中心服务器的同步方法
    @Transactional(rollbackFor = Exception.class)
    public List<SysDictData> handleSelectDictData(String dictType){
        List<SysDictData> data = new ArrayList<>();

        ErpPlatform currentPlatform = erpPlatformService.getByTips(platformType);
        List<ErpPlatform> platformList = erpPlatformService.list();
        for (ErpPlatform platform : platformList) {
            if (!Objects.equals(currentPlatform.getId(), platform.getId())) {
                ForeignSelectDictDataRequestBody body = new ForeignSelectDictDataRequestBody();
                body.setDictType(dictType);
                String resp = foreignPostTools.postToCenter(platform.getApiUrl() + "/shop-foreign/systemDictData/selectDictDataByType",currentPlatform.getId(), platform.getApiKey(), body);
                ApiResponse<ForeignSelectDictDataResponseBody> apiResponse = JSON.parseObject(resp, new TypeReference<ApiResponse<ForeignSelectDictDataResponseBody>>() {
                });
                if (!apiResponse.getHead().getCode().equals(ApiErrorCode.CODE_00.getCode()) || apiResponse.getBody() == null) {
                    throw new ApiException(ApiErrorCode.CODE_01.getCode(), "同步数据失败");
                } else {
                    List<ForeignSysDictData> list = apiResponse.getBody().getList();

                    SysDictData model = null;
                    for (int j = 0; j <= list.size() - 1; j++) {
                        model = new SysDictData();
                        ForeignSysDictData sysDictData = list.get(j);
                        model.setDictCode(sysDictData.getDictCode());
                        model.setDictSort(sysDictData.getDictSort());
                        model.setDictLabel(sysDictData.getDictLabel());
                        model.setDictValue(sysDictData.getDictValue());
                        model.setDictType(sysDictData.getDictType());
                        model.setCssClass(sysDictData.getCssClass());
                        model.setListClass(sysDictData.getListClass());
                        model.setIsDefault(sysDictData.getIsDefault());
                        model.setStatus(sysDictData.getStatus());
                        data.add(model);
                    }
                }
            }
        }
        return data;
    }




}
