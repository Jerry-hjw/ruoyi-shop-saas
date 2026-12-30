package com.ruoyi.pay.sdk.umf.util;

import com.alibaba.fastjson.JSON;
import org.apache.http.HttpEntity;
import org.apache.http.HttpResponse;
import org.apache.http.NameValuePair;
import org.apache.http.client.methods.HttpGet;
import org.apache.http.client.methods.HttpPost;
import org.apache.http.client.methods.HttpUriRequest;
import org.apache.http.client.utils.URLEncodedUtils;
import org.apache.http.entity.ContentType;
import org.apache.http.entity.StringEntity;
import org.apache.http.impl.client.CloseableHttpClient;
import org.apache.http.impl.client.HttpClients;
import org.apache.http.message.BasicNameValuePair;
import org.apache.http.util.EntityUtils;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import javax.servlet.http.HttpServletResponse;
import java.io.IOException;
import java.io.UnsupportedEncodingException;
import java.net.URLDecoder;
import java.nio.charset.Charset;
import java.nio.charset.StandardCharsets;
import java.util.*;

/**
 * 联动支付请求工具类
 *
 * @author yuelong.liang
 */
public class HttpUtils {

    private HttpUtils() {
    }

    public static final String SIGN_HTTP_HEADER = "Signature";
    public static final String AUTH_HTTP_HEADER = "Authorization";
    public static final String ACCEPT_LANGUAGE = "Accept-Language";
    public static final Charset CHARSET = StandardCharsets.UTF_8;

    private static Logger logger = LoggerFactory.getLogger(HttpUtils.class);

    private static CloseableHttpClient httpClient = HttpClients.createDefault();

    public static String doPost(String url, String json, String token, String sign) {
    	logger.info("--------------------- umf post url:" + url);
    	logger.info("--------------------- umf token:" + token);
    	logger.info("--------------------- umf post json:" + JSON.toJSONString(json));
        HttpPost httpPost = new HttpPost(url);
        httpPost.setHeader(AUTH_HTTP_HEADER, "Bearer " + token);
        httpPost.setHeader(SIGN_HTTP_HEADER, sign);
        httpPost.setHeader(ACCEPT_LANGUAGE, "ZH");
        httpPost.setEntity(new StringEntity(json, ContentType.APPLICATION_JSON));
        return send(httpPost);
    }

    public static String doPost(String url, String json) {
    	logger.info("--------------------- umf post url:" + url);
        logger.info("--------------------- umf post json:" + JSON.toJSONString(json));
        HttpPost httpPost = new HttpPost(url);
        httpPost.setEntity(new StringEntity(json, ContentType.APPLICATION_JSON));
        return send(httpPost);
    }

    public static String doGet(String url, String token) {
    	logger.info("--------------------- umf post url:" + url);
    	logger.info("--------------------- umf token:" + token);
        HttpGet httpGet = new HttpGet(url);
        httpGet.setHeader(AUTH_HTTP_HEADER, "Bearer " + token);
        return send(httpGet);
    }

    public static String doGet(String uri, Map<String, Object> params) {
        if (params != null && !params.isEmpty()) {
            List<NameValuePair> nameValuePairList = new ArrayList<>(params.size());
            Set<Map.Entry<String, Object>> entrySet = params.entrySet();
            for (Map.Entry<String, Object> entry : entrySet) {
                Object value = entry.getValue();
                if (value instanceof String) {
                    nameValuePairList.add(new BasicNameValuePair(entry.getKey(), (String) value));
                } else {
                    nameValuePairList.add(new BasicNameValuePair(entry.getKey(), value.toString()));
                }
            }
            uri += '?' + URLEncodedUtils.format(nameValuePairList, StandardCharsets.UTF_8);
        }
        HttpGet get = new HttpGet(uri);
        return executeToString(get);
    }

    public static String executeToString(HttpUriRequest request) {
        try {
            HttpEntity entity = httpClient.execute(request).getEntity();
            return EntityUtils.toString(entity);
        } catch (IOException e) {
            e.printStackTrace();
        }
        return null;
    }

    private static String send(HttpUriRequest request) {
        try {
            HttpResponse response = httpClient.execute(request);
            String result = EntityUtils.toString(response.getEntity());
            logger.info("--------------------- umf return:" + result);
            return result;
//            int statusCode = response.getStatusLine().getStatusCode();
//            if (statusCode >= 200 && statusCode < 400) {
//                return EntityUtils.toString(response.getEntity());
//            } else {
//                throw new RuntimeException("Unexpected Status Code: " + statusCode);
//            }
        } catch (IOException e) {
            throw new RuntimeException(e);
        }
    }

    /**
     *
     * <p>
     * 请求重定向至地址 location
     * </p>
     *
     * @param response
     *            请求响应
     * @param location
     *            重定向至地址
     */
    public static void sendRedirect(HttpServletResponse response, String location) {
        try {
            response.sendRedirect(location);
        } catch (IOException e) {
            logger.error("sendRedirect location:" + location);
            e.printStackTrace();
        }
    }

    public static Map<String, String> buildRequestParameters(Map<?, ?> parameters, String charset) {
        Map<String, String> map = new HashMap<String, String>();
        try {
            if (parameters != null && parameters.size() > 0) {
                for (Iterator<?> iter = parameters.keySet().iterator(); iter.hasNext(); ) {
                    String key = (String) iter.next();
                    String[] values = (String[]) parameters.get(key);
                    if (values.length == 1) {
                        map.put(URLDecoder.decode(key, charset), URLDecoder.decode(values[0], charset));
                    }
                }
            }
        } catch (UnsupportedEncodingException e) {
            logger.error(e.getMessage());
        }
        return map;
    }

}
