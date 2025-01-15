/*
 * Copyright (c) Huawei Technologies Co., Ltd. 2020-2020. All rights reserved.
 */

package com.openlibing.common.utils;

import com.google.common.collect.Lists;

import org.apache.commons.io.FileUtils;
import org.apache.commons.lang.ObjectUtils;
import org.apache.commons.lang.StringUtils;
import org.apache.commons.logging.Log;
import org.apache.commons.logging.LogFactory;
import org.apache.poi.hssf.usermodel.HSSFSheet;
import org.apache.poi.hssf.usermodel.HSSFWorkbook;
import org.apache.poi.openxml4j.opc.OPCPackage;
import org.apache.poi.poifs.filesystem.POIFSFileSystem;
import org.apache.poi.ss.usermodel.Cell;
import org.apache.poi.ss.usermodel.CellStyle;
import org.apache.poi.ss.usermodel.DateUtil;
import org.apache.poi.ss.usermodel.FillPatternType;
import org.apache.poi.ss.usermodel.Font;
import org.apache.poi.ss.usermodel.HorizontalAlignment;
import org.apache.poi.ss.usermodel.IndexedColors;
import org.apache.poi.ss.usermodel.Row;
import org.apache.poi.ss.usermodel.Sheet;
import org.apache.poi.ss.usermodel.Workbook;
import org.apache.poi.xssf.usermodel.XSSFSheet;
import org.apache.poi.xssf.usermodel.XSSFWorkbook;

import java.io.File;
import java.io.FileInputStream;
import java.io.FileOutputStream;
import java.io.IOException;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Locale;
import java.util.Map;

/**
 * The ExcelUtils
 *
 * @since 2020-04-10
 */
public class ExcelUtils {
    private static final Log logger = LogFactory.getLog(ExcelUtils.class);

    private ExcelUtils() {
    }

    /**
     * Excel插入表格
     *
     * @param map map
     * @param workbook workbook
     * @return String
     */
    public static String createExcelFile(Map<String, Object> map, Workbook workbook) {
        FileOutputStream out = null;
        try {
            File file = new File("");
            String type = String.valueOf(map.get("type"));
            String path = file.getCanonicalPath() + "_" + type + ".xlsx";
            out = FileUtils.openOutputStream(new File(path));
            createSheet(map, workbook);
            workbook.write(out);
            return path;
        } catch (Exception e) {
            logger.error(e.getMessage());
        } finally {
            if (workbook != null) {
                try {
                    workbook.close();
                } catch (IOException e) {
                    logger.error(e.getMessage());
                }
            }
            if (out != null) {
                try {
                    out.close();
                } catch (IOException e) {
                    logger.error(e.getMessage());
                }
            }
        }
        return null;
    }

    /**
     * 创建工作表
     *
     * @param map 数据map
     * @param workbook workbook
     */
    @SuppressWarnings("unchecked")
    public static void createSheet(Map<String, Object> map, Workbook workbook) {
        try {
            Object sheetName = map.get("sheetName");
            CellStyle cellStyleWrap = workbook.createCellStyle();
            cellStyleWrap.setWrapText(true);
            cellStyleWrap.setAlignment(HorizontalAlignment.CENTER);
            cellStyleWrap.setFillForegroundColor(IndexedColors.GREY_25_PERCENT.getIndex());
            cellStyleWrap.setFillPattern(FillPatternType.SOLID_FOREGROUND);
            Sheet sheet = workbook.createSheet(String.valueOf(sheetName));
            sheet.setDefaultColumnWidth(25);
            Font font = workbook.createFont();
            font.setBold(true);
            cellStyleWrap.setFont(font);

            List<String> tableList = (List<String>) map.get("tableList");
            List<HashMap<String, String>> mapList = (List<HashMap<String, String>>) map.get("dataList");
            for (int i = 0; i < mapList.size() + 1; i++) {
                Row row = sheet.createRow(i);
                for (int j = 0; j < tableList.size(); j++) {
                    row.createCell(j);
                }
            }
            Row headRow = sheet.getRow(0);
            setHeadRow(headRow, cellStyleWrap, tableList);

            Map<String, String> tableMap = (Map<String, String>) map.get("tableMap");
            for (int i = 0; i < mapList.size(); i++) {
                Row row = sheet.getRow(i + 1);
                HashMap<String, String> hashMap = mapList.get(i);

                for (int j = 0; j < tableList.size(); j++) {
                    String name = tableList.get(j);
                    String property = tableMap.get(name);
                    String value = String.valueOf(hashMap.get(property));
                    row.getCell(j).setCellValue(value);
                }
            }
        } catch (Exception e) {
            logger.error(e.getMessage());
        }
    }

