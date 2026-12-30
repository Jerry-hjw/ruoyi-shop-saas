package com.ruoyi.foreign.api.controller.core;

import com.alibaba.fastjson.JSON;
import com.alibaba.fastjson.serializer.SerializerFeature;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.web.bind.ServletRequestDataBinder;
import org.springframework.web.bind.annotation.InitBinder;

import javax.servlet.http.HttpServletRequest;
import javax.servlet.http.HttpServletResponse;
import javax.validation.ConstraintViolation;
import javax.validation.Validation;
import javax.validation.Validator;
import javax.validation.ValidatorFactory;
import java.io.*;
import java.net.SocketException;
import java.util.*;
import java.util.zip.ZipEntry;
import java.util.zip.ZipOutputStream;

public class SuperController {

    private final Logger logger = LoggerFactory.getLogger(this.getClass());

    @InitBinder
    public void initBinder(ServletRequestDataBinder binder) {
        /**
         * 自动转换日期类型的字段格式
         */
        binder.registerCustomEditor(Date.class, new DateRegexpEditor());
        /**
         * 防止XSS攻击
         */
        binder.registerCustomEditor(String.class, new StringEscapeEditor(true, false));
    }

    /**
     * 返回 JSON 格式对象
     *
     * @param object 转换对象
     * @return
     */
    protected String toJson(Object object) {
        return JSON.toJSONString(object, SerializerFeature.BrowserCompatible);
    }

    /**
     * 返回 JSON 格式对象
     *
     * @param object 转换对象
     * @param format 序列化特点
     * @return
     */
    protected String toJson(Object object, String format) {
        if (format == null) {
            return toJson(object);
        }
        return JSON.toJSONStringWithDateFormat(object, format, SerializerFeature.WriteDateUseDateFormat);
    }

    protected <Bean> String validateBean(Bean bean) {
        String errorMessage = null;
        ValidatorFactory factory = Validation.buildDefaultValidatorFactory();
        Validator validator = factory.getValidator();
        Set<ConstraintViolation<Bean>> violations = validator.validate(bean);
        if (violations.size() == 0) {
            return errorMessage;
        }
        for (ConstraintViolation<Bean> violation : violations) {
            errorMessage = violation.getMessage();
            break;
        }
        return errorMessage;
    }

    protected <Bean> String validateBean(Bean bean, String[] propertyNames) {
        String errorMessage = null;
        ValidatorFactory factory = Validation.buildDefaultValidatorFactory();
        Validator validator = factory.getValidator();
        if (propertyNames == null || propertyNames.length == 0) {
            return null;
        }
        for (int i = 0; i < propertyNames.length; i++) {
            Set<ConstraintViolation<Bean>> violations = validator.validateProperty(bean, propertyNames[i]);
            if (violations.size() == 0) {
                continue;
            }
            for (ConstraintViolation<Bean> violation : violations) {
                errorMessage = violation.getMessage();
                break;
            }
        }
        return errorMessage;
    }

    protected <Bean> ConstraintViolation<Bean> validateBeans(Bean bean) {
        ValidatorFactory factory = Validation.buildDefaultValidatorFactory();
        Validator validator = factory.getValidator();
        Set<ConstraintViolation<Bean>> violations = validator.validate(bean);
        if (violations.size() == 0) {
            return null;
        }
        for (ConstraintViolation<Bean> violation : violations) {
            return violation;
        }
        return null;
    }

    protected <Bean> ConstraintViolation<Bean> validateBeans(Bean bean, String[] propertyNames) {
        ValidatorFactory factory = Validation.buildDefaultValidatorFactory();
        Validator validator = factory.getValidator();
        if (propertyNames == null || propertyNames.length == 0) {
            return null;
        }
        for (int i = 0; i < propertyNames.length; i++) {
            Set<ConstraintViolation<Bean>> violations = validator.validateProperty(bean, propertyNames[i]);
            if (violations.size() == 0) {
                continue;
            }
            for (ConstraintViolation<Bean> violation : violations) {
                return violation;
            }
        }
        return null;
    }

