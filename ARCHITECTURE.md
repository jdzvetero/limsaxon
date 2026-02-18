# LIMS Axon Architecture Diagrams

## 🏗️ System Architecture Overview

```
┌─────────────────────────────────────────────────────────────────┐
│                         CLIENT LAYER                             │
│  (Browser, Postman, Mobile App, etc.)                           │
└────────────────┬────────────────────────────────────────────────┘
                 │
                 │ HTTP Requests
                 ▼
┌─────────────────────────────────────────────────────────────────┐
│                      API GATEWAY LAYER                           │
│                                                                  │
│  ┌──────────────────┐         ┌─────────────────┐              │
│  │  REST Endpoints  │         │ GraphQL Endpoint│              │
│  │  /api/samples    │         │  /graphql       │              │
│  └──────────────────┘         └─────────────────┘              │
└──────────┬──────────────────────────┬───────────────────────────┘
           │                          │
           │                          │
    ┌──────▼──────┐            ┌──────▼──────┐
    │   COMMAND   │            │    QUERY    │
    │  CONTROLLER │            │  CONTROLLER │
    └──────┬──────┘            └──────┬──────┘
           │                          │
           │                          │ Direct Read
           │                          │
┌──────────▼──────────────┐    ┌──────▼──────────────┐
│    COMMAND SIDE         │    │    QUERY SIDE       │
│    (WRITE PATH)         │    │    (READ PATH)      │
│                         │    │                     │
│  ┌─────────────────┐   │    │  ┌───────────────┐ │
│  │ CommandGateway  │   │    │  │  Repository   │ │
│  └────────┬────────┘   │    │  └───────┬───────┘ │
│           │             │    │          │         │
│           ▼             │    │          ▼         │
│  ┌─────────────────┐   │    │  ┌───────────────┐ │
│  │   Aggregate     │   │    │  │  MySQL        │ │
│  │  (Validation)   │   │    │  │  Database     │ │
│  └────────┬────────┘   │    │  └───────────────┘ │
│           │             │    │                     │
│           │ Emit Event  │    │                     │
│           ▼             │    │                     │
│  ┌─────────────────┐   │    │                     │
│  │  Event Store    │───┼────┼──► Event Handler   │
│  │  (History)      │   │    │       │             │
│  └─────────────────┘   │    │       │ Update      │
│                         │    │       ▼             │
│                         │    │  ┌───────────────┐ │
│                         │    │  │  MySQL        │ │
│                         │    │  │  Database     │ │
│                         │    │  └───────────────┘ │
└─────────────────────────┘    └─────────────────────┘
```

---

## 📊 CQRS Data Flow - CREATE Operation

