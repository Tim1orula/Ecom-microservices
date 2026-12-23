E-commerce Microservices Platform

A distributed e-commerce backend built with Java, Spring Boot and Spring Cloud. The system is organized into independent microservices responsible for customer management, product inventory, order processing and payment processing.

The services communicate through synchronous REST APIs and asynchronous event-driven messaging using RabbitMQ. Service discovery and centralized routing are handled by Eureka Server and Spring Cloud Gateway.

Architecture

The platform consists of six independent services:

Service| Responsibility| Port
Customer Service| Customer registration and management| 8081
Payment Service| Payment processing and payment status management| 8082
Inventory Service| Product and stock management| 8083
Order Service| Order creation and lifecycle management| 8084
API Gateway| Central entry point for client requests| 9090
Eureka Server| Service registration and discovery| 8761

Technology Stack

- Language: Java 21
- Framework: Spring Boot 4.2.0
- Microservices: Spring Cloud 2026.0.0
- Service Discovery: Netflix Eureka
- API Gateway: Spring Cloud Gateway
- Database: MariaDB
- Persistence: Spring Data JPA / Hibernate
- Inter-service Communication: REST APIs
- Message Broker: RabbitMQ
- API Documentation: Springdoc OpenAPI
- Monitoring: Spring Boot Actuator and Prometheus
- Distributed Tracing: Micrometer Tracing and OpenTelemetry
- Version Control: Git and GitHub

Project Structure

ecommerce-microservices/
│
├── api-gateway/
├── customer-service/
├── database/
├── eureka-server/
├── inventory-service/
├── order-service/
├── payment-service/
│
├── .env.example
├── .gitignore
└── README.md

Each service is maintained as an independent Spring Boot application with its own configuration and dependencies.

Architecture and Communication

The system combines two communication approaches:

1. Synchronous communication

REST APIs are used when a service needs an immediate response from another service.

2. Asynchronous communication

RabbitMQ handles event-driven communication between services. This reduces direct dependencies and allows services to react to events independently.

Order Processing Workflow

The system implements the Saga Choreography pattern for distributed order processing.

The general workflow is:

1. A customer submits an order.
2. Order Service validates the customer and creates the order.
3. Order Service publishes an "OrderCreated" event.
4. Inventory Service processes the event and attempts to reserve stock.
5. Inventory Service publishes an inventory reservation result.
6. Order Service requests payment after successful stock reservation.
7. Payment Service processes the payment request.
8. Payment Service publishes a payment result.
9. Order Service updates the final order status.
10. If payment fails, Inventory Service releases the reserved stock.

Each service manages its own business responsibilities and participates in the workflow through events.

Service Discovery and Routing

Eureka Server maintains the registry of available microservices.

The API Gateway provides a centralized entry point for external requests and routes them to the appropriate services.

Monitoring and Observability

The project includes an observability setup based on:

- Spring Boot Actuator for application metrics.
- Micrometer with Prometheus for metrics collection.
- OpenTelemetry-based tracing integration.
- Jaeger for distributed trace visualization.
- RabbitMQ metrics for message broker monitoring.

Configuration

Application-specific configuration and credentials should be supplied through environment variables.

Use ".env.example" as a reference for the required configuration.

Do not commit actual passwords, database credentials, JWT secrets or other sensitive configuration values.

Running the Project

The general startup order is:

1. Start MariaDB.
2. Start RabbitMQ.
3. Start Eureka Server.
4. Start Customer, Inventory and Payment Services.
5. Start Order Service.
6. Start API Gateway.

Ensure each service has the correct database, RabbitMQ and Eureka configuration before starting it.

Project Goals

- Apply microservices architecture principles.
- Implement service discovery and API routing.
- Explore synchronous and asynchronous communication.
- Implement distributed transactions using Saga choreography.
- Handle failures and compensating actions.
- Apply monitoring and distributed tracing.
- Develop a maintainable, independently deployable backend system