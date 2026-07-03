# Search System - 实施计划

For agentic workers: Use superpowers:subagent-driven-development to execute this plan task-by-task.

Goal: Build a Spring Boot 3 + Vue 3 full-stack admin framework MVP with authentication, RBAC, and base layout.

Architecture: Frontend-backend separation. Backend: multi-module Maven project. Frontend: Vue 3 + Element Plus.

Tech Stack: Spring Boot 3.2.x / Java 17 / MyBatis-Plus 3.5.x / JWT / MySQL 8 / Vue 3.4 / Element Plus 2.6 / Vite 5

---

### Task 1: Backend multi-module project structure

Files:
- Create: backend/pom.xml - Parent POM
- Create: backend/search-common/pom.xml - Common module
- Create: backend/search-api/pom.xml - API module
- Create: backend/search-app/pom.xml - App module
- Create: backend/search-app/src/main/resources/application.yml
- Create: backend/search-app/src/main/resources/application-dev.yml
- Create: backend/search-app/src/main/java/com/search/SearchApplication.java

Interfaces:
- Produces: Maven parent POM + 3 child module POMs
- Produces: Spring Boot launcher class

- [ ] Step 1: Create parent POM

backend/pom.xml:
```xml
<?xml version="1.0" encoding="UTF-8"?>
<project xmlns="http://maven.apache.org/POM/4.0.0"
         xmlns:xsi="http://www.w3.org/2001/XMLSchema-instance"
         xsi:schemaLocation="http://maven.apache.org/POM/4.0.0 http://maven.apache.org/xsd/maven-4.0.0.xsd">
    <modelVersion>4.0.0</modelVersion>
    <parent>
        <groupId>org.springframework.boot</groupId>
        <artifactId>spring-boot-dependencies</artifactId>
        <version>3.2.5</version>
        <relativePath/>
    </parent>
    <groupId>com.search</groupId>
    <artifactId>search-system</artifactId>
    <version>1.0.0</version>
    <packaging>pom</packaging>
    <name>Search System</name>
    <modules>
        <module>search-common</module>
        <module>search-app</module>
        <module>search-api</module>
    </modules>
    <properties>
        <java.version>17</java.version>
        <mybatis-plus.version>3.5.6</mybatis-plus.version>
        <jjwt.version>0.12.5</jjwt.version>
        <hutool.version>5.8.28</hutool.version>
        <knife4j.version>4.5.0</knife4j.version>
        <lombok.version>1.18.32</lombok.version>
    </properties>
    <dependencyManagement>
        <dependencies>
            <dependency><groupId>com.search</groupId><artifactId>search-common</artifactId><version>${project.version}</version></dependency>
            <dependency><groupId>com.search</groupId><artifactId>search-api</artifactId><version>${project.version}</version></dependency>
        </dependencies>
    </dependencyManagement>
    <build>
        <plugins>
            <plugin><groupId>org.apache.maven.plugins</groupId><artifactId>maven-compiler-plugin</artifactId><version>3.12.1</version>
                <configuration><source>${java.version}</source><target>${java.version}</target>
                    <annotationProcessorPaths>
                        <path><groupId>org.projectlombok</groupId><artifactId>lombok</artifactId><version>${lombok.version}</version></path>
                    </annotationProcessorPaths>
                </configuration>
            </plugin>
        </plugins>
    </build>
</project>
```

- [ ] Step 2: Create search-common POM

backend/search-common/pom.xml:
```xml
<?xml version="1.0" encoding="UTF-8"?>
<project xmlns="http://maven.apache.org/POM/4.0.0"
         xmlns:xsi="http://www.w3.org/2001/XMLSchema-instance"
         xsi:schemaLocation="http://maven.apache.org/POM/4.0.0 http://maven.apache.org/xsd/maven-4.0.0.xsd">
    <modelVersion>4.0.0</modelVersion>
    <parent><groupId>com.search</groupId><artifactId>search-system</artifactId><version>1.0.0</version></parent>
    <artifactId>search-common</artifactId>
    <name>search-common</name>
    <dependencies>
        <dependency><groupId>org.springframework.boot</groupId><artifactId>spring-boot-starter-web</artifactId></dependency>
        <dependency><groupId>org.springframework.boot</groupId><artifactId>spring-boot-starter-security</artifactId></dependency>
        <dependency><groupId>org.springframework.boot</groupId><artifactId>spring-boot-starter-validation</artifactId></dependency>
        <dependency><groupId>org.springframework.boot</groupId><artifactId>spring-boot-starter-data-redis</artifactId></dependency>
        <dependency><groupId>com.baomidou</groupId><artifactId>mybatis-plus-spring-boot3-starter</artifactId><version>${mybatis-plus.version}</version></dependency>
        <dependency><groupId>com.mysql</groupId><artifactId>mysql-connector-j</artifactId><scope>runtime</scope></dependency>
        <dependency><groupId>io.jsonwebtoken</groupId><artifactId>jjwt-api</artifactId><version>${jjwt.version}</version></dependency>
        <dependency><groupId>io.jsonwebtoken</groupId><artifactId>jjwt-impl</artifactId><version>${jjwt.version}</version><scope>runtime</scope></dependency>
        <dependency><groupId>io.jsonwebtoken</groupId><artifactId>jjwt-jackson</artifactId><version>${jjwt.version}</version><scope>runtime</scope></dependency>
        <dependency><groupId>cn.hutool</groupId><artifactId>hutool-all</artifactId><version>${hutool.version}</version></dependency>
        <dependency><groupId>com.github.xiaoymin</groupId><artifactId>knife4j-openapi3-jakarta-spring-boot-starter</artifactId><version>${knife4j.version}</version></dependency>
        <dependency><groupId>org.projectlombok</groupId><artifactId>lombok</artifactId><version>${lombok.version}</version><scope>provided</scope></dependency>
    </dependencies>
</project>
```

