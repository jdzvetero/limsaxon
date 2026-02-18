# API Testing Guide

## Using cURL (Command Line)

### 1. Create a Sample
```bash
curl -X POST http://localhost:8080/api/samples \
  -H "Content-Type: application/json" \
  -d '{
    "sampleName": "Blood Sample A1",
    "sampleType": "Blood",
    "status": "RECEIVED"
  }'
```
**Expected Response:** Sample ID (UUID)
```
"3f4b5c6d-7e8f-9a0b-1c2d-3e4f5a6b7c8d"
```

---

### 2. Get All Samples
```bash
curl -X GET http://localhost:8080/api/samples
```
**Expected Response:**
```json
[
  {
    "sampleId": "3f4b5c6d-7e8f-9a0b-1c2d-3e4f5a6b7c8d",
    "sampleName": "Blood Sample A1",
    "sampleType": "Blood",
    "status": "RECEIVED"
  }
]
```

---

### 3. Get Sample by ID
```bash
# Replace {sampleId} with actual ID from step 1
curl -X GET http://localhost:8080/api/samples/3f4b5c6d-7e8f-9a0b-1c2d-3e4f5a6b7c8d
```

---

### 4. Update Sample
```bash
# Replace {sampleId} with actual ID
curl -X PUT http://localhost:8080/api/samples/3f4b5c6d-7e8f-9a0b-1c2d-3e4f5a6b7c8d \
  -H "Content-Type: application/json" \
  -d '{
    "sampleName": "Blood Sample A1 - Updated",
    "sampleType": "Blood",
    "status": "TESTING"
  }'
```
**Expected Response:**
```
"Sample updated successfully"
```

---

### 5. Delete Sample
```bash
# Replace {sampleId} with actual ID
curl -X DELETE http://localhost:8080/api/samples/3f4b5c6d-7e8f-9a0b-1c2d-3e4f5a6b7c8d
```
**Expected Response:**
```
"Sample deleted successfully"
```

---

## Using GraphQL (GraphiQL)

Visit: http://localhost:8080/graphiql

### Query All Samples
```graphql
query {
  getAllSamples {
    sampleId
    sampleName
    sampleType
    status
  }
}
```

### Query Single Sample
```graphql
query {
  getSampleById(sampleId: "3f4b5c6d-7e8f-9a0b-1c2d-3e4f5a6b7c8d") {
    sampleId
    sampleName
    sampleType
    status
  }
}
```

### Create Sample (Mutation)
```graphql
mutation {
  createSample(input: {
    sampleName: "Urine Sample B2"
    sampleType: "Urine"
    status: "RECEIVED"
  })
}
```

### Update Sample (Mutation)
```graphql
mutation {
  updateSample(
    sampleId: "3f4b5c6d-7e8f-9a0b-1c2d-3e4f5a6b7c8d"
    input: {
      sampleName: "Updated Sample Name"
      sampleType: "Blood"
      status: "COMPLETED"
    }
  )
}
```

### Delete Sample (Mutation)
```graphql
mutation {
  deleteSample(sampleId: "3f4b5c6d-7e8f-9a0b-1c2d-3e4f5a6b7c8d")
}
```

---

## Complete Test Scenario

### Scenario: Full CRUD Workflow

```bash
# 1. CREATE
SAMPLE_ID=$(curl -X POST http://localhost:8080/api/samples \
  -H "Content-Type: application/json" \
  -d '{
    "sampleName": "Test Sample 001",
    "sampleType": "Blood",
    "status": "RECEIVED"
  }' | tr -d '"')

echo "Created sample: $SAMPLE_ID"

# 2. READ (Get by ID)
curl -X GET http://localhost:8080/api/samples/$SAMPLE_ID
echo ""

# 3. READ (Get all)
curl -X GET http://localhost:8080/api/samples
echo ""

# 4. UPDATE
curl -X PUT http://localhost:8080/api/samples/$SAMPLE_ID \
  -H "Content-Type: application/json" \
  -d '{
    "sampleName": "Test Sample 001 - Updated",
    "sampleType": "Blood",
    "status": "TESTING"
  }'
echo ""

# 5. VERIFY UPDATE
curl -X GET http://localhost:8080/api/samples/$SAMPLE_ID
echo ""

# 6. DELETE
curl -X DELETE http://localhost:8080/api/samples/$SAMPLE_ID
echo ""

# 7. VERIFY DELETION (should return 404)
curl -X GET http://localhost:8080/api/samples/$SAMPLE_ID
echo ""
```

---

## Validation Testing

### Test Empty Name (Should Fail)
```bash
curl -X POST http://localhost:8080/api/samples \
  -H "Content-Type: application/json" \
  -d '{
    "sampleName": "",
    "sampleType": "Blood",
    "status": "RECEIVED"
  }'
```
**Expected Response:** Error message about empty name

### Test Update Non-Existent Sample (Should Fail)
```bash
curl -X PUT http://localhost:8080/api/samples/non-existent-id \
  -H "Content-Type: application/json" \
  -d '{
    "sampleName": "Test",
    "sampleType": "Blood",
    "status": "RECEIVED"
  }'
```

---

## What to Observe

### In Console Logs:
1. **When Creating:**
   ```
   Creating new sample: Blood Sample A1
   Handling SampleCreatedEvent for sampleId: {uuid}
   Sample saved to database: {uuid}
   Sample created successfully: {uuid}
   ```

2. **When Updating:**
   ```
   Updating sample: {uuid}
   Handling SampleUpdatedEvent for sampleId: {uuid}
   Sample updated in database: {uuid}
   ```

3. **When Deleting:**
   ```
   Deleting sample: {uuid}
   Handling SampleDeletedEvent for sampleId: {uuid}
   Sample deleted from database: {uuid}
   ```

### In MySQL:
```sql
-- Check samples table
SELECT * FROM samples;

-- After CREATE: 1 row
-- After UPDATE: same row, updated fields
-- After DELETE: 0 rows
```

---

## Performance Testing

### Create Multiple Samples Quickly
```bash
for i in {1..10}
do
  curl -X POST http://localhost:8080/api/samples \
    -H "Content-Type: application/json" \
    -d "{
      \"sampleName\": \"Sample $i\",
      \"sampleType\": \"Blood\",
      \"status\": \"RECEIVED\"
    }" &
done
wait

# Verify all created
curl -X GET http://localhost:8080/api/samples | jq 'length'
```

This should create 10 samples and show count of 10.

---

## Troubleshooting

### If you get connection refused:
- Check if application is running
- Verify port 8080 is not in use

### If you get MySQL errors:
- Ensure MySQL is running
- Check database credentials in application.properties
- Verify database exists: `CREATE DATABASE limsaxon_db;`

### If commands fail silently:
- Check application logs for exceptions
- Verify aggregate validation logic
- Check event handlers are executing

---

## Expected Behavior Summary

| Operation | HTTP Method | Endpoint | Result |
|-----------|-------------|----------|--------|
| Create | POST | /api/samples | Returns sample ID |
| Read All | GET | /api/samples | Returns array of samples |
| Read One | GET | /api/samples/{id} | Returns single sample |
| Update | PUT | /api/samples/{id} | Returns success message |
| Delete | DELETE | /api/samples/{id} | Returns success message |

All operations should:
1. Log to console
2. Update MySQL database
3. Be visible in subsequent GET requests
4. Maintain data consistency
