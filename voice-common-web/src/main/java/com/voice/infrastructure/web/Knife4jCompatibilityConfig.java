package com.voice.infrastructure.web;

import com.github.xiaoymin.knife4j.annotations.ApiSupport;
import com.github.xiaoymin.knife4j.spring.configuration.Knife4jProperties;
import com.github.xiaoymin.knife4j.spring.configuration.Knife4jSetting;
import com.github.xiaoymin.knife4j.spring.extension.Knife4jOpenApiCustomizer;
import com.github.xiaoymin.knife4j.spring.extension.OpenApiExtensionResolver;
import io.swagger.v3.oas.annotations.tags.Tag;
import io.swagger.v3.oas.models.OpenAPI;
import org.springdoc.core.properties.SpringDocConfigProperties;
import org.springframework.beans.factory.config.BeanDefinition;
import org.springframework.boot.autoconfigure.condition.ConditionalOnProperty;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.ClassPathScanningCandidateComponentProvider;
import org.springframework.context.annotation.Configuration;
import org.springframework.core.type.filter.AnnotationTypeFilter;
import org.springframework.util.CollectionUtils;
import org.springframework.web.bind.annotation.RestController;

import java.util.Collection;
import java.util.HashMap;
import java.util.HashSet;
import java.util.Map;
import java.util.Set;
import java.util.stream.Collectors;

/**
 * Knife4j 4.5.0 按 List 调用 getGroupConfigs，SpringDoc 2.8 实际返回 Set。
 * 用同类型 Bean 替换自动配置里的定制器，增强模式可以继续打开。
 *
 * @author scx
 */
@Configuration
@ConditionalOnProperty(prefix = "knife4j", name = "enable", havingValue = "true")
public class Knife4jCompatibilityConfig {
    @Bean
    public Knife4jOpenApiCustomizer knife4jOpenApiCustomizer(Knife4jProperties knife4jProperties,
                                                             SpringDocConfigProperties docProperties) {
        return new CompatibleKnife4jOpenApiCustomizer(knife4jProperties, docProperties);
    }

    /**
     * 按 List 读取 Knife4j 分组。SpringDoc 2.8 实际返回 Set，这里先转成 List。
     *
     * @author scx
     */
    static final class CompatibleKnife4jOpenApiCustomizer extends Knife4jOpenApiCustomizer {
        private final Knife4jProperties knife4jProperties;
        private final SpringDocConfigProperties docProperties;

        CompatibleKnife4jOpenApiCustomizer(Knife4jProperties knife4jProperties, SpringDocConfigProperties docProperties) {
            super(knife4jProperties, docProperties);
            this.knife4jProperties = knife4jProperties;
            this.docProperties = docProperties;
        }

        @Override
        public void customise(OpenAPI openApi) {
            // 总开关关闭时不写扩展字段。
            if (!knife4jProperties.isEnable()) {
                return;
            }
            Knife4jSetting setting = knife4jProperties.getSetting();
            OpenApiExtensionResolver resolver = new OpenApiExtensionResolver(setting, knife4jProperties.getDocuments());
            resolver.start();
            Map<String, Object> extensions = new HashMap<>();
            extensions.put("x-setting", setting);
            extensions.put("x-markdownFiles", resolver.getMarkdownFiles());
            openApi.addExtension("x-openapi", extensions);
            addTagOrder(openApi);
        }

        private void addTagOrder(OpenAPI openApi) {
            Set<SpringDocConfigProperties.GroupConfig> groups = docProperties.getGroupConfigs();
            // 没有分组或没有标签，排序无处可挂。
            if (CollectionUtils.isEmpty(groups) || openApi.getTags() == null) {
                return;
            }
            Set<String> packages = groups.stream()
                    .map(SpringDocConfigProperties.GroupConfig::getPackagesToScan)
                    .filter(packagesToScan -> !CollectionUtils.isEmpty(packagesToScan))
                    .flatMap(Collection::stream)
                    .collect(Collectors.toSet());
            // 分组没配扫描包，不扫全类路径。
            if (packages.isEmpty()) {
                return;
            }
            Map<String, Integer> orders = new HashMap<>();
            packages.stream()
                    .map(this::scanRestControllers)
                    .flatMap(Collection::stream)
                    .filter(type -> type.isAnnotationPresent(ApiSupport.class))
                    .forEach(type -> rememberOrder(orders, type));
            openApi.getTags().forEach(tag -> {
                Integer order = orders.get(tag.getName());
                // 没标 ApiSupport 的标签保持原顺序。
                if (order != null) {
                    tag.addExtension("x-order", order);
                }
            });
        }

        private void rememberOrder(Map<String, Integer> orders, Class<?> type) {
            Tag tag = findTag(type);
            ApiSupport support = type.getAnnotation(ApiSupport.class);
            // 缺标签或排序注解就没有顺序可记；同名以先扫到的为准。
            if (tag != null && support != null) {
                orders.putIfAbsent(tag.name(), support.order());
            }
        }

        private Set<Class<?>> scanRestControllers(String basePackage) {
            ClassPathScanningCandidateComponentProvider scanner = new ClassPathScanningCandidateComponentProvider(false);
            scanner.addIncludeFilter(new AnnotationTypeFilter(RestController.class));
            Set<Class<?>> types = new HashSet<>();
            for (BeanDefinition definition : scanner.findCandidateComponents(basePackage)) {
                String className = definition.getBeanClassName();
                // 没有类名的定义加载不了，跳过。
                if (className == null) {
                    continue;
                }
                try {
                    types.add(Class.forName(className));
                } catch (ClassNotFoundException ignored) {
                    // 扫到的类加载失败时跳过，不影响文档生成。
                }
            }
            return types;
        }

        private static Tag findTag(Class<?> type) {
            Tag tag = type.getAnnotation(Tag.class);
            // 类上的 @Tag 优先，避免和接口上的名字不一致。
            if (tag != null) {
                return tag;
            }
            // 有的 @Tag 写在接口上。
            for (Class<?> iface : type.getInterfaces()) {
                tag = iface.getAnnotation(Tag.class);
                // 多个接口时用先声明的那个。
                if (tag != null) {
                    return tag;
                }
            }
            return null;
        }
    }
}
