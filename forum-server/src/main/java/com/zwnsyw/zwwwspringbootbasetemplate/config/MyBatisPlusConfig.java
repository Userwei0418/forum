package com.zwnsyw.zwwwspringbootbasetemplate.config;

import com.baomidou.mybatisplus.annotation.DbType;
import com.baomidou.mybatisplus.core.handlers.MetaObjectHandler;
import com.baomidou.mybatisplus.extension.plugins.MybatisPlusInterceptor;
import com.baomidou.mybatisplus.extension.plugins.inner.OptimisticLockerInnerInterceptor;
import com.baomidou.mybatisplus.extension.plugins.inner.PaginationInnerInterceptor;
import lombok.extern.slf4j.Slf4j;
import org.apache.ibatis.reflection.MetaObject;
import org.mybatis.spring.annotation.MapperScan;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

import java.time.LocalDateTime;

/**
 * MyBatis Plus 配置
 * <p>
 * 包含：
 * - 分页插件
 * - 乐观锁插件
 * - 自动填充处理器
 * </p>
 *
 * @author your-name
 */
@Configuration
@MapperScan("com.zwnsyw.zwwwspringbootbasetemplate.mapper")
@Slf4j
public class MyBatisPlusConfig {

    /**
     * 配置 MyBatis Plus 插件
     * <p>
     * 注意：插件的添加顺序会影响执行顺序
     * 建议顺序：多租户 -> 动态表名 -> 分页 -> 乐观锁 -> SQL性能规范
     * </p>
     *
     * @return MybatisPlusInterceptor
     */
    @Bean
    public MybatisPlusInterceptor mybatisPlusInterceptor() {
        MybatisPlusInterceptor interceptor = new MybatisPlusInterceptor();

        // ==================== 分页插件 ====================
        PaginationInnerInterceptor paginationInterceptor = new PaginationInnerInterceptor(DbType.MYSQL);
        // 设置最大单页限制数量，-1 不受限制
        paginationInterceptor.setMaxLimit(500L);
        // 溢出总页数后是否进行处理（true：回到第一页）
        paginationInterceptor.setOverflow(false);
        interceptor.addInnerInterceptor(paginationInterceptor);

        // ==================== 乐观锁插件 ====================
        // 配合实体类 @Version 注解使用
        // 更新时自动检查版本号，防止并发更新冲突
        interceptor.addInnerInterceptor(new OptimisticLockerInnerInterceptor());

        return interceptor;
    }

    /**
     * 字段自动填充处理器
     * <p>
     * 配合实体类 @TableField(fill = FieldFill.INSERT) 等注解使用
     * 自动填充创建时间、更新时间、创建人、更新人等字段
     * </p>
     *
     * @return MetaObjectHandler
     */
    @Bean
    public MetaObjectHandler metaObjectHandler() {
        return new MetaObjectHandler() {

            /**
             * 插入时自动填充
             */
            @Override
            public void insertFill(MetaObject metaObject) {
                log.debug("开始插入填充...");
                LocalDateTime now = LocalDateTime.now();

                // 强制设置值（覆盖原有，如果存在）
                this.setFieldValByName("createTime", now, metaObject);
                this.setFieldValByName("updateTime", now, metaObject);
                // 如果 editTime 需要插入时填充，可添加
                // this.setFieldValByName("editTime", now, metaObject);

                // 创建人（需要从上下文获取当前登录用户ID）
                // Long currentUserId = UserContext.getCurrentUserId();
                // if (currentUserId != null) {
                //     this.setFieldValByName("createBy", currentUserId, metaObject);
                //     this.setFieldValByName("updateBy", currentUserId, metaObject);
                // }

                // 逻辑删除初始值
                this.setFieldValByName("isDelete", 0, metaObject);
            }

            /**
             * 更新时自动填充
             */
            @Override
            public void updateFill(MetaObject metaObject) {
                log.debug("开始更新填充...");
                LocalDateTime now = LocalDateTime.now();

                // 强制设置值（覆盖原有，确保自动更新）
                this.setFieldValByName("updateTime", now, metaObject);
//                this.setFieldValByName("editTime", now, metaObject);  // 如果 editTime 需要自动更新

                // 更新人
                // Long currentUserId = UserContext.getCurrentUserId();
                // if (currentUserId != null) {
                //     this.setFieldValByName("updateBy", currentUserId, metaObject);
                // }
            }
        };
    }
}