package com.ruoyi.common.utils.i18n;


import org.apache.commons.lang.StringUtils;

import java.io.File;
import java.io.FileNotFoundException;
import java.io.UnsupportedEncodingException;
import java.net.URLDecoder;
import java.text.MessageFormat;
import java.util.Properties;


/**
 * @author Monster
 * 
 */
public class I18NApi extends I18N {

    // API取国际化文件
//    public static String getI18N(String language, String type, String proNode) {
//        if (MessageType.cpsType.getCode().equals(type)) {
//            return getI18N(language).getProperty(MessageType.cpsType.getName() + proNode);
//        }
//        if (MessageType.verificationType.getCode().equals(type)) {
//            return getI18N(language).getProperty(MessageType.verificationType.getName()+proNode);
//        }
//        return getI18N(language).getProperty(proNode);
//    }

    // message为替换的字符
    public static String getI18N(String language, String type, String proNode,String message) {
        if (MessageType.cpsType.getCode().equals(type)) {
            return getI18N(language).getProperty(MessageType.cpsType.getName() + proNode);
        }
        if (MessageType.verificationType.getCode().equals(type)) {
            return getI18N(language).getProperty(MessageType.verificationType.getName()+proNode);
        }
        String value = getI18N(language).getProperty(proNode);
        return MessageFormat.format(value,message);
    }

    // message为替换的字符
    public static String getI18N(String language, String proNode,String message) {
        String value = getI18N(language).getProperty(proNode);
        return MessageFormat.format(value,message);
    }

    public static Properties getI18N(String language) {
        Properties prop = null;
        try {
            if (StringUtils.isEmpty(language)) {
                prop=getNewPropI18N();
            } else {
                prop = getPropI18N(language);
            }
        } catch (FileNotFoundException e) {
            e.printStackTrace();
        }
        return prop;
    }
    public static Properties getNewPropI18N()
            throws FileNotFoundException {
        Properties prop;
        File file = getPropFile();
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
    protected static File getPropFile() {
        String path = I18N.class.getClassLoader().getResource(File.separator)
                .getPath();
        try {
            path = URLDecoder.decode(path, "UTF-8");
            path = path.substring(0, path.length() - 1);
            path += I18N + CN;
        } catch (UnsupportedEncodingException e) {
            e.printStackTrace();
        }
        return new File(path);
    }
}
