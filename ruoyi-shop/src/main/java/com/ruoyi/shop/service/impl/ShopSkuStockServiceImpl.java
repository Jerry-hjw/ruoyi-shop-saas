package com.ruoyi.shop.service.impl;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.ruoyi.common.core.domain.model.LoginUser;
import com.ruoyi.common.utils.ServletUtils;
import com.ruoyi.common.utils.bean.BeanUtils;
import com.ruoyi.erp.service.IErpInventoryService;
import com.ruoyi.framework.web.service.TokenService;
import com.ruoyi.shop.common.enums.ProductIsRemovableEnum;
import com.ruoyi.shop.common.enums.ProductPublishStatus;
import com.ruoyi.shop.common.enums.ProductType;
import com.ruoyi.shop.common.enums.WarehouseTypeEnum;
import com.ruoyi.shop.domain.ShopProduct;
import com.ruoyi.shop.domain.ShopSkuStock;
import com.ruoyi.shop.domain.ShopSuperWarehouse;
import com.ruoyi.shop.handler.AsyncHandler;
import com.ruoyi.shop.mapper.ShopProductMapper;
import com.ruoyi.shop.mapper.ShopSkuStockMapper;
import com.ruoyi.shop.model.NoSkuERPModel;
import com.ruoyi.shop.model.ShopSkuStockExample;
import com.ruoyi.shop.model.SkuStockERPModel;
import com.ruoyi.shop.service.IShopChangeProductPriceHistoryService;
import com.ruoyi.shop.service.IShopProductService;
import com.ruoyi.shop.service.IShopSkuStockService;
import com.ruoyi.shop.tools.NotifyMessageTools;
import com.ruoyi.shop.tools.ProductTools;
import com.ruoyi.system.service.ISysConfigService;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.context.annotation.Lazy;
import org.springframework.stereotype.Service;

import java.math.BigDecimal;
import java.util.ArrayList;
import java.util.List;
import java.util.Map;

/**
 * sku的库存Service业务层处理
 *
 * @author ruoyi
 * @date 2020-12-22
 */
@Service
public class ShopSkuStockServiceImpl extends ServiceImpl<ShopSkuStockMapper, ShopSkuStock> implements IShopSkuStockService {

    private final Logger logger = LoggerFactory.getLogger(this.getClass());

//    @Autowired
//    private IShopSkuStockService iShopSkuStockService;

    @Autowired
    private IErpInventoryService iErpInventoryService;

    @Autowired
    private ISysConfigService sysConfigService;

    @Autowired
    private IShopProductService shopProductService;

    @Autowired
    private ProductTools productTools;

    @Autowired
    private TokenService tokenService;

//    @Autowired
//    private IShopMemberService memberService;

    @Autowired
    @Lazy
    private AsyncHandler asyncHandler;

    @Autowired
    private NotifyMessageTools messageTools;

    @Autowired
    private IShopChangeProductPriceHistoryService changeProductPriceHistoryService;

    @Autowired
    private ShopProductMapper shopProductMapper;

