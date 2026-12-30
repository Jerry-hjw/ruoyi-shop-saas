package com.ruoyi.shop.utils;

import com.alibaba.fastjson.JSON;
import com.ruoyi.common.constant.Constants;
import com.ruoyi.common.core.domain.model.LoginUser;
import com.ruoyi.common.utils.DateUtils;
import com.ruoyi.common.utils.ServletUtils;
import com.ruoyi.shop.common.enums.IntegrationChangeType;
import com.ruoyi.shop.common.enums.IntegrationSourceType;
import com.ruoyi.shop.domain.ShopExpressCompany;
import com.ruoyi.shop.domain.ShopOrder;
import com.ruoyi.shop.model.ShopDeliveryMessageMapping;
import com.ruoyi.shop.model.ShopIntegrationChangeHistoryModel;
import com.ruoyi.shop.model.ShopMapping;
import org.apache.commons.lang3.RandomStringUtils;
import org.apache.commons.lang3.StringUtils;
import org.apache.commons.lang3.time.DateFormatUtils;

import javax.servlet.http.HttpServletRequest;
import java.math.BigDecimal;
import java.text.SimpleDateFormat;
import java.util.*;
import java.util.regex.Pattern;

/**
 * @author team
 */
public class CommonUtils {

    private final static String[] mobileAgents = { "iphone", "android", "phone", "mobile", "wap", "netfront", "java", "opera mobi","opera mini","ucweb", "windows ce", "symbian", "series", "webos", "sony", "blackberry", "dopod",  "nokia", "samsung", "palmsource", "xda", "pieplus", "meizu", "midp", "cldc", "motorola", "foma", "docomo", "up.browser", "up.link", "blazer", "helio", "hosin", "huawei", "novarra", "coolpad", "webos",  "techfaith", "palmsource", "alcatel", "amoi", "ktouch", "nexian","ericsson", "philips", "sagem","wellcom", "bunjalloo", "maui","smartphone", "iemobile", "spice", "bird", "zte-", "longcos","pantech", "gionee", "portalmmm", "jig browser", "hiptop", "benq", "haier", "^lct", "320x320", "240x320", "176x220", "w3c ", "acs-", "alav", "alca", "amoi", "audi", "avan", "benq", "bird", "blac","blaz", "brew", "cell", "cldc", "cmd-", "dang", "doco", "eric", "hipt", "inno", "ipaq", "java", "jigs","kddi", "keji", "leno", "lg-c", "lg-d", "lg-g", "lge-", "maui", "maxo", "midp", "mits", "mmef", "mobi","mot-", "moto", "mwbp", "nec-", "newt", "noki", "oper", "palm", "pana", "pant", "phil", "play", "port","prox", "qwap", "sage", "sams", "sany", "sch-", "sec-", "send", "seri", "sgh-", "shar", "sie-", "siem","smal", "smar", "sony", "sph-", "symb", "t-mo", "teli", "tim-", "tosh", "tsm-", "upg1", "upsi", "vk-v","voda", "wap-", "wapa", "wapi", "wapp", "wapr", "webc", "winw", "winw", "xda", "xda-","Googlebot-Mobile" };

    /**
     * 获取上个月
     * @param monthOffset 月份偏移量 -1上个月 1下个月...
     * @return
     */
    public static String getLastMonth(int monthOffset) {
        Calendar c = Calendar.getInstance();
        if (monthOffset != 0) {
            c.add(Calendar.MONTH, monthOffset);
        }
        Date d = c.getTime();
        SimpleDateFormat toMonthString = new SimpleDateFormat("yyyy-MM");

        c.clear();
        return toMonthString.format(d);
    }

    /**
     * 判断字符串是否数字
     */
    public static boolean isNumeric(String str) {
        for (int i = str.length(); --i >= 0; ) {
            if (!Character.isDigit(str.charAt(i))) {
                return false;
            }
        }
        return true;
    }

