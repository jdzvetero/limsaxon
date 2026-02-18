# LIMS Axon - CQRS Learning Project

## 🎯 Project Overview

A **basic** Laboratory Information Management System (LIMS) built with:
- **Axon Framework** (CQRS & Event Sourcing)
- **Spring Boot 3.4.0**
- **Java 17**
- **MySQL** (Query database)
- **REST API** + **GraphQL**

This project demonstrates the **complete CQRS workflow** with clear separation between write and read operations.

---

## 📚 What is CQRS?

**CQRS = Command Query Responsibility Segregation**

### Traditional Architecture (Non-CQRS):
```
Controller → Service → Database
(Both reads and writes use same path)
```

### CQRS Architecture (This Project):
```
WRITE PATH (Commands):
Controller → CommandGateway → Aggregate → Event → Event Store
                                            ↓
                                     Event Handler → MySQL

READ PATH (Queries):
Controller → Repository → MySQL (Direct read)
```

### Why CQRS?
1. **Separation of Concerns**: Write logic separate from read logic
2. **Scalability**: Scale reads and writes independently
3. **Audit Trail**: Event store provides complete history
4. **Flexibility**: Optimize reads and writes differently

---

## 🏗️ Architecture Explained

### The Complete Flow

#### CREATING A SAMPLE (Write Operation):

```
1. REST POST Request
   ↓
2. SampleCommandController.createSample()
   - Generates UUID for sample
   - Creates CreateSampleCommand
   ↓
3. CommandGateway.send(command)
   - Axon's messaging bus
   ↓
4. SampleAggregate (NEW instance created)
   - @CommandHandler constructor runs
   - Validates: "Is sample name empty?"
   - If valid: AggregateLifecycle.apply(SampleCreatedEvent)
   ↓
5. Event Store
   - Axon saves event to event store
   - Permanent record of what happened
   ↓
6. SampleAggregate.on(SampleCreatedEvent)
   - @EventSourcingHandler updates aggregate's internal state
   ↓
7. SampleProjection.on(SampleCreatedEvent)
   - @EventHandler catches published event
   - Creates Sample entity
   - Saves to MySQL via SampleRepository
   ↓
8. Response to User
   - Returns created sample ID
```

#### READING SAMPLES (Query Operation):

```
1. REST GET Request
   ↓
2. SampleQueryController.getAllSamples()
   - Direct call to repository
   - NO commands, NO events, NO aggregates
   ↓
3. SampleRepository.findAll()
   - JPA query to MySQL
   ↓
4. Response to User
   - Returns list of samples
```

### Why Two Different Paths?

**Writes are complex:**
- Need validation (business rules)
- Create audit trail (events)
- May trigger multiple side effects

**Reads are simple:**
- Just fetch data
- No validation needed
- Optimized for speed

---

## 📦 Project Structure

```
src/main/java/com/lims/limsaxon/
│
├── LimsAxonApplication.java          # Main entry point
│
├── commands/                          # Write intentions
│   ├── CreateSampleCommand.java      # "Create a sample"
│   ├── UpdateSampleCommand.java      # "Update a sample"
│   └── DeleteSampleCommand.java      # "Delete a sample"
│
├── events/                            # Things that happened
│   ├── SampleCreatedEvent.java       # "Sample was created"
│   ├── SampleUpdatedEvent.java       # "Sample was updated"
│   └── SampleDeletedEvent.java       # "Sample was deleted"
│
├── aggregates/                        # Business logic core
│   └── SampleAggregate.java          # Validates commands, emits events
│
├── query/
│   ├── entities/
│   │   └── Sample.java               # JPA entity (MySQL table)
│   │
│   ├── repositories/
│   │   └── SampleRepository.java     # Database access
│   │
│   └── projections/
│       └── SampleProjection.java     # Event handlers (updates MySQL)
│
├── controllers/                       # API endpoints
│   ├── SampleCommandController.java  # POST, PUT, DELETE (REST)
│   ├── SampleQueryController.java    # GET (REST)
│   └── SampleGraphQLController.java  # GraphQL queries & mutations
│
└── config/
    └── AxonConfig.java               # Axon configuration
```

---

## 🔑 Key Concepts Explained

### 1. Commands vs Events

**Command (Request):**
- Represents an **intention** to do something
- Can be **rejected** (validation fails)
- Named as imperatives: "CreateSample", "UpdateSample"
- Example: `CreateSampleCommand`