```
Step 1: USER REQUEST
┌──────────────────────────────────────────────────────────┐
│  POST /api/samples                                       │
│  {                                                       │
│    "sampleName": "Blood A1",                            │
│    "sampleType": "Blood",                               │
│    "status": "RECEIVED"                                 │
│  }                                                       │
└────────────────────────┬─────────────────────────────────┘
                         │
                         ▼
Step 2: CONTROLLER
┌──────────────────────────────────────────────────────────┐
│  SampleCommandController                                 │
│  ┌────────────────────────────────────────────────────┐ │
│  │ 1. Generate UUID: "abc-123"                        │ │
│  │ 2. Create: CreateSampleCommand                     │ │
│  │    - sampleId: "abc-123"                           │ │
│  │    - sampleName: "Blood A1"                        │ │
│  │    - sampleType: "Blood"                           │ │
│  │    - status: "RECEIVED"                            │ │
│  │ 3. commandGateway.send(command)                    │ │
│  └────────────────────────────────────────────────────┘ │
└────────────────────────┬─────────────────────────────────┘
                         │
                         ▼
Step 3: AXON COMMAND GATEWAY
┌──────────────────────────────────────────────────────────┐
│  Routes command to correct aggregate                     │
│  (Uses @TargetAggregateIdentifier)                      │
└────────────────────────┬─────────────────────────────────┘
                         │
                         ▼
Step 4: AGGREGATE (Business Logic)
┌──────────────────────────────────────────────────────────┐
│  SampleAggregate Constructor                             │
│  ┌────────────────────────────────────────────────────┐ │
│  │ @CommandHandler                                    │ │
│  │ public SampleAggregate(CreateSampleCommand cmd) {  │ │
│  │                                                    │ │
│  │   // VALIDATION                                    │ │
│  │   if (cmd.getSampleName().isEmpty()) {            │ │
│  │     throw new IllegalArgumentException();         │ │
│  │   }                                                │ │
│  │                                                    │ │
│  │   // EMIT EVENT                                    │ │
│  │   apply(new SampleCreatedEvent(                   │ │
│  │     cmd.getSampleId(),                            │ │
│  │     cmd.getSampleName(),                          │ │
│  │     cmd.getSampleType(),                          │ │
│  │     cmd.getStatus()                               │ │
│  │   ));                                              │ │
│  │ }                                                  │ │
│  └────────────────────────────────────────────────────┘ │
└────────────────────────┬─────────────────────────────────┘
                         │
                         ▼
Step 5: EVENT STORE (Persistence)
┌──────────────────────────────────────────────────────────┐
│  Axon stores event in Event Store                        │
│  ┌────────────────────────────────────────────────────┐ │
│  │ Event ID: evt-789                                  │ │
│  │ Aggregate ID: abc-123                              │ │
│  │ Event Type: SampleCreatedEvent                     │ │
│  │ Timestamp: 2024-02-12 10:30:15                     │ │
│  │ Data: { sampleId, name, type, status }            │ │
│  └────────────────────────────────────────────────────┘ │
└────────────────────────┬─────────────────────────────────┘
                         │
                         ▼
Step 6: AGGREGATE STATE UPDATE
┌──────────────────────────────────────────────────────────┐
│  SampleAggregate                                         │
│  ┌────────────────────────────────────────────────────┐ │
│  │ @EventSourcingHandler                              │ │
│  │ public void on(SampleCreatedEvent event) {         │ │
│  │   this.sampleId = event.getSampleId();            │ │
│  │   this.sampleName = event.getSampleName();        │ │
│  │   this.sampleType = event.getSampleType();        │ │
│  │   this.status = event.getStatus();                │ │
│  │ }                                                  │ │
│  └────────────────────────────────────────────────────┘ │
└────────────────────────┬─────────────────────────────────┘
                         │
                         ▼
Step 7: EVENT HANDLER (Query Side)
┌──────────────────────────────────────────────────────────┐
│  SampleProjection                                        │
│  ┌────────────────────────────────────────────────────┐ │
│  │ @EventHandler                                      │ │
│  │ public void on(SampleCreatedEvent event) {         │ │
│  │                                                    │ │
│  │   Sample sample = new Sample(                     │ │
│  │     event.getSampleId(),                          │ │
│  │     event.getSampleName(),                        │ │
│  │     event.getSampleType(),                        │ │
│  │     event.getStatus()                             │ │
│  │   );                                               │ │
│  │                                                    │ │
│  │   sampleRepository.save(sample); // MySQL         │ │
│  │ }                                                  │ │
│  └────────────────────────────────────────────────────┘ │
└────────────────────────┬─────────────────────────────────┘
                         │
                         ▼
Step 8: MYSQL DATABASE
┌──────────────────────────────────────────────────────────┐
│  samples table                                           │
│  ┌────────────┬─────────────┬────────────┬────────────┐│
│  │ sample_id  │ sample_name │ sample_type│ status     ││
│  ├────────────┼─────────────┼────────────┼────────────┤│
│  │ abc-123    │ Blood A1    │ Blood      │ RECEIVED   ││
│  └────────────┴─────────────┴────────────┴────────────┘│
└──────────────────────────────────────────────────────────┘
                         │
                         ▼
Step 9: RESPONSE TO USER
┌──────────────────────────────────────────────────────────┐
│  HTTP 201 Created                                        │
│  "abc-123"                                               │
└──────────────────────────────────────────────────────────┘
```

---

## 📖 Query Flow - GET Operation

