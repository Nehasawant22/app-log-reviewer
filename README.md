# AI-Powered Log Reviewer Application

An AI-powered log analysis application built using **Java 17, Spring Boot, Spring AI, and Ollama**.

The application accepts Java application log files, identifies errors, groups repeated exceptions, and generates structured JSON containing severity, root causes, and suggested fixes.

Ollama runs locally, so no paid OpenAI API key is required.

## Features

- Upload `.log` and `.txt` files using Postman
- Extract exception types and stack traces
- Identify error timestamps and service names
- Extract Java source line numbers
- Group repeated exceptions
- Calculate error occurrence counts
- Analyze errors using Ollama
- Classify error severity
- Identify possible root causes
- Suggest debugging steps and fixes
- Return structured JSON responses

## Technology Stack

| Technology | Purpose |
|------------|---------|
| Java 17 | Backend development |
| Spring Boot | REST API development |
| Spring AI | AI integration |
| Ollama | Local AI inference |
| Llama 3.2 | Language model |
| Maven | Dependency management |
| Postman | API testing |

## Project Structure

```text
java-ai-demo/
├── src/
│   └── main/
│       ├── java/com/java/ai/
│       │   ├── JavaAiDemoApplication.java
│       │   └── logs/
│       │       ├── LogReviewController.java
│       │       ├── LogReviewService.java
│       │       ├── LogParserService.java
│       │       ├── ParsedLogError.java
│       │       ├── LogError.java
│       │       └── LogReviewResponse.java
│       └── resources/
│           └── application.properties
├── pom.xml
└── README.md
```

## Prerequisites

Install the following:

1. Java 17
2. Maven
3. Spring Tool Suite or IntelliJ IDEA
4. Ollama
5. Postman

## Ollama Setup

### Step 1: Install Ollama

Download Ollama:

https://ollama.com/download

### Step 2: Download the Model

```bash
ollama pull llama3.2
```

### Step 3: Verify the Model

```bash
ollama run llama3.2
```

Ollama runs locally at:

http://localhost:11434

## Maven Dependencies

Add the following dependencies to `pom.xml`:

```xml
<dependency>
    <groupId>org.springframework.boot</groupId>
    <artifactId>spring-boot-starter-web</artifactId>
</dependency>

<dependency>
    <groupId>org.springframework.ai</groupId>
    <artifactId>spring-ai-starter-model-ollama</artifactId>
</dependency>
```

Use a compatible Spring AI BOM for dependency version management.

## Application Configuration

Add the following properties to `application.properties`:

```properties
spring.application.name=java-ai-demo

server.port=8080

spring.ai.model.chat=ollama

spring.ai.ollama.base-url=http://localhost:11434

spring.ai.ollama.chat.options.model=llama3.2

spring.ai.ollama.chat.options.temperature=0.1

spring.servlet.multipart.max-file-size=2MB

spring.servlet.multipart.max-request-size=2MB
```

## Application Workflow

1. User uploads a log file using Postman.
2. Spring Boot receives the file.
3. LogParserService extracts error information.
4. Repeated exceptions are grouped.
5. Occurrence counts are calculated.
6. LogReviewService sends unique errors to Ollama.
7. Ollama analyzes root causes and severity.
8. Spring Boot returns structured JSON.

## Main Components

### LogReviewController

Handles HTTP requests and file uploads.

Responsibilities:

- Accept multipart file uploads
- Validate uploaded files
- Read log contents
- Call LogReviewService
- Return structured JSON

Endpoint:

```http
POST /api/logs/upload
```

### LogParserService

Responsible for parsing application logs.

Extracts:

- Timestamp
- Service name
- Exception type
- Source line number
- Error details

Main methods:

```java
parseLogs(String logs)

groupRepeatedErrors(List<ParsedLogError> errors)
```

### LogReviewService

Responsible for AI-based log analysis.

Main methods:

```java
analyzeLogs(String logs)

analyzeSingleError(ParsedLogError parsed)
```

The service uses Spring AI ChatClient:

```java
LogError response = chatClient.prompt()
        .system(systemPrompt)
        .user(parsed.logDetails())
        .call()
        .entity(LogError.class);
```

The `entity()` method converts the AI response into a Java object.

## Error Grouping

Repeated errors are grouped using:

- Service name
- Exception type
- Source line number

Example:

```java
String key = error.serviceName() + "|" +
        error.errorType() + "|" +
        error.lineNumber();
```

If the same exception occurs five times, the response contains:

```json
{
  "errorType": "java.lang.NullPointerException",
  "occurrenceCount": 5
}
```

Grouping reduces unnecessary Ollama calls.

## Error Severity Classification

| Severity | Description |
|----------|-------------|
| LOW | Minor issue with limited impact |
| MEDIUM | Recoverable error affecting some operations |
| HIGH | Significant functionality affected |
| CRITICAL | Application outage, data loss, or widespread failure |

Severity is estimated based on available log evidence.

## Root Cause Confidence

| Confidence | Description |
|------------|-------------|
| CONFIRMED | Directly supported by logs |
| LIKELY | Strong supporting evidence |
| UNCERTAIN | Insufficient evidence |

## Running the Application

### Step 1: Start Ollama

Ensure Ollama is running locally.

### Step 2: Start Spring Boot

