package com.ruoyi.shop.utils;

import com.aspose.words.License;
import com.aspose.words.SaveFormat;
import com.ruoyi.common.config.RuoYiConfig;
import org.springframework.util.ResourceUtils;

import java.io.File;
import java.io.FileInputStream;
import java.io.FileOutputStream;
import java.io.InputStream;
import java.util.UUID;

public class DocUtil {

	public static boolean getLicense() {
		try {
			File file = ResourceUtils.getFile("classpath:templates/License.xml");
			InputStream is = new FileInputStream(file);
			License license = new License();
			license.setLicense(is);
			return true;
		} catch (Exception e) {
			e.printStackTrace();
		}
		return false;
	}

	/**
	 * 转换文件流
	 *
	 * @param address 本地文件地址
	 */
	public static void doc2pdf(String address,String out) {

		if (getLicense()) {
			try {
				File file = new File(out);
				if (!file.exists()) {
					file.createNewFile();
				}
				FileOutputStream os = new FileOutputStream(file);
				com.aspose.words.Document doc = new com.aspose.words.Document(address);                    //Address是将要被转化的word文档

				doc.save(os, SaveFormat.PDF);//支持DOC, DOCX, OOXML, RTF HTML, OpenDocument, PDF, EPUB, XPS, SWF 相互转换
			} catch (Exception e) {
				e.printStackTrace();
			}
		} else {
			System.out.println("转化失败");
		}

	}

	public static String encodingFilename(String filename)
	{
		filename = UUID.randomUUID() + "_" + filename + ".docx";
		return filename;
	}

	public static String encodingFilenamePdf(String filename)
	{
		filename = UUID.randomUUID() + "_" + filename + ".pdf";
		return filename;
	}

	public static String getAbsoluteFile(String filename)
	{
		String downloadPath = RuoYiConfig.getDownloadPath() + filename;
		File desc = new File(downloadPath);
		if (!desc.getParentFile().exists())
		{
			desc.getParentFile().mkdirs();
		}
		return downloadPath;
	}

}