**Event (Fact):**
- Represents something that **already happened**
- Cannot be rejected (it's a fact!)
- Named in past tense: "SampleCreated", "SampleUpdated"
- Example: `SampleCreatedEvent`

### 2. Aggregate

**What is it?**
- The "brain" that makes decisions
- Holds business logic and validation
- Maintains state of ONE entity (one sample)
- Protected by Axon - only one instance per ID at a time

**Why Aggregate?**
- Ensures business rules are enforced
- Prevents invalid state changes
- Single source of truth

**Example:**
```java
@Aggregate
public class SampleAggregate {
    @AggregateIdentifier
    private String sampleId;
    
    @CommandHandler
    public SampleAggregate(CreateSampleCommand cmd) {
        // VALIDATE
        if (cmd.getSampleName().isEmpty()) {
            throw new IllegalArgumentException("Name required!");
        }
        
        // EMIT EVENT
        apply(new SampleCreatedEvent(...));
    }
}
```

### 3. Event Sourcing

**Traditional Database:**
- Stores current state only
- Lost history of changes

**Event Sourcing:**
- Stores all events (complete history)
- Current state = replay all events
- Benefits:
  - Full audit trail
  - Can rebuild state anytime
  - Time travel (see state at any point)

**In This Project:**
- Events stored in Event Store (in-memory for demo)
- Aggregate state rebuilt from events
- Query database (MySQL) stores current state for fast reads

### 4. Projection

**What is it?**
- Listens to events
- Updates read database (MySQL)
- Creates "view" of data

**Why separate from Aggregate?**
- Aggregate = write model (business logic)
- Projection = read model (optimized for queries)

---

## 🚀 How to Run

### Prerequisites

1. **Java 17** installed
2. **MySQL** installed and running
3. **Maven** installed

### Setup Steps

1. **Create MySQL Database:**
```sql
CREATE DATABASE limsaxon_db;
```

2. **Configure Database:**
Edit `src/main/resources/application.properties`:
```properties
spring.datasource.username=root
spring.datasource.password=yourpassword
```

3. **Build Project:**
```bash
mvn clean install
```

4. **Run Application:**
```bash
mvn spring-boot:run
```

Application starts on:
- REST API: http://localhost:8080
- GraphQL: http://localhost:8080/graphiql

---

## 🧪 Testing the API

### REST API Examples

#### 1. Create Sample
```bash
POST http://localhost:8080/api/samples
Content-Type: application/json

{
  "sampleName": "Blood Sample A1",
  "sampleType": "Blood",
  "status": "RECEIVED"
}

Response: "123e4567-e89b-12d3-a456-426614174000" (sample ID)
```

#### 2. Get All Samples
```bash
GET http://localhost:8080/api/samples

Response:
[
  {
    "sampleId": "123e4567-e89b-12d3-a456-426614174000",
    "sampleName": "Blood Sample A1",
    "sampleType": "Blood",
    "status": "RECEIVED"
  }
]
```

#### 3. Get Sample By ID
```bash
GET http://localhost:8080/api/samples/123e4567-e89b-12d3-a456-426614174000
```

#### 4. Update Sample
```bash
PUT http://localhost:8080/api/samples/123e4567-e89b-12d3-a456-426614174000
Content-Type: application/json

{
  "sampleName": "Blood Sample A1 - Updated",
  "sampleType": "Blood",
  "status": "TESTING"
}
```

#### 5. Delete Sample
```bash
DELETE http://localhost:8080/api/samples/123e4567-e89b-12d3-a456-426614174000
```

### GraphQL Examples

Visit: http://localhost:8080/graphiql

#### Query All Samples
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

#### Create Sample
```graphql
mutation {
  createSample(input: {
    sampleName: "Urine Sample B2"
    sampleType: "Urine"
    status: "RECEIVED"
  })
}
```

#### Update Sample
```graphql
mutation {
  updateSample(
    sampleId: "123e4567-e89b-12d3-a456-426614174000"
    input: {
      sampleName: "Updated Name"
      sampleType: "Blood"
      status: "COMPLETED"
    }
  )
}
```

---

## 🎓 For Your Interview

### Key Points to Explain

1. **CQRS Separation:**
   - "Writes go through commands → aggregate → events"
   - "Reads query database directly, bypassing Axon"

2. **Axon's Role:**
   - "Routes commands to correct aggregate instance"
   - "Stores events in event store"
   - "Publishes events to handlers automatically"

3. **Why Event Sourcing:**
   - "Complete audit trail of all changes"
   - "Can rebuild state from events"
   - "Supports complex workflows"

4. **Data Flow:**
   - "Command creates event"
   - "Event updates aggregate state"
   - "Event handler updates MySQL"
   - "Queries read from MySQL directly"

### Questions You Might Be Asked

**Q: Why not just use events for reads?**
A: Events are optimized for writes and history. Query database is optimized for fast reads. CQRS separates these concerns.

**Q: What if event handler fails?**
A: Axon retries failed event handlers. Events are persistent, so they won't be lost.

**Q: Why CommandGateway instead of direct aggregate calls?**
A: CommandGateway provides asynchronous processing, routing, and error handling automatically.

**Q: What's the difference between Event Store and MySQL?**
A: Event Store = complete history (all events). MySQL = current state (for queries).

---

## 📝 Common Mistakes to Avoid

1. **Don't put business logic in controllers** - belongs in Aggregate
2. **Don't query aggregates directly** - use query database
3. **Don't modify state in @CommandHandler** - only in @EventSourcingHandler
4. **Don't forget @TargetAggregateIdentifier** - Axon needs it for routing

---

## 🎯 Next Steps for Learning

1. Add more entities (Test, Result, Patient)
2. Implement Sagas (multi-aggregate transactions)
3. Add event upcasting (evolving events)
4. Switch to Axon Server (production-ready)
5. Add authorization and security

---

## 📚 Resources

- [Axon Framework Documentation](https://docs.axoniq.io/)
- [CQRS Pattern](https://martinfowler.com/bliki/CQRS.html)
- [Event Sourcing](https://martinfowler.com/eaaDev/EventSourcing.html)

---

**Good luck with your interview! 🚀**
