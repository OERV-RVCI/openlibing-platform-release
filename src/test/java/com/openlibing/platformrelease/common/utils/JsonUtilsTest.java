/*
 * Copyright (c) Huawei Technologies Co., Ltd. 2025-2026. All rights reserved.
 */

package com.openlibing.platformrelease.common.utils;

import com.google.gson.reflect.TypeToken;
import org.junit.jupiter.api.Test;

import java.lang.reflect.Type;
import java.util.Date;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

import static org.junit.jupiter.api.Assertions.*;

class JsonUtilsTest {

    // 测试用的普通JavaBean类
    static class TestBean {
        private String name;
        private int age;
        private Date createTime;

        public TestBean() {
        }

        public TestBean(String name, int age, Date createTime) {
            this.name = name;
            this.age = age;
            this.createTime = createTime;
        }

        public String getName() {
            return name;
        }

        public void setName(String name) {
            this.name = name;
        }

        public int getAge() {
            return age;
        }

        public void setAge(int age) {
            this.age = age;
        }

        public Date getCreateTime() {
            return createTime;
        }

        public void setCreateTime(Date createTime) {
            this.createTime = createTime;
        }

        @Override
        public boolean equals(Object o) {
            if (this == o) return true;
            if (o == null || getClass() != o.getClass()) return false;

            TestBean testBean = (TestBean) o;

            if (age != testBean.age) return false;
            if (name != null ? !name.equals(testBean.name) : testBean.name != null) return false;
            return createTime != null ? createTime.equals(testBean.createTime) : testBean.createTime == null;
        }

        @Override
        public int hashCode() {
            int result = name != null ? name.hashCode() : 0;
            result = 31 * result + age;
            result = 31 * result + (createTime != null ? createTime.hashCode() : 0);
            return result;
        }
    }

    @Test
    void testToJsonWithNullObject() {
        // 测试null对象
        String result = JsonUtils.toJson(null);
        assertEquals("null", result);
    }

    @Test
    void testToJsonWithNormalObject() {
        // 测试普通对象
        TestBean testBean = new TestBean("test", 18, null);
        String result = JsonUtils.toJson(testBean);
        assertNotNull(result);
        assertTrue(result.contains("test"));
        assertTrue(result.contains("18"));
    }

    @Test
    void testToJsonWithDateObject() {
        // 测试包含日期字段的对象
        Date date = new Date();
        TestBean testBean = new TestBean("test", 18, date);
        String result = JsonUtils.toJson(testBean);
        assertNotNull(result);
        assertTrue(result.contains("test"));
        assertTrue(result.contains("18"));
    }

    @Test
    void testToJsonWithCollectionObject() {
        // 测试集合对象
        Map<String, Object> map = new HashMap<>();
        map.put("name", "test");
        map.put("age", 18);
        map.put("active", true);
        String result = JsonUtils.toJson(map);
        assertNotNull(result);
        assertTrue(result.contains("test"));
        assertTrue(result.contains("18"));
        assertTrue(result.contains("true"));
    }

    @Test
    void testFromJsonWithNullJson() {
        // 测试null JSON字符串
        TestBean result = JsonUtils.fromJson(null, TestBean.class);
        assertNull(result);
    }

    @Test
    void testFromJsonWithEmptyJson() {
        // 测试空JSON字符串
        TestBean result = JsonUtils.fromJson("", TestBean.class);
        assertNull(result);
    }

    @Test
    void testFromJsonWithValidJson() {
        // 测试有效的JSON字符串转换为普通对象
        String json = "{\"name\":\"test\",\"age\":18}";
        TestBean result = JsonUtils.fromJson(json, TestBean.class);
        assertNotNull(result);
        assertEquals("test", result.getName());
        assertEquals(18, result.getAge());
    }

    @Test
    void testFromJsonWithTypeTokenForList() {
        // 测试将JSON字符串转换为泛型集合
        String json = "[{\"name\":\"test1\",\"age\":18},{\"name\":\"test2\",\"age\":20}]";
        Type type = new TypeToken<List<TestBean>>() {}.getType();
        List<TestBean> result = JsonUtils.fromJson(json, type);
        assertNotNull(result);
        assertEquals(2, result.size());
        assertEquals("test1", result.get(0).getName());
        assertEquals("test2", result.get(1).getName());
    }

    @Test
    void testFromJsonWithTypeTokenForMap() {
        // 测试将JSON字符串转换为泛型Map
        String json = "{\"test1\":{\"name\":\"test1\",\"age\":18},\"test2\":{\"name\":\"test2\",\"age\":20}}";
        Type type = new TypeToken<Map<String, TestBean>>() {}.getType();
        Map<String, TestBean> result = JsonUtils.fromJson(json, type);
        assertNotNull(result);
        assertEquals(2, result.size());
        assertNotNull(result.get("test1"));
        assertNotNull(result.get("test2"));
    }
}