    public static String getSpecName(String jsonString) {
        List<ShopMapping> specMappingList = JSON.parseArray(jsonString, ShopMapping.class);
        StringBuilder spec = new StringBuilder();
        if (specMappingList != null && specMappingList.size() > 0) {
            for (int x = 0; x < specMappingList.size(); x++) {
                if (x == specMappingList.size() - 1) {
                    spec.append(specMappingList.get(x).getKey()).append("：").append(specMappingList.get(x).getValue());
                } else {
                    spec.append(specMappingList.get(x).getKey()).append("：").append(specMappingList.get(x).getValue()).append("，");
                }
            }
        }
        return spec.toString();
    }

    public static Integer getFranchiseeType(LoginUser loginUser) {
        Integer franchiseeType = -1;
        if (loginUser != null && loginUser.getShopMemberModel() != null && loginUser.getShopMemberModel().getFranchiseeType() != null) {
            franchiseeType = loginUser.getShopMemberModel().getFranchiseeType();
        }
        return franchiseeType;
    }

    public static void historyListFinallySetting(List<ShopIntegrationChangeHistoryModel> historyList) {
        String who;
        String time = "";
        String sourceType = "";
        String changeType = "";
        for (ShopIntegrationChangeHistoryModel history : historyList) {
            if (history.getSourceType() == IntegrationSourceType.ADMINISTRATOR_CHANGE.getCode().intValue()) {
                who = "管理员";
            } else if (history.getSourceType() == IntegrationSourceType.REFUND.getCode().intValue()) {
                who = "系统";
            } else {
                who = "用户";
            }
            if (history.getCreateTime() != null) {
                time = DateUtils.parseDateToStr(DateUtils.YYYY_MM_DD_HH_MM_SS, history.getCreateTime());
            }
            if (history.getSourceType() != null) {
                sourceType = IntegrationSourceType.getInfo(history.getSourceType());
            }
            if (history.getChangeType() != null) {
                changeType = IntegrationChangeType.getInfo(history.getChangeType());
            }
            history.setChangeDescription(who + " " + time + " " + sourceType + changeType + " " + history.getChangeCount() + " 分");
        }
    }

    /**
     * 获取HTML代码里的内容
     */
    public static String getTextFromHtml(String htmlStr) {
        if (StringUtils.isBlank(htmlStr)) {
            return "";
        }
        //去除html标签
        htmlStr = delHtmlTags(htmlStr);
        //去除空格" "
        htmlStr = htmlStr.replaceAll(" ", "");
        return htmlStr;
    }

    public static String delHtmlTags(String htmlStr) {
        //定义script的正则表达式，去除js可以防止注入
        String scriptRegex = "<script[^>]*?>[\\s\\S]*?<\\/script>";
        //定义style的正则表达式，去除style样式，防止css代码过多时只截取到css样式代码
        String styleRegex = "<style[^>]*?>[\\s\\S]*?<\\/style>";
        //定义HTML标签的正则表达式，去除标签，只提取文字内容
        String htmlRegex = "<[^>]+>";
        //定义空格,回车,换行符,制表符
        String spaceRegex = "\\s*|\t|\r|\n";

        // 过滤script标签
        htmlStr = htmlStr.replaceAll(scriptRegex, "");
        // 过滤style标签
        htmlStr = htmlStr.replaceAll(styleRegex, "");
        // 过滤html标签
        htmlStr = htmlStr.replaceAll(htmlRegex, "");
        // 过滤空格等
        htmlStr = htmlStr.replaceAll(spaceRegex, "");
        return htmlStr.trim(); // 返回文本字符串
    }

    public static String[] formatSearchValueArray(String[] valueArray) {
        for (int x = 0; x < valueArray.length; x++) {
            String s = valueArray[x];
            valueArray[x] = "'" + s + "'";
        }
        return valueArray;
    }

    public static String formatMoney(String money) {
        return money.split("\\.")[0];
    }

    public static BigDecimal calculateTotalDiscountAmount(ShopOrder shopOrder) {
        BigDecimal couponAmount = amountNotNullHandle(shopOrder.getCouponAmount());
        BigDecimal integrationAmount = amountNotNullHandle(shopOrder.getIntegrationAmount());
        BigDecimal shippingCouponAmount = amountNotNullHandle(shopOrder.getShippingCouponAmount());
        BigDecimal memberDiscountAmount = amountNotNullHandle(shopOrder.getMemberDiscountAmount());
        return couponAmount.add(shippingCouponAmount)
                .add(memberDiscountAmount)
                .add(integrationAmount)
                .setScale(2, BigDecimal.ROUND_DOWN);
    }

