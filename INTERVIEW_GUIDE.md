# CQRS & AXON CHEAT SHEET - Quick Interview Reference

## 🔄 Complete Data Flow Diagram

```
USER ACTION: Create Sample
│
├─► REST POST /api/samples
│   └─► SampleCommandController.createSample()
│       └─► commandGateway.send(CreateSampleCommand)
│
├─► COMMAND SIDE (Write Path)
│   │
│   ├─► CommandGateway
│   │   └─► Routes command to correct aggregate
│   │
│   ├─► SampleAggregate Constructor
│   │   ├─► Validate: if (name.isEmpty()) throw error
│   │   └─► AggregateLifecycle.apply(SampleCreatedEvent)
│   │
│   ├─► Event Store
│   │   └─► Saves SampleCreatedEvent (permanent history)
│   │
│   └─► SampleAggregate.on(SampleCreatedEvent)
│       └─► Updates internal state (sampleId, name, type, status)
│
└─► QUERY SIDE (Read Path)
    │
    └─► SampleProjection.on(SampleCreatedEvent)
        └─► Creates Sample entity
        └─► sampleRepository.save(sample)
        └─► Saves to MySQL

USER ACTION: Get Samples
│
└─► REST GET /api/samples
    └─► SampleQueryController.getAllSamples()
        └─► sampleRepository.findAll()
        └─► Query MySQL directly (NO commands, NO events)
```

---

## 📊 Key Differences

| Aspect | Traditional | CQRS (This Project) |
|--------|-------------|---------------------|
| **Write Path** | Controller → Service → DB | Controller → Command → Aggregate → Event → DB |
| **Read Path** | Controller → Service → DB | Controller → Repository → DB (direct) |
| **Database** | Single database | Event Store + Query DB |
| **History** | Current state only | Full event history |
| **Validation** | Service layer | Aggregate |
| **Scalability** | Read/Write together | Scale independently |

---

## 🎯 Core Components - At a Glance

### 1. Command
```java
@Data
@AllArgsConstructor
public class CreateSampleCommand {
    @TargetAggregateIdentifier  // ← Routes to aggregate
    private String sampleId;
    private String sampleName;
    private String sampleType;
    private String status;
}
```
**Purpose:** Intention to create sample  
**Can be:** Rejected if validation fails  
**Naming:** Imperative (Create, Update, Delete)

---

### 2. Event
```java
@Data
@AllArgsConstructor
public class SampleCreatedEvent {
    private String sampleId;
    private String sampleName;
    private String sampleType;
    private String status;
}
```
**Purpose:** Fact that sample was created  
**Cannot be:** Rejected (already happened!)  
**Naming:** Past tense (Created, Updated, Deleted)

---

### 3. Aggregate
```java
@Aggregate
public class SampleAggregate {
    @AggregateIdentifier
    private String sampleId;
    
    // Constructor = CREATE command
    @CommandHandler
    public SampleAggregate(CreateSampleCommand cmd) {
        // 1. VALIDATE
        if (cmd.getSampleName().isEmpty()) {
            throw new IllegalArgumentException("Name required");
        }
        
        // 2. EMIT EVENT
        apply(new SampleCreatedEvent(...));
    }
    
    // Method = UPDATE/DELETE command
    @CommandHandler
    public void handle(UpdateSampleCommand cmd) {
        // Validate + Emit event
        apply(new SampleUpdatedEvent(...));
    }
    
    // Update internal state from event
    @EventSourcingHandler
    public void on(SampleCreatedEvent event) {
        this.sampleId = event.getSampleId();
        this.sampleName = event.getSampleName();
        // ... set other fields
    }
}
```
**Purpose:** Business logic & validation  
**Emits:** Events when state changes  
**Updates:** Own state via @EventSourcingHandler

---

### 4. Projection (Event Handler)
```java
@Component
public class SampleProjection {
    private final SampleRepository repository;
    
    @EventHandler
    public void on(SampleCreatedEvent event) {
        Sample sample = new Sample(
            event.getSampleId(),
            event.getSampleName(),
            event.getSampleType(),
            event.getStatus()
        );
        repository.save(sample);  // ← Save to MySQL
    }
}
```
**Purpose:** Updates query database  
**Listens to:** Events from aggregates  
**Updates:** MySQL for fast reads

---

### 5. Controller (Command)
```java
@RestController
@RequestMapping("/api/samples")
public class SampleCommandController {
    private final CommandGateway commandGateway;
    
    @PostMapping
    public CompletableFuture<String> createSample(@RequestBody CreateRequest req) {
        String id = UUID.randomUUID().toString();
        
        CreateSampleCommand cmd = new CreateSampleCommand(
            id, req.getName(), req.getType(), req.getStatus()
        );
        
        return commandGateway.send(cmd)  // ← Send to Axon
            .thenApply(result -> id);
    }
}
```
**Purpose:** Receives REST requests  
**Creates:** Commands from request data  
**Sends:** Commands via CommandGateway

