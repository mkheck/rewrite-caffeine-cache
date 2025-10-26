# Caffeine Cache Migration Recipes

OpenRewrite recipes for migrating Spring Boot applications to use Caffeine cache.

## Overview

This project provides OpenRewrite recipes to automate the migration of Spring Boot applications to use Caffeine cache. The recipes handle:

- Adding required dependencies (spring-boot-starter-cache, cache-api, caffeine)
- Adding `@EnableCaching` annotation
- Creating cache configuration classes
- Setting up JCacheManagerCustomizer beans

## Recipes

### `com.yourorg.MigrateToCaffeineCache`

Master recipe that orchestrates the complete migration process.

**Usage:**

```bash
mvn rewrite:run -Drewrite.activeRecipes=com.yourorg.MigrateToCaffeineCache
```

### Individual Recipes

1. **`com.yourorg.AddCaffeineCacheDependencies`** - Adds required Maven dependencies
2. **`com.yourorg.AddEnableCachingAnnotation`** - Adds @EnableCaching to configuration class
3. **`com.yourorg.AddCaffeineConfiguration`** - Creates CacheConfiguration class

## Installation

### Maven

Add to your project's `pom.xml`:

```xml
<plugin>
    <groupId>org.openrewrite.maven</groupId>
    <artifactId>rewrite-maven-plugin</artifactId>
    <version>6.22.1</version>
    <configuration>
        <activeRecipes>
            <recipe>com.yourorg.MigrateToCaffeineCache</recipe>
        </activeRecipes>
    </configuration>
    <dependencies>
        <dependency>
            <groupId>com.yourorg</groupId>
            <artifactId>rewrite-caffeine-cache</artifactId>
            <version>0.1.0-SNAPSHOT</version>
        </dependency>
    </dependencies>
</plugin>
```

Then run:

```bash
./mvnw rewrite:run
```

### Moderne CLI

```bash
mod config recipes jar install target/rewrite-caffeine-cache-0.1.0-SNAPSHOT.jar
mod run com.yourorg.MigrateToCaffeineCache /path/to/repositories
```

## Building

```bash
./mvnw clean install
```

## Testing

The project includes comprehensive tests using `RewriteTest` framework.

```bash
./mvnw test
```

## Reference

Based on the Spring PetClinic Caffeine cache implementation pattern:
- Uses JCache (JSR-107) API
- Configures Caffeine as the cache provider
- Enables cache statistics
- Uses `@Cacheable` annotations for method-level caching

## License

Apache License 2.0

## See Also

- [OpenRewrite Documentation](https://docs.openrewrite.org/)
- [Moderne Documentation](https://docs.moderne.io/)
- [Caffeine Cache](https://github.com/ben-manes/caffeine)
- [Spring Boot Caching](https://docs.spring.io/spring-boot/docs/current/reference/html/io.html#io.caching)
