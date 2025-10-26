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

import org.junit.jupiter.api.Test;
import org.openrewrite.DocumentExample;
import org.openrewrite.java.JavaParser;
import org.openrewrite.test.RecipeSpec;
import org.openrewrite.test.RewriteTest;

import static org.openrewrite.java.Assertions.java;
import static org.openrewrite.maven.Assertions.pomXml;

class MigrateToCaffeineCacheTest implements RewriteTest {

    @Override
    public void defaults(RecipeSpec spec) {
        spec.recipeFromYaml("""
                ---
                type: specs.openrewrite.org/v1beta/recipe
                name: com.yourorg.MigrateToCaffeineCache
                displayName: Migrate to Caffeine Cache
                description: Comprehensive recipe to add Caffeine caching support to Spring Boot applications.
                recipeList:
                  - com.yourorg.AddCaffeineCacheDependencies
                  - com.yourorg.AddEnableCachingAnnotation
                """,
                "com.yourorg.MigrateToCaffeineCache"
        ).parser(JavaParser.fromJavaVersion()
                .logCompilationWarningsAndErrors(true)
                .classpath("spring-boot", "spring-context", "cache-api"));
    }

    @DocumentExample
    @Test
    void completeSpringBootCaffeineMigration() {
        rewriteRun(
                pomXml(
                        """
                        <project>
                            <groupId>com.example</groupId>
                            <artifactId>demo</artifactId>
                            <version>1.0.0</version>
                            <parent>
                                <groupId>org.springframework.boot</groupId>
                                <artifactId>spring-boot-starter-parent</artifactId>
                                <version>4.0.0-M3</version>
                            </parent>
                            <dependencies>
                                <dependency>
                                    <groupId>org.springframework.boot</groupId>
                                    <artifactId>spring-boot-starter-web</artifactId>
                                </dependency>
                            </dependencies>
                        </project>
                        """,
                        """
                        <project>
                            <groupId>com.example</groupId>
                            <artifactId>demo</artifactId>
                            <version>1.0.0</version>
                            <parent>
                                <groupId>org.springframework.boot</groupId>
                                <artifactId>spring-boot-starter-parent</artifactId>
                                <version>4.0.0-M3</version>
                            </parent>
                            <dependencies>
                                <dependency>
                                    <groupId>org.springframework.boot</groupId>
                                    <artifactId>spring-boot-starter-web</artifactId>
                                </dependency>
                                <dependency>
                                    <groupId>org.springframework.boot</groupId>
                                    <artifactId>spring-boot-starter-cache</artifactId>
                                </dependency>
                                <dependency>
                                    <groupId>javax.cache</groupId>
                                    <artifactId>cache-api</artifactId>
                                </dependency>
                                <dependency>
                                    <groupId>com.github.ben-manes.caffeine</groupId>
                                    <artifactId>caffeine</artifactId>
                                </dependency>
                            </dependencies>
                        </project>
                        """
                ),
                java(
                        """
                        package com.example.demo;

                        import org.springframework.boot.SpringApplication;
                        import org.springframework.boot.autoconfigure.SpringBootApplication;

                        @SpringBootApplication
                        public class DemoApplication {
                            public static void main(String[] args) {
                                SpringApplication.run(DemoApplication.class, args);
                            }
                        }
                        """,
                        """
                        package com.example.demo;

                        import org.springframework.boot.SpringApplication;
                        import org.springframework.boot.autoconfigure.SpringBootApplication;
                        import org.springframework.cache.annotation.EnableCaching;

                        @EnableCaching
                        @SpringBootApplication
                        public class DemoApplication {
                            public static void main(String[] args) {
                                SpringApplication.run(DemoApplication.class, args);
                            }
                        }
                        """
                )
        );
    }

    @Test
    void noChangeWhenFullyConfigured() {
        rewriteRun(
                pomXml(
                        """
                        <project>
                            <groupId>com.example</groupId>
                            <artifactId>demo</artifactId>
                            <version>1.0.0</version>
                            <parent>
                                <groupId>org.springframework.boot</groupId>
                                <artifactId>spring-boot-starter-parent</artifactId>
                                <version>4.0.0-M3</version>
                            </parent>
                            <dependencies>
                                <dependency>
                                    <groupId>org.springframework.boot</groupId>
                                    <artifactId>spring-boot-starter-cache</artifactId>
                                </dependency>
                                <dependency>
                                    <groupId>javax.cache</groupId>
                                    <artifactId>cache-api</artifactId>
                                </dependency>
                                <dependency>
                                    <groupId>com.github.ben-manes.caffeine</groupId>
                                    <artifactId>caffeine</artifactId>
                                </dependency>
                            </dependencies>
                        </project>
                        """
                ),
                java(
                        """
                        package com.example.demo;

                        import org.springframework.boot.SpringApplication;
                        import org.springframework.boot.autoconfigure.SpringBootApplication;
                        import org.springframework.cache.annotation.EnableCaching;

                        @SpringBootApplication
                        @EnableCaching
                        public class DemoApplication {
                            public static void main(String[] args) {
                                SpringApplication.run(DemoApplication.class, args);
                            }
                        }
                        """
                )
        );
    }
}