    /**
     * 商品列表 sku库存 更新多规格数据
     * @param pid
     * @param skuStockList
     * @return
     */
    @Override
    public boolean updateList(Long pid, List<ShopSkuStock> skuStockList) {
        boolean isOpenPrice = Boolean.parseBoolean((sysConfigService.getConfigValueByConfigKey("shop.price.adjustment.isOpen")));
        ShopProduct shopProduct = shopProductService.getById(pid);
        Boolean changePriceResult;
        for (ShopSkuStock shopSkuStock : skuStockList) {
            //判断上架的商品是否调价
           /* if (shopSkuStock.getStatus().equals(ProductPublishStatus.ON_SALE.getCode())) {
                changePriceResult = changeProductPriceHistoryService.getProductChangePriceWhether(shopSkuStock.getProductId(), shopSkuStock.getId(), shopSkuStock.getWarehouseType());
                if (!changePriceResult) {
                    throw new RuntimeException("商品尚未调价，不可上架");
                }
            }else{
                Integer productActivityQty = shopProductMapper.getProductActivityQty(shopSkuStock.getProductId(), shopSkuStock.getId(), shopSkuStock.getWarehouseType());
                if (productActivityQty > 0) {
                    throw new RuntimeException("活动进行中商品，不可以下架");
                }
            }*/
            this.checkPublishStatus(
                    shopSkuStock.getStatus(),
                    shopSkuStock.getProductId(),
                    shopSkuStock.getWarehouseType(),
                    shopSkuStock.getId());
            ShopSkuStock old = this.getById(shopSkuStock.getId());
            shopSkuStock.setPriceOld(old.getPrice());
            shopSkuStock.setAgentPriceOld(old.getAgentPrice());
            shopSkuStock.setSecAgentPriceOld(old.getSecAgentPrice());
            shopSkuStock.setRegionalAgentPriceOld(old.getRegionalAgentPrice());
            shopSkuStock.setProvincialAgentPriceOld(old.getProvincialAgentPrice());
            shopSkuStock.setPriceOld(old.getPrice());
        }
        this.updateBatchById(skuStockList);
        if (shopProduct.getBelongWarehouse().contains(WarehouseTypeEnum.BONDED.getCode().toString())) {
            shopProductService.updateShowSkuPrice(pid, WarehouseTypeEnum.BONDED.getCode());
        }
        if (shopProduct.getBelongWarehouse().contains(WarehouseTypeEnum.DOMESTIC.getCode().toString())) {
            shopProductService.updateShowSkuPrice(pid, WarehouseTypeEnum.DOMESTIC.getCode());
        }
        if (shopProduct.getBelongWarehouse().contains(WarehouseTypeEnum.OVERSEAS.getCode().toString())) {
            shopProductService.updateShowSkuPrice(pid, WarehouseTypeEnum.OVERSEAS.getCode());
        }
        //更新商品默认价格
        shopProductService.updateProductPrice(pid);
        //同步修改购物车的价格
        if (!isOpenPrice) {
            asyncHandler.updateCartItemPrice(skuStockList, tokenService.getLoginUser(ServletUtils.getRequest()));
        }
        return true;
    }

