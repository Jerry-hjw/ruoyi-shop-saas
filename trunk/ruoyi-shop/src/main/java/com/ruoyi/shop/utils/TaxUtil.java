package com.ruoyi.shop.utils;

import com.ruoyi.shop.common.enums.WarehouseTypeEnum;
import com.ruoyi.shop.domain.ShopRate;

import java.math.BigDecimal;

public class TaxUtil {

    private static ShopRate shopRate;

    public static void setShopRate(ShopRate shopRate){
        if(shopRate == null){
            String zero = "0";
            shopRate = new ShopRate(zero,zero,zero,zero,zero,zero,zero,zero,zero,zero,zero,zero,zero,zero,zero,zero,zero,zero);
        }
        TaxUtil.shopRate = shopRate;
    }

    /**
     * 传入价格，根据仓库计算含税价
     *
     * @param storePrice    价格
     * @param warehouseType 仓库
     * @return 含税价
     */
    public static BigDecimal calcSellPrice(BigDecimal storePrice, int warehouseType) {
        return calcSellPrice(storePrice, WarehouseTypeEnum.convert(warehouseType));
    }

    /**
     * 传入价格，根据仓库计算含税价
     *
     * @param price             店铺价
     * @param warehouseTypeEnum 仓库
     * @return 含税价
     */
    public static BigDecimal calcSellPrice(BigDecimal price, WarehouseTypeEnum warehouseTypeEnum) {
        // 关税 = 产品售价*关税税率 * 关税税率折扣
        BigDecimal tariffTax;
        // 增值税 =（产品售价+关税）*增值税税率*增值税税率折扣
        BigDecimal valueAddedTax;
        // 消费税 =（产品售价+关税+增值税）*消费税税率*消费税税率折扣
        BigDecimal consumptionTax;
        switch (warehouseTypeEnum) {
            case DOMESTIC:
                // 关税
                tariffTax = calcDomesticTariffTax(price);
                valueAddedTax = calcDomesticValueAddedTax(price, tariffTax);
                consumptionTax = calcDomesticExciseTax(price, tariffTax, valueAddedTax);
                break;
            case OVERSEAS:
                tariffTax = calcOrerseasTariffTax(price);
                valueAddedTax = calcOrerseasValueAddedTax(price, tariffTax);
                consumptionTax = calcOrerseasExciseTax(price, tariffTax, valueAddedTax);
                break;
            default:
                tariffTax = calcTariffTax(price);
                valueAddedTax = calcValueAddedTax(price, tariffTax);
                consumptionTax = calcExciseTax(price, tariffTax, valueAddedTax);
        }
        // 返回含税价
        return price.add(tariffTax).add(valueAddedTax).add(consumptionTax);
    }

    /**
     * 传入含税价，根据仓库回推价格
     *
     * @param sellPrice     含税价
     * @param warehouseType 仓库
     * @return 价格
     */
    public static BigDecimal calcPrice(BigDecimal sellPrice, int warehouseType) {
        return calcPrice(sellPrice, WarehouseTypeEnum.convert(warehouseType));
    }

    /**
     * 输入含税价，根据仓库回推售价
     * 售价 = 含税价 - 关税 - 增值税 - 消费税
     *
     * @param sellPrice         含税价
     * @param warehouseTypeEnum 仓库
     * @return 店铺价
     */
    public static BigDecimal calcPrice(BigDecimal sellPrice, WarehouseTypeEnum warehouseTypeEnum) {
        sellPrice = sellPrice.setScale(2, BigDecimal.ROUND_DOWN);
        BigDecimal min = BigDecimal.ZERO;
        BigDecimal max = sellPrice;
        BigDecimal input = BigDecimal.ZERO;
        BigDecimal lastInput;
        BigDecimal price;
        int scale = 2;
        while (true) {
            lastInput = input;
            input = new BigDecimal("0.5").multiply(max.subtract(min)).add(min).setScale(scale, BigDecimal.ROUND_DOWN);
            // 当input = 最大值时, 说明当前精度不够用，需拓展精度
            if (lastInput.equals(input)) {
                scale++;
                continue;
            }
            price = calcSellPrice(input, warehouseTypeEnum).setScale(scale, BigDecimal.ROUND_DOWN);
            int compare = price.compareTo(sellPrice);
            if (compare == 0) {
                break;
            }
            if (input.compareTo(price) == 0) {
                break;
            }
            if (compare < 0) {
                min = input;
            } else {
                max = input;
            }
        }
        return input;
    }

    /**
     * 传入价格，计算国内仓关税
     *
     * @param price 价格
     * @return 国内仓关税
     */
    public static BigDecimal calcDomesticTariffTax(BigDecimal price) {
        return price.multiply(new BigDecimal(shopRate.getDomesticTariffRate())).multiply(new BigDecimal(shopRate.getDomesticTariffRateDiscount()));
    }

    /**
     * 传入价格与关税，计算国内仓增值税
     *
     * @param price     售价
     * @param tariffTax 关税
     * @return 国内仓增值税
     */
    public static BigDecimal calcDomesticValueAddedTax(BigDecimal price, BigDecimal tariffTax) {
        return price.add(tariffTax).multiply(new BigDecimal(shopRate.getDomesticVatRate())).multiply(new BigDecimal(shopRate.getDomesticVatRateDiscount()));
    }

    /**
     * 传入价格、关税、增值税，计算国内仓消费税
     *
     * @param price         价格
     * @param tariffTax     关税
     * @param valueAddedTax 增值随
     * @return 国内仓消费税
     */
    public static BigDecimal calcDomesticExciseTax(BigDecimal price, BigDecimal tariffTax, BigDecimal valueAddedTax) {
        return price.add(tariffTax).add(valueAddedTax).multiply(new BigDecimal(shopRate.getDomesticConsumptionRate())).multiply(new BigDecimal(shopRate.getDomesticConsumptionRateDiscount()));
    }