    public static BigDecimal calculateRefundAmount(ShopOrder shopOrder) {
        BigDecimal payAmount = shopOrder.getPayAmount(); // 销售总价
        BigDecimal shippingAmount = shopOrder.getFreightAmount();
        return payAmount.subtract(shippingAmount).setScale(2, BigDecimal.ROUND_DOWN);
    }

    public static BigDecimal amountNotNullHandle(BigDecimal amount) {
        return amount == null ? BigDecimal.ZERO : amount;
    }

    public static Map<String, String> getDeliverySerialNumberAndCompany(List<ShopExpressCompany> expressCompanyList, String waybillNumber) {
        Map<String, String> resultMap = new HashMap<>();
        StringBuilder deliveryCompany = new StringBuilder();
        StringBuilder deliverySerialNumber = new StringBuilder();
        if (StringUtils.isNotBlank(waybillNumber)) {
            List<ShopDeliveryMessageMapping> deliveryMessageMappingList = JSON.parseArray(waybillNumber, ShopDeliveryMessageMapping.class);
            for (ShopDeliveryMessageMapping m : deliveryMessageMappingList) {
                deliveryCompany.append(CommonUtils.getCompanyNameById(expressCompanyList, m.getId())).append("、");
                deliverySerialNumber.append(m.getDeliverySn()).append("、");
            }
            resultMap.put("deliveryCompany", deliveryCompany.substring(0, deliveryCompany.length() - 1));
            resultMap.put("deliverySerialNumber", deliverySerialNumber.substring(0, deliverySerialNumber.length() - 1));
        }
        return resultMap;
    }

    public static String getCompanyNameById(List<ShopExpressCompany> expressCompanyList, Long id) {
        for (ShopExpressCompany company : expressCompanyList) {
            if (company.getId() == id.longValue()) {
                return company.getCompanyName();
            }
        }
        return "";
    }

    /**
     * 计算订单可获积分
     */
    public static Long calculateGainIntegration(BigDecimal payAmount, String orderChangeIntegration) {
        long integration = 0;
        if (StringUtils.isNotBlank(orderChangeIntegration)) {
            BigDecimal rule = new BigDecimal(orderChangeIntegration.trim());
            if (rule.signum() > 0 && (payAmount != null && payAmount.signum() > 0)) {
                integration = payAmount.divide(rule, 0, BigDecimal.ROUND_DOWN).longValue();
            }
        }
        return integration;
    }

    /**
     * 计算订单可获积分（部分退）
     */
    public static Long calculateGainIntegration(Long currentGainIntegration, BigDecimal refundPercent) {
        if (currentGainIntegration == null || refundPercent == null) {
            return currentGainIntegration;
        }
        if (currentGainIntegration > 0 && refundPercent.signum() > 0) {
            BigDecimal refundGainIntegration = new BigDecimal(currentGainIntegration).multiply(refundPercent);
            BigDecimal finalGainIntegration = new BigDecimal(currentGainIntegration).subtract(refundGainIntegration);
            return finalGainIntegration.setScale(0, BigDecimal.ROUND_HALF_UP).longValue();
        } else {
            return currentGainIntegration;
        }
    }

    public static String ipAdressUrl(HttpServletRequest request) {
        //如果跟请求为根目录则自动跳转到登录页面
        String url = request.getRequestURL().toString();
        String head = url.substring(0, url.indexOf("//") + 2);
        String serverName = request.getServerName();
        int port = request.getServerPort();
        String context = request.getContextPath();
        String url2 = head + serverName + ":" + port + context;
        return url2;
    }

