package com.gdgp.metric.service;

import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.gdgp.metric.context.UserContext;
import com.gdgp.metric.entity.DimTableDef;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.mockito.Mock;

import java.lang.reflect.Field;
import java.lang.reflect.Modifier;
import java.time.LocalDateTime;

import static org.junit.jupiter.api.Assertions.*;

/**
 * BaseService 自动填充功能单元测试（纯单元测试，不依赖 Spring）
 *
 * 测试目标：
 * 1. 验证 fillCreatedFields() 方法
 * 2. 验证 fillUpdatedFields() 方法
 * 3. 验证反射字段的正确填充
 * 4. 验证 UserContext 集成
 *
 * @author Claude Code
 * @since 2026-03-10
 */
class BaseServiceUnitTest {

    private TestBaseService testService;

    @BeforeEach
    void setUp() {
        testService = new TestBaseService();
        UserContext.setCurrentUser("testUser");
    }

    @AfterEach
    void tearDown() {
        UserContext.clear();
    }

    // ========== fillCreatedFields() 测试 ==========

    @Test
    void testFillCreatedFields_AllFieldsNull() throws Exception {
        // Arrange
        DimTableDef entity = new DimTableDef();
        entity.setTableCode("TEST");
        entity.setTableName("测试表");

        LocalDateTime beforeFill = LocalDateTime.now();

        // Act
        testService.fillCreatedFieldsPublic(entity);

        // Assert
        assertEquals("testUser", entity.getCreatedBy(), "createdBy should be filled");
        assertNotNull(entity.getCreatedTime(), "createdTime should be filled");
        assertTrue(
            entity.getCreatedTime().isAfter(beforeFill) || entity.getCreatedTime().isEqual(beforeFill),
            "createdTime should be after or equal to beforeFill"
        );
        assertEquals(Integer.valueOf(0), entity.getIsDeleted(), "isDeleted should be 0");
    }

    @Test
    void testFillCreatedFields_WithDefaultUser() {
        // Arrange - 清除用户上下文
        UserContext.clear();

        DimTableDef entity = new DimTableDef();
        entity.setTableCode("TEST");
        entity.setTableName("测试表");

        // Act
        testService.fillCreatedFieldsPublic(entity);

        // Assert
        assertEquals("admin", entity.getCreatedBy(), "Should use default 'admin'");
    }

    @Test
    void testFillCreatedFields_WithPreFilledValues() {
        // Arrange
        DimTableDef entity = new DimTableDef();
        entity.setTableCode("TEST");
        entity.setTableName("测试表");

        // 预填充字段
        entity.setCreatedBy("existingUser");
        entity.setCreatedTime(LocalDateTime.of(2025, 1, 1, 0, 0));
        entity.setIsDeleted(1);

        // Act
        testService.fillCreatedFieldsPublic(entity);

        // Assert - 字段已存在时不应覆盖
        assertEquals("existingUser", entity.getCreatedBy(), "Should not override existing createdBy");
        assertEquals(LocalDateTime.of(2025, 1, 1, 0, 0), entity.getCreatedTime(), "Should not override existing createdTime");
        assertEquals(Integer.valueOf(1), entity.getIsDeleted(), "Should not override existing isDeleted");
    }

    // ========== fillUpdatedFields() 测试 ==========

    @Test
    void testFillUpdatedFields_AllFields() throws Exception {
        // Arrange
        UserContext.setCurrentUser("updater");
        LocalDateTime beforeFill = LocalDateTime.now();

        DimTableDef entity = new DimTableDef();
        entity.setTableCode("TEST");
        entity.setTableName("测试表");

        // Act
        testService.fillUpdatedFieldsPublic(entity);

        // Assert
        assertEquals("updater", entity.getUpdatedBy(), "updatedBy should be filled");
        assertNotNull(entity.getUpdatedTime(), "updatedTime should be filled");
        assertTrue(
            entity.getUpdatedTime().isAfter(beforeFill) || entity.getUpdatedTime().isEqual(beforeFill),
            "updatedTime should be after or equal to beforeFill"
        );
    }

    @Test
    void testFillUpdatedFields_WithDefaultUser() {
        // Arrange
        UserContext.clear();

        DimTableDef entity = new DimTableDef();
        entity.setTableCode("TEST");
        entity.setTableName("测试表");

        // Act
        testService.fillUpdatedFieldsPublic(entity);

        // Assert
        assertEquals("admin", entity.getUpdatedBy(), "Should use default 'admin'");
    }

