package com.ruoyi.shop.tools;

import com.github.kevinsawicki.http.HttpRequest;
import lombok.extern.slf4j.Slf4j;
import org.springframework.http.MediaType;
import org.springframework.stereotype.Component;

/**
 * @description:
 * @author: genlin.Li
 * @create: 2023-04-27 14:03
 **/
@Component
@Slf4j
public class HttpRequestTools {


    public String doPost(String url,String data) {
        String responseBody = HttpRequest.post(url)
                .contentType(MediaType.APPLICATION_JSON_VALUE, HttpRequest.CHARSET_UTF8)
                .trustAllCerts()
                .trustAllHosts()
                .send(data)
                .connectTimeout(60 * 1000)
                .readTimeout(60 * 1000).body();
        log.info("responseBody:{}",responseBody);
        return responseBody;
    }

}