- [ ] Step 3: Create search-api and search-app POMs

search-api pom.xml:
```xml
<?xml version="1.0" encoding="UTF-8"?>
<project xmlns="http://maven.apache.org/POM/4.0.0"
         xmlns:xsi="http://www.w3.org/2001/XMLSchema-instance"
         xsi:schemaLocation="http://maven.apache.org/POM/4.0.0 http://maven.apache.org/xsd/maven-4.0.0.xsd">
    <modelVersion>4.0.0</modelVersion>
    <parent><groupId>com.search</groupId><artifactId>search-system</artifactId><version>1.0.0</version></parent>
    <artifactId>search-api</artifactId>
    <dependencies><dependency><groupId>com.search</groupId><artifactId>search-common</artifactId></dependency></dependencies>
</project>
```

search-app pom.xml:
```xml
<?xml version="1.0" encoding="UTF-8"?>
<project xmlns="http://maven.apache.org/POM/4.0.0"
         xmlns:xsi="http://www.w3.org/2001/XMLSchema-instance"
         xsi:schemaLocation="http://maven.apache.org/POM/4.0.0 http://maven.apache.org/xsd/maven-4.0.0.xsd">
    <modelVersion>4.0.0</modelVersion>
    <parent><groupId>com.search</groupId><artifactId>search-system</artifactId><version>1.0.0</version></parent>
    <artifactId>search-app</artifactId>
    <dependencies><dependency><groupId>com.search</groupId><artifactId>search-api</artifactId></dependency></dependencies>
    <build>
        <plugins>
            <plugin><groupId>org.springframework.boot</groupId><artifactId>spring-boot-maven-plugin</artifactId>
                <configuration><excludes><exclude><groupId>org.projectlombok</groupId><artifactId>lombok</artifactId></exclude></excludes></configuration>
            </plugin>
        </plugins>
    </build>
</project>
```

- [ ] Step 4: Create application.yml

backend/search-app/src/main/resources/application.yml:
```yaml
server:
  port: 8080
spring:
  profiles:
    active: dev
```

- [ ] Step 5: Create application-dev.yml

backend/search-app/src/main/resources/application-dev.yml:
```yaml
spring:
  datasource:
    driver-class-name: com.mysql.cj.jdbc.Driver
    url: jdbc:mysql://localhost:3306/search_system?useUnicode=true&characterEncoding=utf-8&useSSL=false&serverTimezone=Asia/Shanghai&allowPublicKeyRetrieval=true
    username: root
    password: root
  redis:
    host: localhost
    port: 6379
    database: 0
    timeout: 5000ms
mybatis-plus:
  configuration:
    map-underscore-to-camel-case: true
    log-impl: org.apache.ibatis.logging.stdout.StdOutImpl
  global-config:
    db-config:
      id-type: ASSIGN_ID
      logic-delete-field: delFlag
      logic-delete-value: 1
      logic-not-delete-value: 0
    banner: false
jwt:
  secret: SearchSystemJWTSecretKey2026SearchSystemJWTSecretKey
  expiration: 7200000
  refresh-expiration: 604800000
file:
  path: ./uploads/
knife4j:
  enable: true
  setting:
    language: zh_cn
```

- [ ] Step 6: Create SearchApplication.java

backend/search-app/src/main/java/com/search/SearchApplication.java:
```java
package com.search;
import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
@SpringBootApplication
public class SearchApplication {
    public static void main(String[] args) {
        SpringApplication.run(SearchApplication.class, args);
    }
}
```

- [ ] Step 7: Verify structure

Verify:
```
backend/
  pom.xml
  search-common/pom.xml
  search-api/pom.xml
  search-app/pom.xml
  search-app/src/main/resources/application.yml
  search-app/src/main/resources/application-dev.yml
  search-app/src/main/java/com/search/SearchApplication.java
```

- [ ] Step 8: Commit

```bash
git add backend/
git commit -m "chore: init backend multi-module project structure"
```