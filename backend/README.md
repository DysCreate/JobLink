# Job Platform Backend

## Running the Application

### Using Maven
```bash
mvn clean install
mvn exec:java -Dexec.mainClass="com.jobplatform.App"
```

### Using Java directly
```bash
mvn clean package
java -cp target/classes:target/dependency/* com.jobplatform.App
```

## API Endpoints

All endpoints are prefixed with `/api`

### Public Endpoints
- `GET /api/health` - Health check
- `POST /api/auth/register` - Register new user
- `POST /api/auth/login` - Login user
- `GET /api/jobs` - Get all jobs
- `GET /api/jobs/{id}` - Get job by ID

### Protected Endpoints (Require JWT token)
- `POST /api/jobs` - Create job (Employer only)
- `PUT /api/jobs/{id}/assign` - Apply for job (Employee only)
- `GET /api/users/{id}/jobs` - Get user's jobs

## Configuration

Update `src/main/resources/hibernate.cfg.xml` with your MySQL credentials:
```xml
<property name="hibernate.connection.username">your_username</property>
<property name="hibernate.connection.password">your_password</property>
```

## Database

The application will automatically create tables using Hibernate's `hbm2ddl.auto=update` setting.

For manual setup, run the SQL script in `src/main/resources/schema.sql`
