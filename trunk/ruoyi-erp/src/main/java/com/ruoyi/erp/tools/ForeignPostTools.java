package com.ruoyi.erp.tools;

import com.alibaba.fastjson.JSON;
import com.alibaba.fastjson.PropertyNamingStrategy;
import com.alibaba.fastjson.serializer.SerializeConfig;
import com.alibaba.fastjson.serializer.SerializerFeature;
import com.github.kevinsawicki.http.HttpRequest;
import com.ruoyi.common.utils.SignatureUtil;
import com.ruoyi.common.utils.uuid.IdUtils;
import com.ruoyi.model.api.v1.AuthForeignHead;
import com.ruoyi.model.api.v1.request.ApiAuthForeignRequest;
import com.ruoyi.model.api.v1.request.body.RequestBody;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.stereotype.Component;

import javax.net.ssl.*;
import java.io.BufferedReader;
import java.io.DataOutputStream;
import java.io.IOException;
import java.io.InputStreamReader;
import java.net.Socket;
import java.net.URL;
import java.net.URLEncoder;
import java.nio.charset.StandardCharsets;
import java.security.KeyManagementException;
import java.security.NoSuchAlgorithmException;
import java.security.cert.CertificateException;
import java.security.cert.X509Certificate;
import java.util.Map;

@Component
public class ForeignPostTools {

    private final Logger logger = LoggerFactory.getLogger(this.getClass());

    private static final int HTTP_CONNECT_TIME_OUT = 15;
    private static final int HTTP_READ_TIME_OUT = 15;

    public String postToCenter(String url, Long fromPlatformId, String toApiKey, RequestBody body) {
        AuthForeignHead head = new AuthForeignHead();
        head.setPlatformId(fromPlatformId);
        head.setRequestId(IdUtils.fastUUID());
        head.setVersion("1.0");
        Map<String, String> map = SignatureUtil.getSignatureMap(head);
        Map<String, String> bodyMap = SignatureUtil.getSignatureMap(body);
        map.putAll(bodyMap);
        String sign = SignatureUtil.generateSignature(map, toApiKey);
        head.setSign(sign);
        ApiAuthForeignRequest<RequestBody> apiRequest = new ApiAuthForeignRequest<>();
        apiRequest.setHead(head);
        apiRequest.setBody(body);

        SerializeConfig config = new SerializeConfig();
        config.propertyNamingStrategy = PropertyNamingStrategy.SnakeCase;


        String data = JSON.toJSONString(apiRequest, config, SerializerFeature.DisableCircularReferenceDetect);

        logger.info("---------------postToCenter request url:" + url);
        logger.info("---------------postToCenter request parameter:" + data);
        String resp;
        try {
            if(url.startsWith("https")){
                resp = doPostHttps(url,data);
            }else {
                resp = HttpRequest.post(url).contentType(HttpRequest.CONTENT_TYPE_JSON, HttpRequest.CHARSET_UTF8)
                        .trustAllCerts().trustAllHosts().send(data)
                        .connectTimeout(HTTP_CONNECT_TIME_OUT * 1000)
                        .readTimeout(HTTP_READ_TIME_OUT * 1000).body();
            }
            logger.info("---------------postToCenter response parameter:" + resp);
        } catch (Exception e) {
            logger.error(e.getMessage(), e);
            throw new RuntimeException("连接中心服务器失败");
        }
        return resp;
    }

    private String doPostHttps(String url, String data) throws NoSuchAlgorithmException, KeyManagementException, IOException {
        String strRet = "";
        URL requestUrl = new URL(url);
        HttpsURLConnection conn = (HttpsURLConnection)requestUrl.openConnection();
        SSLContext sc = createSslContext();
        conn.setSSLSocketFactory(sc.getSocketFactory());
        conn.setHostnameVerifier((s, sslSession) -> true);
        conn.setConnectTimeout(HTTP_CONNECT_TIME_OUT * 1000);
        conn.setReadTimeout(HTTP_READ_TIME_OUT * 1000);
        conn.setDoInput(true);
        conn.setDoOutput(true);
        conn.setRequestMethod("POST");
        conn.setRequestProperty("Content-Type", "application/json;charset=UTF-8");
        conn.connect();
        DataOutputStream out = new DataOutputStream(conn.getOutputStream());
        if (data != null){
            byte[] content = data.getBytes(StandardCharsets.UTF_8);
            out.write(content);
        }
        out.flush();
        out.close();
        StringBuilder result = new StringBuilder();
        try (BufferedReader br = new BufferedReader(new InputStreamReader(conn.getInputStream(), StandardCharsets.UTF_8))) {
            String line;
            while (null != (line = br.readLine())) {
                result.append(line).append("\n");
            }
        }
        conn.disconnect();
        strRet = result.toString();
        return strRet;
    }

    private static SSLContext createSslContext() throws NoSuchAlgorithmException, KeyManagementException {
        SSLContext sc = SSLContext.getInstance("SSL");
        sc.init(null, new TrustManager[]{new X509ExtendedTrustManager() {
            @Override
            public void checkClientTrusted(X509Certificate[] chain, String authType) throws CertificateException {

            }

            @Override
            public void checkServerTrusted(X509Certificate[] chain, String authType) throws CertificateException {

            }

            @Override
            public X509Certificate[] getAcceptedIssuers() {
                return null;
            }

            @Override
            public void checkClientTrusted(X509Certificate[] chain, String authType, Socket socket) throws CertificateException {

            }

            @Override
            public void checkServerTrusted(X509Certificate[] chain, String authType, Socket socket) throws CertificateException {

            }

            @Override
            public void checkClientTrusted(X509Certificate[] chain, String authType, SSLEngine engine) throws CertificateException {

            }

            @Override
            public void checkServerTrusted(X509Certificate[] chain, String authType, SSLEngine engine) throws CertificateException {

            }

        }}, new java.security.SecureRandom());

        return sc;
    }

}
