# Quick Setup Guide

## Prerequisites Checklist
- [ ] Java 17 installed (`java -version`)
- [ ] Maven installed (`mvn -version`)
- [ ] MySQL installed and running
- [ ] Git installed (optional)

---

## Setup Steps (5 Minutes)

### 1. Database Setup
```sql
-- Connect to MySQL
mysql -u root -p

-- Create database
CREATE DATABASE limsaxon_db;

-- Verify
SHOW DATABASES;

-- Exit
exit;
```

### 2. Configure Application
Edit: `src/main/resources/application.properties`

Change these lines to match your MySQL:
```properties
spring.datasource.username=root
spring.datasource.password=YOUR_MYSQL_PASSWORD
```

### 3. Build Project
```bash
# Navigate to project directory
cd limsaxon

# Clean and build
mvn clean install
```

Expected output: `BUILD SUCCESS`

### 4. Run Application
```bash
mvn spring-boot:run
```

Wait for:
```
========================================
LIMS Axon Application Started!
REST API: http://localhost:8080
GraphQL: http://localhost:8080/graphiql
========================================
```

### 5. Test It Works
Open new terminal:
```bash
# Test REST API
curl -X GET http://localhost:8080/api/samples

# Expected: []
```

---

## Verify Everything Works

### Test 1: Create Sample
```bash
curl -X POST http://localhost:8080/api/samples \
  -H "Content-Type: application/json" \
  -d '{
    "sampleName": "Test Sample",
    "sampleType": "Blood",
    "status": "RECEIVED"
  }'
```

Should return a UUID like: `"abc123-def456-..."`

### Test 2: Get Samples
```bash
curl -X GET http://localhost:8080/api/samples
```

Should return array with your sample.

### Test 3: Check MySQL
```sql
mysql -u root -p

USE limsaxon_db;

SHOW TABLES;
-- Should show: samples

SELECT * FROM samples;
-- Should show your test sample

exit;
```

---

## Understanding the Logs

### What You'll See When Creating a Sample:

```
2024-02-12 10:30:15 INFO  : Creating new sample: Test Sample
2024-02-12 10:30:15 INFO  : Handling SampleCreatedEvent for sampleId: abc123...
2024-02-12 10:30:15 INFO  : Sample saved to database: abc123...
2024-02-12 10:30:15 INFO  : Sample created successfully: abc123...
```

### What Each Line Means:

1. **Creating new sample** = Controller received request
2. **Handling SampleCreatedEvent** = Event handler caught the event
3. **Sample saved to database** = MySQL insert successful
4. **Sample created successfully** = Response sent to user

---

## Common Issues & Solutions

### Issue: Port 8080 already in use
**Solution:**
```bash
# Find process using port 8080
lsof -i :8080

# Kill it
kill -9 <PID>

# OR change port in application.properties
server.port=8081
```

### Issue: MySQL connection refused
**Solution:**
```bash
# Check MySQL is running
sudo systemctl status mysql

# Start MySQL
sudo systemctl start mysql
```

### Issue: Access denied for user 'root'
**Solution:**
Update password in `application.properties`:
```properties
spring.datasource.password=YOUR_ACTUAL_PASSWORD
```

### Issue: BUILD FAILURE - Cannot resolve dependencies
**Solution:**
```bash
# Clear Maven cache
rm -rf ~/.m2/repository

# Rebuild
mvn clean install
```

---

## Project Structure Quick View

```
limsaxon/
├── pom.xml                          # Dependencies
├── src/main/
│   ├── java/com/lims/limsaxon/
│   │   ├── LimsAxonApplication.java # Main class
│   │   ├── commands/                # Write intentions
│   │   ├── events/                  # What happened
│   │   ├── aggregates/              # Business logic
│   │   ├── query/                   # Read side
│   │   └── controllers/             # REST + GraphQL
│   └── resources/
│       ├── application.properties   # Configuration
│       └── graphql/
│           └── schema.graphqls      # GraphQL schema
├── README.md                        # Full documentation
├── INTERVIEW_GUIDE.md              # Quick reference
└── API_TESTING.md                  # Test examples
```

---

## Next Steps

1. ✅ Verify application starts
2. ✅ Test CREATE operation
3. ✅ Test READ operation
4. ✅ Check MySQL has data
5. 📖 Read README.md for architecture
6. 📖 Read INTERVIEW_GUIDE.md for interview prep
7. 🧪 Try all examples in API_TESTING.md

---

## For Your Interview

### What to Demonstrate:

1. **Show running application**
   - Application logs
   - MySQL database with samples

2. **Walk through code**
   - Start with controller
   - Show command creation
   - Explain aggregate validation
   - Show event handler
   - Demonstrate query side

3. **Explain flow**
   - Draw the diagram from INTERVIEW_GUIDE.md
   - Explain CQRS separation
   - Show event store vs query database

4. **Live coding** (if asked)
   - Add new field to Sample
   - Update command, event, aggregate
   - Show it works end-to-end

---

## Emergency Checklist (Day Before Interview)

- [ ] Application starts without errors
- [ ] Can create sample via REST
- [ ] Can query samples
- [ ] MySQL shows data
- [ ] Understand command → event → database flow
- [ ] Can explain why CQRS
- [ ] Can explain Axon's role
- [ ] Know all annotations (@Aggregate, @CommandHandler, etc.)
- [ ] Can draw the architecture diagram
- [ ] Comfortable explaining to interviewer

---

**You're ready! The code is clean, well-commented, and follows all CQRS/Axon best practices. Good luck! 🚀**