    @Test
    void testFillUpdatedFields_OverwriteExistingValues() {
        // Arrange
        UserContext.setCurrentUser("newUpdater");

        DimTableDef entity = new DimTableDef();
        entity.setTableCode("TEST");
        entity.setTableName("测试表");

        // 预填充字段
        entity.setUpdatedBy("oldUpdater");
        entity.setUpdatedTime(LocalDateTime.of(2025, 1, 1, 0, 0));

        // Act
        testService.fillUpdatedFieldsPublic(entity);

        // Assert - 更新字段应该总是被覆盖
        assertEquals("newUpdater", entity.getUpdatedBy(), "Should override existing updatedBy");
        assertNotNull(entity.getUpdatedTime(), "Should override existing updatedTime");
        assertNotEquals(LocalDateTime.of(2025, 1, 1, 0, 0), entity.getUpdatedTime(), "Should override existing updatedTime");
    }

    // ========== UserContext 集成测试 ==========

    @Test
    void testUserContext_ChangeBetweenOperations() {
        // Arrange
        DimTableDef entity1 = new DimTableDef();
        entity1.setTableCode("TEST1");
        entity1.setTableName("测试表1");

        UserContext.setCurrentUser("user1");
        testService.fillCreatedFieldsPublic(entity1);

        // 切换用户
        UserContext.setCurrentUser("user2");
        DimTableDef entity2 = new DimTableDef();
        entity2.setTableCode("TEST2");
        entity2.setTableName("测试表2");

        // Act
        testService.fillCreatedFieldsPublic(entity2);

        // Assert
        assertEquals("user1", entity1.getCreatedBy(), "First entity should have user1");
        assertEquals("user2", entity2.getCreatedBy(), "Second entity should have user2");
    }

    @Test
    void testUserContext_ClearAndDefault() {
        // Arrange
        UserContext.setCurrentUser("tempUser");
        DimTableDef entity1 = new DimTableDef();
        entity1.setTableCode("TEST1");
        testService.fillCreatedFieldsPublic(entity1);

        // 清理并使用默认值
        UserContext.clear();
        DimTableDef entity2 = new DimTableDef();
        entity2.setTableCode("TEST2");

        // Act
        testService.fillCreatedFieldsPublic(entity2);

        // Assert
        assertEquals("tempUser", entity1.getCreatedBy());
        assertEquals("admin", entity2.getCreatedBy(), "Should use default after clear");
    }

    // ========== 反射机制测试 ==========

    @Test
    void testReflection_AccessPrivateFields() throws Exception {
        // Arrange
        DimTableDef entity = new DimTableDef();
        entity.setTableCode("TEST");
        entity.setTableName("测试表");

        // Act
        testService.fillCreatedFieldsPublic(entity);

        // Assert - 验证反射成功访问了父类的私有字段
        assertNotNull(entity.getCreatedBy(), "Should access private createdBy field via reflection");
        assertNotNull(entity.getCreatedTime(), "Should access private createdTime field via reflection");
        assertNotNull(entity.getIsDeleted(), "Should access private isDeleted field via reflection");
    }

    // ========== 边界条件测试 ==========

    @Test
    void testFillCreatedFields_MultipleCalls() {
        // Arrange
        UserContext.setCurrentUser("user1");
        DimTableDef entity = new DimTableDef();
        entity.setTableCode("TEST");
        entity.setTableName("测试表");

        LocalDateTime firstCallTime = LocalDateTime.now();

        // Act - 第一次调用
        testService.fillCreatedFieldsPublic(entity);

        // 等待
        try {
            Thread.sleep(10);
        } catch (InterruptedException e) {
            e.printStackTrace();
        }

        // 切换用户并第二次调用
        UserContext.setCurrentUser("user2");
        testService.fillCreatedFieldsPublic(entity);

        // Assert - 第一次填充的值应该保留（因为非 null）
        assertEquals("user1", entity.getCreatedBy(), "First filled value should be kept");
    }

    @Test
    void testFillUpdatedFields_MultipleCalls() {
        // Arrange
        UserContext.setCurrentUser("user1");
        DimTableDef entity = new DimTableDef();
        entity.setTableCode("TEST");
        entity.setTableName("测试表");

        LocalDateTime firstCallTime = LocalDateTime.now();

        // Act - 第一次调用
        testService.fillUpdatedFieldsPublic(entity);

        // 等待
        try {
            Thread.sleep(10);
        } catch (InterruptedException e) {
            e.printStackTrace();
        }

        // 切换用户并第二次调用
        UserContext.setCurrentUser("user2");
        testService.fillUpdatedFieldsPublic(entity);

        // Assert - 每次调用都应该覆盖
        assertEquals("user2", entity.getUpdatedBy(), "Last filled value should be kept");
        assertTrue(entity.getUpdatedTime().isAfter(firstCallTime), "Time should be updated");
    }

    // ========== 测试辅助类 ==========

    /**
     * 测试用的 BaseService 子类
     * 将 protected 方法暴露为 public 以便测试
     */
    private static class TestBaseService extends BaseService<BaseMapper<DimTableDef>, DimTableDef> {
        public void fillCreatedFieldsPublic(DimTableDef entity) {
            fillCreatedFields(entity);
        }

        public void fillUpdatedFieldsPublic(DimTableDef entity) {
            fillUpdatedFields(entity);
        }
    }
}
