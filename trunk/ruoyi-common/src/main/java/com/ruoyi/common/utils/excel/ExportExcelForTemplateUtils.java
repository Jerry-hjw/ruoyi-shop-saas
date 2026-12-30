package com.ruoyi.common.utils.excel;

import cn.afterturn.easypoi.excel.ExcelExportUtil;
import cn.afterturn.easypoi.excel.entity.ExportParams;
import cn.afterturn.easypoi.excel.entity.TemplateExportParams;
import cn.afterturn.easypoi.handler.inter.IExcelExportServer;
import com.ruoyi.common.config.RuoYiConfig;
import com.ruoyi.common.exception.CustomException;
import org.apache.poi.ss.usermodel.*;
import java.io.File;
import java.io.FileOutputStream;
import java.io.IOException;
import java.io.OutputStream;
import java.util.ArrayList;
import java.util.List;
import java.util.Map;

public class ExportExcelForTemplateUtils {

    public static void exportExcel(TemplateExportParams templateExportParams,
                                   Map<String, Object> reportMap, String sheetName) {
        OutputStream out = null;
        Workbook workBook = null;
        try {
            //打开横向遍历
            templateExportParams.setColForEach(true);
            long l = System.currentTimeMillis();
            workBook = ExcelExportUtil.exportExcel(templateExportParams, reportMap);
            System.out.println(System.currentTimeMillis() - l);
            File saveFile = new File(RuoYiConfig.getDownloadPath() + sheetName);
            if (!saveFile.getParentFile().exists()) {
                saveFile.getParentFile().mkdirs();
            }
            out = new FileOutputStream(saveFile);
            workBook.write(out);
        } catch (Exception e) {
            throw new CustomException("导出Excel失败，请联系网站管理员！");
        } finally {
            if (workBook != null) {
                try {
                    workBook.close();
                } catch (IOException e1) {
                    e1.printStackTrace();
                }
            }
            if (out != null) {
                try {
                    out.close();
                } catch (IOException e1) {
                    e1.printStackTrace();
                }
            }
        }
    }

    public static void exportBigExcel(Class cls,
                                   Map<String, Object> reportMap, String sheetName) {
        OutputStream out = null;
        Workbook workBook = null;
        ExportParams params = new ExportParams((String) reportMap.get("title"),"時間："+ reportMap.get("dateStr").toString(),"sheet");
        params.setHeaderHeight(30);
        params.setStyle(ExcelExportStyler.class);
        try {
            List orderList = (ArrayList) reportMap.get("orderList");
            int orderSize = orderList.size();
            workBook = ExcelExportUtil.exportBigExcel(params, cls, new IExcelExportServer() {
                @Override
                public List<Object> selectListForExcelExport(Object o, int page) {
                    if ((int)o == page && page != 1){return null;}
                    if (page > (int)o){return null;}
                    if ((int)o == 1) {
                        return orderList;
                    }
                    if ((int)o == page + 1) {
                        return orderList.subList((page - 1) * 10000, orderSize);
                    }
                    return orderList.subList((page - 1) * 10000, page * 10000);
                }
            }, orderSize / 10000 + 1);
            sheetEnd(workBook,orderSize);//导出表结尾
            File saveFile = new File(RuoYiConfig.getDownloadPath() + sheetName);
            if (!saveFile.getParentFile().exists()) {
                saveFile.getParentFile().mkdirs();
            }
            out = new FileOutputStream(saveFile);
            workBook.write(out);
        } catch (Exception e) {
            throw new CustomException("导出Excel失败，请联系网站管理员！");
        } finally {
            if (workBook != null) {
                try {
                    workBook.close();
                } catch (IOException e1) {
                    e1.printStackTrace();
                }
            }
            if (out != null) {
                try {
                    out.close();
                } catch (IOException e1) {
                    e1.printStackTrace();
                }
            }
        }
    }
    private static void sheetEnd(Workbook workBook, int orderSize){
        String endSheetName ="sheet" +(orderSize > 90000 ? (orderSize - 90000)/100000 + 1 : "");
        Sheet sheet = workBook.getSheet(endSheetName);
        sheet.setDisplayGridlines(false);
        Cell cell = sheet.createRow(orderSize > 90000 ? (orderSize-90000)%100000+4 : orderSize + 3 + 4).createCell(4);
        CellStyle cellStyle = workBook.createCellStyle();
        Font font = workBook.createFont();
        font.setFontName("宋体"); // 字体样式
        font.setFontHeightInPoints((short) 14);   // 字体大小
        font.setFontHeight((short) 280);
        cellStyle.setFont(font);
        cell.setCellStyle(cellStyle);
        cell.setCellValue("財務簽名:");
    }
}
