/*
 * Copyright (c) Huawei Technologies Co., Ltd. 2012-2020. All rights reserved.
 */

package com.openlibing.platformrelease.common.utils;

import lombok.extern.slf4j.Slf4j;

import java.io.File;
import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.util.Comparator;
import java.util.stream.Stream;

/**
 * @Title: FileUtil
 * @Package: com.openlibing.platformrelease.common.utils
 * @Description:
 * @Author: lidebin
 * @Date: 2025/12/23 17:34
 * @Version: 1.0
 */
@Slf4j
public class FileUtil {
    public static void deleteFile(String filePath) throws IOException {
        Path path = Paths.get(filePath);
        if (!path.toFile().exists()) {
            return;
        }
        if (path.toFile().isDirectory()) {
            // 目录的话先删除目录下所有文件
            try (Stream<Path> pathStream = Files.walk(path)) {
                Stream<File> fileStream = pathStream.sorted(Comparator.reverseOrder()).map(Path::toFile);
                fileStream.forEach(file -> {
                    boolean delete = file.delete();
                    if (!delete) {
                        log.warn("file {} delete failed", file.getAbsolutePath());
                    }
                });
            } catch (IOException e) {
                log.error("delete file {} failed:{}", filePath, e.getMessage());
                throw new IOException(e);
            }
        }
        // 删除自身目录
        path.toFile().delete();
    }

    public static String getFileNameWithoutExtFromFileName(String fileName) {
        if (fileName.contains(".")) {
            return fileName.substring(0, fileName.lastIndexOf("."));
        }
        return fileName;
    }
}