    private static void setHeadRow(Row row, CellStyle cellStyleWrap, List<String> tableList) {
        for (int i = 0; i < tableList.size(); i++) {
            row.getCell(i).setCellValue(tableList.get(i));
            row.getCell(i).setCellStyle(cellStyleWrap);
        }
    }

    /**
     * 读取 excel指定sheet页数据 到集合
     *
     * @param file file
     * @param sheetName sheetName
     * @return 二维集合
     */
    public static List<List<String>> readExcel(File file, String sheetName) {
        List<List<String>> list = Lists.newArrayList();
        HSSFWorkbook hwb;
        XSSFWorkbook wb;
        String fileName = file.getName();
        try (
            FileInputStream fis = FileUtils.openInputStream(file);
            // 利用poi读取excel文件流
            POIFSFileSystem fs = new POIFSFileSystem(fis);
            OPCPackage pkg = OPCPackage.open(file)) {
            Sheet sheet;
            if (fileName.endsWith("xls")) {
                hwb = new HSSFWorkbook(fs);
                HSSFSheet sheetAt = hwb.getSheetAt(0);
                String sheetNameValue = sheetAt.getSheetName();
                if (!sheetNameValue.equalsIgnoreCase(sheetName)) {
                    return Lists.newArrayList();
                }
                sheet = hwb.getSheet(sheetName);
            } else {
                wb = new XSSFWorkbook(pkg);
                XSSFSheet sheetAt = wb.getSheetAt(0);
                String sheetNameValue = sheetAt.getSheetName();
                if (!sheetNameValue.equalsIgnoreCase(sheetName)) {
                    return Lists.newArrayList();
                }
                sheet = wb.getSheet(sheetName);
            }
            list = realSheetValue(sheet);
        } catch (Exception e) {
            logger.error(
                String.format(Locale.ROOT, "[read Excel(%s) error]：%s", fileName.replace('\n', '_').replace('\r', '_'),
                    e));
        }
        return list;
    }

    /**
     * 读取sheet页数据
     *
     * @param sheet 工作表
     * @return List
     */
    private static List<List<String>> realSheetValue(Sheet sheet) {
        List<List<String>> list = Lists.newArrayList();
        if (sheet != null) {
            int lastRowNum = sheet.getLastRowNum();
            int lastCellNum;
            for (int i = 0; i <= lastRowNum; i++) {
                Row row = sheet.getRow(i); // 取出sheet中的某一行数据
                if (row == null) {
                    continue;
                }

                // 如果本行第一个单元格数据为空则判定本行为空，数据区域完结
                if (StringUtils.isEmpty(getCellValue(row.getCell(0)))) {
                    break;
                }
                List<String> rowList = new ArrayList<>(row.getPhysicalNumberOfCells());
                lastCellNum = row.getLastCellNum();
                String cellValue = "";
                for (int j = 0; j < lastCellNum; j++) {
                    Cell cell = row.getCell(j); // 获取该行中的一个单元格对象
                    if (null == cell) {
                        rowList.add("");
                        continue;
                    }
                    cellValue = getCellValue(cell);
                    rowList.add(cellValue);
                }
                list.add(rowList);
            }
        }
        return list;
    }

    private static String getCellValue(Cell cell) {
        Object value;

        if (cell == null) {
            return "";
        }

        switch (cell.getCellType()) {
            case NUMERIC:
                cell.getCellType();
                if (DateUtil.isCellDateFormatted(cell)) {
                    value = cell.getDateCellValue();
                } else {
                    value = cell.getNumericCellValue();
                }
                break;
            case STRING:
                value = cell.getStringCellValue();
                break;
            case FORMULA:
                value = cell.getCellFormula();
                break;
            case BLANK:
                value = "";
                break;
            case BOOLEAN:
                value = cell.getBooleanCellValue();
                break;
            case ERROR:
                value = cell.getErrorCellValue();
                break;
            default:
                value = "";
                break;
        }

        return ObjectUtils.toString(value);
    }
}
