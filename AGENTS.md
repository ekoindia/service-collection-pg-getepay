# Copilot Instructions for Getepay Service

## Project Context
This is a Spring Boot payment gateway webservice that handles payment processing, refunds, and transaction management. The service provides REST APIs and includes background schedulers for retry mechanisms.

## Codebase Overview
- **Language**: Java 8
- **Framework**: Spring Boot 2.7.18
- **Build Tool**: Maven
- **Database**: JPA/Hibernate with Flyway migrations
- **Scheduler**: Quartz
- **Security**: AES/CBC/PKCS5 encryption

## Package Structure
```
in.getepay/
├── Application.java              # Main Spring Boot application
├── config/                       # Configuration classes
│   ├── AsyncConfig.java         # Async processing configuration
│   ├── QuartzConfig.java        # Quartz scheduler configuration
│   └── ConfigService.java       # Application configuration service
├── controller/                   # REST controllers
│   ├── PayController.java       # Payment endpoints
│   ├── RefundController.java    # Refund endpoints
│   ├── RequeryController.java   # Transaction query endpoints
│   ├── CallbackController.java  # Payment gateway callbacks
│   └── HealthController.java    # Health monitoring
├── service/                      # Business logic services
├── repository/                   # JPA repositories
├── model/                        # Entity classes
├── dto/                         # Data transfer objects
├── scheduler/                   # Background job schedulers
└── util/                        # Utility classes
```

## Key Technologies & Dependencies
- **Spring Boot Starter Web**: REST API framework
- **Spring Boot Starter Data JPA**: Database operations
- **Spring Boot Starter Quartz**: Job scheduling
- **Lombok**: Code generation for boilerplate
- **Flyway**: Database migrations
- **JSON**: JSON processing

## Development Guidelines

### Code Style
- Follow standard Java naming conventions
- Use Lombok annotations for reducing boilerplate (@Data, @NoArgsConstructor, etc.)
- Keep methods focused and single-responsibility
- Use meaningful variable and method names

### Architecture Patterns
- **Controller-Service-Repository**: Standard Spring Boot layered architecture
- **DTO Pattern**: Use DTOs for API request/response objects
- **Configuration Pattern**: Centralized configuration management
- **Scheduler Pattern**: Background job processing with Quartz

### Database Guidelines
- All database changes must use Flyway migrations
- Entity classes should be in the `model` package
- Use JPA repositories for data access
- Follow naming conventions for tables and columns

### API Guidelines
- RESTful endpoints with appropriate HTTP methods
- Consistent response structure across all endpoints
- Proper error handling and status codes
- Request/response encryption for sensitive data
- Input validation on all endpoints

### Security Considerations
- AES encryption for sensitive request/response data
- Secure configuration management
- Input validation and sanitization
- Audit logging for all transactions

### Scheduler Guidelines
- Use feature flags for enabling/disabling schedulers
- Implement proper error handling in job classes
- Use appropriate scheduling intervals
- Add logging for scheduler execution

### Testing Approach
- Unit tests for service layer logic
- Integration tests for API endpoints
- Mock external dependencies
- Test both success and failure scenarios

## Key Business Logic

### Payment Flow
1. Request validation and decryption
2. Payment entity creation
3. External gateway integration
4. Response encryption and return
5. Background retry handling

### Refund Flow
1. Validation against original payment
2. External refund processing
3. Status updates and notifications

### Callback Processing
1. Gateway callback validation
2. Payment status updates
3. Webhook notifications to merchants

## Configuration Management
- Application settings in `application.yml`
- Feature flags stored in database (`master_configurations`)
- Environment-specific configurations
- Secure handling of sensitive configuration data

## Common Patterns to Follow

### Exception Handling
```java
try {
    // Business logic
} catch (SpecificException e) {
    log.error("Specific error occurred", e);
    // Handle specific error
} catch (Exception e) {
    log.error("Unexpected error", e);
    // Handle general error
}
```

### Service Method Structure
```java
@Service
public class SampleService {
    
    @Autowired
    private SampleRepository repository;
    
    public ResponseDto processRequest(RequestDto request) {
        // 1. Validation
        // 2. Business logic
        // 3. Data persistence
        // 4. Response construction
    }
}
```

### Controller Structure
```java
@RestController
@RequestMapping("/api/endpoint")
public class SampleController {
    
    @Autowired
    private SampleService service;
    
    @PostMapping
    public ResponseEntity<ApiResponse> handleRequest(@RequestBody RequestDto request) {
        // 1. Input validation
        // 2. Service call
        // 3. Response formatting
    }
}
```

## When Making Changes

### Adding New Endpoints
1. Create/update DTO classes in `dto` package
2. Add controller method with proper mapping
3. Implement service layer logic
4. Add repository methods if needed
5. Update API documentation

### Database Changes
1. Create new Flyway migration file
2. Update entity classes if needed
3. Modify repositories for new queries
4. Test migration thoroughly

### Adding New Schedulers
1. Create job class extending QuartzJobBean
2. Add configuration in QuartzConfig
3. Implement feature flag check
4. Add proper logging and error handling

### Configuration Changes
1. Update application.yml
2. Modify ConfigService if needed
3. Ensure environment-specific values
4. Document configuration options

## Troubleshooting Common Issues

### Database Connection Issues
- Check application.yml database configuration
- Verify Flyway migrations have run
- Check database connectivity

### Scheduler Not Running
- Verify feature flags in master_configurations table
- Check QuartzConfig for proper job scheduling
- Review application logs for scheduler errors

### Encryption/Decryption Issues
- Verify AES key configuration
- Check hex encoding/decoding
- Validate request format

### API Integration Issues
- Verify endpoint mappings
- Check request/response DTOs
- Validate JSON structure

## Best Practices
- Always log important operations with appropriate levels
- Handle all exceptions gracefully
- Use transactions for database operations
- Implement proper validation for all inputs
- Follow the existing code patterns and conventions
- Add comments for complex business logic
- Keep methods small and focused
- Use dependency injection properly

## Files to Reference
- `README.md`: Basic project information and setup
- `application.yml`: Configuration reference
- `pom.xml`: Dependencies and build configuration
- Controller classes: API endpoint patterns
- Service classes: Business logic patterns
- Repository classes: Data access patterns
