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
import org.openrewrite.test.RecipeSpec;
import org.openrewrite.test.RewriteTest;

import static org.openrewrite.maven.Assertions.pomXml;

class AddCaffeineCacheDependenciesTest implements RewriteTest {

    @Override
    public void defaults(RecipeSpec spec) {
        spec.recipeFromYaml("""
                ---
                type: specs.openrewrite.org/v1beta/recipe
                name: com.yourorg.AddCaffeineCacheDependencies
                displayName: Add Caffeine cache dependencies
                description: Adds spring-boot-starter-cache, cache-api, and caffeine dependencies to a Spring Boot project.
                recipeList:
                  - org.openrewrite.maven.AddDependency:
                      groupId: org.springframework.boot
                      artifactId: spring-boot-starter-cache
                      version: ""
                      onlyIfUsing: org.springframework.boot.SpringApplication
                      acceptTransitive: true
                  - org.openrewrite.maven.AddDependency:
                      groupId: javax.cache
                      artifactId: cache-api
                      version: ""
                      onlyIfUsing: org.springframework.boot.SpringApplication
                      acceptTransitive: true
                  - org.openrewrite.maven.AddDependency:
                      groupId: com.github.ben-manes.caffeine
                      artifactId: caffeine
                      version: ""
                      onlyIfUsing: org.springframework.boot.SpringApplication
                      acceptTransitive: true
                """,
                "com.yourorg.AddCaffeineCacheDependencies"
        );
    }

    @DocumentExample
    @Test
    void addsCaffeineDependenciesToSpringBootProject() {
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
                )
        );
    }

    @Test
    void noChangeWhenDependenciesAlreadyExist() {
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
                )
        );
    }
}
