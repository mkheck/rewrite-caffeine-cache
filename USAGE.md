# Usage Guide - Caffeine Cache Migration Recipes

## Quick Start

### 1. Build the Recipe Project

```bash
cd /Users/mark/dev/claudeplay/rewrite-caffeine-cache
mvn clean install
```

This will:
- Compile all recipe classes
- Run all tests
- Install the recipe JAR to your local Maven repository (`~/.m2/repository`)

### 2. Apply Recipes to Your Project

#### Option A: Using Maven

Add the rewrite-maven-plugin to your Spring Boot project's `pom.xml`:

```xml
<build>
    <plugins>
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
    </plugins>
</build>
```

Then run:

```bash
# Dry run to see what would change
mvn rewrite:dryRun

# Apply the changes
mvn rewrite:run
```

#### Option B: Using Moderne CLI

```bash
# Install the recipe JAR
mod config recipes jar install /Users/mark/dev/claudeplay/rewrite-caffeine-cache/target/rewrite-caffeine-cache-0.1.0-SNAPSHOT.jar

# Run against one or more repositories
mod run com.yourorg.MigrateToCaffeineCache /path/to/your/repositories
```

## Individual Recipes

### Recipe 1: Add Dependencies Only

If you only want to add the Caffeine dependencies:

```bash
mvn rewrite:run -Drewrite.activeRecipes=com.yourorg.AddCaffeineCacheDependencies
```

### Recipe 2: Add @EnableCaching Only

To add the `@EnableCaching` annotation to your configuration:

```bash
mvn rewrite:run -Drewrite.activeRecipes=com.yourorg.AddEnableCachingAnnotation
```

### Recipe 3: Add Cache Configuration

To create a CacheConfiguration class:

```bash
mvn rewrite:run -Drewrite.activeRecipes=com.yourorg.AddCaffeineConfiguration
```

## Testing the Recipe

### Test Against Spring PetClinic (Read-Only Validation)

```bash
# Navigate to spring-petclinic
cd /Users/mark/dev/springrecipes26/spring-projects/spring-petclinic

# Dry run to validate (no changes will be made)
mvn rewrite:dryRun -Drewrite.activeRecipes=com.yourorg.MigrateToCaffeineCache

# Expected result: No changes (already has Caffeine configured)
```

### Test Against a Clean Spring Boot Project

Create a test Spring Boot project:

```bash
cd /tmp
curl https://start.spring.io/starter.zip \
  -d dependencies=web \
  -d type=maven-project \
  -d baseDir=demo \
  -o demo.zip
unzip demo.zip
cd demo
```

Add the rewrite plugin and run:

```bash
# Add the plugin configuration to pom.xml (see Option A above)
mvn rewrite:run -Drewrite.activeRecipes=com.yourorg.MigrateToCaffeineCache
```

Expected changes:
- ✅ Three new dependencies added (spring-boot-starter-cache, cache-api, caffeine)
- ✅ `@EnableCaching` annotation added to main application class

## Debugging in IntelliJ with Moderne Plugin

1. Open the recipe project in IntelliJ IDEA
2. Install the Moderne plugin
3. Open a recipe test file (e.g., `MigrateToCaffeineCacheTest.java`)
4. Set breakpoints in the recipe code
5. Run the test in debug mode
6. Step through the AST visitor logic

## Recipe Options

### AddCaffeineConfiguration with Custom Cache Names

You can customize the cache names created:

```xml
<plugin>
    <configuration>
        <activeRecipes>
            <recipe>com.yourorg.AddCaffeineConfiguration</recipe>
        </activeRecipes>
        <recipeConfig>
            <com.yourorg.AddCaffeineConfiguration>
                <cacheNames>users,products,orders</cacheNames>
            </com.yourorg.AddCaffeineConfiguration>
        </recipeConfig>
    </configuration>
</plugin>
```

## Common Issues

### Issue: "Recipe not found"

**Solution:** Make sure you've run `mvn install` in the recipe project first.

### Issue: Tests fail with compilation errors

**Solution:** Ensure you have the required dependencies in classpath. Check that Spring Boot version is 4.0.0-M3 or compatible.

### Issue: Recipe runs but makes no changes

**Reasons:**
1. The target project already has the configuration (idempotent behavior)
2. The precondition check failed (e.g., not a Spring Boot project)
3. Check that `UsesType` precondition can find `org.springframework.boot.SpringApplication`

**Debug:** Run with `-X` flag for verbose output:
```bash
mvn rewrite:run -X -Drewrite.activeRecipes=com.yourorg.MigrateToCaffeineCache
```

## What Gets Created/Modified

### Dependencies Added (pom.xml)
```xml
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
```

### Annotation Added
```java
@EnableCaching
@SpringBootApplication
public class YourApplication {
    // ...
}
```

### Configuration Class Template
Note: The AddCaffeineConfiguration recipe is designed to suggest creation of this class. Due to OpenRewrite limitations, creating entirely new source files requires additional setup. The recipe will identify where this should be added.

```java
@Configuration(proxyBeanMethods = false)
@EnableCaching
public class CacheConfiguration {
    @Bean
    public JCacheManagerCustomizer cacheConfigurationCustomizer() {
        return cm -> cm.createCache("default", cacheConfiguration());
    }

    private javax.cache.configuration.Configuration<Object, Object> cacheConfiguration() {
        return new MutableConfiguration<>().setStatisticsEnabled(true);
    }
}
```

## Next Steps After Migration

1. **Add @Cacheable annotations** to methods that should be cached:
   ```java
   @Cacheable("users")
   public User findById(Long id) {
       return userRepository.findById(id);
   }
   ```

2. **Configure cache properties** in `application.properties`:
   ```properties
   spring.cache.type=jcache
   ```

3. **Customize cache names** by modifying the `CacheConfiguration` class

4. **Monitor cache statistics** via Spring Boot Actuator endpoints

## Resources

- [Spring Boot Caching Documentation](https://docs.spring.io/spring-boot/docs/current/reference/html/io.html#io.caching)
- [Caffeine Cache](https://github.com/ben-manes/caffeine)
- [OpenRewrite Documentation](https://docs.openrewrite.org/)
- [Moderne CLI Documentation](https://docs.moderne.io/)
