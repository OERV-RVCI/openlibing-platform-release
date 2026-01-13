/*
 * Copyright (c) Huawei Technologies Co., Ltd. 2025-2025. All rights reserved.
 */

package com.openlibing.platformrelease.business.service.impl;

import com.openlibing.common.security.security.SecurityUtil;
import com.openlibing.platformrelease.business.service.PyPiUploadService;

import lombok.Data;
import lombok.extern.slf4j.Slf4j;

import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;

import java.io.BufferedReader;
import java.io.File;
import java.io.IOException;
import java.io.InputStream;
import java.io.InputStreamReader;
import java.nio.charset.StandardCharsets;
import java.util.ArrayList;
import java.util.List;
import java.util.Locale;
import java.util.Objects;

/**
 * PyPI包上传工具类
 * 通过调用Python的twine工具实现Java环境下的PyPI包上传
 */
@Slf4j
@Service
public class PyPiUploadServiceImpl implements PyPiUploadService {
    
    // 默认twine命令名
    private static final String DEFAULT_TWINE_COMMAND = "twine";
    
    @Value("${security.part1}")
    private String part1;

    /**
     * 上传结果类
     */
    @Data
    public static class UploadResult {
        private final int exitCode;        // 命令退出码
        private final String output;       // 命令输出
        private final String error;        // 命令错误
        private final boolean success;     // 是否成功
        private String fileName;
        
        public UploadResult(int exitCode, String output, String error) {
            this.exitCode = exitCode;
            this.output = output;
            this.error = error;
            this.success = exitCode == 0;
        }

        @Override
        public String toString() {
            return String.format(Locale.ROOT, "UploadResult{success=%b, exitCode=%d, output='%s', error='%s'}",
                    success, exitCode, output, error);
        }
    }

    @Data
    public static class PypiInfo {
        private String pypiRepositoryUrl;
        private String username;
        private String password;

        public boolean isValid() {
            return this.password != null && this.username != null && this.pypiRepositoryUrl != null;
        }

        @Override
        public String toString() {
            return String.format(Locale.ROOT, "PypiInfo{pypiRepositoryUrl='%s', username='%s', password=%b}",
                this.pypiRepositoryUrl, this.username, this.password != null);
        }
    }

    /**
     * 上传多个Python包到PyPI
     * @param packagePaths 包文件路径列表
     * @return 上传结果
     * @throws IOException 如果执行命令时发生错误
     */
    public ArrayList<UploadResult> upload(List<String> packagePaths, PypiInfo pypiInfo) throws IOException {
        Objects.requireNonNull(packagePaths, "包路径列表不能为空");
        if (packagePaths.isEmpty()) {
            throw new IllegalArgumentException("包路径列表不能为空");
        }
        if (!pypiInfo.isValid()) {
            log.error("pypi仓库信息不合规,{}", pypiInfo);
            throw new IllegalArgumentException("pypi仓库信息不合规");
        }
        ArrayList<UploadResult> uploadResultList = new ArrayList<>();
        for (String packagePath : packagePaths) {
            File file = new File(packagePath);
            log.warn("file {} exists {}", packagePath, file.exists());
            List<String> command = buildUploadCommand(packagePath, pypiInfo);
            String decrypted = SecurityUtil.decrypt(pypiInfo.getPassword(), part1);
            UploadResult uploadResult = executeCommand(command, pypiInfo.username, decrypted);
            uploadResult.setFileName(file.getName());
            uploadResultList.add(uploadResult);
        }
        return uploadResultList;
    }

    /**
     * 构建上传命令
     * @param packagePath 包文件路径
     * @return 命令列表
     */
    private List<String> buildUploadCommand(String packagePath, PypiInfo pypiInfo) {
        List<String> command = new ArrayList<>();

        // 添加twine命令
        command.add(DEFAULT_TWINE_COMMAND);
        command.add("upload");

        // 添加仓库URL
        command.add("--repository-url");
        command.add(pypiInfo.getPypiRepositoryUrl());

        // 不打印进度条
        command.add("--disable-progress-bar");
        // 非交互模式
        command.add("--non-interactive");
        // 开启详细信息模式
        command.add("--verbose");
        // 添加包路径
        command.add(packagePath);
        return command;
    }

    /**
     * 执行命令
     * @param command 命令列表
     * @return 执行结果
     * @throws IOException 如果执行命令时发生错误
     */
    private UploadResult executeCommand(List<String> command, String username, String password) throws IOException {
        ProcessBuilder processBuilder = new ProcessBuilder(command);
        processBuilder.redirectErrorStream(false);
        // 设置Python编码环境变量，确保twine使用UTF-8输出，避免Windows系统上的GBK编码错误
        processBuilder.environment().put("PYTHONIOENCODING", "utf-8");
        // 通过设置临时环境变量防止命令行中暴露密码
        processBuilder.environment().put("TWINE_USERNAME", username);
        processBuilder.environment().put("TWINE_PASSWORD", password);

        try {
            Process process = processBuilder.start();

            // 读取输出
            String output = readStream(process.getInputStream());
            String error = readStream(process.getErrorStream());
            int exitCode = process.waitFor();
            UploadResult uploadResult = new UploadResult(exitCode, output, error);
            log.info("上传结果:{}, output:{}, error:{}", uploadResult.success, output, error);
            return uploadResult;
        } catch (InterruptedException e) {
            Thread.currentThread().interrupt();
            throw new IOException("命令执行被中断: " + e.getMessage(), e);
        } finally {
            // 清理临时环境变量
            processBuilder.environment().clear();
        }
    }
    
    /**
     * 读取流内容
     * @param inputStream 输入流
     * @return 流内容
     * @throws IOException 如果读取流时发生错误
     */
    private String readStream(InputStream inputStream) throws IOException {
        StringBuilder sb = new StringBuilder();
        try (BufferedReader reader = new BufferedReader(new InputStreamReader(inputStream, StandardCharsets.UTF_8))) {
            String line;
            while ((line = reader.readLine()) != null) {
                sb.append(line).append(System.lineSeparator());
            }
        }
        return sb.toString().trim();
    }
}
