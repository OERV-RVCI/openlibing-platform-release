/*
 * Copyright (c) Huawei Technologies Co., Ltd. 2020-2020. All rights reserved.
 *
 */

package com.openlibing.common.utils;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import javax.servlet.http.HttpServletResponse;
import java.io.*;
import java.util.ArrayList;
import java.util.List;
import java.util.zip.ZipEntry;
import java.util.zip.ZipOutputStream;

/**
 * 文件工具类
 *
 * @since 2020-05-18
 */
public class FileUtils {
    private static final Logger LOG = LoggerFactory.getLogger(FileUtils.class);

    /**
     * 删除目标文件
     *
     * @param dest 目标文件
     */
    public static void deleteFile(File dest) {
        boolean delete = false;
        if (dest.exists() && dest.isFile()) {
            delete = dest.delete();
        }
        LOG.info("{} delete result:{} ",dest.getName(),delete);
    }

    /**
     * 获取工程文件根目录
     *
     * @return String
     */
    public static String getBasePath() {
        return FileUtils.class.getClassLoader().getResource("attachment").toString();
    }

    /**
     * 下载zip文件
     *
     * @param response     响应信息
     * @param fileNameList 文件列表
     * @param timeStr      timeStr
     * @return String
     */
    public static String downloadZipFile(HttpServletResponse response, List<String> fileNameList, String timeStr) {
        FileOutputStream fous = null;
        ZipOutputStream zipOut = null;
        File file = null;
        String zipFilename = null;
        try {
            // 获取需要压缩的xls文件
            List<File> fileList = new ArrayList<>();
            for (String string : fileNameList) {
                File file3 = new File(string);
                fileList.add(file3);
            }

            // 生成zip文件
            File file3 = new File("");
            String path = file3.getCanonicalPath();
            zipFilename = path + File.separator + "PBIOverviewIndicProblemExport_" + timeStr + ".zip";
            file = new File(zipFilename);
            if (!file.exists()) {
                boolean newFile = file.createNewFile();
                LOG.info("create file result:{}", newFile);
            }
            response.reset();
            // 创建文件输出流
            fous = org.apache.commons.io.FileUtils.openOutputStream(file);
            zipOut = new ZipOutputStream(fous);
            for (File file2 : fileList) {
                zipFile(file2, zipOut);
            }
        } catch (IOException e) {
            LOG.error(e.getMessage());
        } finally {
            if (zipOut != null) {
                try {
                    zipOut.close();
                } catch (IOException e) {
                    LOG.error(e.getMessage());
                }
            }
            if (fous != null) {
                try {
                    fous.close();
                } catch (IOException e) {
                    LOG.error(e.getMessage());
                }
            }
        }
        for (String string : fileNameList) {
            File excleFile = new File(string);
            boolean delete = false;
            if (excleFile.exists()) {
                delete = excleFile.delete();
            }
            if (file!= null){
                LOG.info("{} delete result:{} ",file.getName(),delete);
            }
        }
        return zipFilename;
    }

    private static void zipFile(File inputFile, ZipOutputStream ouputStream) {
        FileInputStream in = null;
        BufferedInputStream bins = null;
        try {
            if (inputFile.exists()) {
                if (inputFile.isFile()) {
                    in = new FileInputStream(inputFile);
                    bins = new BufferedInputStream(in, 512);
                    ZipEntry entry = new ZipEntry(inputFile.getName());
                    ouputStream.putNextEntry(entry);
                    // 向压缩文件中输出数据
                    int number;
                    byte[] buffer = new byte[512];
                    while ((number = bins.read(buffer)) != -1) {
                        ouputStream.write(buffer, 0, number);
                    }
                } else {
                    try {
                        File[] files = inputFile.listFiles();
                        if (files != null) {
                            for (int i = 0; i < files.length; i++) {
                                zipFile(files[i], ouputStream);
                            }
                        }
                    } catch (Exception e) {
                        LOG.error(e.getMessage());
                    }
                }
            }
        } catch (Exception e) {
            LOG.error(e.getMessage());
        } finally {
            if (bins != null) {
                try {
                    bins.close();
                } catch (IOException e) {
                    LOG.error("The file fail");
                }
            }
            if (in != null) {
                try {
                    in.close();
                } catch (IOException e) {
                    LOG.error("The file fail");
                }
            }
        }
    }

    private static HttpServletResponse downloadZip(File file, HttpServletResponse response) {
        if (!file.exists()) {
            LOG.error("The file directory to be compressed does not exist：{}", file);
        } else {
            InputStream fis = null;
            OutputStream toClient = null;
            try {
                // 以流的形式下载文件。
                fis = new BufferedInputStream(new FileInputStream(file.getPath()));
                byte[] buffer = new byte[fis.available()];
                int read = fis.read(buffer);
                if (read != -1) {
                    // 清空response
                    response.reset();
                    toClient = new BufferedOutputStream(response.getOutputStream());

                    // 如果输出的是中文名的文件，在此处就要用URLEncoder.encode方法进行处理
                    response.setHeader("Content-Disposition",
                            "attachment;filename=" + new String(file.getName().getBytes("GB2312"), "ISO8859-1"));
                    toClient.write(buffer);
                }
            } catch (Exception ex) {
                LOG.error(ex.getMessage());
            } finally {
                try {
                    File tempFile = new File(file.getPath());
                    boolean delete = tempFile.delete();
                    LOG.info("file delete result:{}", delete);
                } catch (Exception e) {
                    LOG.error(e.getMessage());
                }
                if (fis != null) {
                    try {
                        fis.close();
                    } catch (IOException e) {
                        LOG.error(e.getMessage());
                    }
                }
                if (toClient != null) {
                    try {
                        toClient.close();
                    } catch (IOException e) {
                        LOG.error(e.getMessage());
                    }
                }
            }
        }
        return response;
    }
}
