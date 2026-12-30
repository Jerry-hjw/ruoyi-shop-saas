package com.ruoyi.common.utils.i18n;

import com.ruoyi.common.enums.LanguageEnum;

import java.io.*;
import java.net.URLDecoder;
import java.text.MessageFormat;
import java.util.Properties;

/**
 * @author Monster
 * 
 */
public class I18N {

	protected static final String I18N = File.separator + "i18n"
			+ File.separator;
	protected static final String US = "message_en_US.properties";
	protected static final String CN = "message_zh_CN.properties";
	protected static final String PT = "message_pt_PT.properties";

	protected static final String LANGUAGE_ZH_TW = "zh_TW";

	public static String getI18N(String language, String key) {
		String val;
		Properties prop = null;
		try {
			prop = getPropI18N(check(language));
		} catch (FileNotFoundException e) {
			e.printStackTrace();
		}
		val = prop.getProperty(key);
		return val;
	}

	private static String check(String language) {
		if (language == null || language == "") {
			language = LANGUAGE_ZH_TW;
		}
		return language;
	}

	public static Properties getPropI18N(String language)
			throws FileNotFoundException {
		Properties prop;
		File file = getPropFile(language);
		if (file == null) {
			throw new NullPointerException();
		}
		if (!file.exists()) {
			throw new FileNotFoundException("国际化资源文件没有找到！");
		} else {
			prop = getProp(file);
		}
		return prop;
	}

	public static EnumFake[] getI18N(String language, EnumFake[] enumFakes) {
		Properties prop = null;
		try {
			prop = getPropI18N(language);
		} catch (FileNotFoundException e) {
			e.printStackTrace();
		}
		int len = enumFakes.length;
		for (int i = 0; i < len; i++) {
			EnumFake enumFake = enumFakes[i];
			enumFake.setName(prop.getProperty(enumFake.getName()));
		}
		return enumFakes;
	}

	public static String[] getI18N(String language, String[] strs) {
		try {
			Properties prop = getPropI18N(language);
			int len = strs.length;
			for (int i = 0; i < len; i++) {
				strs[i] = prop.getProperty(strs[i]);
			}
		} catch (Exception e) {
			e.printStackTrace();
		}
		return strs;
	}

	protected static Properties getProp(File file) {
		Properties prop = null;
		try {
			prop = new Properties();
			InputStream in = new BufferedInputStream(new FileInputStream(file));
			prop.load(new InputStreamReader(in, "UTF-8"));
		} catch (IOException e) {
			e.printStackTrace();
		}
		return prop;
	}

	protected static File getPropFile(String lanauge) {
		String path = I18N.class.getClassLoader().getResource(File.separator)
				.getPath();
		try {
			path = URLDecoder.decode(path, "UTF-8");
			path = path.substring(0, path.length() - 1);
			if (lanauge.equals(LanguageEnum.CN.getName())) {
				path += I18N + CN;
			} else if (lanauge.equals(LanguageEnum.PT.getName())) {
				path += I18N + PT;
			} else if (lanauge.equals(LanguageEnum.EN.getName())) {
				path += I18N + US;
			}
		} catch (UnsupportedEncodingException e) {
			e.printStackTrace();
		}
		return new File(path);
	}

	public static void main(String[] args) throws UnsupportedEncodingException {
		String path = "D:\\Git\\master-market-info\\ruoyi-admin\\src\\main\\resources\\i18n\\message_zh_CN.properties";
		path = URLDecoder.decode(path, "UTF-8");
		Properties properties = getProp(new File(path));
		String a = properties.getProperty("system.config.add.error");
		String msg= MessageFormat.format(a,"停车场");
		System.out.println("模板字符串："+properties);
		System.out.println("替换后的字符串："+msg);
	}
}
