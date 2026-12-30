package com.ruoyi.shop.service.impl;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.ruoyi.common.utils.StringUtils;
import com.ruoyi.shop.domain.ShopTransportRule;
import com.ruoyi.shop.domain.ShopTransportRuleArea;
import com.ruoyi.shop.domain.ShopTransportTemplate;
import com.ruoyi.shop.mapper.ShopTransportTemplateMapper;
import com.ruoyi.shop.model.ShopCityModel;
import com.ruoyi.shop.model.ShopRuleModel;
import com.ruoyi.shop.model.ShopTemplateModel;
import com.ruoyi.shop.service.IShopTransportRuleAreaService;
import com.ruoyi.shop.service.IShopTransportRuleService;
import com.ruoyi.shop.service.IShopTransportTemplateService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.transaction.interceptor.TransactionAspectSupport;

import java.math.BigDecimal;
import java.util.*;

/**
 * 商城运费模板Service业务层处理
 *
 * @author ruoyi
 * @date 2021-03-19
 */
@Service
public class ShopTransportTemplateServiceImpl extends ServiceImpl<ShopTransportTemplateMapper, ShopTransportTemplate> implements IShopTransportTemplateService {

    @Autowired
    private IShopTransportRuleService iShopTransportRuleService;

    @Autowired
    private IShopTransportRuleAreaService iShopTransportRuleAreaService;

    @Override
    @Transactional(rollbackFor = Exception.class)
    public boolean saveTemplate(Map<String, Object> data) {
        boolean b;
        try {
            ShopTransportTemplate shopTransportTemplate = new ShopTransportTemplate();
            shopTransportTemplate.setChargeWay(Integer.parseInt(String.valueOf(data.get("chargeWay"))));
            shopTransportTemplate.setName(String.valueOf(data.get("name")));
            shopTransportTemplate.setDefaultFee(new BigDecimal(String.valueOf(data.get("defaultFee"))));
            shopTransportTemplate.setCreateTime(new Date());
            this.save(shopTransportTemplate);
            List<Map<String, Object>> rules = (List<Map<String, Object>>) data.get("rule");
            for (Map<String, Object> rule : rules) {
                ShopTransportRule shopTransportRule = new ShopTransportRule();
                shopTransportRule.setAmountFee(BigDecimal.valueOf(Double.parseDouble(String.valueOf(rule.get("amountFee")))));
                String maxAmount = String.valueOf(rule.get("maxAmount"));
                if ("不限".equals(maxAmount)) {
                    maxAmount = "-1";
                }
                shopTransportRule.setMaxAmount(BigDecimal.valueOf(Double.parseDouble(maxAmount)));
                shopTransportRule.setMinAmount(BigDecimal.valueOf(Double.parseDouble(String.valueOf(rule.get("minAmount")))));
                shopTransportRule.setTemplateId(shopTransportTemplate.getId());
                shopTransportRule.setCreateTime(new Date());
                iShopTransportRuleService.save(shopTransportRule);
                List<Map<String, Object>> cityList = (List<Map<String, Object>>) rule.get("cityList");
                List<ShopTransportRuleArea> shopTransportRuleAreaList = new ArrayList<>();
                for (Map<String, Object> city : cityList) {
                    ShopTransportRuleArea shopTransportRuleArea = new ShopTransportRuleArea();
                    shopTransportRuleArea.setAreaId(Long.valueOf(String.valueOf(city.get("id"))));
                    shopTransportRuleArea.setTransportRuleId(shopTransportRule.getId());
                    shopTransportRuleArea.setCreateTime(new Date());
                    shopTransportRuleAreaList.add(shopTransportRuleArea);
                }
                iShopTransportRuleAreaService.saveBatch(shopTransportRuleAreaList);
            }
            b = true;
        } catch (Exception e) {
            e.printStackTrace();
            b = false;
            TransactionAspectSupport.currentTransactionStatus().setRollbackOnly();
        }
        return b;
    }

