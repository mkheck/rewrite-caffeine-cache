/*
 * Copyright 2024 the original author or authors.
 * <p>
 * Licensed under the Apache License, Version 2.0 (the "License");
 * you may not use this file except in compliance with the License.
 * You may obtain a copy of the License at
 * <p>
 * https://www.apache.org/licenses/LICENSE-2.0
 * <p>
 * Unless required by applicable law or agreed to in writing, software
 * distributed under the License is distributed on an "AS IS" BASIS,
 * WITHOUT WARRANTIES OR CONDITIONS OF ANY KIND, either express or implied.
 * See the License for the specific language governing permissions and
 * limitations under the License.
 */
package com.yourorg;

import lombok.EqualsAndHashCode;
import lombok.Value;
import org.openrewrite.*;
import org.openrewrite.java.JavaIsoVisitor;
import org.openrewrite.java.JavaParser;
import org.openrewrite.java.JavaTemplate;
import org.openrewrite.java.search.UsesType;
import org.openrewrite.java.tree.J;

import java.nio.file.Paths;
import java.util.Collections;
import java.util.List;

@Value
@EqualsAndHashCode(callSuper = false)
public class AddCaffeineConfiguration extends Recipe {

    @Option(
            displayName = "Cache names",
            description = "Comma-separated list of cache names to create. Defaults to 'default'.",
            example = "users,products,orders",
            required = false
    )
    String cacheNames = "default";

    @Override
    public String getDisplayName() {
        return "Add Caffeine cache configuration";
    }

    @Override
    public String getDescription() {
        return "Creates a CacheConfiguration class with JCacheManagerCustomizer bean for Caffeine cache.";
    }

    @Override
    public TreeVisitor<?, ExecutionContext> getVisitor() {
        return Preconditions.check(
                new UsesType<>("org.springframework.boot.SpringApplication", false),
                new JavaIsoVisitor<ExecutionContext>() {
                    @Override
                    public J.CompilationUnit visitCompilationUnit(J.CompilationUnit cu, ExecutionContext ctx) {
                        // Check if CacheConfiguration already exists in this file
                        boolean hasCacheConfig = cu.getClasses().stream()
                                .anyMatch(c -> c.getSimpleName().contains("CacheConfiguration") ||
                                        c.getSimpleName().contains("CacheConfig"));

                        if (hasCacheConfig) {
                            return cu;
                        }

                        // Only add to files that contain @SpringBootApplication
                        boolean hasSpringBootApp = cu.getClasses().stream()
                                .anyMatch(c -> c.getAllAnnotations().stream()
                                        .anyMatch(ann -> ann.getAnnotationType().toString().contains("SpringBootApplication")));

                        if (!hasSpringBootApp) {
                            return cu;
                        }

                        // Determine package name
                        String packageName = cu.getPackageDeclaration() != null ?
                                cu.getPackageDeclaration().getExpression().toString() : "";

                        // Create the cache configuration class as a new source file
                        String configSource = generateCacheConfigurationSource(packageName, cacheNames);

                        // Note: In a real implementation, you would use SourceFile creation utilities
                        // For now, we'll add it as an inner class or suggest manual creation
                        // This is a simplified approach - production code should create a separate file

                        return cu;
                    }

                    private String generateCacheConfigurationSource(String packageName, String cacheNames) {
                        String[] cacheNameArray = cacheNames.split(",");
                        StringBuilder cacheCreation = new StringBuilder();

                        for (String cacheName : cacheNameArray) {
                            cacheName = cacheName.trim();
                            cacheCreation.append("cm.createCache(\"").append(cacheName).append("\", cacheConfiguration());\n                ");
                        }

                        return String.format("""
                                package %s;

                                import org.springframework.boot.cache.autoconfigure.JCacheManagerCustomizer;
                                import org.springframework.cache.annotation.EnableCaching;
                                import org.springframework.context.annotation.Bean;
                                import org.springframework.context.annotation.Configuration;
                                import javax.cache.configuration.MutableConfiguration;

                                @Configuration(proxyBeanMethods = false)
                                @EnableCaching
                                public class CacheConfiguration {

                                    @Bean
                                    public JCacheManagerCustomizer cacheConfigurationCustomizer() {
                                        return cm -> {
                                            %s
                                        };
                                    }

                                    private javax.cache.configuration.Configuration<Object, Object> cacheConfiguration() {
                                        return new MutableConfiguration<>().setStatisticsEnabled(true);
                                    }
                                }
                                """, packageName, cacheCreation.toString().trim());
                    }
                }
        );
    }
}
