package com.ruoyi.common.utils.sms;


import com.baomidou.mybatisplus.core.toolkit.IdWorker;
import com.github.kevinsawicki.http.HttpRequest;
import com.ruoyi.common.constant.SmsErrorCode;
import org.apache.commons.codec.binary.Base64;
import org.apache.commons.codec.digest.DigestUtils;
import org.apache.commons.lang3.ArrayUtils;
import org.apache.commons.lang3.StringUtils;
import org.apache.commons.lang3.exception.ExceptionUtils;
import org.apache.logging.log4j.LogManager;
import org.apache.logging.log4j.Logger;

import javax.net.ssl.HostnameVerifier;
import javax.net.ssl.HttpsURLConnection;
import javax.net.ssl.SSLSession;
import java.io.BufferedInputStream;
import java.io.BufferedOutputStream;
import java.io.IOException;
import java.io.UnsupportedEncodingException;
import java.net.URL;
import java.net.URLConnection;
import java.util.LinkedList;
import java.util.ListIterator;
import java.util.Map;
import java.util.TreeMap;

/**
 * 发送短信工具类
 * 
 * @author Stephen.wong
 *
 */
public class SendSmsUtils {
	private static final Logger logger = LogManager.getLogger(SendSmsUtils.class);

	private static final String SMS_URL_KEY = "ectone.sms.url";
	private static final String SMS_MERID_KEY = "ectone.sms.merId";
	private static final String SMS_SECRETKEY_KEY = "ectone.sms.secretKey";
	private static final String SMS_MESSAGE_TEMPLATE_KEY = "ectone.sms.messageTemplate";

	private static final String SMS_API_RESPONSE_STATUS_KEY = "status";

	/**
	 * 对接SMS平台发送验证码短信
	 * 
	 * @param callNumber
	 *            区号-手机号码
	 * @return boolean
	 */
	public static boolean sendVerifyCode(String callNumber, String messageContent, String SMS_URL,String SMS_MERID,String SMS_SECRETKEY) {

		boolean sendFlag = false;
		try {
//			PropertiesConfiguration configuration = PropertiesFileUtil.getInstance("config.properties");
			// 替换成你的AK


			Map<String, String> smsParamsMap = new TreeMap<>();
			// 发送任务流水号（不可重复）
			smsParamsMap.put("sequenceNumber", IdWorker.get32UUID());
			// 商户编号
			smsParamsMap.put("merId", SMS_MERID);
			// 商戶對接私匙
			smsParamsMap.put("secretKey", SMS_SECRETKEY);
			// 接收短信手机号码 格式要求：区号-手机号码
			smsParamsMap.put("callNumber", callNumber);
			// 回調Url
			smsParamsMap.put("callbackUrl", "");
			// 短訊內容
			smsParamsMap.put("messageContent", messageContent);
			// 保留域，暫未用
			smsParamsMap.put("reserved", "");

			logger.info("SMS - Send parameters(" + smsParamsMap + ")");
			logger.info("SMS - URL : " + SMS_URL);
			String responseStr = sendSms(SMS_URL, smsParamsMap);
			logger.info("SMS - Receive data(" + responseStr + ")");

			if (responseStr.isEmpty()) {
				logger.info("SMS-Error: " + SmsErrorCode.message500);
			}
			String[] respMsgStr = responseStr.split(SMS_API_RESPONSE_STATUS_KEY + "=");
			String[] errorMsgArr = respMsgStr[1].substring(0, respMsgStr[1].indexOf("&")).split(":");
			if (SmsErrorCode.code00.equals(errorMsgArr[0])) {
				sendFlag = true;
			} else {
				logger.info("SMS-Error: " + SmsErrorCode.message500);
			}
		} catch (Exception e) {
			logger.error(ExceptionUtils.getStackTrace(e));
		}
		return sendFlag;
	}

