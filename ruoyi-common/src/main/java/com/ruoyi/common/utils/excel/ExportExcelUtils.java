//package com.ruoyi.common.utils.excel;
//
//
//
//
//import com.ruoyi.common.annotation.excel.*;
//import com.ruoyi.common.utils.StringUtils;
//import org.apache.poi.hssf.util.HSSFColor;
//import org.apache.poi.ss.usermodel.Font;
//import org.apache.poi.hssf.usermodel.HSSFClientAnchor;
//import org.apache.poi.hssf.usermodel.HSSFDataFormat;
//import org.apache.poi.hssf.usermodel.HSSFRichTextString;
//import org.apache.poi.hssf.usermodel.HSSFWorkbook;
//import org.apache.poi.ss.usermodel.*;
//import org.apache.poi.ss.util.CellRangeAddress;
//
//import java.io.IOException;
//import java.lang.annotation.Annotation;
//
//
//import java.io.OutputStream;
//import java.lang.reflect.Field;
//import java.lang.reflect.Method;
//import java.math.BigDecimal;
//import java.text.DecimalFormat;
//import java.text.SimpleDateFormat;
//import java.util.*;
//
//
//@SuppressWarnings({ "rawtypes" })
//public class ExportExcelUtils<T> {
//    private DecimalFormat df = new DecimalFormat("##.00");
//    private DecimalFormat bf = new DecimalFormat("##.#######");
//    //public final static String V_LONG_DATE = "yyyy-MM-dd HH:mm:ss";
//    public final static String V_LONG_DATE = "yyyy-MM-dd";
//
//    /**
//     * 用户导出的excel的方法
//     *
//     * @param conditions
//     * @param dataset
//     * @param out
//     * @param type
//     */
//    public void exportExcel(Map conditions, Collection<T> dataset, OutputStream out, Class<? extends T> type,
//                            Date createTime) {
//        exportExcel(conditions, dataset, out, V_LONG_DATE, type, true, createTime);
//    }
//
//    /**
//     * 这是一个通用的方法，利用了JAVA的反射机制，可以将放置在JAVA集合中并且符号一定条件的数据以EXCEL 的形式输出到指定IO设备上
//     *
//     * @param dataset
//     *            需要显示的数据集合,集合中一定要放置符合javabean风格的类的对象。此方法支持的.
//     *            javabean属性的数据类型有基本数据类型及String,Date,byte[](图片数据)
//     * @param out
//     *            与输出设备关联的流对象，可以将EXCEL文档导出到本地文件或者网络中
//     * @param pattern
//     *            如果有时间数据，设定输出格式。默认为"yyyy-MM-dd"
//     */
//    public void exportExcel(Map conditions, Collection<T> dataset, OutputStream out, String pattern,
//                            Class<? extends T> type, boolean needPageFoot, Date createTime) {
//        // 声明一个工作薄
//        // Workbook workbook = new Workbook();
//        // Workbook workbook = new SXSSFWorkbook(100);
//        HSSFWorkbook workbook = new HSSFWorkbook();
//        workbook.setForceFormulaRecalculation(true);
//        // 生成一个表格
//        Sheet sheet = workbook.createSheet(getExcelTableName(type));
//        // 设置表格默认列宽度为15个字节
//        // sheet.setDefaultColumnWidth((short) 15);
//        // sheet.autoSizeColumn((short) 15);
//        // sheet.setDefaultColumnWidth(15);
//        // 生成表标题样式
//        CellStyle titleStyle = generateTitleStyle(workbook);
//        // 生成条件样式
//        CellStyle conditionStyle = generateConditionStyle(workbook);
//        // 生成列表标题样式
//        CellStyle columnTitleStyle = generateColumnTitleStyle(workbook);
//        // 生成列表样式
//        CellStyle columnStyle = generateColumnStyle(workbook);
//        // 生成后2位百分比样式
//        CellStyle percentageStyle = generatePercentageStyle(workbook);
//        // 生成后4位百分比样式
//        CellStyle percentageFourStyle = generatePercentageFourStyle(workbook);
//        // 生成列表綠色样式
//        // CellStyle greenColoumnStyle = generateColumnGreenStyle(workbook);
//        // 生成列表紅色样式
//        // CellStyle redColoumnStyle = generateColumnRedStyle(workbook);
//        // 右對齊
//        CellStyle rightColoumnStyle = generateColumnRightStyle(workbook);
//        // 2014-10-15右對齊且帶小數
//        CellStyle BigDecimalColoumnStyle = generateColumnBigDecimal(workbook);
//
//        CellStyle currencyColoumnStyle = generateColumnCurrency(workbook);
//
//        /*
//         * // 声明一个画图的顶级管理器 Patriarch patriarch = sheet.createDrawingPatriarch(); //
//         * 定义注释的大小和位置,详见文档 Comment comment = patriarch.createComment(new
//         * HSSFClientAnchor(0, 0, 0, 0, (short) 4, 2, (short) 6, 5)); // 设置注释内容
//         * comment.setString(new HSSFRichTextString("可以在POI中添加注释！")); //
//         * 设置注释作者，当鼠标移动到单元格上是可以在状态栏中看到该内容. comment.setAuthor("__REDACTED_BRAND__");
//         */
//        int index = 0;
//        // 产生表格标题行
//        Row row = sheet.createRow(index++);
//        Cell cellTitle = row.createCell(0);
//        HSSFRichTextString textTitle = new HSSFRichTextString(getExcelTableName(type));
//        cellTitle.setCellValue(textTitle);
//        cellTitle.setCellStyle(titleStyle);
//        row.setHeight((short) 550);
//        CellRangeAddress region = new CellRangeAddress(0, (short) 0, 0, (short) getFieldNumber(type) - 1);
//        sheet.addMergedRegion(region);
//        Iterator iterator = conditions.keySet().iterator();
//        int keyIndex = 0;
//        Row conditionRow = null;
//        HSSFDataFormat dataFormat = workbook.createDataFormat();
//        // 单元格格式为文本
//        short textDataFormat = dataFormat.getFormat("@");
//
//        while (iterator.hasNext()) {
//            Object object = iterator.next();
//            int columnIndex = 0;
//            if (keyIndex % 2 == 0) {
//                conditionRow = sheet.createRow(index);
//            } else {
//                columnIndex = 2;
//                index++;
//            }
//            Cell cell0 = conditionRow.createCell(columnIndex++);
//            cell0.setCellStyle(columnTitleStyle);
//            HSSFRichTextString nameText = new HSSFRichTextString(object.toString());
//            cell0.setCellValue(nameText);
//            Cell cell1 = conditionRow.createCell(columnIndex);
//            cell1.setCellStyle(columnStyle);
//            HSSFRichTextString valueText = new HSSFRichTextString(conditions.get(object).toString());
//            cell1.setCellValue(valueText);
//            keyIndex++;
//        }
//        index++;
//        if (keyIndex % 2 != 0) {
//            index++;
//        }
//        // 产生列表标题行
//        row = sheet.createRow(index++);
//        row.setHeight(getExcelTableTitleHeight(type));
//        // row.setHeight((short) 800);
//        int rowIndex = -1;
//        int addColNum = 0;
//        for (Field field : type.getDeclaredFields()) {
//            Annotation[] anns = field.getDeclaredAnnotations();
//            if (anns.length < 1)
//                continue;
//            if (anns[0] instanceof ExportString) {
//                ExportString excelString = (ExportString) anns[0];
//                rowIndex++;
//                sheet.setColumnWidth(rowIndex, excelString.width() - 300);
//                Cell cell = row.createCell(rowIndex);
//                cell.setCellStyle(columnTitleStyle);
//                HSSFRichTextString text = new HSSFRichTextString(excelString.name());
//                cell.setCellValue(text);
//            }
//            if (anns[0] instanceof ExportFormat) {
//                ExportFormat excelFormat = (ExportFormat) anns[0];
//                rowIndex++;
//                sheet.setColumnWidth(rowIndex, excelFormat.width() - 300);
//                Cell cell = row.createCell(rowIndex);
//                cell.setCellStyle(columnTitleStyle);
//                HSSFRichTextString text = new HSSFRichTextString(excelFormat.name());
//                cell.setCellValue(text);
//            }
//            if (anns[0] instanceof ExportList) {
//                ExportList exportList = (ExportList) anns[0];
//                if (List.class.isAssignableFrom(field.getType())) {// 如果是list容易类型遍历
//
//                    Iterator<T> it = dataset.iterator();
//                    T t = (T) it.next();
//                    List<?> list = null;
//                    try {
//                        field.setAccessible(true);
//                        list = (List<?>) field.get(t);
//                    } catch (IllegalArgumentException | IllegalAccessException e) {
//                        e.printStackTrace();
//                    }
//                    String prefix[] = { "1st", "2nd", "3rd", "4th", "5th" };
//
//                    int start = exportList.start();
//                    for (int i = 0; i < list.size(); i++) {
//
//                        String collectionClass = exportList.collectionClass();
//                        Class entityClass = null;
//                        try {
//                            entityClass = Class.forName(collectionClass);
//                        } catch (ClassNotFoundException e) {
//                            e.printStackTrace();
//                        }
//                        Field entityFields[] = entityClass.getDeclaredFields();
//                        int j = 0;
//                        for (; j < entityFields.length; j++) {
//                            Annotation[] entityAnns = entityFields[j].getDeclaredAnnotations();
//                            if (entityAnns[0] instanceof ExportString) {
//                                ExportString excelString = (ExportString) entityAnns[0];
//                                rowIndex++;
//                                sheet.setColumnWidth(rowIndex, excelString.width() - 300);
//                                Cell cell = row.createCell(rowIndex);
//                                cell.setCellStyle(columnTitleStyle);
//                                String colName = getColName(prefix[i+start], excelString.name());
//                                HSSFRichTextString text = new HSSFRichTextString(colName);
//                                cell.setCellValue(text);
//                            }
//                        }
//                        addColNum += j;
//                        if (i == 0) {
//                            addColNum--;
//                        }
//                    }
//
//                }
//            }
//            if (anns[0] instanceof ExcelStatu) {
//                ExcelStatu excelStatu = (ExcelStatu) anns[0];
//                rowIndex++;
//                sheet.setColumnWidth(rowIndex, excelStatu.width() - 600);
//                Cell cell = row.createCell(rowIndex);
//                cell.setCellStyle(columnTitleStyle);
//                HSSFRichTextString text = new HSSFRichTextString(excelStatu.name());
//                cell.setCellValue(text);
//            }
//        }
//        // 遍历集合数据，产生数据行
//        Iterator<T> it = dataset.iterator();
//        try {
//            while (it.hasNext()) {
//                row = sheet.createRow(index++);
//                row.setHeight((short) 330);
//                T t = (T) it.next();
//                // 利用反射，根据javabean属性的先后顺序，动态调用getXxx()方法得到属性值
//                Field[] fields = t.getClass().getDeclaredFields();
//                for (int i = 0, k = 0; i < fields.length + addColNum; i++) {
//                    Cell cell = row.createCell(i);
//
//                    Field field = fields[i - k];
//
//                    String fieldName = field.getName();
//                    String getMethodName = "get" + fieldName.substring(0, 1).toUpperCase() + fieldName.substring(1);
//                    Class<? extends Object> tCls = t.getClass();
//                    Method getMethod = tCls.getMethod(getMethodName, new Class[] {});
//                    Object value = getMethod.invoke(t, new Object[] {});
//                    // 判断值的类型后进行强制类型转换
//                    String textValue = null;
//                    if (value instanceof Boolean) {
//                        boolean bValue = (Boolean) value;
//                        textValue = "男";
//                        if (!bValue) {
//                            textValue = "女";
//                        }
//                    } else if (value instanceof Date) {
//                        Date date = (Date) value;
//                        SimpleDateFormat sdf = new SimpleDateFormat(pattern);
//                        textValue = sdf.format(date);
//                        // 2014-10-15
//                        cell.setCellValue(textValue);
//                    } else if (value instanceof List) {
//                        List<?> list = (List<?>) value;
//                        int j = 0;
//                        for (; j < list.size(); j++) {
//                            cell.setCellStyle(columnStyle);
//                            // 利用反射，根据javabean属性的先后顺序，动态调用getXxx()方法得到属性值
//                            Field[] fieldsList = list.get(j).getClass().getDeclaredFields();
//                            int l = 0;
//                            for (; l < fieldsList.length; l++) {
//                                if ((j == 0 && l != 0) || j != 0) {
//                                    cell = row.createCell(i + l);
//                                    cell.setCellStyle(columnStyle);
//                                }
//                                String fieldListName = fieldsList[l].getName();
//                                String getFieldMethodName = "get" + fieldListName.substring(0, 1).toUpperCase()
//                                        + fieldListName.substring(1);
//                                Class<? extends Object> fCls = list.get(j).getClass();
//                                Method getFieldMethod = fCls.getMethod(getFieldMethodName, new Class[] {});
//                                Object val = getFieldMethod.invoke(list.get(j), new Object[] {});
//                                cell.setCellValue(val != null ? val.toString() : "");
//                            }
//                            if (l != 0) {
//                                i += l;
//                                k += l;
//                            }
//                        }
//                        if (j != 0) {
//                            i--;
//                            k--;
//                        }
//                    } else if (value instanceof byte[]) {
//                        // 有图片时，设置行高为60px;
//                        row.setHeightInPoints(60);
//                        // 设置图片所在列宽度为80px,注意这里单位的一个换算
//                        sheet.setColumnWidth(i, (short) (35.7 * 80) - 600);
//                        // sheet.autoSizeColumn(i);
//                        HSSFClientAnchor anchor = new HSSFClientAnchor(0, 0, 1023, 255, (short) 6, index, (short) 6,
//                                index);
//                        anchor.setAnchorType(2);
//                        // patriarch.createPicture(anchor,
//                        // workbook.addPicture(
//                        // bsValue, Workbook.PICTURE_TYPE_JPEG));
//                        // 2014-10-15
//                        HSSFRichTextString richString = new HSSFRichTextString(textValue);
//                        cell.setCellValue(richString);
//                    } else if (value instanceof Float || value instanceof Double) {
//                        textValue = df.format(value);
//                        cell.setCellStyle(rightColoumnStyle);
//                        // 2014-10-15
//                        cell.setCellValue(df.format(value));
//                    } else if (value instanceof BigDecimal) {
//                        textValue = bf.format(((BigDecimal) value).doubleValue());
//                        // 2014-10-15
//                        cell.setCellStyle(BigDecimalColoumnStyle);
//                        cell.setCellValue(((BigDecimal) value).doubleValue());
//                    } else {
//                        // 其它数据类型都当作字符串简单处理
//                        @SuppressWarnings("unused")
//                        Annotation[] anns = field.getDeclaredAnnotations();
//                        // if (anns[0] instanceof ExcelStatu) {
//                        // ExcelStatu excelStatu = (ExcelStatu) anns[0];
//                        // if (value.equals(excelStatu.red())) {
//                        // cell.setCellStyle(redColoumnStyle);
//                        // }
//                        // if (value.equals(excelStatu.green())) {
//                        // cell.setCellStyle(greenColoumnStyle);
//                        // }
//                        // }
//                        textValue = value != null ? value.toString() : "";
//                        // 2014-10-15
//                        cell.setCellValue(textValue);
//                        columnStyle.setDataFormat(textDataFormat);
//                    }
//                    // 如果不是图片数据，就利用正则表达式判断textValue是否全部由数字组成
//                    // if (textValue != null) {
//                    // //Pattern p = Pattern.compile("^\\d+(\\.\\d+)?$");
//                    // //Matcher matcher = p.matcher(textValue);
//                    // //2014-10-15
//                    // Pattern pattern_int = Pattern.compile("^\\d+$|-\\d+$");
//                    // // 就是判断是否为整数
//                    // Pattern pattern_double =
//                    // Pattern.compile("\\d+\\.\\d+$|-\\d+\\.\\d+$");//判断是否为小数
//                    //
//                    // Matcher matcherint = pattern_int.matcher(textValue);
//                    // Matcher matcherdouble =
//                    // pattern_double.matcher(textValue);
//                    // System.out.println(matcherint.matches()+" x
//                    // "+matcherdouble.matches()+"=="+textValue);
//                    // if (matcherint.matches()) {
//                    // // 是数字当作double处理
//                    // cell.setCellValue(textValue);
//                    // }else if (matcherdouble.matches()) {
//                    // // 是数字当作double处理
//                    // cell.setCellValue(textValue);
//                    // }else {
//                    // HSSFRichTextString richString = new
//                    // HSSFRichTextString(textValue);
//                    // // Font font3 = workbook.createFont();
//                    // // font3.setColor(Color.BLUE.index);
//                    // // richString.applyFont(font3);
//                    // cell.setCellValue(richString);
//                    // }
//                    // }
//                    Annotation[] formatAnns = field.getDeclaredAnnotations();
//                    if (formatAnns.length < 1)
//                        continue;
//                    if (formatAnns[0] instanceof ExportFormat) {
//                        ExportFormat excelFormat = (ExportFormat) formatAnns[0];
//                        if("percentage".equals(excelFormat.type())) {
//                            cell.setCellStyle(percentageStyle);
//                            if(StringUtils.isNoneBlank(textValue) && textValue.charAt(0)!='=') {
//                                cell.setCellValue(new BigDecimal(textValue).divide(new BigDecimal(100)).doubleValue());
//                            }else if(StringUtils.isNoneBlank(textValue) && textValue.charAt(0)=='=') {
//                                cell.setCellFormula(StringUtils.substring(textValue, 1));
//                                cell.setCellStyle(percentageStyle);
//                            }
//                        }else if("percentageFour".equals(excelFormat.type())) {
//                            cell.setCellStyle(percentageFourStyle);
//                            if(StringUtils.isNoneBlank(textValue) && textValue.charAt(0)!='=') {
//                                cell.setCellValue(new BigDecimal(textValue).divide(new BigDecimal(100)).doubleValue());
//                            }else if(StringUtils.isNoneBlank(textValue) && textValue.charAt(0)=='=') {
//                                cell.setCellFormula(StringUtils.substring(textValue, 1));
//                                cell.setCellStyle(percentageFourStyle);
//                            }
//                        }else if("currency".equals(excelFormat.type())) {
//                            cell.setCellStyle(currencyColoumnStyle);
//                            if(StringUtils.isNoneBlank(textValue) && textValue.charAt(0)!='=') {
//                                cell.setCellValue(Double.parseDouble(textValue));
//                            }else if(StringUtils.isNoneBlank(textValue) && textValue.charAt(0)=='=') {
//                                cell.setCellFormula(StringUtils.substring(textValue, 1));
//                                cell.setCellStyle(currencyColoumnStyle);
//                            }
//
//                        }
//                    }else {
//                        cell.setCellStyle(columnStyle);
//                    }
//                }
//            }
//        } catch (Exception ex) {
//            ex.printStackTrace();
//            throw new RuntimeException(ex);
//        }
//        index = index + 1;
//        if (needPageFoot)
//            generatePageFoot(row, sheet, conditionStyle, 0, index++, createTime, workbook);
//        try {
//            workbook.write(out);
//        } catch (IOException e) {
//            e.printStackTrace();
//            throw new RuntimeException(e);
//        }
//    }
//
//    private String getColName(String subStr, String parentStr) {
//        return parentStr.replace("{0}", subStr);
//    }
//
//
//    /**
//     * 生成页尾
//     * @param row
//     * @param sheet
//     * @param conditionStyle
//     * @param columnNum
//     * @param rowNum
//     * @param createTime
//     * @param workbook
//     */
//    private void generatePageFoot(Row row, Sheet sheet, CellStyle conditionStyle, int columnNum, int rowNum,
//                                  Date createTime, Workbook workbook) {
//        CellStyle cellStyle = workbook.createCellStyle();
//        cellStyle.setAlignment(CellStyle.ALIGN_CENTER);
//        Font font = workbook.createFont();
//        font.setFontHeightInPoints((short) 7);
//        font.setBoldweight(Font.BOLDWEIGHT_BOLD);
//        // 把字体应用到当前的样式
//        cellStyle.setFont(font);
//        cellStyle.setFillPattern(CellStyle.SOLID_FOREGROUND);
//        /*
//         * if (createTime != null) { row = sheet.createRow(num++); String createTimeText
//         * = sdf.format(createTime); Cell cell1 = row.createCell(columnNum);
//         * cell1.setCellStyle(conditionStyle); HSSFRichTextString dateText = new
//         * HSSFRichTextString("Create Time:" + createTimeText);
//         * cell1.setCellValue(dateText); cell1.setCellStyle(cellStyle);
//         * sheet.addMergedRegion(new CellRangeAddress(num, num, 0, 2)); }
//         */
//        // if (dataTime != null) {
//        // row = sheet.createRow(num++);
//        // String dataTimeText = sdf.format(dataTime);
//        // Cell cell2 = row.createCell(columnNum);
//        // cell2.setCellStyle(conditionStyle);
//        // HSSFRichTextString dataText = new HSSFRichTextString("Data Time:" +
//        // dataTimeText);
//        // cell2.setCellValue(dataText);
//        // cell2.setCellStyle(cellStyle);
//        // sheet.addMergedRegion(new CellRangeAddress(num, num, 0, 2));
//        // }
//    }
//
//    private String getExcelTableName(Class<? extends T> type) {
//        ExporTable excelTable = type.getAnnotation(ExporTable.class);
//        if (excelTable == null) {
//            throw new RuntimeException("ExcelTableName did not define!");
//        }
//        return excelTable.titleName();
//    }
//
//    private short getExcelTableTitleHeight(Class<? extends T> type) {
//        ExporTable excelTable = type.getAnnotation(ExporTable.class);
//        if (excelTable == null) {
//            return 800;
//        }
//        return excelTable.titleHeight();
//    }
//
//    private List<Field> getFields(Class<? extends T> type) {
//        List<Field> fieldList = new ArrayList<Field>();
//        for (Field field : type.getDeclaredFields()) {
//            Annotation[] anns = field.getAnnotations();
//            if (anns.length > 0)
//                fieldList.add(field);
//        }
//        return fieldList;
//    }
//
//    private int getFieldNumber(Class<? extends T> type) {
//        return getFields(type).size();
//    }
//
//    /**
//     * 生成标题样式
//     *
//     * @param workbook
//     * @return
//     */
//    private CellStyle generateTitleStyle(Workbook workbook) {
//        // 生成一个样式
//        CellStyle style = workbook.createCellStyle();
//        // 设置这些样式
//        style.setFillForegroundColor(HSSFColor.WHITE.index);
//        style.setFillPattern(CellStyle.SOLID_FOREGROUND);
//        style.setAlignment(CellStyle.ALIGN_CENTER);
//        // 生成一个字体
//        Font font = workbook.createFont();
//        font.setFontHeightInPoints((short) 18);
//        font.setBoldweight(Font.BOLDWEIGHT_BOLD);
//        // 把字体应用到当前的样式
//        style.setFont(font);
//        return style;
//    }
//
//    /**
//     * 生成条件样式
//     *
//     * @param workbook
//     * @return
//     */
//    private CellStyle generateConditionStyle(Workbook workbook) {
//        // 生成一个样式
//        CellStyle style = workbook.createCellStyle();
//        // 设置这些样式
//        style.setFillForegroundColor(HSSFColor.WHITE.index);
//        style.setAlignment(CellStyle.ALIGN_CENTER);
//        // 生成一个字体
//        Font font = workbook.createFont();
//        font.setFontHeightInPoints((short) 12);
//        // 把字体应用到当前的样式
//        style.setFont(font);
//        return style;
//    }
//
//    /**
//     * 生成列表标题样式
//     *
//     * @param workbook
//     * @return
//     */
//    private CellStyle generateColumnTitleStyle(Workbook workbook) {
//        // 生成一个样式
//        CellStyle style = workbook.createCellStyle();
//        // 设置这些样式
//        style.setFillForegroundColor(HSSFColor.WHITE.index);
//        style.setFillPattern(CellStyle.SOLID_FOREGROUND);
//        style.setBorderBottom(CellStyle.BORDER_THIN);
//        style.setBorderLeft(CellStyle.BORDER_THIN);
//        style.setBorderRight(CellStyle.BORDER_THIN);
//        style.setBorderTop(CellStyle.BORDER_THIN);
//        style.setAlignment(CellStyle.ALIGN_CENTER);
//        style.setWrapText(true);
//        // 生成一个字体
//        Font font = workbook.createFont();
//        font.setFontHeightInPoints((short) 11);
//        font.setBoldweight(Font.BOLDWEIGHT_BOLD);
//        // 把字体应用到当前的样式
//        style.setFont(font);
//        return style;
//    }
//
//    /**
//     * 生成列表样式
//     *
//     * @param workbook
//     * @return
//     */
//    private CellStyle generateColumnStyle(Workbook workbook) {
//        // 生成并设置另一个样式
//        CellStyle style = workbook.createCellStyle();
//        style.setFillForegroundColor(HSSFColor.WHITE.index);
//        style.setFillPattern(CellStyle.SOLID_FOREGROUND);
//        style.setBorderBottom(CellStyle.BORDER_THIN);
//        style.setBorderLeft(CellStyle.BORDER_THIN);
//        style.setBorderRight(CellStyle.BORDER_THIN);
//        style.setBorderTop(CellStyle.BORDER_THIN);
//        style.setAlignment(CellStyle.ALIGN_CENTER);
//        style.setVerticalAlignment(CellStyle.VERTICAL_CENTER);
//        // 生成另一个字体
//        Font font = workbook.createFont();
//        // 把字体应用到当前的样式
//        style.setFont(font);
//        return style;
//
//    }
//
//    /**
//     * 生成列表样式紅色
//     *
//     * @param workbook
//     * @return
//     */
//    @SuppressWarnings("unused")
//    private CellStyle generateColumnRedStyle(Workbook workbook) {
//        // 生成并设置另一个样式
//        CellStyle style = workbook.createCellStyle();
//        style.setFillForegroundColor(HSSFColor.WHITE.index);
//        style.setFillPattern(CellStyle.SOLID_FOREGROUND);
//        style.setBorderBottom(CellStyle.BORDER_THIN);
//        style.setBorderLeft(CellStyle.BORDER_THIN);
//        style.setBorderRight(CellStyle.BORDER_THIN);
//        style.setBorderTop(CellStyle.BORDER_THIN);
//        style.setAlignment(CellStyle.ALIGN_CENTER);
//        style.setVerticalAlignment(CellStyle.VERTICAL_CENTER);
//        // 生成另一个字体
//        Font font = workbook.createFont();
//        font.setColor(HSSFColor.RED.index);
//        // 把字体应用到当前的样式
//        style.setFont(font);
//        return style;
//    }
//
//    /**
//     * 生成列表綠色样式
//     *
//     * @param workbook
//     * @return
//     */
//    @SuppressWarnings("unused")
//    private CellStyle generateColumnGreenStyle(Workbook workbook) {
//        // 生成并设置另一个样式
//        CellStyle style = workbook.createCellStyle();
//        style.setFillForegroundColor(HSSFColor.WHITE.index);
//        style.setFillPattern(CellStyle.SOLID_FOREGROUND);
//        style.setBorderBottom(CellStyle.BORDER_THIN);
//        style.setBorderLeft(CellStyle.BORDER_THIN);
//        style.setBorderRight(CellStyle.BORDER_THIN);
//        style.setBorderTop(CellStyle.BORDER_THIN);
//        style.setAlignment(CellStyle.ALIGN_CENTER);
//        style.setVerticalAlignment(CellStyle.VERTICAL_CENTER);
//        // 生成另一个字体
//        Font font = workbook.createFont();
//        font.setColor(HSSFColor.GREEN.index);
//        // 把字体应用到当前的样式
//        style.setFont(font);
//        return style;
//    }
//
//    /**
//     * 右對齊
//     *
//     * @param workbook
//     * @return
//     */
//    private CellStyle generateColumnRightStyle(Workbook workbook) {
//        // 生成并设置另一个样式
//        CellStyle style = workbook.createCellStyle();
//        style.setFillForegroundColor(HSSFColor.WHITE.index);
//        style.setFillPattern(CellStyle.SOLID_FOREGROUND);
//        style.setBorderBottom(CellStyle.BORDER_THIN);
//        style.setBorderLeft(CellStyle.BORDER_THIN);
//        style.setBorderRight(CellStyle.BORDER_THIN);
//        style.setBorderTop(CellStyle.BORDER_THIN);
//        style.setAlignment(CellStyle.ALIGN_RIGHT);
//        style.setVerticalAlignment(CellStyle.VERTICAL_CENTER);
//        // 生成另一个字体
//        Font font = workbook.createFont();
//        // 把字体应用到当前的样式
//        style.setFont(font);
//        return style;
//    }
//
//    /**
//     * 右對齊且格式為##.#######
//     *
//     * @param workbook
//     * @return
//     */
//    private CellStyle generateColumnBigDecimal(Workbook workbook) {
//        // 生成并设置另一个样式
//        CellStyle style = workbook.createCellStyle();
//        style.setBorderBottom(CellStyle.BORDER_THIN);
//        style.setBorderLeft(CellStyle.BORDER_THIN);
//        style.setBorderRight(CellStyle.BORDER_THIN);
//        style.setBorderTop(CellStyle.BORDER_THIN);
//        style.setAlignment(CellStyle.ALIGN_RIGHT);
//        DataFormat d = workbook.createDataFormat();
//        style.setDataFormat(d.getFormat("#0.00#####"));
//        return style;
//    }
//
//
//    /**
//     * 貨幣格式
//     *
//     * @param workbook
//     * @return
//     */
//    private CellStyle generateColumnCurrency(Workbook workbook) {
//        // 生成并设置另一个样式
//        CellStyle style = workbook.createCellStyle();
//        style.setBorderBottom(CellStyle.BORDER_THIN);
//        style.setBorderLeft(CellStyle.BORDER_THIN);
//        style.setBorderRight(CellStyle.BORDER_THIN);
//        style.setBorderTop(CellStyle.BORDER_THIN);
//        style.setAlignment(CellStyle.ALIGN_RIGHT);
//        DataFormat d = workbook.createDataFormat();
//        style.setDataFormat(d.getFormat("#,##0.00"));
//        return style;
//    }
//
//    /**
//     * 生成百分比样式
//     *
//     * @param workbook
//     * @return
//     */
//    private CellStyle generatePercentageStyle(Workbook workbook) {
//        // 生成并设置另一个样式
//        CellStyle style = workbook.createCellStyle();
//        style.setFillForegroundColor(HSSFColor.WHITE.index);
//        style.setFillPattern(CellStyle.SOLID_FOREGROUND);
//        style.setBorderBottom(CellStyle.BORDER_THIN);
//        style.setBorderLeft(CellStyle.BORDER_THIN);
//        style.setBorderRight(CellStyle.BORDER_THIN);
//        style.setBorderTop(CellStyle.BORDER_THIN);
//        style.setAlignment(CellStyle.ALIGN_CENTER);
//        style.setVerticalAlignment(CellStyle.VERTICAL_CENTER);
//        // 生成另一个字体
//        Font font = workbook.createFont();
//        // 把字体应用到当前的样式
//        style.setFont(font);
//        style.setDataFormat(HSSFDataFormat.getBuiltinFormat("0.00%"));
//        return style;
//
//    }
//
//    /**
//     * 生成后4位百分比样式
//     *
//     * @param workbook
//     * @return
//     */
//    private CellStyle generatePercentageFourStyle(Workbook workbook) {
//        // 生成并设置另一个样式
//        CellStyle style = workbook.createCellStyle();
//        style.setFillForegroundColor(HSSFColor.WHITE.index);
//        style.setFillPattern(CellStyle.SOLID_FOREGROUND);
//        style.setBorderBottom(CellStyle.BORDER_THIN);
//        style.setBorderLeft(CellStyle.BORDER_THIN);
//        style.setBorderRight(CellStyle.BORDER_THIN);
//        style.setBorderTop(CellStyle.BORDER_THIN);
//        style.setAlignment(CellStyle.ALIGN_CENTER);
//        style.setVerticalAlignment(CellStyle.VERTICAL_CENTER);
//        // 生成另一个字体
//        Font font = workbook.createFont();
//        // 把字体应用到当前的样式
//        style.setFont(font);
//        style.setDataFormat(HSSFDataFormat.getBuiltinFormat("0.0000%"));
//        return style;
//
//    }
//}
