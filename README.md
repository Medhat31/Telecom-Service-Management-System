# Telecom Service Management System

A RESTful backend system inspired by TM Forum standards for telecom service ordering and service activation management.

This project demonstrates how telecom operators manage service requests from order submission through activation using industry-inspired APIs and workflows.

## Overview

The Telecom Service Management System simulates a telecom operator environment where customers can order telecom services and those services progress through an activation lifecycle.

The project is inspired by:

- TMF641 Service Ordering Management API
- TMF640 Service Activation and Configuration API

This is **not a full TM Forum implementation**, but an educational and professional backend project that follows telecom industry concepts and best practices.

## Features

### Service Ordering

- Create service orders
- Retrieve service orders
- Update service orders
- Track order status
- Manage order lifecycle

### Service Activation

- Activate ordered services
- Configure service activation details
- Retrieve activation information
- Update activation status
- Manage activation lifecycle

### RESTful API Design

- Resource-oriented architecture
- JSON request/response format
- Layered application structure
- DAO pattern implementation
- Separation of concerns

## Architecture

The project follows a layered architecture:

```text
Controller Layer
       │
       ▼
Service Layer
       │
       ▼
DAO Layer
       │
       ▼
Database
```

### Main Components

#### Service Ordering Module

Responsible for:

- Order creation
- Order retrieval
- Order updates
- Order lifecycle management

#### Service Activation Module

Responsible for:

- Service activation
- Configuration management
- Activation status tracking
- Activation lifecycle management

## Technologies Used

- Java
- Jakarta Servlet API
- Maven
- JDBC
- MySQL
- RESTful APIs
- JSON

## Project Structure

```text
src/
├── controller/
│   ├── ServiceOrderServlet.java
│   └── ServiceActivationServlet.java
│
├── dao/
│   ├── ServiceOrderDAO.java
│   └── ServiceActivationDAO.java
│
├── model/
│   ├── ServiceOrder.java
│   └── ServiceActivation.java
│
└── util/
```

## API Endpoints

### Service Orders

| Method | Endpoint | Description |
|----------|------------|-------------|
| POST | /serviceOrders | Create a new service order |
| GET | /serviceOrders | Retrieve all orders |
| GET | /serviceOrders/{id} | Retrieve order by ID |
| PUT | /serviceOrders/{id} | Update order |

### Service Activations

| Method | Endpoint | Description |
|----------|------------|-------------|
| POST | /serviceActivations | Activate a service |
| GET | /serviceActivations | Retrieve activations |
| GET | /serviceActivations/{id} | Retrieve activation by ID |
| PUT | /serviceActivations/{id} | Update activation |

## Example Workflow

```text
Customer
    │
    ▼
Create Service Order
    │
    ▼
Order Accepted
    │
    ▼
Service Activation Request
    │
    ▼
Service Activated
    │
    ▼
Activation Completed
```

## Installation

### Prerequisites

- Java 17+
- Maven
- MySQL
- Apache Tomcat 10+

### Clone Repository

```bash
git clone git@github.com:Medhat31/Telecom-Service-Management-System.git
cd Telecom-Service-Management-System
```

### Configure Database

Update database credentials in the configuration file.

```properties
db.url=jdbc:mysql://localhost:3306/telecom_db
db.username=root
db.password=your_password
```

### Build Project

```bash
mvn clean install
```

### Deploy

Deploy the generated WAR file to Apache Tomcat.

## Sample Request

### Create Service Order

```http
POST /serviceOrders
Content-Type: application/json
```

```json
{
  "customerId": "1001",
  "serviceType": "Mobile Data",
  "description": "5G Data Package"
}
```

### Response

```json
{
  "id": 1,
  "status": "Acknowledged"
}
```

## Educational Objectives

This project demonstrates:

- Telecom business processes
- TM Forum-inspired API design
- Enterprise Java backend development
- REST API implementation
- Database integration
- Layered software architecture

## Future Enhancements

- Authentication and authorization
- Swagger/OpenAPI documentation
- Docker deployment
- Event-driven activation workflow
- Notification services
- Frontend dashboard
- Full TM Forum resource modeling

## Team

### Group 5

Telecom Service Management System

Developed as an academic and professional telecom backend project inspired by TM Forum standards.

## License

This project is intended for educational and learning purposes.
