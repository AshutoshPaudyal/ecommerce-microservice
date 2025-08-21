# 🛒 E-Commerce Microservice Application

This repository contains a **full-fledged e-commerce system** built using a **microservices architecture**.  
It demonstrates modern distributed system practices including **service discovery, API Gateway, inter-service communication (REST, gRPC, Kafka), fault tolerance, and centralized configuration**.

---

### 🔹 Services

- **API Gateway (`api-gateway`)**  
  - Single entry point for all client requests  
  - Routes requests to respective microservices  
  - Handles cross-cutting concerns (security, logging, etc.)  
  - Built with **Spring Cloud Gateway**  
  - Secured with **OAuth2/JWT**

- **Discovery Server (`discovery-server`)**  
  - Service registry using **Spring Cloud Netflix Eureka**  
  - All services register here to enable dynamic discovery and communication

- **Product Service (`product-service`)**  
  - Manages the **product catalog**  
  - CRUD operations for products  
  - Persists data in **MongoDB**

- **Order Service (`order-service`)**  
  - Manages **customer orders**  
  - Uses **gRPC** to communicate with the Inventory Service for stock validation  
  - Persists data in **PostgreSQL**  
  - Fault tolerance with **Resilience4j** (Circuit Breaker, Retry, TimeLimiter)  
  - Publishes **OrderPlacedEvent** to Kafka upon successful order placement

- **Inventory Service (`inventory-service`)**  
  - Manages **stock levels**  
  - Exposes a **gRPC API** for order validation and updates  
  - Persists data in **PostgreSQL**

- **Notification Service (`notification-service`)**  
  - Message-driven service listening for **OrderPlacedEvent** from Kafka  
  - Simulates sending user notifications (e.g., email)

---

## ⚙️ Technology Stack

| Component              | Technology                                                                 |
|-------------------------|-----------------------------------------------------------------------------|
| **Backend Framework**  | Java 17, Spring Boot 3                                                     |
| **Microservice Patterns** | Spring Cloud (Gateway, Netflix Eureka), Resilience4j (Circuit Breaker, Retry) |
| **Databases**          | PostgreSQL (Orders & Inventory), MongoDB (Products)                        |
| **Communication**      | REST API, gRPC (Order → Inventory), Apache Kafka (Async Events)            |
| **Security**           | Spring Security, OAuth2, JWT (Keycloak Integration)                        |
| **Build & Containers** | Maven, Docker, Jib                                                         |
| **Testing**            | JUnit 5, Testcontainers                                                    |

---

## 📂 Project Structure (High-Level)

