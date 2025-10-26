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

class AddCaffeineConfigurationTest implements RewriteTest {

    @Override
    public void defaults(RecipeSpec spec) {
        spec.recipe(new AddCaffeineConfiguration())
                .parser(JavaParser.fromJavaVersion()
                        .logCompilationWarningsAndErrors(true)
                        .classpath("spring-boot", "spring-context", "cache-api"));
    }

    @DocumentExample
    @Test
    void noChangeWhenCacheConfigurationExists() {
        rewriteRun(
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
    void noChangeWhenCacheConfigClassAlreadyExists() {
        rewriteRun(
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
                        """
                ),
                java(
                        """
                        package com.example.demo;

                        import org.springframework.context.annotation.Configuration;
                        import org.springframework.cache.annotation.EnableCaching;

                        @Configuration
                        @EnableCaching
                        public class CacheConfiguration {
                            // Existing cache configuration
                        }
                        """
                )
        );
    }
}