```
Step 1: USER REQUEST
┌──────────────────────────────────────────────────────────┐
│  GET /api/samples/abc-123                                │
└────────────────────────┬─────────────────────────────────┘
                         │
                         ▼
Step 2: QUERY CONTROLLER
┌──────────────────────────────────────────────────────────┐
│  SampleQueryController                                   │
│  ┌────────────────────────────────────────────────────┐ │
│  │ @GetMapping("/{sampleId}")                         │ │
│  │ public Sample getSampleById(String sampleId) {     │ │
│  │   return sampleRepository.findById(sampleId);     │ │
│  │ }                                                  │ │
│  └────────────────────────────────────────────────────┘ │
└────────────────────────┬─────────────────────────────────┘
                         │
                         ▼ DIRECT DATABASE ACCESS
                         │ (NO commands, NO events!)
                         │
Step 3: REPOSITORY
┌──────────────────────────────────────────────────────────┐
│  SampleRepository.findById("abc-123")                    │
│  ↓                                                       │
│  SELECT * FROM samples WHERE sample_id = 'abc-123'      │
└────────────────────────┬─────────────────────────────────┘
                         │
                         ▼
Step 4: MYSQL DATABASE
┌──────────────────────────────────────────────────────────┐
│  Returns sample data                                     │
└────────────────────────┬─────────────────────────────────┘
                         │
                         ▼
Step 5: RESPONSE TO USER
┌──────────────────────────────────────────────────────────┐
│  HTTP 200 OK                                             │
│  {                                                       │
│    "sampleId": "abc-123",                               │
│    "sampleName": "Blood A1",                            │
│    "sampleType": "Blood",                               │
│    "status": "RECEIVED"                                 │
│  }                                                       │
└──────────────────────────────────────────────────────────┘
```

---

## 🔄 Component Relationships

```
┌─────────────────────────────────────────────────────────────┐
│                    COMMAND SIDE (Write)                      │
│                                                              │
│  ┌──────────────┐                                           │
│  │   Command    │ ─── "Intent to modify state"              │
│  └──────┬───────┘                                           │
│         │                                                    │
│         ▼                                                    │
│  ┌──────────────┐                                           │
│  │  Aggregate   │ ─── "Validates & makes decisions"         │
│  └──────┬───────┘                                           │
│         │                                                    │
│         ▼                                                    │
│  ┌──────────────┐                                           │
│  │    Event     │ ─── "Fact of what happened"               │
│  └──────┬───────┘                                           │
│         │                                                    │
│         └────────────────┐                                  │
│                          │                                  │
└──────────────────────────┼──────────────────────────────────┘
                           │
                           │ Event Published
                           │
┌──────────────────────────▼──────────────────────────────────┐
│                    QUERY SIDE (Read)                         │
│                                                              │
│  ┌──────────────┐                                           │
│  │EventHandler  │ ─── "Reacts to events"                    │
│  │(Projection)  │                                           │
│  └──────┬───────┘                                           │
│         │                                                    │
│         ▼                                                    │
│  ┌──────────────┐                                           │
│  │  Repository  │ ─── "Saves to database"                   │
│  └──────┬───────┘                                           │
│         │                                                    │
│         ▼                                                    │
│  ┌──────────────┐                                           │
│  │  MySQL DB    │ ─── "Current state for queries"           │
│  └──────────────┘                                           │
│                                                              │
└──────────────────────────────────────────────────────────────┘
```

---

## 🎯 Key Takeaways

1. **Write Path (Commands):**
   - Goes through: Controller → CommandGateway → Aggregate → Event → EventHandler → Database
   - Complex but provides validation, audit trail, and consistency

2. **Read Path (Queries):**
   - Goes directly: Controller → Repository → Database
   - Simple and fast because no business logic needed

3. **Two Databases:**
   - Event Store: Complete history (all events)
   - MySQL: Current state (for fast queries)

4. **Event-Driven:**
   - Aggregates emit events
   - Multiple handlers can react
   - Loose coupling between components

---

Print this diagram and use it during your interview! 🚀
