/**
 * Copyright (c) 2011-2014, hubin (__REDACTED_EMAIL__).
 * <p>
 * Licensed under the Apache License, Version 2.0 (the "License"); you may not
 * use this file except in compliance with the License. You may obtain a copy of
 * the License at
 * <p>
 * http://www.apache.org/licenses/LICENSE-2.0
 * <p>
 * Unless required by applicable law or agreed to in writing, software
 * distributed under the License is distributed on an "AS IS" BASIS, WITHOUT
 * WARRANTIES OR CONDITIONS OF ANY KIND, either express or implied. See the
 * License for the specific language governing permissions and limitations under
 * the License.
 */
package com.ruoyi.pay.sdk.util;

import com.alibaba.fastjson.JSONObject;

import java.io.BufferedReader;
import java.io.IOException;
import java.io.InputStream;
import java.io.InputStreamReader;
import java.io.PrintWriter;
import java.io.UnsupportedEncodingException;
import java.net.URLDecoder;
import java.net.URLEncoder;
import java.util.HashMap;
import java.util.Iterator;
import java.util.Map;
import java.util.logging.Logger;

import javax.servlet.ServletException;
import javax.servlet.http.HttpServletRequest;
import javax.servlet.http.HttpServletResponse;

/**
 * <p>
 * HTTP工具类
 * </p>
 *
 * @author hubin
 * @Date 2014-5-8
 */
public class HttpUtils {

	private static final Logger logger = Logger.getLogger("HttpUtil");

	/**
	 *
	 * 允许 JS 跨域设置
	 *
	 * <p>
	 * <!-- 使用 nginx 注意在 nginx.conf 中配置 -->
	 *
	 * http { ...... add_header Access-Control-Allow-Origin *; ...... }
	 * </p>
	 *
	 * <p>
	 * 非 ngnix 下，如果该方法设置不管用、可以尝试增加下行代码。
	 *
	 * response.setHeader("Access-Control-Allow-Origin", "*");
	 * </p>
	 *
	 * @param response
	 *            响应请求
	 */
	public static void allowJsCrossDomain(HttpServletResponse response) {
		response.setHeader("Access-Control-Allow-Credentials", "true");
		response.setHeader("Access-Control-Allow-Methods", "GET, OPTIONS, POST, PUT, DELETE");
		response.setHeader("Access-Control-Allow-Headers", "Origin, X-Requested-With, Content-Type, Accept");
		response.setHeader("Access-Control-Max-Age", "3600");
	}

	/**
	 *
	 * <p>
	 * 判断请求是否为 AJAX
	 * </p>
	 *
	 * @param request
	 *            当前请求
	 * @return
	 */
	public static boolean isAjax(HttpServletRequest request) {
		return "XMLHttpRequest".equals(request.getHeader("X-Requested-With"));
	}

	/**
	 *
	 * <p>
	 * AJAX 设置 response 返回状态
	 * </p>
	 *
	 * @param response
	 * @param status
	 *            HTTP 状态码
	 * @param tip
	 */
	public static void ajaxStatus(HttpServletResponse response, String charset, int status, String tip) {
		try {
			response.setContentType("text/html;charset=" + charset);
			response.setStatus(status);
			PrintWriter out = response.getWriter();
			out.print(tip);
			out.flush();
		} catch (IOException e) {
			logger.severe(e.toString());
		}
	}

	/**
	 *
	 * <p>
	 * 获取当前 URL 包含查询条件
	 * </p>
	 *
	 * @param request
	 * @param encode
	 *            URLEncoder编码格式
	 * @return
	 * @throws IOException
	 */
	public static String getQueryString(HttpServletRequest request, String encode) throws IOException {
		StringBuffer sb = new StringBuffer(request.getRequestURL());
		String query = request.getQueryString();
		if (query != null && query.length() > 0) {
			sb.append("?").append(query);
		}
		return URLEncoder.encode(sb.toString(), encode);
	}

	/**
	 *
	 * <p>
	 * getRequestURL是否包含在URL之内
	 * </p>
	 *
	 * @param request
	 * @param url
	 *            参数为以';'分割的URL字符串
	 * @return
	 */
	public static boolean inContainURL(HttpServletRequest request, String url) {
		boolean result = false;
		if (url != null && !"".equals(url.trim())) {
			String[] urlArr = url.split(";");
			StringBuffer reqUrl = new StringBuffer(request.getRequestURL());
			for (int i = 0; i < urlArr.length; i++) {
				if (reqUrl.indexOf(urlArr[i]) > 1) {
					result = true;
					break;
				}
			}
		}
		return result;
	}

	/**
	 * <p>
	 * URLEncoder 返回地址
	 * </p>
	 *
	 * @param url
	 *            跳转地址
	 * @param retParam
	 *            返回地址参数名
	 * @param retUrl
	 *            返回地址
	 * @return
	 */
	public static String encodeRetURL(String url, String retParam, String retUrl, String charset) {
		return encodeRetURL(url, retParam, retUrl, null, charset);
	}

