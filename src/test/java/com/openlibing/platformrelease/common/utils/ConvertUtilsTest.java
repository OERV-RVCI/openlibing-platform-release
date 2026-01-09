/*
 * Copyright (c) Huawei Technologies Co., Ltd. 2025-2026. All rights reserved.
 */

package com.openlibing.platformrelease.common.utils;

import org.junit.jupiter.api.Test;

import java.util.ArrayList;
import java.util.List;

import static org.junit.jupiter.api.Assertions.*;

class ConvertUtilsTest {

    // 测试单个对象转换 - 正常情况
    @Test
    void testSourceToTargetSingleObject() {
        // 准备测试数据
        SourceObject source = new SourceObject();
        source.setId(1L);
        source.setName("Test Name");
        source.setValue(100);

        // 执行转换
        TargetObject target = ConvertUtils.sourceToTarget(source, TargetObject.class);

        // 验证转换结果
        assertNotNull(target);
        assertEquals(source.getId(), target.getId());
        assertEquals(source.getName(), target.getName());
        assertEquals(source.getValue(), target.getValue());
    }

    // 测试单个对象转换 - 目标类型为null
    @Test
    void testSourceToTargetNullTargetClass() {
        SourceObject source = new SourceObject();
        source.setId(1L);
        source.setName("Test Name");

        Object target = ConvertUtils.sourceToTarget(source, null);
        assertNull(target);
    }

    // 测试单个对象转换 - 目标类无无参构造函数
    @Test
    void testSourceToTargetNoNoArgsConstructor() {
        SourceObject source = new SourceObject();
        source.setId(1L);
        source.setName("Test Name");

        // TargetObjectWithoutNoArgsConstructor 没有无参构造函数
        TargetObjectWithoutNoArgsConstructor target = ConvertUtils.sourceToTarget(source, TargetObjectWithoutNoArgsConstructor.class);
        assertNull(target); // 应该返回null，因为会抛出异常
    }

    // 测试集合转换 - 正常情况
    @Test
    void testSourceToTargetCollection() {
        // 准备测试数据
        List<SourceObject> sourceList = new ArrayList<>();
        for (int i = 0; i < 3; i++) {
            SourceObject source = new SourceObject();
            source.setId((long) i);
            source.setName("Test Name " + i);
            source.setValue(100 + i);
            sourceList.add(source);
        }

        // 执行转换
        List<TargetObject> targetList = ConvertUtils.sourceToTarget(sourceList, TargetObject.class);

        // 验证转换结果
        assertNotNull(targetList);
        assertEquals(sourceList.size(), targetList.size());
        for (int i = 0; i < sourceList.size(); i++) {
            assertEquals(sourceList.get(i).getId(), targetList.get(i).getId());
            assertEquals(sourceList.get(i).getName(), targetList.get(i).getName());
            assertEquals(sourceList.get(i).getValue(), targetList.get(i).getValue());
        }
    }

    // 测试集合转换 - 源集合为null
    @Test
    void testSourceToTargetNullCollection() {
        List<TargetObject> targetList = ConvertUtils.sourceToTarget(null, TargetObject.class);
        assertNotNull(targetList);
        assertTrue(targetList.isEmpty());
    }

    // 测试集合转换 - 目标类型为null
    @Test
    void testSourceToTargetCollectionNullTargetClass() {
        List<SourceObject> sourceList = new ArrayList<>();
        SourceObject source = new SourceObject();
        source.setId(1L);
        source.setName("Test Name");
        sourceList.add(source);

        List<?> targetList = ConvertUtils.sourceToTarget(sourceList, null);
        assertNotNull(targetList);
        assertTrue(targetList.isEmpty());
    }

    // 测试集合转换 - 包含null元素
    @Test
    void testSourceToTargetCollectionWithNullElements() {
        // 准备测试数据，包含null元素
        List<SourceObject> sourceList = new ArrayList<>();
        SourceObject source1 = new SourceObject();
        source1.setId(1L);
        source1.setName("Test Name 1");
        source1.setValue(100);
        sourceList.add(source1);

        // 添加null元素
        sourceList.add(null);

        SourceObject source2 = new SourceObject();
        source2.setId(2L);
        source2.setName("Test Name 2");
        source2.setValue(200);
        sourceList.add(source2);

        // 执行转换
        List<TargetObject> targetList = ConvertUtils.sourceToTarget(sourceList, TargetObject.class);

        // 验证转换结果 - 应该跳过null元素，只转换非null元素
        assertNotNull(targetList);
        assertEquals(2, targetList.size()); // 只应该有2个元素
        assertEquals(source1.getId(), targetList.get(0).getId());
        assertEquals(source2.getId(), targetList.get(1).getId());
    }

    // 测试集合转换 - 包含无无参构造函数的目标类
    @Test
    void testSourceToTargetCollectionWithNoArgsConstructorError() {
        // 准备测试数据
        List<SourceObject> sourceList = new ArrayList<>();
        SourceObject source = new SourceObject();
        source.setId(1L);
        source.setName("Test Name");
        source.setValue(100);
        sourceList.add(source);

        // 执行转换 - 目标类没有无参构造函数
        List<TargetObjectWithoutNoArgsConstructor> targetList = ConvertUtils.sourceToTarget(sourceList, TargetObjectWithoutNoArgsConstructor.class);

        // 验证转换结果 - 应该返回空列表，因为转换失败
        assertNotNull(targetList);
        assertTrue(targetList.isEmpty());
    }

    // 测试集合转换 - 空集合
    @Test
    void testSourceToTargetEmptyCollection() {
        List<SourceObject> sourceList = new ArrayList<>();
        List<TargetObject> targetList = ConvertUtils.sourceToTarget(sourceList, TargetObject.class);
        assertNotNull(targetList);
        assertTrue(targetList.isEmpty());
    }

    // 源对象类
    static class SourceObject {
        private Long id;
        private String name;
        private Integer value;

        public Long getId() {
            return id;
        }

        public void setId(Long id) {
            this.id = id;
        }

        public String getName() {
            return name;
        }

        public void setName(String name) {
            this.name = name;
        }

        public Integer getValue() {
            return value;
        }

        public void setValue(Integer value) {
            this.value = value;
        }
    }

    // 目标对象类
    static class TargetObject {
        private Long id;
        private String name;
        private Integer value;

        public Long getId() {
            return id;
        }

        public void setId(Long id) {
            this.id = id;
        }

        public String getName() {
            return name;
        }

        public void setName(String name) {
            this.name = name;
        }

        public Integer getValue() {
            return value;
        }

        public void setValue(Integer value) {
            this.value = value;
        }
    }

    // 没有无参构造函数的目标对象类
    static class TargetObjectWithoutNoArgsConstructor {
        private Long id;
        private String name;

        // 只有带参构造函数，没有无参构造函数
        public TargetObjectWithoutNoArgsConstructor(Long id, String name) {
            this.id = id;
            this.name = name;
        }

        public Long getId() {
            return id;
        }

        public void setId(Long id) {
            this.id = id;
        }

        public String getName() {
            return name;
        }

        public void setName(String name) {
            this.name = name;
        }
    }
}