	private static String sendSms(String url, Map<String, String> params) throws UnsupportedEncodingException {

//		String response = doPostQueryCmd(url, createPostStri(params));
		String response = HttpRequest.post(url)
				.trustAllCerts().trustAllHosts().send(createPostStri(params))
				.body();
		logger.info("---------------HttpRequest response:" + response);
		return response;
	}

	private static String createPostStri(Map<String, String> params) throws UnsupportedEncodingException {
		String result;
		String secretKey = params.get("secretKey");
		params.remove("secretKey");

		params.put("accessKey", signMap(params, secretKey));

		result = joinMap2PostParam(params, "&", true);

		return result;
	}

	/**
	 * 
	 * @param params
	 * @param key
	 * @return
	 * @throws UnsupportedEncodingException
	 */
	private static String signMap(Map<String, String> params, String key) throws UnsupportedEncodingException {
		String str = joinMap2PostParam(params, "&", false) + key;
		return DigestUtils.sha256Hex(str);
	}

	/**
	 * 将参数Map中的值组装成String
	 * @param map
	 * @param connector
	 * @param isencode
	 * @return
	 * @throws UnsupportedEncodingException
	 */
	private static String joinMap2PostParam(Map<String, String> map, String connector, boolean isencode) throws UnsupportedEncodingException {
		StringBuffer b = new StringBuffer();
		for (Map.Entry<String, String> entry : map.entrySet()) {
			if (!ArrayUtils.contains(new String[] { "" }, entry.getKey())) {
				b.append(entry.getKey());
				b.append('=');
				if (entry.getValue() != null) {
					if (!isencode) {
						b.append(entry.getValue());
					} else {
						b.append(StringUtils.isBlank(entry.getValue()) ? "" : new String(new Base64().encode(entry.getValue().getBytes("UTF-8"))));
					}
				}
				b.append(connector);
			}
		}
		return b.toString();
	}

	private static String doPostQueryCmd(String strURL, String req) {
		String result;
		BufferedInputStream in = null;
		BufferedOutputStream out = null;
		try {
			URL url = new URL(strURL);
			URLConnection con = url.openConnection();
			if (con instanceof HttpsURLConnection) {
				((HttpsURLConnection) con).setHostnameVerifier(new HostnameVerifier() {
					@Override
					public boolean verify(String hostname, SSLSession session) {
						return true;
					}
				});
			}
			con.setUseCaches(false);
			con.setDoInput(true);
			con.setDoOutput(true);
			out = new BufferedOutputStream(con.getOutputStream());
			byte outBuf[] = req.getBytes("UTF-8");
			System.out.println(req);
			out.write(outBuf);
			out.close();
			in = new BufferedInputStream(con.getInputStream());
			result = ReadByteStream(in);
			logger.info("SMS result : " + result);
		} catch (Exception ex) {
			System.out.print(ex);
			return "";
		} finally {
			if (out != null) {
				try {
					out.close();
				} catch (IOException e) {
				}
			}
			if (in != null) {
				try {
					in.close();
				} catch (IOException e) {
				}
			}
		}
		if (result == null) {
			return "";
		} else {
			return result;
		}
	}

	private static String ReadByteStream(BufferedInputStream in) throws IOException {
		LinkedList<Mybuf> bufList = new LinkedList<>();
		int size = 0;
		byte buf[];
		do {
			buf = new byte[128];
			int num = in.read(buf);
			if (num == -1)
				break;
			size += num;
			bufList.add(new Mybuf(buf, num));
		} while (true);
		buf = new byte[size];
		int pos = 0;
		for (ListIterator<Mybuf> p = bufList.listIterator(); p.hasNext();) {
			Mybuf b = p.next();
			for (int i = 0; i < b.size;) {
				buf[pos] = b.buf[i];
				i++;
				pos++;
			}

		}
		return new String(buf, "UTF-8");
	}
}

/**
 *
 * @author carson.liang
 *
 */
class Mybuf {
	public byte buf[];
	public int size;

	public Mybuf(byte b[], int s) {
		buf = b;
		size = s;
	}
}
