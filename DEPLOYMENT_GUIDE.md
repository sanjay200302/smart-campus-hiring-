# Smart Campus Placement Portal - Complete Setup & Deployment Guide

## 📋 Table of Contents
1. [Local Development Setup](#local-development-setup)
2. [Email Verification System](#email-verification-system)
3. [Pagination Implementation](#pagination-implementation)
4. [Role-Based UI](#role-based-ui)
5. [Testing](#testing)
6. [Deployment](#deployment)
7. [API Endpoints](#api-endpoints)

---

## 🚀 Local Development Setup

### Prerequisites
- Java 17 LTS
- MySQL 8.0+
- Maven 3.9.6+
- Node.js (for frontend, optional)

### Step 1: Database Setup

```bash
# Connect to MySQL
mysql -u root -p

# Create database and user
CREATE DATABASE placement_portal;
CREATE USER 'placement'@'localhost' IDENTIFIED BY 'placement123';
GRANT ALL PRIVILEGES ON placement_portal.* TO 'placement'@'localhost';
FLUSH PRIVILEGES;
```

### Step 2: Application Setup

```bash
# Navigate to project directory
cd smart-campus-placement

# Copy and configure environment variables
cp .env.example .env

# Update .env with your values (especially Gmail credentials)
# Update email configuration in .env:
# - Enable 2FA on Gmail
# - Generate App Password: https://support.google.com/accounts/answer/185833

# Build project
mvn clean install

# Run application
mvn spring-boot:run

# Application will start on: http://localhost:8080
```

### Step 3: Configure application.properties

Update `src/main/resources/application.properties`:

```properties
# Development (H2) or MySQL
spring.datasource.url=jdbc:mysql://localhost:3306/placement_portal
spring.datasource.username=placement
spring.datasource.password=placement123

# Email Configuration
spring.mail.username=your-email@gmail.com
spring.mail.password=your-app-password

# Frontend URL
app.frontend.url=http://localhost:3000
```

---

## 📧 Email Verification System

### How It Works

1. **User Registration**
   - User registers with email and password
   - System generates verification token (valid for 24 hours)
   - Verification email sent to user

2. **Email Verification**
   - User clicks link in email: `/verify?token=XYZ`
   - Token validated and email marked as verified
   - Welcome email sent

3. **Login Verification**
   - Login only allowed if `isVerified = true`
   - Failed login if email not verified

### API Endpoints - Verification

#### Register Student
```bash
POST /api/auth/register/student
Content-Type: application/json

{
    "name": "John Doe",
    "email": "john@example.com",
    "password": "password123"
}

# Response: Email verification link sent to john@example.com
```

#### Verify Email
```bash
GET /api/verify/student?token=VERIFICATION_TOKEN
# Redirects to: /verify?token=TOKEN (Frontend handles this)
```

#### Resend Verification Email
```bash
POST /api/verify/resend
Content-Type: application/json
Body: {
    "email": "john@example.com",
    "type": "student"  // or "company"
}
```

#### Login (Only Verified Users)
```bash
POST /api/auth/login
Content-Type: application/json

{
    "email": "john@example.com",
    "password": "password123"
}

# Response: JWT token (only if email verified)
```

---

## 📑 Pagination Implementation

### How Pagination Works

The pagination system uses Spring Data's `Page` and `Pageable` interfaces.

### API Endpoints - Pagination

#### Get All Jobs (with Pagination)
```bash
GET /api/jobs/paginated?page=0&size=10

# Response:
{
    "content": [
        {
            "id": 1,
            "title": "Senior Java Developer",
            "location": "San Francisco",
            "salary": 120000,
            "companyName": "Tech Corp"
        }
    ],
    "totalElements": 50,
    "totalPages": 5,
    "number": 0,
    "size": 10,
    "hasNext": true,
    "hasPrevious": false
}
```

#### Search Jobs (with Pagination)
```bash
GET /api/jobs/search/paginated?title=Java&location=NYC&page=0&size=10

# Parameters:
# - title (optional): Search in job title
# - location (optional): Filter by location
# - minSalary (optional): Minimum salary
# - maxSalary (optional): Maximum salary
# - page (default: 0): Page number (0-indexed)
# - size (default: 10): Items per page
```

### Frontend JavaScript Example

```javascript
// Load jobs with pagination
async function loadJobsPage(page = 0) {
    const response = await fetch(`http://localhost:8080/api/jobs/paginated?page=${page}&size=10`, {
        headers: {
            'Authorization': 'Bearer ' + localStorage.getItem('authToken')
        }
    });
    
    const data = await response.json();
    displayJobs(data.content);
    displayPaginationControls(data);
}

// Call this function on page load
loadJobsPage(0);
```

---

## 🎨 Role-Based UI

### How Role-Based UI Works

1. **Role Storage**: User role stored in `localStorage` after login
2. **UI Elements**: Elements tagged with `data-role` attribute
3. **Dynamic Display**: Elements shown/hidden based on user role

### HTML Example

```html
<!-- Only STUDENT role sees this -->
<button data-role="STUDENT" onclick="applyForJob(jobId)">
    Apply Job
</button>

<!-- Only COMPANY role sees this -->
<button data-role="COMPANY" onclick="postNewJob()">
    Post Job
</button>

<!-- STUDENT and COMPANY roles see this -->
<div data-role="STUDENT" data-role="COMPANY">
    User Dashboard
</div>
```

### Usage in JavaScript

Include the role-based UI script in your HTML:

```html
<script src="js/role-based-ui.js"></script>
```

### Key Functions

```javascript
// Check if logged in
isLoggedIn()  // returns true/false

// Get user role
getUserRole()  // returns "STUDENT", "COMPANY", or "ADMIN"

// Protect page (redirects to login if not authenticated)
protectPage()

// Update UI based on role
updateUIBasedOnRole()

// Apply for job (STUDENT)
applyForJob(jobId)

// Post new job (COMPANY)
postNewJob(jobData)

// Logout
handleLogout()
```

### localStorage Keys

```javascript
localStorage.getItem('authToken')    // JWT token
localStorage.getItem('userRole')     // User role
localStorage.getItem('userEmail')    // User email
localStorage.getItem('userName')     // User name
localStorage.getItem('apiUrl')       // API base URL
```

---

## 🧪 Testing

### Unit Tests

Run unit tests:
```bash
mvn test

# Run specific test class
mvn test -Dtest=StudentServiceTest

# Run with coverage
mvn test jacoco:report
```

### Test Classes

1. **StudentServiceTest**
   - Tests registration, login, email verification
   - Mocks repository and password encoder
   - Location: `src/test/java/com/campus/placement/service/StudentServiceTest.java`

2. **JobServiceTest**
   - Tests job creation, retrieval, search
   - Tests pagination functionality
   - Location: `src/test/java/com/campus/placement/service/JobServiceTest.java`

3. **JobControllerIntegrationTest**
   - Tests API endpoints
   - Tests authentication and authorization
   - Uses MockMvc for HTTP testing
   - Location: `src/test/java/com/campus/placement/controller/JobControllerIntegrationTest.java`

### Example Test Execution

```bash
# Run all tests
mvn clean test

# Output should show:
# StudentServiceTest - 4 tests passed
# JobServiceTest - 5 tests passed
# JobControllerIntegrationTest - 4 tests passed
# Total: 13 tests passed
```

---

## 🚀 Deployment

### Option 1: Docker Deployment (Recommended)

#### Prerequisites
- Docker installed
- Docker Compose installed

#### Deployment Steps

```bash
# 1. Configure environment
cp .env.example .env
# Edit .env with your values

# 2. Build and start services
docker-compose up -d

# 3. Check logs
docker-compose logs -f backend

# 4. Access application
# Frontend: http://localhost
# Backend: http://localhost:8080
# MySQL: localhost:3306
```

#### Docker Compose Services
- **mysql**: Database server
- **backend**: Spring Boot application
- **nginx**: Reverse proxy (optional)

### Option 2: AWS Deployment

#### Using AWS EC2 + RDS

```bash
# 1. Launch EC2 instance (Ubuntu 20.04)
# 2. Create RDS MySQL database

# 3. SSH into EC2 and setup
ssh -i key.pem ubuntu@your-instance-ip

# 4. Install Java and Maven
sudo apt update
sudo apt install openjdk-17-jdk maven -y

# 5. Clone repository
git clone https://github.com/yourrepo/smart-campus-placement.git
cd smart-campus-placement

# 6. Configure environment
export DB_HOST=your-rds-endpoint.amazonaws.com
export DB_USER=admin
export DB_PASSWORD=your_password
export MAIL_USERNAME=your-email@gmail.com
export MAIL_PASSWORD=your-app-password
export JWT_SECRET=your-secret-key
export APP_FRONTEND_URL=https://yourdomain.com

# 7. Build and run
mvn clean package
java -jar target/smart-campus-placement-1.0.0.jar --spring.profiles.active=prod
```

### Option 3: Railway.app Deployment

```bash
# 1. Install Railway CLI
npm install -g @railway/cli

# 2. Login
railway login

# 3. Create project
railway init

# 4. Add MySQL service
# Via Railway dashboard

# 5. Deploy
railway up

# 6. Set environment variables
railway variables set DB_HOST=your-mysql-host
railway variables set MAIL_USERNAME=your-email@gmail.com
# ... set all required variables
```

### Option 4: Heroku Deployment

```bash
# 1. Install Heroku CLI
# 2. Create Procfile
echo "web: java -Dserver.port=\$PORT -Dspring.profiles.active=prod -jar target/smart-campus-placement-1.0.0.jar" > Procfile

# 3. Deploy
heroku create your-app-name
heroku addons:create cleardb:ignite  # MySQL database
git push heroku main

# 4. Set environment variables
heroku config:set JWT_SECRET=your-secret-key
heroku config:set MAIL_USERNAME=your-email@gmail.com
# ... set all required variables
```

---

## 📚 API Endpoints

### Authentication

| Method | Endpoint | Role | Description |
|--------|----------|------|-------------|
| POST | `/api/auth/login` | Public | Login user |
| POST | `/api/auth/register/student` | Public | Register student |
| POST | `/api/auth/register/company` | Public | Register company |

### Email Verification

| Method | Endpoint | Role | Description |
|--------|----------|------|-------------|
| GET | `/api/verify/student?token=` | Public | Verify student email |
| GET | `/api/verify/company?token=` | Public | Verify company email |
| POST | `/api/verify/resend` | Public | Resend verification email |

### Jobs

| Method | Endpoint | Role | Description |
|--------|----------|------|-------------|
| GET | `/api/jobs/all` | STUDENT, COMPANY, ADMIN | Get all jobs |
| GET | `/api/jobs/paginated?page=0&size=10` | STUDENT, COMPANY, ADMIN | Get jobs with pagination |
| GET | `/api/jobs/search?title=...&location=...` | STUDENT, COMPANY, ADMIN | Search jobs |
| GET | `/api/jobs/search/paginated` | STUDENT, COMPANY, ADMIN | Search jobs with pagination |
| POST | `/api/jobs/create` | COMPANY | Create new job |

### Applications

| Method | Endpoint | Role | Description |
|--------|----------|------|-------------|
| POST | `/api/applications?jobId=` | STUDENT | Apply for job |
| GET | `/api/applications/all` | ADMIN | Get all applications |
| GET | `/api/applications/student` | STUDENT | Get my applications |
| GET | `/api/applications/job/{jobId}` | COMPANY, ADMIN | Get job applicants |

### Students

| Method | Endpoint | Role | Description |
|--------|----------|------|-------------|
| GET | `/api/students/{id}` | STUDENT, COMPANY, ADMIN | Get student profile |
| PUT | `/api/students/{id}` | STUDENT | Update profile |
| GET | `/api/students/resume/{id}` | STUDENT, COMPANY, ADMIN | Download resume |

---

## 📞 Support & Troubleshooting

### Common Issues

#### 1. Email not sending
- Check Gmail App Password is correct
- Enable 2FA on Gmail account
- Check MAIL_HOST and MAIL_PORT settings

#### 2. Database connection failed
- Verify MySQL is running
- Check DB_HOST, DB_USER, DB_PASSWORD
- Ensure database exists: `SHOW DATABASES;`

#### 3. Verification token expired
- Token valid for 24 hours
- Use `/api/verify/resend` to get new token

#### 4. Role not working in UI
- Clear localStorage and login again
- Check data-role attributes in HTML
- Check role-based-ui.js is loaded

### Debugging

```bash
# Check application logs
tail -f logs/application.log

# Docker logs
docker-compose logs -f backend

# Database connection test
mysql -h $DB_HOST -u $DB_USER -p$DB_PASSWORD

# Test API
curl -X GET http://localhost:8080/actuator/health
```

---

## 📄 License

This project is licensed under the MIT License - see LICENSE file for details.

---

## 👥 Contributors

- Development Team
- University Technical Committee

---

## 🎯 Future Enhancements

- [ ] Two-factor authentication (2FA)
- [ ] Advanced search with filters
- [ ] Rating and review system
- [ ] Interview scheduling
- [ ] Notification system (push/SMS)
- [ ] Mobile application
- [ ] Analytics dashboard
- [ ] Admin panel enhancements

---

**Last Updated**: April 2026
**Version**: 1.0.0