    public static String getFullPath(String path) {
        if (StringUtils.isEmpty(path)){
            return "";
        }
        HttpServletRequest request = ServletUtils.getRequest();
        //如果跟请求为根目录则自动跳转到登录页面
        String url = request.getRequestURL().toString();
        String head = url.substring(0, url.indexOf("//") + 2);
        String serverName = request.getServerName();
        int port = request.getServerPort();
        String context = request.getContextPath();
        String url2 = head + serverName + ":" + port + context;
        return path.replaceAll(Constants.RESOURCE_PREFIX, url2 + Constants.POS_RESOURCE_PREFIX);
    }

    /**
     * 通用 webPath 路径
     */
    private static String webPath = null;

    private static Pattern pattern = Pattern.compile("(\\d{1,3}:){3}\\d{1,3}.*");

    public static String getWebPath(HttpServletRequest request) {
        if (webPath != null) {
            return webPath;
        }
        // 协议
        String schema = request.getScheme() + "://";
        // 域名或 ip 地址
        String address = request.getServerName();
        // 端口
        int port = request.getServerPort();
        // 项目名
        String contextPath = request.getContextPath();
        // 拼接
        StringBuilder webPath = new StringBuilder(schema + address);
        if (port != 80) {
            webPath.append(':').append(port);
        }
        webPath.append("/".equals(contextPath) ? "" : contextPath);
        // 如果不是 ip 地址，存到 webPath 中
        if (pattern.matcher(webPath).find()) {
            CommonUtils.webPath = webPath.toString();
            return CommonUtils.webPath;
        }
        return webPath.toString();
    }

    /**
     * 获取HttpServletRequest里面的参数, 并decode
     */
    public static Map<String, String> getRequestParams(HttpServletRequest request) {
        Map<String, String[]> params = request.getParameterMap();
        Map<String, String> params2 = new HashMap<>(params.size());
        for (String key : params.keySet()) {
            String[] values = params.get(key);
            if (values.length > 0) {
                params2.put(key, values[0]);
            }
        }
        return params2;
    }

    public static String UUId() {
        return DateFormatUtils.format(new Date(), "yyyyMMddHHmmss") + RandomStringUtils.randomNumeric(3);
    }

    //判断是pc还是移动端
    public static boolean JudgeIsMoblie(HttpServletRequest request) {
        boolean isMoblie = false;
        if (request.getHeader("User-Agent") != null) {
            for (String mobileAgent : mobileAgents) {
                if (request.getHeader("User-Agent").toLowerCase().indexOf(mobileAgent) >= 0) {
                    isMoblie = true;
                    break;
                }
            }
        }
        return isMoblie;
    }

    //判断是pc还是移动端
    public static boolean JudgeIsMoblie() {
        HttpServletRequest request = ServletUtils.getRequest();
        boolean isMoblie = false;
        if (request.getHeader("User-Agent") != null) {
            for (String mobileAgent : mobileAgents) {
                if (request.getHeader("User-Agent").toLowerCase().indexOf(mobileAgent) >= 0) {
                    isMoblie = true;
                    break;
                }
            }
        }
        return isMoblie;
    }

    /**
     * 电话号码脱敏
     */
    public static String mobileEncrypt(String mobile) {
        if (StringUtils.isBlank(mobile)) {
            return mobile;
        }
        if (mobile.length() == 11) {
            // 137****4148
            return mobile.replaceAll("(\\d{3})\\d{4}(\\d{4})", "$1****$2");
        } else if (mobile.length() == 8) {
            // 668****3
            return mobile.replaceAll("(\\d{3})\\d*(\\d)", "$1****$2");
        } else {
            return "********";
        }
    }

    /**
     * 判断金额是否为null
     *
     * @param number 金额
     * @return 对比的金额，如果是null，则返回0
     */
    public static BigDecimal getValidNumber(BigDecimal number) {
        return Optional.ofNullable(number).orElse(BigDecimal.ZERO);
    }


    public static void main(String[] a) {
//        Calendar c = Calendar.getInstance();
//        c.add(Calendar.MONTH, -1);
//        Date d = c.getTime();
//        SimpleDateFormat toMonthString = new SimpleDateFormat("yyyy-MM");
//        System.out.println(toMonthString.format(d));
        // 668****3
        System.out.println("66855553".replaceAll("(\\d{3})\\d*(\\d)", "$1****$2"));
    }

}
