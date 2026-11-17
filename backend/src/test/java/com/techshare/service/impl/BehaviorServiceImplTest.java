package com.techshare.service.impl;

import com.baomidou.mybatisplus.core.MybatisConfiguration;
import com.baomidou.mybatisplus.core.conditions.AbstractWrapper;
import com.baomidou.mybatisplus.core.conditions.Wrapper;
import com.baomidou.mybatisplus.core.metadata.TableInfoHelper;
import com.techshare.common.BusinessException;
import com.techshare.common.UserContext;
import com.techshare.entity.UserBehavior;
import com.techshare.mapper.ArticleMapper;
import com.techshare.mapper.UserBehaviorMapper;
import org.apache.ibatis.builder.MapperBuilderAssistant;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeAll;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.ArgumentCaptor;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.test.util.ReflectionTestUtils;

import java.util.Collection;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class BehaviorServiceImplTest {

    @Mock
    private UserBehaviorMapper behaviorMapper;
    @Mock
    private ArticleMapper articleMapper;

    private BehaviorServiceImpl behaviorService;

    @BeforeAll
    static void initializeTableInfo() {
        TableInfoHelper.initTableInfo(new MapperBuilderAssistant(new MybatisConfiguration(), ""), UserBehavior.class);
    }

    @BeforeEach
    void setUp() {
        behaviorService = new BehaviorServiceImpl();
        ReflectionTestUtils.setField(behaviorService, "baseMapper", behaviorMapper);
        ReflectionTestUtils.setField(behaviorService, "behaviorMapper", behaviorMapper);
        ReflectionTestUtils.setField(behaviorService, "articleMapper", articleMapper);
    }

    @AfterEach
    void tearDown() {
        UserContext.clear();
    }

    @Test
    void clearBrowseOnlyDeletesCurrentUsersBrowseHistory() {
        assertClear("browse", 1);
    }

    @Test
    void clearSearchOnlyDeletesCurrentUsersSearchHistory() {
        assertClear("search", 2);
    }

    @Test
    void clearAllDeletesEveryBehaviorTypeForCurrentUserOnly() {
        assertClear("all", null);
    }

    @Test
    void clearRejectsAnonymousUser() {
        BusinessException exception = assertThrows(BusinessException.class,
                () -> behaviorService.clearMyBehaviors("all"));

        assertEquals(401, exception.getCode());
        verify(behaviorMapper, never()).delete(any(Wrapper.class));
    }

    @Test
    void clearRejectsUnknownType() {
        UserContext.setUserId(8L);

        BusinessException exception = assertThrows(BusinessException.class,
                () -> behaviorService.clearMyBehaviors("collect"));

        assertEquals(400, exception.getCode());
        verify(behaviorMapper, never()).delete(any(Wrapper.class));
    }

    private void assertClear(String type, Integer expectedBehaviorType) {
        UserContext.setUserId(8L);
        when(behaviorMapper.delete(any(Wrapper.class))).thenReturn(3);

        int deletedCount = behaviorService.clearMyBehaviors(type);

        assertEquals(3, deletedCount);
        ArgumentCaptor<Wrapper> wrapperCaptor = ArgumentCaptor.forClass(Wrapper.class);
        verify(behaviorMapper).delete(wrapperCaptor.capture());
        AbstractWrapper<?, ?, ?> wrapper = (AbstractWrapper<?, ?, ?>) wrapperCaptor.getValue();
        wrapper.getSqlSegment();
        Collection<Object> parameters = wrapper.getParamNameValuePairs().values();
        assertTrue(parameters.contains(8L));
        if (expectedBehaviorType == null) {
            assertEquals(1, parameters.size());
        } else {
            assertEquals(2, parameters.size());
            assertTrue(parameters.contains(expectedBehaviorType));
        }
    }
}
