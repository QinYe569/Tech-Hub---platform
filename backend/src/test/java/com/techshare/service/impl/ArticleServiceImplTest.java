package com.techshare.service.impl;

import com.baomidou.mybatisplus.core.MybatisConfiguration;
import com.baomidou.mybatisplus.core.conditions.Wrapper;
import com.baomidou.mybatisplus.core.metadata.TableInfoHelper;
import com.techshare.common.BusinessException;
import com.techshare.common.UserContext;
import com.techshare.entity.Article;
import com.techshare.mapper.ArticleMapper;
import com.techshare.mapper.UserBehaviorMapper;
import com.techshare.service.BehaviorService;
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

import java.util.Map;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.*;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class ArticleServiceImplTest {

    @Mock
    private ArticleMapper articleMapper;
    @Mock
    private UserBehaviorMapper behaviorMapper;
    @Mock
    private BehaviorService behaviorService;

    private ArticleServiceImpl articleService;

    @BeforeAll
    static void initializeTableInfo() {
        TableInfoHelper.initTableInfo(new MapperBuilderAssistant(new MybatisConfiguration(), ""), Article.class);
    }

    @BeforeEach
    void setUp() {
        articleService = new ArticleServiceImpl();
        ReflectionTestUtils.setField(articleService, "baseMapper", articleMapper);
        ReflectionTestUtils.setField(articleService, "behaviorMapper", behaviorMapper);
        ReflectionTestUtils.setField(articleService, "behaviorService", behaviorService);
    }

    @AfterEach
    void tearDown() {
        UserContext.clear();
    }

    @Test
    void createOriginalRejectsForgedPublishedStatus() {
        UserContext.setUserId(8L);
        Article article = new Article();
        article.setStatus(1);

        BusinessException exception = assertThrows(BusinessException.class,
                () -> articleService.createOriginal(article));

        assertEquals(400, exception.getCode());
        verify(articleMapper, never()).insert(any(Article.class));
    }

    @Test
    void getArticleDetailRejectsAnonymousDraft() {
        when(articleMapper.selectById(10L)).thenReturn(article(10L, 8L, -1, 1));

        BusinessException exception = assertThrows(BusinessException.class,
                () -> articleService.getArticleDetail(10L));

        assertEquals(401, exception.getCode());
        verifyNoInteractions(behaviorService);
    }

    @Test
    void getArticleDetailRejectsOtherUsersPrivateArticle() {
        UserContext.setUserId(9L);
        UserContext.setRole(0);
        when(articleMapper.selectById(10L)).thenReturn(article(10L, 8L, 1, 0));

        BusinessException exception = assertThrows(BusinessException.class,
                () -> articleService.getArticleDetail(10L));

        assertEquals(403, exception.getCode());
        verifyNoInteractions(behaviorService);
    }

    @Test
    void getArticleDetailAllowsAuthorPreviewWithoutTracking() {
        UserContext.setUserId(8L);
        UserContext.setRole(0);
        when(articleMapper.selectById(10L)).thenReturn(article(10L, 8L, 0, 1));

        Map<String, Object> detail = articleService.getArticleDetail(10L);

        assertEquals(true, detail.get("isAuthor"));
        assertEquals(0, detail.get("status"));
        verify(articleMapper, never()).update(isNull(), any(Wrapper.class));
        verifyNoInteractions(behaviorService);
    }

    @Test
    void updateOriginalResubmitsPublishedArticleForAudit() {
        UserContext.setUserId(8L);
        UserContext.setRole(0);
        when(articleMapper.selectById(10L)).thenReturn(article(10L, 8L, 1, 1));
        when(articleMapper.updateById(any(Article.class))).thenReturn(1);
        when(articleMapper.update(isNull(), any(Wrapper.class))).thenReturn(1);
        Article input = article(10L, 8L, 0, 1);
        input.setTitle("重新提交");
        input.setContent("更新后的正文");

        articleService.updateOriginal(input);

        ArgumentCaptor<Article> articleCaptor = ArgumentCaptor.forClass(Article.class);
        verify(articleMapper).updateById(articleCaptor.capture());
        assertEquals(0, articleCaptor.getValue().getStatus());
        ArgumentCaptor<Wrapper> wrapperCaptor = ArgumentCaptor.forClass(Wrapper.class);
        verify(articleMapper).update(isNull(), wrapperCaptor.capture());
        assertTrue(wrapperCaptor.getValue().getSqlSet().contains("reject_reason"));
    }

    @Test
    void auditRejectsArticleThatIsNotPending() {
        UserContext.setUserId(1L);
        UserContext.setRole(1);
        when(articleMapper.selectById(10L)).thenReturn(article(10L, 8L, 1, 1));

        BusinessException exception = assertThrows(BusinessException.class,
                () -> articleService.audit(10L, 2, "内容不完整"));

        assertEquals("仅待审核文章可执行审核", exception.getMessage());
        verify(articleMapper, never()).update(isNull(), any(Wrapper.class));
    }

    @Test
    void auditRequiresReasonWhenRejecting() {
        UserContext.setUserId(1L);
        UserContext.setRole(1);
        when(articleMapper.selectById(10L)).thenReturn(article(10L, 8L, 0, 1));

        BusinessException exception = assertThrows(BusinessException.class,
                () -> articleService.audit(10L, 2, "  "));

        assertEquals("驳回文章必须填写理由", exception.getMessage());
        verify(articleMapper, never()).update(isNull(), any(Wrapper.class));
    }

    private Article article(Long articleId, Long authorId, Integer status, Integer visibility) {
        Article article = new Article();
        article.setArticleId(articleId);
        article.setAuthorId(authorId);
        article.setStatus(status);
        article.setVisibility(visibility);
        article.setTitle("测试文章");
        article.setContent("测试正文");
        article.setContentType(1);
        return article;
    }
}
