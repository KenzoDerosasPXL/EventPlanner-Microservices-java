# Architecture

![EventPlanner Architecture](https://github.com/user-attachments/assets/98b33662-ef1b-42dc-851e-c651e75f810b)

## Description

This diagram illustrates the architecture of the **EventPlanner** application. The system is built using a microservices approach and consists of the following components:

- **Angular Web App (SPA)**: Handles the user interface and interacts with backend services via REST. Uses an AuthService to manage user roles locally.

- **API Gateway**: Routes REST requests from the frontend to the appropriate microservices. Can also provide central logging, authentication, or request aggregation if needed.

- **EventService**: Manages events (create, update, cancel, list). Publishes important events (`EventCreated`, `EventUpdated`, `EventCancelled`) to the Event Bus. Owns its own database for event data.

- **RegistrationService**: Manages registrations and cancellations, tracks available seats, and enforces business rules.  
  - Uses **OpenFeign** to call **EventService API** synchronously when a user registers, to check event existence, active status, and capacity.  
  - Listens to the **Event Bus** via its **EventProcessor** to react asynchronously to events like `EventCancelled` or `EVENT_CAPACITY_UPDATED` (e.g., to handle overflow or trigger alerts).  
  - Has its own database for registrations.

- **ReviewService**: Manages feedback and ratings for events. Listens to the Event Bus via its EventProcessor to prepare or update feedback when events are created or cancelled. Uses its own database.

- **Event Bus (Kafka/RabbitMQ)**: Facilitates asynchronous communication between microservices. Events published by EventService are consumed by RegistrationService, ReviewService, and optionally an Admin/Webhook service.

- **Admin/Webhook Service (optional)**: Listens to events from the Event Bus to collect logs, metrics, and observability information. Can provide a dashboard for monitoring system health and activity.

### Communication Flow

1. The **Angular frontend** sends REST requests directly to the services or via the **API Gateway**.
2. **RegistrationService** uses **OpenFeign** to call **EventService API** synchronously when checking live event data during user registration.
3. **EventService** publishes events to the **Event Bus** when events are created, updated, or cancelled.
4. **RegistrationService** and **ReviewService** have **EventProcessors** that consume these events asynchronously and update their internal databases or trigger business logic accordingly.
5. **Admin/Webhook Service** (if implemented) can also consume these events to provide observability, logging, or notifications.
6. No events are sent back to EventService; the Event Bus is one-way for event distribution. Consumers act independently.

This architecture ensures that each microservice is independent, scalable, and loosely coupled, while still maintaining consistency through asynchronous event-driven communication.
