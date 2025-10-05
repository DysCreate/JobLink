# Deployment Guide

This guide covers deploying the Job Platform application to production.

## Pre-Deployment Checklist

### Security
- [ ] Change JWT secret in `JWTUtil.java`
- [ ] Use environment variables for sensitive data
- [ ] Enable HTTPS/SSL
- [ ] Implement rate limiting
- [ ] Add input validation and sanitization
- [ ] Enable SQL injection protection
- [ ] Add CSRF protection
- [ ] Implement refresh tokens
- [ ] Set secure password policies

### Configuration
- [ ] Update database credentials
- [ ] Set production database URL
- [ ] Configure CORS for specific domains only
- [ ] Set proper logging levels
- [ ] Configure connection pooling
- [ ] Set up database backups
- [ ] Configure session timeout

### Code Quality
- [ ] Remove debug code and console.logs
- [ ] Add error handling
- [ ] Write tests
- [ ] Code review
- [ ] Performance testing
- [ ] Security audit

## Backend Deployment

### Option 1: Deploy as JAR

1. **Build the application**:
```bash
cd backend
mvn clean package
```

2. **Run the JAR**:
```bash
java -jar target/job-platform-backend-1.0-SNAPSHOT.jar
```

3. **Use a process manager** (e.g., systemd):

Create `/etc/systemd/system/job-platform.service`:
```ini
[Unit]
Description=Job Platform Backend
After=network.target

[Service]
Type=simple
User=www-data
WorkingDirectory=/opt/job-platform
ExecStart=/usr/bin/java -jar /opt/job-platform/backend.jar
Restart=always

[Install]
WantedBy=multi-user.target
```

Enable and start:
```bash
sudo systemctl enable job-platform
sudo systemctl start job-platform
```

### Option 2: Deploy with Docker

1. **Create `Dockerfile` in backend directory**:
```dockerfile
FROM maven:3.8-openjdk-17 AS build
WORKDIR /app
COPY pom.xml .
COPY src ./src
RUN mvn clean package -DskipTests

FROM openjdk:17-jdk-slim
WORKDIR /app
COPY --from=build /app/target/*.jar app.jar
EXPOSE 7070
ENTRYPOINT ["java", "-jar", "app.jar"]
```

2. **Build and run**:
```bash
docker build -t job-platform-backend .
docker run -d -p 7070:7070 --name job-backend job-platform-backend
```

### Option 3: Deploy to Cloud Platform

#### AWS Elastic Beanstalk
1. Install EB CLI
2. Initialize: `eb init`
3. Create environment: `eb create job-platform-prod`
4. Deploy: `eb deploy`

#### Heroku
1. Create `Procfile`:
```
web: java -jar target/job-platform-backend-1.0-SNAPSHOT.jar
```
2. Deploy:
```bash
heroku create job-platform-backend
git push heroku main
```

## Frontend Deployment

### Option 1: Deploy to Netlify

1. **Build the application**:
```bash
cd frontend
npm run build
```

2. **Deploy to Netlify**:
```bash
npm install -g netlify-cli
netlify deploy --prod --dir=build
```

3. **Configure environment**:
Create `frontend/.env.production`:
```
REACT_APP_API_URL=https://your-backend-domain.com/api
```

### Option 2: Deploy to Vercel

1. **Install Vercel CLI**:
```bash
npm install -g vercel
```

2. **Deploy**:
```bash
cd frontend
vercel --prod
```

### Option 3: Deploy to AWS S3 + CloudFront

1. **Build**:
```bash
npm run build
```

2. **Upload to S3**:
```bash
aws s3 sync build/ s3://your-bucket-name
```

3. **Configure CloudFront** for HTTPS and caching

### Option 4: Deploy with Docker + Nginx

1. **Create `Dockerfile` in frontend directory**:
```dockerfile
FROM node:16-alpine AS build
WORKDIR /app
COPY package*.json ./
RUN npm install
COPY . .
RUN npm run build

FROM nginx:alpine
COPY --from=build /app/build /usr/share/nginx/html
COPY nginx.conf /etc/nginx/conf.d/default.conf
EXPOSE 80
CMD ["nginx", "-g", "daemon off;"]
```

2. **Create `nginx.conf`**:
```nginx
server {
    listen 80;
    server_name localhost;
    root /usr/share/nginx/html;
    index index.html;

    location / {
        try_files $uri $uri/ /index.html;
    }

    location /api {
        proxy_pass http://backend:7070;
        proxy_http_version 1.1;
        proxy_set_header Upgrade $http_upgrade;
        proxy_set_header Connection 'upgrade';
        proxy_set_header Host $host;
        proxy_cache_bypass $http_upgrade;
    }
}
```

## Database Deployment

### MySQL in Production

1. **Use managed database service**:
   - AWS RDS
   - Google Cloud SQL
   - Azure Database for MySQL
   - DigitalOcean Managed Databases

2. **Configure connection pooling** in `hibernate.cfg.xml`:
```xml
<property name="hibernate.connection.pool_size">20</property>
<property name="hibernate.c3p0.min_size">5</property>
<property name="hibernate.c3p0.max_size">20</property>
<property name="hibernate.c3p0.timeout">300</property>
```

3. **Set up backups**:
   - Automated daily backups
   - Point-in-time recovery
   - Backup retention policy

4. **Enable monitoring**:
   - Query performance
   - Connection pool metrics
   - Storage usage

## Environment Variables

### Backend
Create `.env` or use system environment variables:
```bash
DB_URL=jdbc:mysql://your-db-host:3306/job_platform_db
DB_USERNAME=your_username
DB_PASSWORD=your_password
JWT_SECRET=your-super-secret-key-change-this
SERVER_PORT=7070
```

