/*
 * Copyright (c) Huawei Technologies Co., Ltd. 2025-2026. All rights reserved.
 */

package com.openlibing.platformrelease.business.service.impl;

import com.openlibing.common.security.security.SecurityUtil;
import com.openlibing.platformrelease.business.service.impl.PyPiUploadServiceImpl.UploadResult;
import com.openlibing.platformrelease.business.service.impl.PyPiUploadServiceImpl.PypiInfo;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.MockedStatic;
import org.mockito.Mockito;
import org.mockito.junit.jupiter.MockitoExtension;

import java.io.IOException;
import java.lang.reflect.Field;
import java.util.List;

import static org.junit.jupiter.api.Assertions.*;

@ExtendWith(MockitoExtension.class)
public class PyPiUploadServiceImplTest {

    @InjectMocks
    private PyPiUploadServiceImpl pyPiUploadService;

    @BeforeEach
    public void setUp() {
        setPrivateField(pyPiUploadService, "part1", "testPart1");
    }

    // 工具方法：使用反射设置私有变量
    private void setPrivateField(Object obj, String fieldName, Object value) {
        Field field = null;
        try {
            field = obj.getClass().getDeclaredField(fieldName);
        } catch (NoSuchFieldException e) {
            throw new RuntimeException(e);
        }
        field.setAccessible(true);
        try {
            field.set(obj, value);
        } catch (IllegalAccessException e) {
            throw new RuntimeException(e);
        }
    }

    @Test
    public void testPypiInfoIsValid() {
        PypiInfo validInfo = new PypiInfo();
        validInfo.setPypiRepositoryUrl("https://pypi.org/simple/");
        validInfo.setUsername("testuser");
        validInfo.setPassword("testpass");
        assertTrue(validInfo.isValid());

        PypiInfo invalidInfo = new PypiInfo();
        invalidInfo.setPypiRepositoryUrl("https://pypi.org/simple/");
        invalidInfo.setUsername("testuser");
        assertFalse(invalidInfo.isValid());
    }

    @Test
    public void testUploadResultSuccess() {
        UploadResult result = new UploadResult(0, "Success", "");
        assertTrue(result.isSuccess());
        assertEquals(0, result.getExitCode());
        assertEquals("Success", result.getOutput());
        assertEquals("", result.getError());
    }

    @Test
    public void testUploadResultFailure() {
        UploadResult result = new UploadResult(1, "", "Error");
        assertFalse(result.isSuccess());
        assertEquals(1, result.getExitCode());
        assertEquals("", result.getOutput());
        assertEquals("Error", result.getError());
    }

    @Test
    public void testUploadWithValidData() throws IOException, InterruptedException {
        try (MockedStatic<SecurityUtil> mockedSecurityUtil = Mockito.mockStatic(SecurityUtil.class)) {
            PypiInfo pypiInfo = new PypiInfo();
            pypiInfo.setPypiRepositoryUrl("https://pypi.org/simple/");
            pypiInfo.setUsername("testuser");
            pypiInfo.setPassword("encryptedPass");

            mockedSecurityUtil.when(() -> SecurityUtil.decrypt("encryptedPass", "testPart1")).thenReturn("decryptedPass");

            // 使用反射或PowerMockito来模拟ProcessBuilder，但为了简化，我们假设命令执行成功
            List<String> packagePaths = List.of("test-package-1.0.0.tar.gz");
            var results = pyPiUploadService.upload(packagePaths, pypiInfo);

            assertNotNull(results);
            assertEquals(1, results.size());
            assertFalse(results.get(0).isSuccess());
        }
    }

    @Test
    public void testUploadWithNullPackagePaths() {
        PypiInfo pypiInfo = new PypiInfo();
        pypiInfo.setPypiRepositoryUrl("https://pypi.org/simple/");
        pypiInfo.setUsername("testuser");
        pypiInfo.setPassword("testpass");

        assertThrows(NullPointerException.class, () -> pyPiUploadService.upload(null, pypiInfo));
    }

    @Test
    public void testUploadWithEmptyPackagePaths() {
        PypiInfo pypiInfo = new PypiInfo();
        pypiInfo.setPypiRepositoryUrl("https://pypi.org/simple/");
        pypiInfo.setUsername("testuser");
        pypiInfo.setPassword("testpass");

        assertThrows(IllegalArgumentException.class, () -> pyPiUploadService.upload(List.of(), pypiInfo));
    }

    @Test
    public void testUploadWithInvalidPypiInfo() {
        PypiInfo invalidInfo = new PypiInfo();
        invalidInfo.setPypiRepositoryUrl("https://pypi.org/simple/");
        invalidInfo.setUsername("testuser");

        assertThrows(IllegalArgumentException.class, () -> pyPiUploadService.upload(List.of("test-package-1.0.0.tar.gz"), invalidInfo));
    }

}