    @Override
    public boolean updateNoSpecList(Long pid, List<NoSkuERPModel> noSkuERPModelList) {
        //对商品上下架状态进行判断
        for (NoSkuERPModel noSkuERPModel : noSkuERPModelList) {
            this.checkPublishStatus(
                    noSkuERPModel.getStatus(),
                    noSkuERPModel.getProductId(),
                    noSkuERPModel.getWarehouseType(),
                    null);
        }
        boolean isOpenPrice = Boolean.parseBoolean((sysConfigService.getConfigValueByConfigKey("shop.price.adjustment.isOpen")));
        ShopProduct shopProduct = shopProductService.getById(pid);
        LoginUser loginUser = tokenService.getLoginUser(ServletUtils.getRequest());
        if (ProductType.COMBINPRODUCT.getCode().equals(shopProduct.getProductType())) {
            //同步修改购物车价格
            ShopProduct shopProduct1 = new ShopProduct();
            BeanUtils.copyNotNullProperties(shopProduct, shopProduct1);
            if (!isOpenPrice) {
                asyncHandler.updateCartItemPriceBySkuModel(noSkuERPModelList.get(0), shopProduct1, loginUser);
            }
            shopProduct.setPrice(noSkuERPModelList.get(0).getPrice());
            shopProduct.setAgentPrice(noSkuERPModelList.get(0).getAgentPrice());
            shopProduct.setSecAgentPrice(noSkuERPModelList.get(0).getSecAgentPrice());
            shopProduct.setRegionalAgentPrice(noSkuERPModelList.get(0).getRegionalAgentPrice());
            shopProduct.setProvincialAgentPrice(noSkuERPModelList.get(0).getProvincialAgentPrice());
            shopProduct.setLowStock(noSkuERPModelList.get(0).getLowStock());
            shopProduct.setPublishStatus(noSkuERPModelList.get(0).getStatus());
            shopProductService.updateById(shopProduct);

        } else {
            for (NoSkuERPModel noSkuERPModel : noSkuERPModelList) {
                ShopSuperWarehouse shopSuperWarehouse = shopProductService.getShopSuperWarehouse(noSkuERPModel.getProductId(), noSkuERPModel.getWarehouseType());
                Integer oldStatus = shopSuperWarehouse.getStatus();
                noSkuERPModel.setPriceOld(shopSuperWarehouse.getPrice());
                noSkuERPModel.setAgentPriceOld(shopSuperWarehouse.getAgentPrice());
                noSkuERPModel.setSecAgentPriceOld(shopSuperWarehouse.getSecAgentPrice());
                noSkuERPModel.setRegionalAgentPriceOld(shopSuperWarehouse.getRegionalAgentPrice());
                noSkuERPModel.setProvincialAgentPriceOld(shopSuperWarehouse.getProvincialAgentPrice());
                noSkuERPModel.setPriceOld(shopSuperWarehouse.getPrice());

                shopSuperWarehouse.setProductId(noSkuERPModel.getProductId());
                shopSuperWarehouse.setPrice(noSkuERPModel.getPrice());
                shopSuperWarehouse.setAgentPrice(noSkuERPModel.getAgentPrice());
                shopSuperWarehouse.setSecAgentPrice(noSkuERPModel.getSecAgentPrice());
                shopSuperWarehouse.setRegionalAgentPrice(noSkuERPModel.getRegionalAgentPrice());
                shopSuperWarehouse.setProvincialAgentPrice(noSkuERPModel.getProvincialAgentPrice());
                shopSuperWarehouse.setLowStock(noSkuERPModel.getLowStock());
                shopSuperWarehouse.setStatus(noSkuERPModel.getStatus());
                shopProductService.updateWarehouseById(shopSuperWarehouse, noSkuERPModel.getWarehouseType());

                if (!oldStatus.equals(noSkuERPModel.getStatus()) && noSkuERPModel.getStatus().equals(1)) {
                    //商品商家上架发送通知
                    ShopProduct product = shopProductService.getById(noSkuERPModel.getProductId());
                    messageTools.sendProductAddMessage(noSkuERPModel.getWarehouseType(), product.getName(), product.getId());
                }
            }
            if (ProductIsRemovableEnum.Y.getCode().equals(shopProduct.getIsRemovable())) {
//                shopProduct.setPublishStatus(noSkuERPModelList.get(0).getStatus());
                shopProduct.setPrice(noSkuERPModelList.get(0).getPrice());
                shopProduct.setAgentPrice(noSkuERPModelList.get(0).getAgentPrice());
                shopProduct.setSecAgentPrice(noSkuERPModelList.get(0).getSecAgentPrice());
                shopProduct.setRegionalAgentPrice(noSkuERPModelList.get(0).getRegionalAgentPrice());
                shopProduct.setProvincialAgentPrice(noSkuERPModelList.get(0).getProvincialAgentPrice());
                shopProductService.updateById(shopProduct);
            }
            //更新商品默认价格
            shopProductService.updateProductPrice(pid);
            //同步修改购物车价格
            if (!isOpenPrice) {
                asyncHandler.updateCartItemPriceBySkuModel(noSkuERPModelList, loginUser);
            }
        }
        return true;
    }


    @Override
    public List<SkuStockERPModel> erpList(Long productId, String keyword) {
        return baseMapper.erpList(productId, keyword);
    }

    @Override
    public boolean saveList(Long productId, Long productWarehouseId, Integer warehouseType, List<ShopSkuStock> shopSkuStockList) {
        for (ShopSkuStock shopSkuStock : shopSkuStockList) {
            if (shopSkuStock.getStatus().equals(ProductPublishStatus.ON_SALE.getCode())) {
                throw new RuntimeException("商品尚未调价，不可上架");
            }
            shopSkuStock.setProductId(productId);
            shopSkuStock.setProductWarehouseId(productWarehouseId);
            shopSkuStock.setWarehouseType(warehouseType);
        }
        return this.saveBatch(shopSkuStockList);
    }

    @Override
    public List<ShopSkuStock> getListByProductWarehouseId(Long productWarehoustId, Integer warehouseType) {
        String isOpenErpStock = sysConfigService.getConfigValueByConfigKey("shop.erp.stock.isOpen");
        if ("true".equals(isOpenErpStock)) {
            return baseMapper.erpListByProductWarehouseId(productWarehoustId, warehouseType);
        }
        LambdaQueryWrapper<ShopSkuStock> queryWrapper = new LambdaQueryWrapper<>();
        queryWrapper.eq(ShopSkuStock::getProductWarehouseId, productWarehoustId);
        queryWrapper.eq(ShopSkuStock::getWarehouseType, warehouseType);
        return this.list(queryWrapper);
    }