Update code to read from environment:
```java
String dbUrl = System.getenv("DB_URL");
String jwtSecret = System.getenv("JWT_SECRET");
```

### Frontend
Create `.env.production`:
```
REACT_APP_API_URL=https://api.yourapp.com/api
```

Update `api.js`:
```javascript
const API_BASE_URL = process.env.REACT_APP_API_URL || 'http://localhost:7070/api';
```

## SSL/HTTPS Configuration

### Using Let's Encrypt (Free SSL)

1. **Install Certbot**:
```bash
sudo apt-get install certbot
```

2. **Generate certificate**:
```bash
sudo certbot certonly --standalone -d yourdomain.com
```

3. **Configure reverse proxy** (Nginx):
```nginx
server {
    listen 443 ssl;
    server_name yourdomain.com;

    ssl_certificate /etc/letsencrypt/live/yourdomain.com/fullchain.pem;
    ssl_certificate_key /etc/letsencrypt/live/yourdomain.com/privkey.pem;

    location / {
        proxy_pass http://localhost:7070;
    }
}

server {
    listen 80;
    server_name yourdomain.com;
    return 301 https://$server_name$request_uri;
}
```

## Monitoring and Logging

### Application Monitoring
- Set up application monitoring (e.g., New Relic, Datadog)
- Configure error tracking (e.g., Sentry)
- Set up uptime monitoring (e.g., UptimeRobot)

### Logging
Configure proper logging in production:
```xml
<!-- logback.xml -->
<configuration>
    <appender name="FILE" class="ch.qos.logback.core.FileAppender">
        <file>/var/log/job-platform/app.log</file>
        <encoder>
            <pattern>%d{HH:mm:ss.SSS} [%thread] %-5level %logger{36} - %msg%n</pattern>
        </encoder>
    </appender>
    <root level="info">
        <appender-ref ref="FILE" />
    </root>
</configuration>
```

## Performance Optimization

### Backend
1. Enable database query caching
2. Implement connection pooling
3. Add indexes on frequently queried columns
4. Enable GZIP compression
5. Implement pagination for large datasets

### Frontend
1. Enable code splitting
2. Lazy load routes
3. Optimize images
4. Use CDN for static assets
5. Enable browser caching

## Scaling

### Horizontal Scaling
1. Deploy multiple backend instances
2. Use load balancer (e.g., AWS ELB, Nginx)
3. Implement session management (Redis)
4. Use database read replicas

### Vertical Scaling
1. Increase server resources (CPU, RAM)
2. Optimize database performance
3. Enable caching (Redis, Memcached)

## Backup and Recovery

### Database Backups
```bash
# Daily backup script
mysqldump -u username -p job_platform_db > backup_$(date +%Y%m%d).sql

# Restore
mysql -u username -p job_platform_db < backup_20251005.sql
```

### Application Backups
- Code: Use version control (Git)
- Configuration: Backup environment variables
- Files: Regular backups of uploads/static files

## Rollback Plan

1. Keep previous version deployment ready
2. Database migration rollback scripts
3. Quick switch capability (blue-green deployment)
4. Monitor for issues after deployment

## Post-Deployment

### Testing
- [ ] Test all API endpoints
- [ ] Verify frontend functionality
- [ ] Check database connections
- [ ] Test user registration and login
- [ ] Verify job posting and application
- [ ] Check error handling
- [ ] Test on different browsers/devices

### Monitoring
- [ ] Check application logs
- [ ] Monitor server resources
- [ ] Watch for errors
- [ ] Check response times
- [ ] Monitor database performance

### Documentation
- [ ] Update API documentation
- [ ] Document deployment process
- [ ] Create runbook for common issues
- [ ] Update architecture diagrams

## Production Maintenance

### Regular Tasks
- Monitor logs daily
- Review security updates weekly
- Database optimization monthly
- Backup verification weekly
- Performance review monthly
- Security audit quarterly

### Updates
1. Test in staging environment first
2. Schedule maintenance window
3. Backup before update
4. Deploy and test
5. Monitor for issues
6. Rollback if needed

## Support and Troubleshooting

### Common Issues

1. **Application not starting**
   - Check logs
   - Verify database connection
   - Check port availability

2. **High response times**
   - Check database queries
   - Review server resources
   - Check network latency

3. **Database connection errors**
   - Verify credentials
   - Check connection pool settings
   - Review firewall rules

## Cost Optimization

### Backend Hosting
- AWS EC2 t3.small: ~$15/month
- Heroku Hobby: $7/month
- DigitalOcean Droplet: $6/month

### Database
- AWS RDS MySQL t3.micro: ~$15/month
- DigitalOcean Managed DB: $15/month

### Frontend Hosting
- Netlify: Free tier available
- Vercel: Free tier available
- AWS S3 + CloudFront: ~$5/month

### Total Estimated Cost
- Small scale: $25-50/month
- Medium scale: $100-200/month
- Large scale: $500+/month

## Security Best Practices

1. Keep dependencies updated
2. Use parameterized queries
3. Implement rate limiting
4. Enable HTTPS only
5. Set secure headers
6. Regular security audits
7. Implement WAF (Web Application Firewall)
8. Use secrets management service
9. Enable database encryption
10. Implement backup encryption

## Compliance

If handling sensitive data:
- GDPR compliance for EU users
- CCPA compliance for California users
- Data retention policies
- Privacy policy
- Terms of service
- Cookie consent

---

Remember: Always test thoroughly before deploying to production!
