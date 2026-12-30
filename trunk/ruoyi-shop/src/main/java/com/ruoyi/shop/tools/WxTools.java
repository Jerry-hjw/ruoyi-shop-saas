package com.ruoyi.shop.tools;

import com.alibaba.fastjson.JSON;
import com.ruoyi.common.core.cache.SystemCacheManager;
import com.ruoyi.common.utils.ExtHashMap;
import com.ruoyi.pay.sdk.umf.util.HttpUtils;
import com.ruoyi.pay.sdk.wx.model.WxToken;
import com.ruoyi.pay.sdk.wx.model.response.TokenResponse;
import com.ruoyi.system.service.ISysConfigService;
import org.apache.commons.codec.digest.DigestUtils;
import org.apache.commons.lang3.StringUtils;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Component;

import java.util.Arrays;
import java.util.Date;

/**
 * 微信工具类
 *
 * @author yuelong.liang
 */
@Component
public class WxTools {

	private Logger logger = LoggerFactory.getLogger(this.getClass());

	@Autowired
	private SystemCacheManager systemCacheManager;

	@Autowired
	private ISysConfigService sysConfigService;

	private WxToken wxToken;

	/**
	 * 调用接口前检查微信 token 是否已过期, 如果已过期, 从数据库获取 token
	 */
	private void checkToken() {
		this.wxToken = systemCacheManager.getCacheObject("wechatTokenModel");
		if(this.wxToken != null){
			logger.info("this.wxToken.token:"+this.wxToken.getAccessToken());
		}
//		if (isTimeout()) {
			this.getToken();
//		}
	}

	/**
	 * 判断 token 是否已过有效期, 如果已过有效期, 从数据库获取新的 token
	 * 7200 * 1000
	 *
	 * @return boolean
	 */
	private boolean isTimeout() {
		if(wxToken == null){
			return true;
		}
		return wxToken.getExpiresIn() * 1000 < System.currentTimeMillis() - wxToken.getUpdateTime().getTime();
	}

	/**
	 * 签名算法
	 * <p>
	 * 签名生成规则如下：参与签名的字段包括noncestr（随机字符串）, 有效的jsapi_ticket, timestamp（时间戳）, url（当前网页的URL，不包含#及其后面部分） 。
	 * 对所有待签名参数按照字段名的ASCII 码从小到大排序（字典序）后，使用URL键值对的格式（即key1=value1&key2=value2…）拼接成字符串string1。
	 * 这里需要注意的是所有参数名均为小写字符。对string1作sha1加密，字段名和字段值都采用原始值，不进行URL 转义。
	 * <p>
	 * 即signature=sha1(string1)。 示例：
	 * <p>
	 * noncestr=Wm3WZYTPz0wzccnW
	 * jsapi_ticket=sM4AOVdWfPE4DxkXGEs8VMCPGGVi4C3VM0P37wVUCFvkVAy_90u5h9nbSlYy3-Sl-HhTdfl2fzFy1AOcHKP7qg
	 * timestamp=1414587457
	 * url=http://mp.weixin.qq.com?params=value
	 *
	 * @return sign
	 */
	public String sign(String url) {
		checkToken();
		int index = url.indexOf("?");
		if (index < 0) {
			return null;
		}
		int endIndex = url.indexOf("#");
		String params = url.substring(index + 1, endIndex == -1 ? url.length() : endIndex);
		// 拼上 jsapi_ticket
		params += "&jsapi_ticket=" + wxToken.getOther();
		String signStr = sortRequestParams(params);
		return DigestUtils.sha256Hex(signStr);
	}

	/**
	 * 对 request 参数进行排序
	 *
	 * @param paramsStr paramStr
	 * @return sort request params
	 */
	private String sortRequestParams(String paramsStr) {
		String[] params = StringUtils.split(paramsStr, "&");
		Arrays.sort(params);
		// 构建代签名字符串
		StringBuilder builder = new StringBuilder();
		for (String param : params) {
			builder.append(param).append('&');
		}
		return builder.deleteCharAt(builder.length() - 1).toString();
	}

	private void getToken(){
		logger.info("wechat get token");
		String tokenUrl = sysConfigService.getConfigValueByConfigKey("wechat.token.url");
		String appId = sysConfigService.getConfigValueByConfigKey("wechat.appId");
		String appSecret = sysConfigService.getConfigValueByConfigKey("wechat.appSecret");
		String ticketUrl = sysConfigService.getConfigValueByConfigKey("wechat.ticket.url");
		logger.info("wechat.appId: " + appId);
		String result = HttpUtils.doGet(tokenUrl, new ExtHashMap<String, Object>("grant_type", "client_credential").extPut("appid", appId).extPut("secret", appSecret));
		logger.info(result);
		TokenResponse response = JSON.parseObject(result, TokenResponse.class);
		if (response != null && response.isSuccess()) {
			wxToken = new WxToken();
			wxToken.setUpdateTime(new Date());
			wxToken.setAccessToken(response.getAccessToken());
			wxToken.setExpiresIn(response.getExpiresIn());
			// 顺便获取 ticket
			logger.info("wxtoken: " + wxToken.getAccessToken());
			logger.info("wechat get ticket");
			result = HttpUtils.doGet(ticketUrl, new ExtHashMap<String, Object>("access_token", wxToken.getAccessToken()).extPut("type", "jsapi"));
			logger.info(result);
			response = JSON.parseObject(result, TokenResponse.class);
			if (response != null && response.isSuccess()) {
				wxToken.setOther(response.getTicket());
			}
			this.systemCacheManager.setCacheObject("wechatTokenModel",wxToken);
		}
	}


}