    @Override
    public List<ShopSkuStock> getListByProductId(Long productId, Integer warehouseType) {
        LambdaQueryWrapper<ShopSkuStock> queryWrapper = new LambdaQueryWrapper<>();
        queryWrapper.eq(ShopSkuStock::getProductId, productId);
        queryWrapper.eq(ShopSkuStock::getWarehouseType, warehouseType);
        queryWrapper.eq(ShopSkuStock::getStatus, ProductPublishStatus.ON_SALE.getCode());
        List<ShopSkuStock> skuStockList = this.list(queryWrapper);
        String isOpenErpStock = sysConfigService.getConfigValueByConfigKey("shop.erp.stock.isOpen");
        if ("true".equals(isOpenErpStock)) {
            for (ShopSkuStock shopSkuStock : skuStockList) {
                shopSkuStock.setStock(iErpInventoryService.getErpInventoryStockBySkuId(shopSkuStock.getWarehouseType(), shopSkuStock.getProductId(), shopSkuStock.getId()));
            }
        }
        return skuStockList;
    }

    @Override
    public BigDecimal getShowPriceByProductId(Long productId, Integer warehouseType, Integer franchiseeType) throws Exception {
        BigDecimal re = null;
        ShopSkuStock shopSkuStock;
        if (WarehouseTypeEnum.BONDED.getCode().equals(warehouseType)) {
            shopSkuStock = baseMapper.getBondedShowPriceByProductId(productId);
        } else if (WarehouseTypeEnum.OVERSEAS.getCode().equals(warehouseType)) {
            shopSkuStock = baseMapper.getOverseasShowPriceByProductId(productId);
        } else {
            shopSkuStock = baseMapper.getDomesticShowPriceByProductId(productId);
        }
        if (shopSkuStock != null) {
            re = productTools.setShopPrice(shopSkuStock, franchiseeType);
        }
        return re;
    }

    @Override
    public List<NoSkuERPModel> erpList(Long productId) {
        List<NoSkuERPModel> skuERPModelList = new ArrayList<>();
        NoSkuERPModel model;
        ShopProduct shopProduct = shopProductService.getById(productId);
        if (ProductType.SINGPRODUCT.getCode().equals(shopProduct.getProductType())) {
            if (shopProduct.getBelongWarehouse().contains(WarehouseTypeEnum.BONDED.getCode().toString())) {
                setNoSkuERPModel(shopProduct, WarehouseTypeEnum.BONDED.getCode(), this.shopProductService.getShopSuperWarehouse(shopProduct.getId(), WarehouseTypeEnum.BONDED.getCode()), skuERPModelList);
            }
            if (shopProduct.getBelongWarehouse().contains(WarehouseTypeEnum.DOMESTIC.getCode().toString())) {
                setNoSkuERPModel(shopProduct, WarehouseTypeEnum.DOMESTIC.getCode(), this.shopProductService.getShopSuperWarehouse(shopProduct.getId(), WarehouseTypeEnum.DOMESTIC.getCode()), skuERPModelList);
            }
            if (shopProduct.getBelongWarehouse().contains(WarehouseTypeEnum.OVERSEAS.getCode().toString())) {
                setNoSkuERPModel(shopProduct, WarehouseTypeEnum.OVERSEAS.getCode(), this.shopProductService.getShopSuperWarehouse(shopProduct.getId(), WarehouseTypeEnum.OVERSEAS.getCode()), skuERPModelList);
            }
        } else {
            model = new NoSkuERPModel();
            model.setLowStock(shopProduct.getLowStock());
            model.setOriginalPrice(shopProduct.getOriginalPrice());
            model.setPrice(shopProduct.getPrice());
            model.setAgentPrice(shopProduct.getAgentPrice());
            model.setSecAgentPrice(shopProduct.getSecAgentPrice());
            model.setRegionalAgentPrice(shopProduct.getRegionalAgentPrice());
            model.setProvincialAgentPrice(shopProduct.getProvincialAgentPrice());
            model.setStatus(shopProduct.getPublishStatus());
            model.setWarehouseType(shopProduct.getWarehouseType());
            model.setStock(this.iErpInventoryService.getStockByProductIdAndWarehouseType(shopProduct.getId(), shopProduct.getWarehouseType()));
            model.setProductId(shopProduct.getId());
            skuERPModelList.add(model);
        }
        return skuERPModelList;
    }

