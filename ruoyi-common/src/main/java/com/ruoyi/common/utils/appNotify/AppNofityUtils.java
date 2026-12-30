package com.ruoyi.common.utils.appNotify;

import com.alibaba.fastjson.JSONArray;
import com.alibaba.fastjson.JSONObject;
import com.ruoyi.common.constant.Constants;
import org.apache.commons.httpclient.HttpClient;
import org.apache.commons.httpclient.NameValuePair;
import org.apache.commons.httpclient.methods.PostMethod;
import org.apache.commons.httpclient.params.HttpMethodParams;
import org.apache.commons.lang3.StringUtils;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import java.nio.charset.StandardCharsets;
import java.util.Base64;
import java.util.HashMap;
import java.util.Iterator;
import java.util.Map;

/**
 * 推送APP通知
 */
public class AppNofityUtils {

    private static final Logger log = LoggerFactory.getLogger(AppNofityUtils.class);

    private static final String CONTENT_TYPE = "application/json; charset=utf-8";

    private static final String UTF8 = "UTF-8";

    /**
     * 推送信息到APP
     *
     * @param url
     * @param parm
     * @param projectId
     * @param pwd
     * @return
     * @throws Exception
     */
    @SuppressWarnings("deprecation")
    public static boolean sendMsg(String url,  JSONObject parm, String projectId, String pwd) throws Exception{

        HttpClient httpClient = new HttpClient() ;
        httpClient.getHttpConnectionManager().getParams().setConnectionTimeout(110000) ;
        httpClient.getHttpConnectionManager().getParams().setSoTimeout(130000);
        httpClient.getParams().setParameter(HttpMethodParams.HEAD_BODY_CHECK_TIMEOUT, 130000);


        PostMethod postMethod = new PostMethod(url) ;
        postMethod.setRequestHeader("ProjectID", projectId);
        postMethod.setRequestHeader("Password", pwd);
        postMethod.setRequestHeader("Content-Type", CONTENT_TYPE);

        postMethod.getParams().setParameter(HttpMethodParams.HTTP_CONTENT_CHARSET, UTF8);
        String respStr;
        try {
            String sendDataStr = getData(parm);
            NameValuePair[] nvs =getNameValuePair(parm) ;
            if ( nvs!=null && nvs.length>0) {
                postMethod.setRequestBody( parm.toJSONString() );
            }
            log.info("postMethod-setRequestBody"+parm.toJSONString());
            log.info("post message to  app  :" + url + (StringUtils.isNotBlank(sendDataStr)? (  "?" + sendDataStr  ) : "" ));

            int statusCode = httpClient.executeMethod(postMethod) ;
            log.info("statusCode"+statusCode);

            if(200 != statusCode){
                throw new Exception("post respCode is  " + statusCode + ", check the http connection");
            }
            byte[] respBody = postMethod.getResponseBody() ;
            respStr = new String(respBody , StandardCharsets.UTF_8);
            log.info("response code:" + statusCode + (StringUtils.isNotBlank(respStr)? (",message:" + respStr ) : ""));

        }catch (Exception ex) {
            log.error(ex.getMessage(), ex);
            throw ex;
        } finally {
            postMethod.releaseConnection();
        }

        return true;
    }


    /**
     * 将map数据转换成http访问参数数据,用&连接
     * @param map
     * @return
     */
    public static String getData(Map<String, Object> map){
        StringBuilder data = new StringBuilder() ;
        if ( null != map ) {
            Iterator<String> its = map.keySet().iterator();
            while(its.hasNext()){
                String key = its.next() ;
                Object value = map.get(key);
                data.append(key).append("=").append(value).append("&");
            }
        }
        String dataStr = data.toString() ;
        if ( dataStr!=null && dataStr.length()>0 ) {
            dataStr = dataStr.substring(0, dataStr.length()-1);
        }
        return dataStr;
    }


    /**
     * 构建Post 参数
     * @param map
     * @return
     */
    private static NameValuePair[] getNameValuePair(Map<String,Object> map){
        if ( null!=map && map.size()>0 ) {
            NameValuePair[] nvpa = new NameValuePair[map.size()];
            Iterator<String> its = map.keySet().iterator();
            int index = 0 ;
            while(its.hasNext()){
                String key = its.next() ;
                Object value = map.get(key);
                NameValuePair nvp = new NameValuePair(key,String.valueOf(value));
                nvpa[index++] = nvp;
            }
            return nvpa;
        }
        return null;
    }

    public static void main(String[] args)throws Exception {
        String url = "http://__REDACTED_DOMAIN__/Test/wsPushNService.asmx/SentCustomMsgByJPush3";
        String deviceToken = "18071adc03f71177f67";

        //apple
//        String url2 = "http://__REDACTED_DOMAIN__/Test/wsPushNService.asmx/SentCustomMsgByApple3";
//        String deviceToken2 = "00da07b57e9fa3972a9c231ca2fdd4607619b4843d438227d4a80d727d37d71e";

        String msg = "国内仓上架一款新品：国内仓上架一款新品国内仓上架一款新品国内仓上架一款新品国内仓上架一款新品国内仓上架一款新品国内仓上架一款新品（单公）木盒单支装 Chateau d'Armailhac 2019 1.5L";

        JSONObject paramsJson;
        JSONArray jsonArray = new JSONArray();
        paramsJson = new JSONObject();
        Map<String, Object> para = new HashMap<>();
        para.put("Key", "userId");
        para.put("Value", 3687);
        jsonArray.add(para);

        Map<String, Object> para1 = new HashMap<>();
        para1.put("Key", "productId");
        para1.put("Value", 13155);
        jsonArray.add(para1);

        Map<String, Object> para2 = new HashMap<>();
        para2.put("Key", "warehouseType");
        para2.put("Value", 0);
        jsonArray.add(para2);

        Map<String, Object> para3 = new HashMap<>();
        para3.put("Key", "platformType");
        para3.put("Value", "CN");
        jsonArray.add(para3);

        Map<String, Object> para4 = new HashMap<>();
        para4.put("Key", "messageType");
        para4.put("Value", 1);
        jsonArray.add(para4);

        paramsJson.put("DeviceToken", deviceToken);
        paramsJson.put("Message", Base64.getEncoder().encodeToString(msg.getBytes()));
        paramsJson.put("CustomParas",jsonArray);
        paramsJson.put("MessageType", "1");//jpush
        AppNofityUtils.sendMsg(url,paramsJson, "jiuweicang_smc", "jiuweicang6084");

        //apple
//        paramsJson.put("DeviceToken", deviceToken2);
//        paramsJson.put("Message", Base64.getEncoder().encodeToString(msg.getBytes()));
//        paramsJson.put("CustomParas",jsonArray);
//        AppNofityUtils.sendMsg(url2,paramsJson, "jiuweicang_smc", "jiuweicang6084");

    }
}
