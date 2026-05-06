# 🏛️ Pulse Ecosystem: System Architecture

## 1. Executive Summary
Pulse is a high-performance, reactive analytics ecosystem designed to process, analyze, and visualize data streams in real-time. The architecture leverages a polyglot microservices approach, combining Java's concurrency with Python's analytical strengths.

## 2. Data Flow Architecture
The system operates on a "Reactive Loop" to ensure low latency from event generation to mobile visualization:

1. **Ingestion & Persistence**: `analytics-backend` (Spring WebFlux) handles incoming data and manages JWT-based security.
2. **Hot Storage**: Transactions are stored in a **MongoDB Capped Collection**, serving as a high-speed circular buffer for real-time retrieval.
3. **Intelligence Sidecar**: For every event, the backend queries `ml-models` (FastAPI). This service performs a linear regression on the last 10 events to determine market trends.
4. **Historical Indexing**: Data is synced to **Elasticsearch**, enabling sub-second full-text search over millions of historical records.
5. **Consumption**: Data is pushed via **Server-Sent Events (SSE)** to the Mobile App, providing a live, battery-efficient stream.

## 3. Component Breakdown
| Service | Technology | Role |
| :--- | :--- | :--- |
| **Mobile App** | React Native / Expo | Real-time dashboard with Haptic feedback and Victory Charts. |
| **Backend** | Java 21 / WebFlux | Reactive stream coordination and Auth gateway. |
| **ML Models** | Python / FastAPI | Statistical trend analysis and predictive scoring. |
| **Search Service** | Python / Elasticsearch | Decoupled historical query engine. |
| **Monitoring** | Prometheus / Grafana | System health and metrics visualization. |

## 4. Security Model
* **Authentication**: Stateless JWT (JSON Web Tokens).
* **Storage**: Encrypted mobile storage via `expo-secure-store`.
* **Network**: Internal Docker bridge network isolates databases from public access.


