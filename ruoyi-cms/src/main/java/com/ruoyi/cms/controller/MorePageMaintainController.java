package com.ruoyi.cms.controller;

import com.ruoyi.cms.model.UploadImgResultModel;
import com.ruoyi.common.annotation.Log;
import com.ruoyi.common.config.RuoYiConfig;
import com.ruoyi.common.core.controller.BaseController;
import com.ruoyi.common.core.domain.AjaxResult;
import com.ruoyi.common.enums.BusinessType;
import com.ruoyi.common.utils.file.FileUploadUtils;
import com.ruoyi.model.enums.LanguageEnum;
import com.ruoyi.system.domain.SysConfig;
import com.ruoyi.system.service.ISysConfigService;
import lombok.RequiredArgsConstructor;
import org.apache.commons.lang3.StringUtils;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.multipart.MultipartFile;

import java.io.File;
import java.io.IOException;
import java.util.*;

/**
 * 更多頁面維護
 */
@RequiredArgsConstructor(onConstructor_ = @Autowired)
@RestController // @RestController 注解相当于：@ResponseBody ＋ @Controller 合在一起的作用，@ResponseBody 将 Java 对象转为 json 串
@RequestMapping("/cms/morePageMaintain")
public class MorePageMaintainController extends BaseController {

    private final ISysConfigService configService;

    private Logger logger = LoggerFactory.getLogger(MorePageMaintainController.class);

    /**
     * 修改頁面
     */
    @PreAuthorize("@ss.hasPermi('cms:morePageMaintain:update')")
    @Log(title = "新增/更新頁面維護", businessType = BusinessType.INSERT)
    @PostMapping("/{key}")
    public AjaxResult add(@PathVariable("key") String key, @RequestBody SysConfig param) {
        SysConfig sysConfig = this.configService.getByKeyAndLanguage(key, param.getLanguage());
        sysConfig.setConfigValue(param.getConfigValue());
        this.configService.updateConfig(sysConfig);
        return toAjax(1);
    }

    /**
     * 獲取頁面
     *
     * @param keyAndLanguage key_language
     * @return
     */
    @GetMapping("/{keyAndLanguage}")
    public AjaxResult getPage(@PathVariable("keyAndLanguage") String keyAndLanguage) {
        String[] paramArr = keyAndLanguage.split("_");
        String key = paramArr[0];
        String language = paramArr.length > 1 ? paramArr[1] : null;

        language = StringUtils.isBlank(language) ? LanguageEnum.CHINESE.getCode() : language;
        String htmlContent = configService.getByKeyAndLanguage(key, language).getConfigValue();
        List<Map<String, String>> languageMapList = new ArrayList<>();
        Map<String, String> languageMap;
        for (LanguageEnum e : LanguageEnum.values()) {
            languageMap = new HashMap<>();
            languageMap.put("code", e.getCode());
            languageMap.put("name", e.getName());
            languageMapList.add(languageMap);
        }

        Map<String, Object> resultMap = new HashMap<>();
        resultMap.put("htmlContent", htmlContent);
        resultMap.put("currLanguage", language);
        resultMap.put("languageMapList", languageMapList);

        return AjaxResult.success(resultMap);
    }

    /**
     * 上传圖片
     */
    @PostMapping("/uploadImg")
    public UploadImgResultModel uploadImg(@RequestParam("imgFile") MultipartFile imgFile) throws IOException {

        UploadImgResultModel result = new UploadImgResultModel();

        if (imgFile.isEmpty()) {
            result.setErrno(1);
        } else {
            result.setErrno(0); // 0：成功
            String url = FileUploadUtils.upload(RuoYiConfig.getProfile(), imgFile).replace("//", "/");
            String[] urlArr = {url};
            result.setData(urlArr);
        }

        return result;

    }

}

