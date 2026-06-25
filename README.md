# 🏨 StayScape — Airbnb Hotel Management & Booking System

[![Spring Boot](https://img.shields.io/badge/Spring%20Boot-3.x-brightgreen?style=flat-square&logo=spring-boot)](https://spring.io/projects/spring-boot)
[![Java](https://img.shields.io/badge/Java-17+-orange?style=flat-square&logo=java)](https://www.oracle.com/java/)
[![PostgreSQL](https://img.shields.io/badge/PostgreSQL-14+-blue?style=flat-square&logo=postgresql)](https://www.postgresql.org/)
[![React](https://img.shields.io/badge/React-18-61DAFB?style=flat-square&logo=react)](https://react.dev/)
[![TypeScript](https://img.shields.io/badge/TypeScript-5.x-3178C6?style=flat-square&logo=typescript)](https://www.typescriptlang.org/)
[![Redis](https://img.shields.io/badge/Redis-Caching-DC382D?style=flat-square&logo=redis)](https://redis.io/)
[![Stripe](https://img.shields.io/badge/Stripe-Payments-blueviolet?style=flat-square&logo=stripe)](https://stripe.com/)
[![Docker](https://img.shields.io/badge/Docker-Containerized-2496ED?style=flat-square&logo=docker)](https://www.docker.com/)
[![Spring AI](https://img.shields.io/badge/Spring%20AI-RAG%20Chatbot-6DB33F?style=flat-square&logo=spring)](https://spring.io/projects/spring-ai)
![Visitors](https://api.visitorbadge.io/api/visitors?path=https%3A%2F%2Fgithub.com%2FARONAGENT%2FAirBnb_App_SpringBoot&label=Visitors&countColor=%23263759&style=flat-square)
[![GitHub issues](https://img.shields.io/github/issues/ARONAGENT/AirBnb_App_SpringBoot?style=flat-square)](https://github.com/ARONAGENT/AirBnb_App_SpringBoot/issues)
[![License](https://img.shields.io/badge/License-Proprietary-red?style=flat-square)](#-license)

> *"The best way to predict the future is to implement it."* — Alan Kay

---

## 📋 Overview

A robust, enterprise-grade hotel management and booking platform designed to handle **10,000+ hotels** with optimized dynamic pricing strategies. This system implements a monolithic architecture featuring an advanced **HotelMinPrice strategy** that efficiently manages **900,000+ records** (90 days × 10,000 hotels) for lightning-fast search operations.

Built with modern software engineering principles, this application showcases JWT authentication, role-based access control, real-time payment processing with Stripe webhooks, Decorator pattern for flexible pricing, comprehensive inventory management, intelligent cancellation policies, an AI-powered chatbot using RAG + pgvector, gamification with XP & leaderboards, real-time WebSocket communities, and a fully responsive React + TypeScript frontend.

### 🎯 Key Highlights

- 🔐 **Secure Authentication** — JWT-based authentication with role-based access control (RBAC)
- 💰 **Dynamic Pricing Engine** — Decorator pattern for seasonal, occupancy, holiday & custom strategies
- 💳 **Payment Integration** — Stripe Checkout & webhook integration for real-time payment processing
- 📊 **Optimized Search** — HotelMinPrice strategy for sub-15ms queries across massive datasets
- ⚡ **Redis Caching** — Sub-2ms repeated API calls with TTL-based cache eviction
- 🤖 **AI Chatbot (RAG)** — Spring AI + pgvector cosine similarity for accurate hotel recommendations
- 🎮 **XP Gamification** — Earn XP for bookings, reviews, and referrals; compete on leaderboards
- 💬 **Real-Time Communities** — WebSocket + STOMP protocol for live travel community chat
- 🏢 **Inventory Management** — Comprehensive room availability, booking, and admin management
- 📝 **API Documentation** — Interactive Swagger UI for seamless API exploration
- 🐳 **Fully Containerised** — Docker Compose setup for consistent deployment

---

## ✨ Features

### Core Functionality
- **User Management** — Complete user registration, authentication, and profile management
- **Hotel Operations** — CRUD operations for hotels with manager-specific access control
- **Room Management** — Dynamic room creation, updates, and inventory tracking
- **Booking System** — End-to-end booking flow with availability checks and conflict resolution
- **Payment Processing** — Secure payment handling via Stripe with webhook confirmation
- **Cancellation Management** — Flexible cancellation policies with automated refund processing
- **Dynamic Pricing** — Multiple pricing strategies using Decorator pattern
- **Reviews & Ratings** — Verified-booking-only reviews with auto-updating average ratings
- **AI Chatbot** — RAG-powered chatbot grounded in real hotel data using pgvector
- **Gamification** — XP rewards for bookings, reviews, and referrals with a global leaderboard
- **Host Approval Workflow** — Structured approval for managers with hotel activation gates
- **Email Notifications** — Transactional emails for registration, booking, cancellation & refunds
- **Real-Time Chat** — WebSocket communities for sharing travel tips and experiences

### Technical Features
- **Scalable Architecture** — Monolithic design optimised for 10,000+ hotels
- **Performance Optimisation** — Efficient algorithms handling 900K+ price records (8–15 ms)
- **Real-time Updates** — Webhook-based payment status synchronisation
- **Data Validation** — Comprehensive input validation at all API endpoints
- **API Documentation** — Auto-generated Swagger documentation
- **Error Handling** — Graceful error handling with meaningful responses
- **Role-Based UI** — Separate dashboards for Guest, User, Manager, and Admin roles

---

## 🔥 StayScape Interface

<img width="1919" height="1079" alt="image" src="https://github.com/user-attachments/assets/3a116e53-cbea-40a2-ba8a-9a0bf0f2b1a8" />

## 🕸️ Prompt Based Booking Demo

https://github.com/user-attachments/assets/61ef0431-c2b5-47ef-96bc-99ab724669eb

---

## 🖥️ Application Screenshots

### Authentication

| # | Screenshot | Description |
|---|------------|-------------|
| 1 | <img width="1919" height="1079" alt="image" src="https://github.com/user-attachments/assets/7b19cde7-dbb0-43e5-b3b6-5539e8fe1bb8" />| **Login Page** — Secure JWT-based authentication portal for all user roles |
| 2 | ![Handles Input Validation](https://github.com/user-attachments/assets/2ec6b1b6-c735-4391-9351-2d8ab3819619) | **Input Validation** — Robust request validation with descriptive error messages |
| 3 | <img width="1918" height="1074" alt="image" src="https://github.com/user-attachments/assets/4a4fb281-5ce5-4151-9857-50763d111876" />| **User Signup** — User registration flow |
| 4 | ![Login the User to Get Access the Token](https://github.com/user-attachments/assets/de9d6a8d-7b51-4510-80c0-503a0fd0f016) | **API Login** — JWT token generation on authentication |

---

### 🔍 Hotel Search & Discovery

| # | Screenshot | Description |
|---|------------|-------------|
| 5 | <img width="1263" height="1075" alt="image" src="https://github.com/user-attachments/assets/756f6f8e-de56-4e3e-b1b3-c7a9c9055816" />| **Hotel Search** — City, date, and room-count based search powered by HotelMinPrice strategy with sub-15ms response times |
| 6 | <img width="1917" height="1079" alt="image" src="https://github.com/user-attachments/assets/dcf93f47-c4b9-446e-a20a-64e05bd2d13d" />| **Hotel Details** — Full hotel profile including amenities, ratings, room types, pricing, and availability calendar |

---

### 📅 Booking

| # | Screenshot | Description |
|---|------------|-------------|
| 7 | <img width="1068" height="470" alt="image" src="https://github.com/user-attachments/assets/5f113fc0-ae60-4843-86da-8ebce2c0a809" />| **Booking Section** — End-to-end booking flow covering reservation, guest addition, payment, and confirmation states |
| 8 | ![Payment Status Of Bookings Flow](https://github.com/user-attachments/assets/7368afde-735e-4706-a6ba-6fcc87eca0b9) | **Payment Status** — Booking payment status with Stripe integration |
| 9 | ![Stripe Payment Confirm Status](https://github.com/user-attachments/assets/75da3b55-d39d-4dcd-979a-e5bcc376533f) | **Stripe Confirmation** — Payment verification via Stripe webhook |

---

### 🧭 Dashboards

| # | Screenshot | Description |
|---|------------|-------------|
| 10 | <img width="1483" height="634" alt="image" src="https://github.com/user-attachments/assets/76f62050-df22-4976-b491-e02d00c8f965" />| **Guest Dashboard** — Discover hotels, explore search results, and access community features without a full account |
| 11 |<img width="1425" height="982" alt="image" src="https://github.com/user-attachments/assets/17fb514d-51da-44f5-b452-ca37db2b7874" />| **User Dashboard** — Overview of active bookings, past stays, XP progress, reviews, and profile management |
| 12 |<img width="1909" height="1079" alt="image" src="https://github.com/user-attachments/assets/95c595d4-e808-457a-af44-772295044754" />| **Manager Dashboard** — Hotel and room management, inventory view, pricing strategy controls, booking & revenue reports |
| 13 | <img width="1092" height="500" alt="image" src="https://github.com/user-attachments/assets/5369b766-26ac-4f9b-93ba-341b68b353df" />| **Admin Dashboard** — Platform-wide oversight including host approvals, hotel activation, revenue analytics, and user management |

---

### 💰 Dynamic Pricing

| # | Screenshot | Description |
|---|------------|-------------|
| 14 | <img width="1179" height="663" alt="image" src="https://github.com/user-attachments/assets/b90f711d-70fa-4ffc-8fdf-43e8303b8a02" />| **Dynamic Pricing Dashboard** — Decorator-based pricing engine with seasonal, occupancy, holiday, and custom multipliers over a 90-day precomputed window. Managers create and assign strategies via the admin API |
| 15 | ![create Hotel By Hotel Manager](https://github.com/user-attachments/assets/023c9563-5224-44b5-a62c-f825c2c8db55) | **Create Hotel** — Hotel creation by manager |
| 16 | ![Update Hotel Info Put Mapping](https://github.com/user-attachments/assets/a1b5fca9-497d-4233-89b3-7edd1f74d263) | **Update Hotel** — Modify hotel details |
| 17 | ![Create Room for Hotel with id 1](https://github.com/user-attachments/assets/f35fd767-e5e9-40d5-881b-120e166b1ad5) | **Create Room** — Room setup under a hotel |
| 18 | ![Update Hotel Room Info](https://github.com/user-attachments/assets/aa604d8d-8777-4841-b38e-a409c20ee5aa) | **Update Room** — Room modifications |
| 19 | ![Inventory View of Room Database](https://github.com/user-attachments/assets/cb2f35bf-8d16-43f8-915d-673fd530607a) | **Inventory View** — Database-level inventory overview |

---

### 🤖 AI Booking Interface

| # | Screenshot | Description |
|---|------------|-------------|
| 20 | <img width="1143" height="675" alt="image" src="https://github.com/user-attachments/assets/0fea9476-a85e-401f-8836-bdbb7251726d" />| **AI Booking Interface** — Spring AI chatbot powered by RAG + pgvector. User queries are converted to embeddings, matched against hotel data using cosine similarity, and answered with LLM-generated responses grounded in real listings |

---

### 🏆 Gamification & Leaderboard

| # | Screenshot | Description |
|---|------------|-------------|
| 21 |<img width="1408" height="944" alt="image" src="https://github.com/user-attachments/assets/65dd3da1-4d64-4038-a823-8bb65bff2a06" />| **Leaderboard** — Global XP-based leaderboard ranking users by bookings, reviews, and referrals. Cached for performance and refreshed after each confirmed booking |

---

# Pending ...
### 💬 Communities

| # | Screenshot | Description |
|---|------------|-------------|
| 23 | ![Communities Dashboard](<!-- ADD: Communities Dashboard screenshot -->) | **Communities Dashboard** — Real-time travel communities using WebSocket + STOMP. Users share tips and reviews; managers post live announcements. Messages arrive instantly without page reload |

---

### 🗄️ Database & ER Diagram

| # | Screenshot | Description |
|---|------------|-------------|
| 24 |<img width="1485" height="1600" alt="image" src="https://github.com/user-attachments/assets/bd4a0baa-acd0-4c4c-a0e9-f7836e630bbc" />
| **ER Diagram** — Full database schema |
| 25 | ![Get Hotel By ID](https://github.com/user-attachments/assets/796ddbf9-2ef8-4bc3-a821-fbbb3edff68c) | **Get Hotel** — Hotel detail retrieval |

---

## 🎥 Video Demonstrations

### Hotel Activation & Inventory Creation
Complete hotel activation process and annual inventory setup (365 days)

https://github.com/user-attachments/assets/8455f206-9942-4fa8-a631-ed89ba7fb948

---

### End-to-End Booking Flow
Full booking demonstration from search to Stripe payment confirmation

https://github.com/user-attachments/assets/52312b78-292f-4bfd-bd1a-164d6b09dab9

---

### Dynamic Pricing Workflow — Decorator Pattern
Every room's 90-day pricing update strategies in action

https://github.com/user-attachments/assets/43f68082-e5ad-4441-adf0-93b52420a1d5

---

## 🛠️ Technologies

### Tech Stack

| Technology | Version | Purpose |
|------------|---------|---------|
| **Java** | 17+ | Core programming language |
| **Spring Boot** | 3.x | Application framework |
| **Spring Security** | 6.x | Authentication & authorisation |
| **Spring Data JPA** | 3.x | Data persistence layer |
| **Spring AI** | Latest | RAG chatbot & vector search |
| **PostgreSQL** | 14+ | Primary database |
| **pgvector** | Latest | Vector similarity search |
| **Redis** | Latest | Caching layer (sub-2ms hits) |
| **Hibernate** | 6.x | ORM framework |
| **JWT** | Latest | Token-based authentication |
| **Stripe API** | Latest | Payment processing |
| **WebSocket / STOMP** | Latest | Real-time community chat |
| **React** | 18 | Frontend framework |
| **TypeScript** | 5.x | Type-safe frontend |
| **Swagger / OpenAPI** | 3.x | API documentation |
| **Docker / Compose** | Latest | Containerised deployment |
| **Maven** | 3.8+ | Dependency management |
| **Lombok** | Latest | Boilerplate reduction |
| **Jackson** | Latest | JSON processing |

### Architecture Patterns
- **Monolithic Architecture** — Unified deployment model optimised for scale
- **Repository Pattern** — Data access abstraction
- **Decorator Pattern** — Flexible, composable pricing strategies
- **Service Layer Pattern** — Business logic separation
- **DTO Pattern** — Data transfer optimisation
- **RAG Pattern** — Retrieval-Augmented Generation for AI chatbot

---

## 📐 System Architecture

```
┌─────────────────────────────────────────────────────────────┐
│                     React + TypeScript Frontend              │
│   Search │ Booking │ Dashboard │ Leaderboard │ Community     │
└──────────────────────────┬──────────────────────────────────┘
                           │ REST / WebSocket
┌──────────────────────────▼──────────────────────────────────┐
│               Spring Boot Application (Monolith)             │
│  Auth │ Hotels │ Rooms │ Bookings │ Payments │ AI │ XP       │
└────┬──────────┬────────────┬───────────────┬────────────────┘
     │          │            │               │
┌────▼───┐  ┌──▼─────┐  ┌───▼──────┐  ┌────▼────────┐
│  PgSQL │  │ Redis  │  │  Stripe  │  │  Spring AI  │
│+pgvect.│  │ Cache  │  │ Webhooks │  │  + pgvector │
└────────┘  └────────┘  └──────────┘  └─────────────┘
```

---

## 🚀 Installation

### Prerequisites

Ensure you have the following installed:
- Java 17 or higher
- Maven 3.8+
- PostgreSQL 14+ with pgvector extension
- Redis
- Docker & Docker Compose (optional but recommended)
- Git
- Stripe Account (for payment processing)

### Option A — Docker Compose (Recommended)

```bash
# Clone the repository
git clone https://github.com/ARONAGENT/AirBnb_App_SpringBoot.git
cd AirBnb_App_SpringBoot

# Start all services (Spring Boot + PostgreSQL + Redis)
docker-compose up --build
```

### Option B — Manual Setup

1. **Clone the repository**
   ```bash
   git clone https://github.com/ARONAGENT/AirBnb_App_SpringBoot.git
   cd AirBnb_App_SpringBoot
   ```

2. **Configure Database**
   ```sql
   CREATE DATABASE airbnb_db;
   -- Enable pgvector extension
   CREATE EXTENSION IF NOT EXISTS vector;
   ```

3. **Configure Application Properties**

   Update `src/main/resources/application.properties`:
   ```properties
   # Database Configuration
   spring.datasource.url=jdbc:postgresql://localhost:5432/airbnb_db
   spring.datasource.username=your_username
   spring.datasource.password=your_password

   # JWT Configuration
   jwt.secret=your_secret_key
   jwt.expiration=86400000

   # Redis Configuration
   spring.redis.host=localhost
   spring.redis.port=6379

   # Stripe Configuration
   stripe.api.key=your_stripe_secret_key
   stripe.webhook.secret=your_webhook_secret

   # Spring AI Configuration
   spring.ai.openai.api-key=your_openai_api_key
   ```

4. **Build and Run**
   ```bash
   mvn clean install
   mvn spring-boot:run
   ```

5. **Access the Application**
   - API Base URL: `http://localhost:8080`
   - Swagger UI: `http://localhost:8080/swagger-ui.html`
   - Frontend: `http://localhost:3000` (run React app separately)

---

## 💻 API Reference

### Authentication
```bash
POST /api/auth/signup          # Register user
POST /api/auth/login           # Login and receive JWT
POST /api/auth/refresh         # Refresh access token
```

### Hotel Management
```bash
POST   /api/hotels             # Create hotel (Manager only)
GET    /api/hotels/{id}        # Get hotel by ID
PUT    /api/hotels/{id}        # Update hotel
DELETE /api/hotels/{id}        # Delete hotel
POST   /api/hotels/{id}/activate  # Activate hotel (Admin only)
```

### Room Management
```bash
POST /api/hotels/{hotelId}/rooms   # Create room
PUT  /api/rooms/{id}               # Update room
GET  /api/rooms/inventory          # Get room inventory
```

### Booking Management
```bash
POST /api/bookings                 # Create booking
GET  /api/bookings/{id}            # Get booking status
PUT  /api/bookings/{id}/cancel     # Cancel booking
GET  /api/bookings/my              # Get current user's bookings
```

### Search
```bash
GET /api/search?city=&checkIn=&checkOut=&rooms=   # Hotel search
```

### Payment
```bash
POST /api/payments/webhook         # Stripe webhook endpoint
```

### Admin
```bash
GET  /api/admin/hosts/pending      # Pending host approvals
PUT  /api/admin/hosts/{id}/approve # Approve host
GET  /api/admin/reports            # Revenue and occupancy reports
```

### AI Chatbot
```bash
POST /api/chat                     # Query the AI chatbot
```

### Communities
```bash
GET  /api/communities              # List communities
POST /api/communities              # Create community
WS   /ws/chat                      # WebSocket endpoint (STOMP)
```

### Reviews
```bash
POST /api/hotels/{id}/reviews      # Post a review (verified bookings only)
GET  /api/hotels/{id}/reviews      # Get hotel reviews
PUT  /api/reviews/{id}             # Edit your review
DELETE /api/reviews/{id}           # Delete your review
```

### Leaderboard & XP
```bash
GET /api/leaderboard               # Global XP leaderboard
GET /api/users/me/xp               # Current user XP and stats
```

### Example Request

**User Registration:**
```json
POST /api/auth/signup
Content-Type: application/json

{
  "username": "john_doe",
  "email": "john@example.com",
  "password": "SecurePass123!",
  "role": "USER"
}
```

**Hotel Search:**
```
GET /api/search?city=Mumbai&checkIn=2025-08-01&checkOut=2025-08-05&rooms=2
```

For complete API documentation, visit **Swagger UI** after running the application at `http://localhost:8080/swagger-ui.html`.

---

## 🔑 Role-Based Access Control

| Feature | GUEST | USER | HOTEL_MANAGER | ADMIN |
|---------|:-----:|:----:|:-------------:|:-----:|
| Browse & Search Hotels | ✅ | ✅ | ✅ | ✅ |
| Create Booking | ❌ | ✅ | ✅ | ✅ |
| Post Reviews | ❌ | ✅ | ✅ | ✅ |
| Earn XP & Leaderboard | ❌ | ✅ | ✅ | ✅ |
| Join Communities | ✅ | ✅ | ✅ | ✅ |
| Manage Hotels & Rooms | ❌ | ❌ | ✅ | ✅ |
| Configure Pricing Strategy | ❌ | ❌ | ✅ | ✅ |
| Approve Host Requests | ❌ | ❌ | ❌ | ✅ |
| Activate Hotels | ❌ | ❌ | ❌ | ✅ |
| View Platform Reports | ❌ | ❌ | ✅ | ✅ |

---

## 🏗️ Implemented Features In Detail

### A. Hotel Search with HotelMinPrice
The search API takes city, dates, and room count and returns results using precomputed HotelMinPrice data. This bypasses real-time inventory aggregation and gives indexed lookups directly. Response times sit consistently around **8–15 ms**, with hotel details, amenities, ratings, and minimum nightly price all returned in a single call.

### B. End-to-End Booking with Stripe
Bookings move through **reservation → guest addition → payment → confirmation** states. Stripe Checkout handles PCI-compliant card processing, and webhook events update booking status automatically. Inventory is locked during the transaction to prevent double reservations, and the Stripe Refund API processes cancellation refunds without manual intervention.

### C. Dynamic Pricing Engine
The pricing engine applies Decorator-based multipliers — seasonal, occupancy, holiday, and custom — over a 90-day precomputed window. Hotel managers can create and assign strategies through the admin API. Updates can be triggered manually or via the nightly scheduled job.

### D. JWT Authentication and RBAC
Spring Security with JWT provides stateless auth across all protected endpoints. Users get an access token on login; refresh tokens are stored in cookies. Three roles supported: **GUEST, USER,** and **HOTEL_MANAGER** (plus ADMIN).

### E. Redis Caching
Redis caches hotel search results, hotel details, and inventory data. TTL-based expiration keeps data consistent, and cache eviction fires automatically on updates. This cuts database load significantly and keeps repeated API calls **under 2 ms**.

### F. XP Gamification and Leaderboard
Users earn XP for completed bookings, posted reviews, and referrals. XP totals and a list of visited places are tracked in the user profile. A global leaderboard ranks users by XP and travel activity, cached for fast access and refreshed after each confirmed booking.

### G. Admin Panel
Hotel managers can create and manage hotels, rooms, and inventory entirely through admin APIs. Inventory is auto-generated for future dates. The admin panel also surfaces booking, revenue, and occupancy reports. All data can be updated live without a system restart.

### H. Cancellation and Refund Management
Each hotel sets its own cancellation policy with refund percentages tied to days before check-in. When a booking is cancelled, the system calculates the refund amount automatically, calls the Stripe Refund API, and restores inventory to available state.

### I. Reviews and Ratings
Only users with confirmed bookings can post reviews. Reviews include a star rating and comments, and authors can edit or delete their own entries. Per-hotel average ratings and review counts update automatically and feed into search ranking and recommendation logic.

### J. Spring AI Chatbot with RAG and pgvector
The chatbot converts user queries into embeddings and matches them against stored hotel data using pgvector's cosine similarity search. Matched documents are added to the prompt context before the LLM generates a response, keeping answers **accurate and grounded in real hotel data**.

### K. Host Approval, Custom Strategy & Hotel Activation
The platform incorporates a structured approval workflow for users applying to become hosts (managers), ensuring authenticity and quality standards are maintained. Once approved, managers can configure custom strategies such as dynamic pricing and personalised offerings. Hotels remain inactive until verified and approved by the platform authority.

### L. Email Notifications
Transactional emails fire automatically for registration, login alerts, booking confirmation, cancellation, and refunds. Each email includes relevant booking details and is triggered by system events rather than scheduled polling.

### M. Real-Time WebSocket Chat
Users can join travel communities and chat in real time using WebSocket with the STOMP protocol. Messages arrive instantly without page reload. Communities support sharing travel tips, reviews, and plans, adding a social layer to the booking experience.

### N. React and TypeScript Frontend
The frontend is built in **React 18 with TypeScript** for type safety across all components. Pages cover search, booking, dashboard, leaderboard, community, and admin workflows. All UI communicates with REST APIs and the interface is fully responsive across modern browsers.

### O. Intelligent Hotel Recommendations
The platform provides personalised hotel recommendations by analysing user reviews and past booking behaviour. By understanding user preferences, travel patterns, and feedback shared by other guests, the system suggests hotels that best match individual needs.

### P. Community Interaction & Updates
Users and guests can post queries and share travel experiences in dedicated community forums, fostering a collaborative social space. Managers directly post real-time updates and announcements. The system enables interactive discussion, allowing users to reply to posts and engage with community managers directly.

### Q. Docker and Deployment
The system is fully containerised using **Docker and Docker Compose**. Services include the Spring Boot backend, PostgreSQL with pgvector, and Redis. Container-based deployment ensures consistent behaviour across development, staging, and production environments.

---

## 🔮 Future Scope

A few enhancements are currently in progress:

- **Dedicated React pages** for admin hotel management and user profile settings including avatar upload
- **Updated ER diagram** reflecting the community module, XP system, and reviews in their final form
- **Comprehensive README** covering local setup, architecture overview, full API reference, and Docker deployment instructions
- **Extended frontend** with community creation flows, personalised recommendation pages, and enhanced admin analytics dashboards
- **Parallelised nightly pricing batch job** using Spring's `@Async` and thread pool executors — cutting the full 10,000-hotel pricing update from ~33 minutes to **under 5 minutes**

---

## 🤝 Contributing

Contributions are currently not accepted as this is a proprietary project. However, feedback and suggestions are welcome!

If you find any bugs or have feature requests, please open an issue on GitHub.

---

## 📄 License

**Copyright (c) 2025 ROHAN UKE**

```
This project and its source code are the exclusive property of the author.
Unauthorized copying, modification, distribution, or commercial use is strictly prohibited.
Limited use is granted for learning, reviewing, and non-commercial demonstration purposes only.
No warranties are provided; use at your own risk.
For permissions beyond this notice, contact: your-rohanuke1@gmail.com
```

---

## 🙏 Acknowledgments

- **Spring Framework Team** — For the incredible Spring Boot ecosystem
- **Stripe** — For robust payment processing APIs
- **PostgreSQL & pgvector Community** — For the reliable database and vector search extension
- **Redis** — For fast in-memory caching
- **React & TypeScript** — For the modern, type-safe frontend ecosystem
- **Spring AI** — For the RAG pipeline and vector store integration
- **Open Source Community** — For the countless libraries that made this project possible
- **Swagger / OpenAPI** — For excellent API documentation capabilities

---

## 📚 References

1. Talluri, K. T., & van Ryzin, G. J. (2004). *The Theory and Practice of Revenue Management*. Springer.
2. Fowler, M., & Lewis, J. (2014). Microservices: A Definition of This New Architectural Term. martinfowler.com.
3. Spring Framework. (2024). *Spring AI Reference Documentation — RAG Pipeline and Vector Store Integration*. https://docs.spring.io/spring-ai/reference/
4. Spring Framework. (2024). *Spring Boot 3.x Reference Documentation*. https://docs.spring.io/spring-boot/
5. Carlson, J. (2013). *Redis in Action*. Manning Publications.
6. Hamari, J., Koivisto, J., & Sarsa, H. (2014). Does Gamification Work? *HICSS*, pp. 3025–3034.
7. pgvector Contributors. (2024). *Open-Source Vector Similarity Search for PostgreSQL*. https://github.com/pgvector/pgvector
8. Gamma, E., Helm, R., Johnson, R., & Vlissides, J. (1994). *Design Patterns: Elements of Reusable Object-Oriented Software*. Addison-Wesley.
9. Spring Security Team. (2024). *Spring Security 6.x — JWT Authentication and RBAC*. https://docs.spring.io/spring-security/reference/
10. Stripe Inc. (2024). *Stripe Payments API, Checkout Sessions, and Webhooks Documentation*. https://stripe.com/docs/webhooks
11. React Documentation Team. (2024). *React 18 — New Features and Concurrent Rendering*. https://react.dev/
12. Docker Inc. (2024). *Docker and Docker Compose Documentation*. https://docs.docker.com/

---

## 📞 Contact

For any inquiries, permissions, or collaboration opportunities:

[![GitHub](https://img.shields.io/badge/GitHub-ARONAGENT-181717?style=flat-square&logo=github)](https://github.com/ARONAGENT)
[![Repository](https://img.shields.io/badge/Repository-AirBnb_App_SpringBoot-blue?style=flat-square&logo=github)](https://github.com/ARONAGENT/AirBnb_App_SpringBoot)

---

<div align="center">

### Built with ❤️ by [ARONAGENT](https://github.com/ARONAGENT)

**🌟 Star this repo if you find it helpful! ⭐**

*"Code is like humor. When you have to explain it, it's bad."* — Cory House

</div>