    /**
     * 下载文件,文件名长度无限制 不支持国际化
     *
     * @param response
     * @param downloadFile 下载文件
     * @param contentType
     * @throws Exception
     */
    protected void download(HttpServletResponse response, File downloadFile, String contentType) {
        BufferedInputStream bis = null;// 缓冲输入流
        BufferedOutputStream bos = null;// 缓冲输出流
        try {
            long fileLength = downloadFile.length();// 获得文件长度
            response.reset();// 清空输出环境
            response.setContentType("application/octet-stream;");// 设置发送到客户端的响应的内容类型
            response.setHeader("Content-disposition",
                    "attachment; filename=" + new String(downloadFile.getName().getBytes("UTF-8"), "ISO8859-1"));// 设置响应头
            response.setHeader("Content-Length", String.valueOf(fileLength));// 设置文件大小
            bis = new BufferedInputStream(new FileInputStream(downloadFile));// 封装输入流
            bos = new BufferedOutputStream(response.getOutputStream());// 封装输出流
            byte[] buff = new byte[2048];
            int bytesRead;
            while ((bytesRead = bis.read(buff, 0, buff.length)) != -1) {
                bos.write(buff, 0, bytesRead);
            }
        } catch (SocketException e) {
            logger.info(
                    "ClientAbortException:  java.net.SocketException: Connection reset by peer: socket write error");
        } catch (IOException e) {
            logger.info(this.getClass() + " : " + e.getMessage());
        } finally {
            if (bis != null) {
                try {
                    bis.close();
                } catch (IOException e) {
                    e.printStackTrace();
                }
            }
            if (bos != null) {
                try {
                    bos.close();
                } catch (IOException e) {
                    e.printStackTrace();
                }
            }
        }
    }

    /**
     * 下载图片
     *
     * @param response
     * @param downloadImage
     */
    protected void downloadImage(HttpServletResponse response, File downloadImage) {
        this.download(response, downloadImage, "image/jpeg;");
    }

    /**
     * 下载文件支持中文,文件名长度无限制 不支持国际化
     *
     * @param response
     * @param downloadFile 下载文件
     * @throws Exception
     */
    protected void downloadFile(HttpServletResponse response, File downloadFile) {
        this.download(response, downloadFile, "application/octet-stream;");
    }

    /**
     * 将文件列表打包成zip供用户下载
     *
     * @param request
     * @param response
     * @param downloadFileList 下载文件列表
     */
    protected void downloadZip(HttpServletRequest request, HttpServletResponse response, List<File> downloadFileList) {
        InputStream input = null;// 定义文件输入流
        ZipOutputStream zipOutput = null;// 定义压缩输出流
        File zipFile = new File(request.getSession().getServletContext().getRealPath("/") + UUID.randomUUID() + ".zip");
        try {
            zipOutput = new ZipOutputStream(new FileOutputStream(zipFile));
            // 将下载文件列表打包成zip压缩包
            for (File file : downloadFileList) {
                input = new FileInputStream(file);// 设置文件输入流
                // 每一个被压缩的文件都用ZipEntry表示,需要为每一个压缩后的文件设置名称
                zipOutput.putNextEntry(new ZipEntry(file.getName()));
                int temp = 0;// 接收输入的数据
                while ((temp = input.read()) != -1) {// 读取内容
                    zipOutput.write(temp);// 压缩输出内容
                }
                input.close();
                // file.delete();// 刪除文件
            }
            zipOutput.close();
            // 下载zip文件
            this.downloadFile(response, zipFile);
            // 下载完毕后刪除zip文件
            zipFile.delete();
        } catch (Exception e) {
            throw new RuntimeException("下載錯誤，文件已不存在");
        }
    }

    @SuppressWarnings("rawtypes")
    public Map<String, String> buildRequestParameters(HttpServletRequest request) throws IOException {
        request.setCharacterEncoding("UTF-8");
        Map parameters = request.getParameterMap();
        Map<String, String> map = new HashMap<String, String>();
        if (parameters != null && parameters.size() > 0) {
            for (Iterator iter = parameters.keySet().iterator(); iter.hasNext(); ) {
                String key = (String) iter.next();
                String[] values = (String[]) parameters.get(key);
                if (values.length == 1) {
                    map.put(key, values[0]);
                }
            }
        }
        return map;
    }
}
