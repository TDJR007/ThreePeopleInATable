# **📘 Contact App API - Notes**

## **🛠️ Prerequisites & Setup**

### **1. Development Tools Installation**
```
✅ Node.js & NPM (**via NVM**)
✅ PostgreSQL & pgAdmin
✅ IntelliJ IDEA (Java/Spring Boot)
```

### **2. Current Versions**
```bash
npm -v          # 11.6.2
node -v         # v24.11.1
nvm -v          # 0.40.3
```

### **3. Project Initialization**
- Visit **[start.spring.io](https://start.spring.io/)**
- Generate Spring Boot project with:
  - Java 17/21
  - Spring Boot 4.x
  - PostgreSQL Driver
  - Spring Data JPA
  - Spring Web

---

## **🧠 JPA vs .NET Entity Framework - Key Differences**

### **🏗️ .NET EF Core Approach**
**One DbContext to rule them all:**
```csharp
public class AppDbContext : DbContext {
    public DbSet<Contact> Contacts { get; set; }
    public DbSet<Project> Projects { get; set; }
    // Single context manages all entities
}
```
- **Centralized**: One context manages all tables
- **Unit of Work**: Tracks all changes
- **Repository Pattern**: Optional, often bypassed

### **🍃 Spring Boot JPA Approach**
**One Repository per Entity:**
```java
// No central DbContext class!
// Each entity gets its own repository:

public interface ContactRepository extends JpaRepository<Contact, String> {}
public interface UserRepository extends JpaRepository<User, Long> {}
public interface ProjectRepository extends JpaRepository<Project, UUID> {}
```
- **Modular**: Each entity has dedicated repository
- **Auto-wired**: Spring manages EntityManager automatically
- **DDD-friendly**: Clear domain boundaries

### **⚡ Philosophy Comparison**
| Aspect | .NET EF Core | Spring Boot JPA |
|--------|-------------|-----------------|
| **Data Context** | One DbContext class | No explicit DbContext |
| **Repository Pattern** | Optional | Mandatory (per entity) |
| **Configuration** | Centralized in DbContext | Distributed via annotations |
| **Transaction Mgmt** | Via DbContext | Via `@Transactional` |
| **Query Generation** | LINQ | Method naming conventions |

### **🧩 Spring Boot Internals**
Spring internally uses:
- **`EntityManagerFactory`** → Creates sessions
- **`EntityManager`** → Similar to DbContext (injected automatically)
- **`Hibernate Session`** → Actual ORM engine

**You rarely touch these directly!**

### **🚫 Anti-patterns to Avoid**
```java
// ❌ NEVER do this in Spring:
// One repository for multiple entities

// ✅ ALWAYS do this:
// One repository PER entity
```

---

## **🐘 PostgreSQL & pgAdmin Setup**

### **1. Docker Compose Configuration**
```yaml
version: '3.8'
services:
  postgres:
    image: postgres:16
    container_name: spring_postgres
    environment:
      POSTGRES_USER: appuser
      POSTGRES_PASSWORD: changeme123
      POSTGRES_DB: threepdb
    ports:
      - "5432:5432"
    volumes:
      - ./postgres-data:/var/lib/postgresql/data

  pgadmin:
    image: dpage/pgadmin4:latest
    container_name: spring_pgadmin
    environment:
      PGADMIN_DEFAULT_EMAIL: admin@local.com
      PGADMIN_DEFAULT_PASSWORD: admin
    ports:
      - "5050:80"
    depends_on:
      - postgres
```

### **2. Spring Boot Configuration**
```yaml
# application.yml
spring:
  datasource:
    url: jdbc:postgresql://localhost:5432/threepdb
    username: appuser
    password: changeme123
    hikari:
      maximum-pool-size: 50
  jpa:
    show-sql: true
    hibernate:
      ddl-auto: update
    properties:
      hibernate:
        dialect: org.hibernate.dialect.PostgreSQLDialect
  servlet:
    multipart:
      enabled: true
      max-file-size: 1000MB
      max-request-size: 1000MB
  mvc:
    throw-exception-if-no-handler-found: true
    async:
      request-timeout: 3600000
server:
  port: 8080
  error:
    path: /user/error
    whitelabel:
      enabled: false
```

### **3. Accessing pgAdmin**
```
URL: http://localhost:5050
Email: admin@local.com
Password: admin
```

### **4. Database Connection Setup**
1. Right-click **Servers** → **Register** → **Server**
2. **General Tab**: Name: `Spring PostgreSQL`
3. **Connection Tab**:
   ```
   Host: postgres (or localhost)
   Port: 5432
   Database: threepdb
   Username: appuser
   Password: changeme123
   ```

### **5. Essential SQL Queries**
```sql
-- List all tables
SELECT table_name 
FROM information_schema.tables 
WHERE table_schema = 'public';

-- View table data
SELECT * FROM contact;

-- Check table structure
SELECT column_name, data_type, is_nullable
FROM information_schema.columns 
WHERE table_name = 'contact';

-- Count rows
SELECT COUNT(*) FROM contact;

-- Insert test data
INSERT INTO contact (name, email, phone, created_at) 
VALUES ('Test User', 'test@example.com', '1234567890', NOW());
```

### **6. Quick Verification Script**
```sql
-- check-db.sql
SELECT '=== TABLES ===' as check;
SELECT table_name FROM information_schema.tables 
WHERE table_schema = 'public';

SELECT '=== CONTACT DATA ===' as check;
SELECT * FROM contact LIMIT 10;

SELECT '=== ROW COUNT ===' as check;
SELECT COUNT(*) as total_contacts FROM contact;

SELECT '=== COLUMNS ===' as check;
SELECT column_name, data_type, is_nullable 
FROM information_schema.columns 
WHERE table_name = 'contact' 
ORDER BY ordinal_position;
```

### **7. Terminal Access Alternative**
```bash
# Direct PostgreSQL access
docker exec -it spring_postgres psql -U appuser -d threepdb

# Inside psql:
\dt                    # List tables
SELECT * FROM contact; # View data
\q                     # Quit
```

---

## **📦 Postman Installation on Linux**

### **Method 1: Compiled Binary Installation (tar.gz)**
```bash
# 1. Extract downloaded archive
cd ~/Downloads
tar -xzf Postman-linux-x64-*.tar.gz

# 2. Move to system directory
sudo mv Postman /opt/

# 3. Create symbolic link
sudo ln -s /opt/Postman/Postman /usr/bin/postman

# 4. Create desktop entry
cat > ~/.local/share/applications/postman.desktop <<EOL
[Desktop Entry]
Encoding=UTF-8
Name=Postman
Exec=/opt/Postman/Postman
Icon=/opt/Postman/app/resources/app/assets/icon.png
Terminal=false
Type=Application
Categories=Development;
EOL

# 5. Make executable
chmod +x ~/.local/share/applications/postman.desktop
```

---

## **Spring Boot Layered Architecture**

### **Standard Project Structure**
```
src/main/java/com/example/myapplication/
├── Application.java              # Main Spring Boot class
├── config/                       # Configuration classes
│   ├── WebConfig.java
│   └── SecurityConfig.java
├── controller/                   # REST Controllers
│   └── ContactController.java
├── service/                      # Business logic layer
│   └── ContactService.java
├── repository/                   # Data access layer
│   └── ContactRepository.java
├── domain/                       # JPA Entities
│   └── Contact.java
├── dto/                          # Data Transfer Objects
│   ├── ContactRequest.java
│   └── ContactResponse.java
├── exception/                    # Custom exceptions
│   ├── ResourceNotFoundException.java
│   └── GlobalExceptionHandler.java
└── util/                         # Utility classes
    └── FileUploadUtil.java
```

### **Alternative Clean Architecture**
```
src/main/java/com/example/myapplication/
├── domain/                       # Core business logic
│   ├── model/                   # Entities, Value Objects
│   ├── repository/              # Repository interfaces
│   └── service/                 # Domain services
├── application/                  # Use cases, application services
├── infrastructure/               # Technical implementations
│   ├── persistence/             # JPA implementations
│   ├── web/                     # REST controllers
│   ├── messaging/               # Kafka/RabbitMQ
│   └── config/                  # Spring configuration
└── shared/                       # Cross-cutting concerns
    ├── kernel/                  # Common utilities
    └── exceptions/              # Custom exceptions
```

---

## **🚀 Key Workflow Notes**

### **1. Startup Sequence**
```bash
# 1. Start infrastructure first
docker-compose up -d

# 2. Wait for PostgreSQL to initialize
sleep 10

# 3. Start Spring Boot application
./mvnw spring-boot:run
# or
java -jar target/*.jar
```

---

## **📋 Best Practices Summary**

1. **One Repository per Entity** in Spring Boot
2. **Keep Infrastructure Config** at project root, not in `src/`
3. **Always .gitignore** database files and sensitive data
4. **Start Database First** before Spring Boot application
5. **Use pgAdmin** for database debugging
6. **Follow Layered Architecture** for maintainability
7. **Implement Proper Error Handling** with custom exceptions
8. **Add Logging** for debugging and monitoring

---

## **📚 Next Learning Steps**

1. **Add Validation** with `@Valid` annotations
2. **Implement Global Exception Handler**
3. **Add Unit Tests** with JUnit & Mockito
4. **Implement Authentication** with Spring Security
5. **Add API Documentation** with Swagger/OpenAPI
6. **Containerize Application** with Docker
7. **Implement Caching** with Redis
8. **Add Monitoring** with Actuator & Prometheus

---

