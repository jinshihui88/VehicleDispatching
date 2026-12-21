package com.fsd.bootstrap.config;

import com.baomidou.mybatisplus.annotation.DbType;
import com.baomidou.mybatisplus.extension.plugins.MybatisPlusInterceptor;
import com.baomidou.mybatisplus.extension.plugins.inner.PaginationInnerInterceptor;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

/**
 * MyBatis-Plus 拦截器配置。
 *
 * <p>SEC-17 修复：启用 {@link PaginationInnerInterceptor}，让 {@code selectPage}
 * 查询通过参数绑定生成标准的 {@code LIMIT ?} 子句，而不是由调用方拼接
 * {@code .last("LIMIT " + n)} 字符串。这样即使 limit 值在服务端做了上限约束，
 * 也能消除 SQL 注入面。
 */
@Configuration
public class MybatisPlusConfig {

    @Bean
    public MybatisPlusInterceptor mybatisPlusInterceptor() {
        MybatisPlusInterceptor interceptor = new MybatisPlusInterceptor();
        PaginationInnerInterceptor pagination = new PaginationInnerInterceptor(DbType.MYSQL);
        // 每页最多允许 500 行；需要更多的调用方应改用显式流式查询。
        // 该值覆盖了代码库中最大的上限值（Webhook 投递日志为 200）并留有余量。
        pagination.setMaxLimit(500L);
        pagination.setOverflow(false);
        interceptor.addInnerInterceptor(pagination);
        return interceptor;
    }
}
