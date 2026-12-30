package com.ruoyi.cms.controller;

/**
 * @author shikun.pang
 */
/*@RequiredArgsConstructor(onConstructor_ = @Autowired)
@RestController
@RequestMapping("/cms/marketConfig")
public class MarketConfigController extends BaseController {

    private final ISysConfigService sysConfigService;

    *//**
     * 獲取頁面
     *//*
    @PreAuthorize("@ss.hasPermi('cms:marketConfig:index')")
    @GetMapping("/list")
    public AjaxResult getPage() {

        List<MarketConfigModel> parkingLotMaintainList = this.getMaintainList("parkingLot");
        List<MarketConfigModel> unitConversionList = this.getMaintainList("unitConversion");
        List<MarketConfigModel> priceList = this.getMaintainList("price");

        Map<String, Object> resultMap = new HashMap<>();
        resultMap.put("parkingLotMaintainList", parkingLotMaintainList);
        resultMap.put("unitConversionList", unitConversionList);
        resultMap.put("priceList", priceList);
        return AjaxResult.success(resultMap);
    }

    private List<MarketConfigModel> getMaintainList(String type) {
        List<MarketConfigModel> resultList = new ArrayList<>();
        MarketConfigModel result;

        SysConfig params = new SysConfig();
        if (type.equals("parkingLot")) {
            params.setConfigKey("cms.market.isShowCarVacancy");
        } else if (type.equals("price")) {
            params.setConfigKey("market_config_price");
        } else {
            params.setConfigKey("cms.market.isUnitConversion");
        }

        List<SysConfig> maintainList = this.sysConfigService.selectConfigList(params);
        for (SysConfig s : maintainList) {
            result = new MarketConfigModel();
            String item = s.getConfigKey();
            result.setItem(item);
            result.setStatus(s.getConfigValue().trim().equals("true"));
            result.setShowName(s.getRemark());
            result.setDefault(s.getDefaultUnit().trim().equals("Y"));
            resultList.add(result);
        }
        return resultList;
    }

    *//**
     * 修改頁面
     *//*
    @PreAuthorize("@ss.hasPermi('cms:marketConfig:update')")
    @Log(title = "更新开关状态", businessType = BusinessType.UPDATE)
    @PostMapping("/{key}")
    public AjaxResult changeSwitchStatus(@PathVariable("key") String key, @RequestBody String status) {
        SysConfig sysConfig = this.sysConfigService.selectSysConfigByKey(key);
        sysConfig.setConfigValue(status);
        return toAjax(this.sysConfigService.updateConfig(sysConfig));
    }

    *//**
     * 更新默認單位
     *//*
    @PreAuthorize("@ss.hasPermi('cms:marketConfig:update')")
    @Log(title = "更新默認單位", businessType = BusinessType.UPDATE)
    @PostMapping("/changeDefaultUnit/{key}")
    public AjaxResult changeDefaultUnit(@PathVariable("key") String key) {
        SysConfig params = new SysConfig();

        // 將以前的默認設為 N
        params.setDefaultUnit("Y");
        if (key.contains("cms.market.isUnitConversion")) {
            params.setConfigKey("isUnitConversion");
        }
        SysConfig oldDefault = this.sysConfigService.selectConfigByDefaultUnitAndConfigKey(params);
        oldDefault.setDefaultUnit("N");
        this.sysConfigService.updateConfig(oldDefault);

        // 將新的單位設為 Y
        params = new SysConfig();
        params.setConfigKey(key);
        SysConfig newDefault = this.sysConfigService.selectConfig(params);
        newDefault.setDefaultUnit("Y");

        return toAjax(this.sysConfigService.updateConfig(newDefault));
    }

}*/