	/**
	 * <p>
	 * URLEncoder 返回地址
	 * </p>
	 *
	 * @param url
	 *            跳转地址
	 * @param retParam
	 *            返回地址参数名
	 * @param retUrl
	 *            返回地址
	 * @param Map
	 *            携带参数
	 * @return
	 */
	public static String encodeRetURL(String url, String retParam, String retUrl, Map<String, String> data,
	                                  String charset) {
		if (url == null) {
			return null;
		}

		StringBuffer retStr = new StringBuffer(url);
		retStr.append("?");
		retStr.append(retParam);
		retStr.append("=");
		try {
			retStr.append(URLEncoder.encode(retUrl, charset));
		} catch (UnsupportedEncodingException e) {
			logger.severe("encodeRetURL error." + url);
			e.printStackTrace();
		}

		if (data != null) {
			for (Map.Entry<String, String> entry : data.entrySet()) {
				retStr.append("&").append(entry.getKey()).append("=").append(entry.getValue());
			}
		}

		return retStr.toString();
	}

	/**
	 * <p>
	 * URLDecoder 解码地址
	 * </p>
	 *
	 * @param url
	 *            解码地址
	 * @return
	 */
	public static String decodeURL(String url, String charset) {
		if (url == null) {
			return null;
		}
		String retUrl = "";

		try {
			retUrl = URLDecoder.decode(url, charset);
		} catch (UnsupportedEncodingException e) {
			logger.severe("encodeRetURL error." + url);
			e.printStackTrace();
		}

		return retUrl;
	}

	/**
	 * <p>
	 * GET 请求
	 * </p>
	 *
	 * @param request
	 * @return boolean
	 */
	public static boolean isGet(HttpServletRequest request) {
		return "GET".equalsIgnoreCase(request.getMethod());
	}

	/**
	 * <p>
	 * POST 请求
	 * </p>
	 *
	 * @param request
	 * @return boolean
	 */
	public static boolean isPost(HttpServletRequest request) {
		return "POST".equalsIgnoreCase(request.getMethod());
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
			logger.severe("sendRedirect location:" + location);
			e.printStackTrace();
		}
	}

	/**
	 * <p>
	 *     转发到 viewName
	 * </p>
	 * @param request request
	 * @param response response
	 * @param viewName viewName
	 */
	public static void forward(HttpServletRequest request, HttpServletResponse response, String viewName) {
		try {
			request.getRequestDispatcher(viewName).forward(request, response);
		} catch (ServletException | IOException e) {
			logger.severe("forward location:" + viewName);
			e.printStackTrace();
		}
	}

	/**
	 * <p>
	 * 获取Request Playload 内容
	 * </p>
	 *
	 * @param request
	 * @return Request Playload 内容
	 */
	public static String requestPlayload(HttpServletRequest request) throws IOException {
		StringBuilder stringBuilder = new StringBuilder();
		BufferedReader bufferedReader = null;
		try {
			InputStream inputStream = request.getInputStream();
			if (inputStream != null) {
				bufferedReader = new BufferedReader(new InputStreamReader(inputStream));
				char[] charBuffer = new char[128];
				int bytesRead = -1;
				while ((bytesRead = bufferedReader.read(charBuffer)) > 0) {
					stringBuilder.append(charBuffer, 0, bytesRead);
				}
			} else {
			}
		} catch (IOException ex) {
			throw ex;
		} finally {
			if (bufferedReader != null) {
				try {
					bufferedReader.close();
				} catch (IOException ex) {
					throw ex;
				}
			}
		}
		return stringBuilder.toString();
	}

	/**
	 * <p>
	 * 获取当前完整请求地址
	 * </p>
	 *
	 * @param request
	 * @return 请求地址
	 */
	public static String getRequestUrl(HttpServletRequest request) {
		StringBuffer url = new StringBuffer(request.getScheme());
		// 请求协议 http,https
		url.append("://");
		url.append(request.getHeader("host"));// 请求服务器
		url.append(request.getRequestURI());// 工程名
		if (request.getQueryString() != null) {
			// 请求参数
			url.append("?").append(request.getQueryString());
		}
		return url.toString();
	}

	/**
	 * <p>
	 * 获取当前项目完整web地址
	 * </p>
	 *
	 * @param request
	 * @return 请求地址
	 */
	public static String getBaseBath(HttpServletRequest request) {
		StringBuffer url = new StringBuffer(request.getScheme());
		// 请求协议 http,https
		url.append("://");
		url.append(request.getServerName());// 服务器名称
		url.append(":");
		url.append(request.getServerPort());// 服务器端口
		url.append(request.getContextPath());// 工程名
		return url.toString();
	}

	/**
	 * 重构请求参数
	 *
	 * @param map
	 *            请求参数集
	 * @return 重构后的请求参数集
	 */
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
			logger.severe(e.getMessage());
		}
		return map;
	}

	public static void responseJson(Object obj, HttpServletResponse response) {
		response.setContentType("application/json");
		response.setCharacterEncoding("UTF-8");
		try {
			response.getWriter().write(JSONObject.toJSONString(obj));
		} catch (IOException e) {
			e.printStackTrace();
		}
	}
}
