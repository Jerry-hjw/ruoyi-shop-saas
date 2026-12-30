package com.ruoyi.shop.service.impl;

import com.alibaba.fastjson.JSON;
import com.alibaba.fastjson.TypeReference;
import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.core.conditions.query.QueryWrapper;
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.ruoyi.common.constant.Constants;
import com.ruoyi.common.enums.ForeignSyncTypeEnum;
import com.ruoyi.common.utils.bean.BeanUtils;
import com.ruoyi.common.utils.uuid.IdUtils;
import com.ruoyi.erp.tools.ForeignPostTools;
import com.ruoyi.model.domain.ErpPlatform;
import com.ruoyi.erp.service.IErpPlatformService;
import com.ruoyi.erp.service.IErpSyncDataService;
import com.ruoyi.model.api.v1.request.body.foreign.ForeignCodeOriginWineryRequestBody;
import com.ruoyi.model.api.v1.response.ApiResponse;
import com.ruoyi.model.api.v1.response.body.foreign.ForeignResponseBody;
import com.ruoyi.model.exception.ApiErrorCode;
import com.ruoyi.model.exception.ApiException;
import com.ruoyi.shop.domain.ShopCodeOriginWinery;
import com.ruoyi.shop.mapper.ShopCodeOriginWineryMapper;
import com.ruoyi.shop.model.ShopCodeOriginWineryModel;
import com.ruoyi.shop.service.IShopCodeOriginWineryService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;
import java.util.Map;

/**
 * 生產酒莊及系列代碼Service业务层处理
 *
 * @author ruoyi
 * @date 2021-09-27
 */
@Service
public class ShopCodeOriginWineryServiceImpl extends ServiceImpl<ShopCodeOriginWineryMapper, ShopCodeOriginWinery> implements IShopCodeOriginWineryService {


    @Value("${common.platformType:HK}")
    private String platformType;
    @Autowired
    private ForeignPostTools foreignPostTools;
    @Autowired
    private IErpPlatformService erpPlatformService;
    @Autowired
    private IErpSyncDataService erpSyncDataService;
    @Override
    public List<ShopCodeOriginWineryModel> getSelectList() {
        return baseMapper.getSelectList();
    }

    @Override
    public Boolean ifExistsCode(ShopCodeOriginWinery shopCodeOriginWinery) {
        LambdaQueryWrapper<ShopCodeOriginWinery> lqw = new LambdaQueryWrapper<>();
        lqw.eq(ShopCodeOriginWinery::getCode, shopCodeOriginWinery.getCode());
        if (shopCodeOriginWinery.getLevel() == 2) {
            lqw.eq(ShopCodeOriginWinery::getParentId, shopCodeOriginWinery.getParentId());
        }
        if (shopCodeOriginWinery.getId() !=null) {
            lqw.ne(ShopCodeOriginWinery::getId, shopCodeOriginWinery.getId());
        }
        return count(lqw)>0;
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public Boolean saveShopCodeOriginWinery(ShopCodeOriginWinery shopCodeOriginWinery) {
        Boolean result = ifExistsCode(shopCodeOriginWinery);
        if (result) {
            throw new RuntimeException("代码已存在");
        }
        String rfidCode = generateCode();
        shopCodeOriginWinery.setRfidCode(rfidCode);
        shopCodeOriginWinery.setCodeUuid(IdUtils.fastUUID());
        Boolean r = save(shopCodeOriginWinery);
        if (Constants.CENTER_ABBREVIATION.equals(platformType)) {
            erpSyncDataService.insertSyncDataRecode(
                    ForeignSyncTypeEnum.SAVE_CODE_ORIGIN_WINERY.getCode(),
                    shopCodeOriginWinery.getId(),
                    -1L);
        }else{
            String suffixUrl = "/shop-foreign/codeOriginWinery/save";
            sendRequestToCenter(shopCodeOriginWinery,suffixUrl);
        }

        return r;
    }

    @Override
    public String generateCode() {
        QueryWrapper<ShopCodeOriginWinery> qw = new QueryWrapper<>();
        qw.select("max(id) +1 as rfidCode");
        Map<String, Object> map = getMap(qw);
        return ((Long) map.get("rfidCode")).toString();
    }

    @Override
    public ShopCodeOriginWinery getByUuid(String uuid) {
        LambdaQueryWrapper<ShopCodeOriginWinery> lqw = new LambdaQueryWrapper<>();
        lqw.eq(ShopCodeOriginWinery::getCodeUuid, uuid);
        return this.getOne(lqw);
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public boolean updateCodeOriginWinery(ShopCodeOriginWinery shopCodeOriginWinery) {
        boolean result = updateById(shopCodeOriginWinery);
        if (Constants.CENTER_ABBREVIATION.equals(platformType)) {
            erpSyncDataService.insertSyncDataRecode(
                    ForeignSyncTypeEnum.EDIT_CODE_ORIGIN_WINERY.getCode(),
                    shopCodeOriginWinery.getId(),
                    -1L);
        }else{
            ShopCodeOriginWinery codeOriginWinery = this.getById(shopCodeOriginWinery.getId());
            String suffixUrl = "/shop-foreign/codeOriginWinery/edit";
            sendRequestToCenter(codeOriginWinery,suffixUrl);
        }

        return result;
    }

    //如果当前是中心，则插入数据到sync表中
    private void sendRequestToCenter(ShopCodeOriginWinery shopCodeOriginWinery,String suffixUrl) {

        ErpPlatform platformCenter = erpPlatformService.getByTips(Constants.CENTER_ABBREVIATION);
        ErpPlatform currentPlatform = erpPlatformService.getByTips(platformType);
        ForeignCodeOriginWineryRequestBody body = new ForeignCodeOriginWineryRequestBody();
        BeanUtils.copyProperties(shopCodeOriginWinery, body);
        if (shopCodeOriginWinery.getLevel() == 2) {
            ShopCodeOriginWinery shopCodeOriginWineryOne = this.lambdaQuery()
                    .eq(ShopCodeOriginWinery::getId, shopCodeOriginWinery.getParentId())
                    .one();
            body.setParentUuid(shopCodeOriginWineryOne.getCodeUuid());
        }

        String url = platformCenter.getApiUrl()+suffixUrl;
        String resp = foreignPostTools.postToCenter(url, currentPlatform.getId(), platformCenter.getApiKey(), body);
        ApiResponse<ForeignResponseBody> apiResponse = JSON.parseObject(resp, new TypeReference<ApiResponse<ForeignResponseBody>>(){});
        if(!apiResponse.getHead().getCode().equals(ApiErrorCode.CODE_00.getCode())){
            throw new ApiException(ApiErrorCode.CODE_01.getCode(), "中心服务器处理数据失败");
        }
    }




    @Override
    public String getCodeById(Long id) {
        ShopCodeOriginWinery o = super.getById(id);
        if (o == null) {
            return "";
        }
        if (o.getLevel() == 1) {
            return o.getCode() + "01";
        } else {
            ShopCodeOriginWinery po = super.getById(o.getParentId());
            if (po == null) {
                return o.getCode();
            }
            return o.getCode() + po.getCode();
        }
    }
}