Run `JavaAiDemoApplication.java` from STS.

Alternatively:

```bash
mvn spring-boot:run
```

### Step 3: Open Postman

Method:

```http
POST
```

URL:

```text
http://localhost:8080/api/logs/upload
```

Select:

**Body → form-data**

| Key | Type | Value |
|-----|------|-------|
| file | File | application.log |

Click **Send**.

## Sample Log File

Create `application.log`:

```text
2026-12-12 10:30:15 ERROR PaymentService - Payment failed
java.lang.NullPointerException: User is null
at com.payment.PaymentService.processPayment(PaymentService.java:45)

2026-12-12 10:31:15 ERROR PaymentService - Payment failed
java.lang.NullPointerException: User is null
at com.payment.PaymentService.processPayment(PaymentService.java:45)

2026-12-12 10:32:15 ERROR DatabaseService - Connection failed
java.sql.SQLTransientConnectionException: Connection timeout
at com.payment.DatabaseService.connect(DatabaseService.java:78)
```

## Sample JSON Response

The following is an illustrative response. Actual AI-generated analysis may vary.

```json
{
  "totalErrors": 2,
  "errors": [
    {
      "timestamp": "2026-12-12 10:30:15",
      "serviceName": "PaymentService",
      "errorType": "java.lang.NullPointerException",
      "lineNumber": 45,
      "occurrenceCount": 2,
      "severity": "MEDIUM",
      "confidence": "LIKELY",
      "rootCause": "The User reference was null when accessed during payment processing.",
      "possibleReasons": [
        "User object was not initialized",
        "Database lookup returned null",
        "Missing null validation"
      ],
      "suggestedFix": "Validate the User object before accessing its methods."
    },
    {
      "timestamp": "2026-12-12 10:32:15",
      "serviceName": "DatabaseService",
      "errorType": "java.sql.SQLTransientConnectionException",
      "lineNumber": 78,
      "occurrenceCount": 1,
      "severity": "MEDIUM",
      "confidence": "UNCERTAIN",
      "rootCause": "A database connection timed out. The underlying reason is not established.",
      "possibleReasons": [
        "Connection pool exhaustion",
        "Slow database queries",
        "Database connectivity issues"
      ],
      "suggestedFix": "Check database connectivity and HikariCP connection pool metrics."
    }
  ]
}
```

## Response Fields

| Field | Description |
|-------|-------------|
| totalErrors | Number of unique grouped errors |
| timestamp | First occurrence timestamp |
| serviceName | Service or logger name |
| errorType | Exception type |
| lineNumber | Java source line number |
| occurrenceCount | Number of matching errors |
| severity | Estimated error severity |
| confidence | Root-cause evidence classification |
| rootCause | AI-generated root-cause explanation |
| possibleReasons | Potential causes |
| suggestedFix | Recommended solution |

## Troubleshooting

| Issue | Solution |
|-------|----------|
| Ollama connection refused | Start Ollama |
| Model not found | Run `ollama pull llama3.2` |
| OpenAI credential error | Remove OpenAI dependencies |
| Empty errors list | Verify supported log format |
| Invalid AI JSON | Reduce input size or add response validation |
| Slow response | Use a smaller Ollama model |
| File upload failure | Verify Postman form-data configuration |
| HTTP 413 | Reduce uploaded file size |

## Known Limitations

- The parser supports a limited set of log formats.
- Large log files may exceed the model context window.
- AI-generated root causes may require verification.
- Severity classification depends on available evidence.
- Errors with the same grouping key may be combined incorrectly.
- The current implementation analyzes each unique error separately.
- Invalid AI-generated JSON may cause conversion errors.

## Future Enhancements

### Phase 1: Basic Log Analysis

- File upload
- Error parsing
- Exception grouping
- Occurrence counting
- Severity classification
- Root-cause analysis

### Phase 2: Advanced Log Analysis

- Support multiple log formats
- Track first and last error timestamps
- Improve exception grouping
- Process large files in chunks
- Redact sensitive information
- Validate AI-generated JSON
- Improve exception handling

### Phase 3: Microservices Log Analysis

- Elasticsearch integration
- Correlation ID tracking
- Distributed tracing
- Cross-service error analysis
- Historical error comparison
- AI-generated troubleshooting recommendations

### Phase 4: Monitoring Dashboard

- Error trends
- Severity distribution
- Most frequently failing services
- Error occurrence statistics
- AI-generated recommendations

## Security Considerations

- Validate uploaded file types and sizes.
- Remove passwords, API keys, tokens, and personal information from logs.
- Avoid exposing the Ollama server publicly.
- Verify AI-generated recommendations before applying fixes.
- Follow organizational data-handling policies.

## Benefits

This project demonstrates:

- Java 17
- Spring Boot REST APIs
- Spring AI integration
- Local AI inference
- Prompt engineering
- Java log parsing
- Exception grouping
- Structured JSON generation
- AI-assisted debugging

## License

This project is intended for learning and experimentation.

Review the selected AI model's license before commercial use.

---

**Project:** AI-Powered Log Reviewer  
**Backend:** Java 17 + Spring Boot  
**AI Framework:** Spring AI  
**Model:** Llama 3.2  
**Inference Engine:** Ollama  
**API Testing:** Postman  
**Cost:** Free local inference
