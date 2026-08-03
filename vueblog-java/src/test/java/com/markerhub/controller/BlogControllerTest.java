package com.markerhub.controller;

import com.baomidou.mybatisplus.core.conditions.Wrapper;
import com.baomidou.mybatisplus.core.metadata.IPage;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.markerhub.common.lang.Result;
import com.markerhub.entity.Blog;
import com.markerhub.service.BlogService;
import com.markerhub.shiro.AccountProfile;
import org.apache.shiro.subject.Subject;
import org.apache.shiro.util.ThreadContext;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.mockito.ArgumentCaptor;

import java.time.LocalDateTime;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertNull;
import static org.junit.jupiter.api.Assertions.assertSame;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

class BlogControllerTest {

    private BlogController blogController;
    private BlogService blogService;

    @BeforeEach
    void setUp() {
        blogController = new BlogController();
        blogService = mock(BlogService.class);
        blogController.blogService = blogService;
    }

    @AfterEach
    void tearDown() {
        ThreadContext.unbindSubject();
    }

    private void loginAs(long userId) {
        AccountProfile profile = new AccountProfile();
        profile.setId(userId);
        Subject subject = mock(Subject.class);
        when(subject.getPrincipal()).thenReturn(profile);
        ThreadContext.bind(subject);
    }

    @SuppressWarnings("unchecked")
    @Test
    void listRequestsFiveBlogsOfTheGivenPage() {
        IPage<Blog> pageData = new Page<>(2, 5);
        when(blogService.page(any(Page.class), any(Wrapper.class))).thenReturn(pageData);

        Result result = blogController.list(2);

        assertEquals(200, result.getCode());
        assertSame(pageData, result.getData());
        ArgumentCaptor<Page> captor = ArgumentCaptor.forClass(Page.class);
        verify(blogService).page(captor.capture(), any(Wrapper.class));
        assertEquals(2, captor.getValue().getCurrent());
        assertEquals(5, captor.getValue().getSize());
    }

    @Test
    void detailReturnsBlog() {
        Blog blog = new Blog().setId(1L).setTitle("hello");
        when(blogService.getById(1L)).thenReturn(blog);

        Result result = blogController.detail(1L);

        assertEquals(200, result.getCode());
        assertSame(blog, result.getData());
    }

    @Test
    void detailOfMissingBlogFails() {
        when(blogService.getById(9L)).thenReturn(null);

        IllegalArgumentException e = assertThrows(IllegalArgumentException.class, () -> blogController.detail(9L));
        assertEquals("该博客已被删除", e.getMessage());
    }

    @Test
    void editWithoutIdCreatesBlogOwnedByCurrentUser() {
        loginAs(7L);
        Blog submitted = new Blog().setTitle("t").setDescription("d").setContent("c");

        Result result = blogController.edit(submitted);

        assertEquals(200, result.getCode());
        ArgumentCaptor<Blog> captor = ArgumentCaptor.forClass(Blog.class);
        verify(blogService).saveOrUpdate(captor.capture());
        Blog saved = captor.getValue();
        assertNull(saved.getId());
        assertEquals(7L, saved.getUserId());
        assertEquals(0, saved.getStatus());
        assertEquals("t", saved.getTitle());
        assertNotNull(saved.getCreated());
    }

    @Test
    void editKeepsImmutableFieldsOfOwnBlog() {
        loginAs(7L);
        LocalDateTime created = LocalDateTime.of(2020, 5, 25, 10, 0);
        when(blogService.getById(1L)).thenReturn(new Blog().setId(1L).setUserId(7L)
                .setTitle("old").setCreated(created).setStatus(1));

        blogController.edit(new Blog().setId(1L).setTitle("new").setDescription("d").setContent("c").setStatus(0));

        ArgumentCaptor<Blog> captor = ArgumentCaptor.forClass(Blog.class);
        verify(blogService).saveOrUpdate(captor.capture());
        Blog saved = captor.getValue();
        assertEquals("new", saved.getTitle());
        assertEquals(1L, saved.getId());
        assertEquals(7L, saved.getUserId());
        assertEquals(created, saved.getCreated());
        assertEquals(1, saved.getStatus());
    }

    @Test
    void editingSomeoneElsesBlogIsRejected() {
        loginAs(7L);
        when(blogService.getById(1L)).thenReturn(new Blog().setId(1L).setUserId(8L));

        IllegalArgumentException e = assertThrows(IllegalArgumentException.class,
                () -> blogController.edit(new Blog().setId(1L).setTitle("new")));
        assertEquals("没有权限编辑", e.getMessage());
        verify(blogService, org.mockito.Mockito.never()).saveOrUpdate(any(Blog.class));
    }
}