    @Override
    public BigDecimal setOriginalPrice(Long productId, Integer warehouseType, Integer franchiseeType) {
        BigDecimal re = null;
        ShopSkuStock shopSkuStock;
        if (WarehouseTypeEnum.BONDED.getCode().equals(warehouseType)) {
            shopSkuStock = baseMapper.getBondedShowPriceByProductId(productId);
        } else if (WarehouseTypeEnum.OVERSEAS.getCode().equals(warehouseType)) {
            shopSkuStock = baseMapper.getOverseasShowPriceByProductId(productId);
        } else {
            shopSkuStock = baseMapper.getDomesticShowPriceByProductId(productId);
        }
        if (shopSkuStock != null) {
            re = shopSkuStock.getPrice();
        }
        return re;
    }

    @Override
    public int deleteByExample(ShopSkuStockExample example) {
        return baseMapper.deleteByExample(example);
    }

    @Override
    public int updateByPrimaryKeySelective(ShopSkuStock record) {
        return baseMapper.updateByPrimaryKeySelective(record);
    }

//    @Override
//    public List<ShopSkuStock> searchShopSkuStockByProductId(Long id) {
//        return baseMapper.searchShopSkuStockByProductId(id);
//    }


    @Override
    public List<ShopSkuStock> getErpInventoryStuStocks(Long productId, Integer type) {
        return baseMapper.selectErpInventoryStuStocks(productId, type);
    }

    @Override
    public List<ShopSkuStock> getErpInventoryStuStocks(Long productId) {
        return baseMapper.selectIsHasErpInventoryStuStocks(productId);
    }

    @Override
    public Integer getErpStock(Long productId) {
        return baseMapper.selectErpSumStock(productId);
    }

    @Override
    public ShopSkuStock getSkuStock(Long productId, String spData) {
        LambdaQueryWrapper<ShopSkuStock> lambdaQueryWrapper = new LambdaQueryWrapper<>();
        lambdaQueryWrapper.eq(ShopSkuStock::getProductId, productId);
        lambdaQueryWrapper.eq(ShopSkuStock::getSpData, spData);
        return this.getOne(lambdaQueryWrapper);
    }

    @Override
    public List<Map<String, Object>> getErpProduct(Long productId, Integer type) {
        return baseMapper.selectErpProduct(productId, type);
    }

    public void setNoSkuERPModel(ShopProduct shopProduct, Integer warehouseType, ShopSuperWarehouse warehouse, List<NoSkuERPModel> skuERPModelList) {
        NoSkuERPModel model = new NoSkuERPModel();
        model.setLowStock(warehouse.getLowStock());
        model.setOriginalPrice(warehouse.getOriginalPrice());
        model.setPrice(warehouse.getPrice());
        model.setAgentPrice(warehouse.getAgentPrice());
        model.setSecAgentPrice(warehouse.getSecAgentPrice());
        model.setRegionalAgentPrice(warehouse.getRegionalAgentPrice());
        model.setProvincialAgentPrice(warehouse.getProvincialAgentPrice());
        model.setStatus(warehouse.getStatus());
        model.setWarehouseType(warehouseType);
        model.setStock(this.iErpInventoryService.getStockByProductIdAndWarehouseType(shopProduct.getId(), warehouseType));
        model.setProductId(shopProduct.getId());
        skuERPModelList.add(model);
    }

    public void checkPublishStatus(Integer publishStatus, Long productId, Integer warehouseType, Long skuStockId) {
        if (publishStatus.equals(ProductPublishStatus.ON_SALE.getCode())) {
            Boolean changePriceResult = changeProductPriceHistoryService.getProductChangePriceWhether(productId, skuStockId, warehouseType);
            if (!changePriceResult) {
                throw new RuntimeException("商品尚未调价，不可上架");
            }
        }else{
            Integer productActivityQty = shopProductMapper.getProductActivityQty(productId, skuStockId, warehouseType);
            if (productActivityQty > 0) {
                throw new RuntimeException("活动进行中商品，不可以下架");
            }
        }
    }
}