    /**
     * 传入价格，计算国外仓关税
     *
     * @param price 价格
     * @return 国外仓关税
     */
    public static BigDecimal calcOrerseasTariffTax(BigDecimal price) {
        return price.multiply(new BigDecimal(shopRate.getOverseasTariffRate())).multiply(new BigDecimal(shopRate.getOverseasTariffRateDiscount()));
    }

    /**
     * 传入价格与关税，计算国外仓增值税
     *
     * @param price     售价
     * @param tariffTax 关税
     * @return 国外仓增值税
     */
    public static BigDecimal calcOrerseasValueAddedTax(BigDecimal price, BigDecimal tariffTax) {
        return price.add(tariffTax).multiply(new BigDecimal(shopRate.getOverseasVatRate())).multiply(new BigDecimal(shopRate.getOverseasVatRateDiscount()));
    }

    /**
     * 传入价格、关税、增值税，计算国外仓消费税
     *
     * @param price         价格
     * @param tariffTax     关税
     * @param valueAddedTax 增值随
     * @return 国外仓消费税
     */
    public static BigDecimal calcOrerseasExciseTax(BigDecimal price, BigDecimal tariffTax, BigDecimal valueAddedTax) {
        return price.add(tariffTax).add(valueAddedTax).multiply(new BigDecimal(shopRate.getOverseasConsumptionRate())).multiply(new BigDecimal(shopRate.getOverseasConsumptionRateDiscount()));
    }

    /**
     * 传入价格，计算保税仓关税
     *
     * @param price 价格
     * @return 保税仓关税
     */
    public static BigDecimal calcTariffTax(BigDecimal price) {
        return price.multiply(new BigDecimal(shopRate.getBondedTariffRate())).multiply(new BigDecimal(shopRate.getBondedTariffRateDiscount()));
    }

    /**
     * 传入价格与关税，计算保税仓增值税
     *
     * @param price     售价
     * @param tariffTax 关税
     * @return 保税仓增值税
     */
    public static BigDecimal calcValueAddedTax(BigDecimal price, BigDecimal tariffTax) {
        return price.add(tariffTax).multiply(new BigDecimal(shopRate.getBondedVatRate())).multiply(new BigDecimal(shopRate.getBondedVatRateDiscount()));
    }


    /**
     * 传入价格、关税、增值税，计算保税仓消费税
     *
     * @param price         价格
     * @param tariffTax     关税
     * @param valueAddedTax 增值随
     * @return 保税仓消费税
     */
    public static BigDecimal calcExciseTax(BigDecimal price, BigDecimal tariffTax, BigDecimal valueAddedTax) {
        return price.add(tariffTax).add(valueAddedTax).multiply(new BigDecimal(shopRate.getBondedConsumptionRate())).multiply(new BigDecimal(shopRate.getBondedConsumptionRateDiscount()));
    }

    /**
     * 传入价格,仓库类型，计算关税
     *
     * @param price 价格
     * @param warehouseType 仓库类型
     * @return 保税仓关税
     */
    public static BigDecimal calcTariffTax(BigDecimal price,Integer warehouseType) {
        WarehouseTypeEnum warehouseTypeEnum = WarehouseTypeEnum.convert(warehouseType);
        BigDecimal tariffTax;
        switch (warehouseTypeEnum) {
            case DOMESTIC:
                // 关税
                tariffTax = calcDomesticTariffTax(price);
                break;
            case OVERSEAS:
                tariffTax = calcOrerseasTariffTax(price);
                break;
            default:
                tariffTax = calcTariffTax(price);
        }
        return tariffTax;
    }

    /**
     * 传入价格,仓库类型，计算增值税
     *
     * @param price 价格
     * @param warehouseType 仓库类型
     * @return 保税仓关税
     */
    public static BigDecimal calcValueAddedTax(BigDecimal price,BigDecimal tariffTax,Integer warehouseType) {
        WarehouseTypeEnum warehouseTypeEnum = WarehouseTypeEnum.convert(warehouseType);
        BigDecimal valueAddedTax;
        switch (warehouseTypeEnum) {
            case DOMESTIC:
                // 关税
                valueAddedTax = calcDomesticValueAddedTax(price,tariffTax);
                break;
            case OVERSEAS:
                valueAddedTax = calcOrerseasValueAddedTax(price,tariffTax);
                break;
            default:
                valueAddedTax = calcValueAddedTax(price,tariffTax);
        }
        return valueAddedTax;
    }

    /**
     * 传入价格,仓库类型，计算消费税
     *
     * @param price 价格
     * @param warehouseType 仓库类型
     * @return 保税仓关税
     */
    public static BigDecimal calcExciseTax(BigDecimal price,BigDecimal tariffTax,BigDecimal valueAddedTax,Integer warehouseType) {
        WarehouseTypeEnum warehouseTypeEnum = WarehouseTypeEnum.convert(warehouseType);
        BigDecimal exciseTax;
        switch (warehouseTypeEnum) {
            case DOMESTIC:
                // 关税
                exciseTax = calcDomesticExciseTax(price,tariffTax,valueAddedTax);
                break;
            case OVERSEAS:
                exciseTax = calcOrerseasExciseTax(price,tariffTax,valueAddedTax);
                break;
            default:
                exciseTax = calcExciseTax(price,tariffTax,valueAddedTax);
        }
        return exciseTax;
    }
}