    @Override
    public ShopTemplateModel getTemplateInfo(Long id) {
        ShopTransportTemplate shopTransportTemplate = new ShopTransportTemplate();
        shopTransportTemplate.setId(id);
        ShopTemplateModel shopTemplateModel = null;
        List<ShopTemplateModel> shopTemplateModelList = baseMapper.getShopTemplateModel(shopTransportTemplate);
        if (StringUtils.isNotNull(shopTemplateModelList) && shopTemplateModelList.size() != 0) {
            shopTemplateModel = shopTemplateModelList.get(0);
            List<ShopRuleModel> ruleModelList = shopTemplateModel.getRule();
            for (ShopRuleModel shopRuleModel : ruleModelList) {
                if ("-1.00".equals(shopRuleModel.getMaxAmount())) {
                    shopRuleModel.setMaxAmount("不限");
                }
                if (StringUtils.isNotNull(shopRuleModel.getCityList()) && shopRuleModel.getCityList().size() == 0) {
                    ShopCityModel shopCityModel = new ShopCityModel();
                    shopCityModel.setId(-1L);
                    shopCityModel.setLabel("全国配送");
                    List<ShopCityModel> shopCityModels = new ArrayList<>();
                    shopCityModels.add(shopCityModel);
                    shopRuleModel.setCityList(shopCityModels);
                }

            }
        }
        List<ShopRuleModel> shopRuleModelList = shopTemplateModel.getRule();
        shopRuleModelList.sort((o1, o2) -> Float.compare(Float.parseFloat(o1.getMinAmount()), Float.parseFloat(o2.getMinAmount())));
        List<ShopRuleModel> rule = new LinkedList<>();
        List<ShopRuleModel> r = shopTemplateModel.getRule();
        if (r != null) {
            for (int i = 0; i < r.size(); i++) {
                rule.add(r.get(i));
                Long areaId = r.get(i).getCityList().get(0).getId();
                for (int j = i + 1; j < r.size(); j++) {
                    Long regionId = r.get(j).getCityList().get(0).getId();
                    if (areaId.equals(regionId)) {
                        rule.add(r.get(j));
                        r.remove(r.get(j));
                        j = i;
                    }
                }
            }
        }
        shopTemplateModel.setRule(rule);
        return shopTemplateModel;
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public boolean deleteTemplate(Long id) {
        boolean b;
        try {
            LambdaQueryWrapper<ShopTransportRule> shopTransportRuleLAW = new LambdaQueryWrapper<>();
            shopTransportRuleLAW.eq(ShopTransportRule::getTemplateId, id);
            List<ShopTransportRule> shopTransportRules = iShopTransportRuleService.list(shopTransportRuleLAW);
            List<Long> transportRuleId = new ArrayList<>();
            for (ShopTransportRule rule : shopTransportRules) {
                transportRuleId.add(rule.getId());
            }
            if (transportRuleId.size() != 0) {
                baseMapper.deleteShopTransportRuleArea(transportRuleId);
            }
            iShopTransportRuleService.remove(shopTransportRuleLAW);
            this.removeById(id);
            b = true;
        } catch (Exception e) {
            e.printStackTrace();
            b = false;
            TransactionAspectSupport.currentTransactionStatus().setRollbackOnly();
        }
        return b;
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public boolean updateTemplate(Map<String, Object> data) {
        boolean b = false;
        try {
            if (StringUtils.isNotNull(data.get("id"))) {
                Long id = Long.valueOf(String.valueOf(data.get("id")));
                LambdaQueryWrapper<ShopTransportRule> shopTransportRuleLAW = new LambdaQueryWrapper<>();
                shopTransportRuleLAW.eq(ShopTransportRule::getTemplateId, id);
                List<ShopTransportRule> shopTransportRules = iShopTransportRuleService.list(shopTransportRuleLAW);
                List<Long> transportRuleId = new ArrayList<>();
                for (ShopTransportRule rule : shopTransportRules) {
                    transportRuleId.add(rule.getId());
                }
                baseMapper.deleteShopTransportRuleArea(transportRuleId);
                iShopTransportRuleService.remove(shopTransportRuleLAW);
                ShopTransportTemplate shopTransportTemplate = new ShopTransportTemplate();
                shopTransportTemplate.setChargeWay(Integer.parseInt(String.valueOf(data.get("chargeWay"))));
                shopTransportTemplate.setName(String.valueOf(data.get("name")));
                shopTransportTemplate.setCreateTime(new Date());
                shopTransportTemplate.setId(id);
                shopTransportTemplate.setDefaultFee(new BigDecimal(String.valueOf(data.get("defaultFee"))));
                this.updateById(shopTransportTemplate);
                List<Map<String, Object>> rules = (List<Map<String, Object>>) data.get("rule");
                for (Map<String, Object> rule : rules) {
                    ShopTransportRule shopTransportRule = new ShopTransportRule();
                    shopTransportRule.setAmountFee(BigDecimal.valueOf(Double.parseDouble(String.valueOf(rule.get("amountFee")))));
                    String maxAmount = String.valueOf(rule.get("maxAmount"));
                    if ("不限".equals(maxAmount)) {
                        maxAmount = "-1";
                    }
                    shopTransportRule.setMaxAmount(BigDecimal.valueOf(Double.parseDouble(maxAmount)));
                    shopTransportRule.setMinAmount(BigDecimal.valueOf(Double.parseDouble(String.valueOf(rule.get("minAmount")))));
                    shopTransportRule.setTemplateId(shopTransportTemplate.getId());
                    shopTransportRule.setCreateTime(new Date());
                    iShopTransportRuleService.save(shopTransportRule);
                    List<Map<String, Object>> cityList = (List<Map<String, Object>>) rule.get("cityList");
                    List<ShopTransportRuleArea> shopTransportRuleAreaList = new ArrayList<>();
                    for (Map<String, Object> city : cityList) {
                        ShopTransportRuleArea shopTransportRuleArea = new ShopTransportRuleArea();
                        shopTransportRuleArea.setAreaId(Long.valueOf(String.valueOf(city.get("id"))));
                        shopTransportRuleArea.setTransportRuleId(shopTransportRule.getId());
                        shopTransportRuleArea.setCreateTime(new Date());
                        shopTransportRuleAreaList.add(shopTransportRuleArea);
                    }
                    iShopTransportRuleAreaService.saveBatch(shopTransportRuleAreaList);
                }
                b = true;
            }
        } catch (Exception e) {
            e.printStackTrace();
            TransactionAspectSupport.currentTransactionStatus().setRollbackOnly();
        }
        return b;
    }
}