---

### 6. Controller (Query)
```java
@RestController
@RequestMapping("/api/samples")
public class SampleQueryController {
    private final SampleRepository repository;
    
    @GetMapping
    public List<Sample> getAllSamples() {
        return repository.findAll();  // ← Direct DB query
    }
}
```
**Purpose:** Handles read requests  
**Queries:** Database directly (no commands/events)  
**Returns:** Current state from MySQL

---

## 🧠 Key Annotations

| Annotation | Where | Purpose |
|------------|-------|---------|
| `@Aggregate` | Class | Marks class as aggregate |
| `@AggregateIdentifier` | Field | Unique ID for aggregate |
| `@CommandHandler` | Method/Constructor | Handles command |
| `@EventSourcingHandler` | Method | Updates state from event |
| `@EventHandler` | Method | Reacts to event (projection) |
| `@TargetAggregateIdentifier` | Field | Routes command to aggregate |

---

## 💡 Interview Talking Points

### "What is CQRS?"
"CQRS separates write operations (commands) from read operations (queries). Commands go through aggregates that validate and emit events. Queries read directly from an optimized database. This allows independent scaling and optimization."

### "How does Axon Framework help?"
"Axon handles command routing, event storage, and event publishing automatically. It ensures only one aggregate instance handles commands at a time, preventing race conditions. It also provides event sourcing out of the box."

### "Walk me through creating a sample"
"When a POST request comes in, the controller creates a CreateSampleCommand and sends it via CommandGateway. Axon routes it to a new SampleAggregate instance. The aggregate validates the data, then applies a SampleCreatedEvent. Axon stores this event and publishes it. The SampleProjection catches the event and saves the sample to MySQL. Queries can now read it."

### "Why two databases?"
"The event store maintains complete history as events. The query database (MySQL) stores current state for fast reads. This separation is the essence of CQRS - optimize writes and reads differently."

### "What if validation fails?"
"The aggregate throws an exception before applying any event. No event is created or stored. The command is rejected and the user receives an error response. The system state remains unchanged."

---

## 🎯 Common Interview Questions

**Q: Why not put business logic in the controller?**  
A: Controllers handle HTTP concerns. Aggregates contain business rules. This separation makes logic reusable and testable.

**Q: Can I query an aggregate?**  
A: No. Aggregates are for commands only. Use the query database for reads. This is fundamental to CQRS.

**Q: What happens if two commands arrive simultaneously?**  
A: Axon ensures commands to the same aggregate are processed sequentially. No race conditions.

**Q: How do you handle failures?**  
A: Axon retries event handlers automatically. Commands can be rejected before events are created. Events, once created, are persistent and will be processed.

**Q: Is this overkill for simple CRUD?**  
A: For simple CRUD, yes. CQRS shines with complex business logic, audit requirements, or when you need to scale reads/writes independently.

---

## 📝 Sample Code Flow

```
1. User sends: POST /api/samples
   Body: { name: "Blood A1", type: "Blood", status: "RECEIVED" }

2. Controller creates command:
   CreateSampleCommand("uuid-123", "Blood A1", "Blood", "RECEIVED")

3. CommandGateway sends command

4. Axon routes to SampleAggregate

5. Aggregate constructor runs:
   - Validates name not empty ✓
   - Applies: SampleCreatedEvent("uuid-123", "Blood A1", "Blood", "RECEIVED")

6. Event stored in Event Store

7. Aggregate.on(SampleCreatedEvent) updates internal state

8. SampleProjection.on(SampleCreatedEvent) saves to MySQL

9. Response to user: "uuid-123"

10. Later, user sends: GET /api/samples

11. Controller queries: sampleRepository.findAll()

12. MySQL returns: [{ sampleId: "uuid-123", sampleName: "Blood A1", ... }]
```

---

## ✅ Pre-Interview Checklist

- [ ] Can explain CQRS in 30 seconds
- [ ] Know difference between Command and Event
- [ ] Understand Aggregate's role
- [ ] Can draw the data flow diagram
- [ ] Know why we have two databases
- [ ] Can explain what CommandGateway does
- [ ] Understand @EventSourcingHandler vs @EventHandler
- [ ] Ready to code a new command/event live
- [ ] Can explain validation flow
- [ ] Know when CQRS is (and isn't) appropriate

---

**Remember:** This is a LEARNING project. It's okay to say "in production, we'd add X" or "this could be improved by Y". Showing you understand the trade-offs is impressive!

**Good luck! 🚀**
