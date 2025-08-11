# MediaHub Video Upload, Streaming, and Authentication Platform

This project is a simplified but **real-world-inspired** implementation of a video platform like YouTube, built for **learning purposes**.  
It covers **chunked video uploads**, **HLS streaming**, **user authentication**, and a **React frontend**.  

It demonstrates:  
- **Backend microservices** with Spring Boot & Spring Cloud  
- **Secure user authentication** with JWT & cookies  
- **Video upload & processing** using MinIO & FFmpeg  
- **React-based frontend** for video browsing and playback  

---

## 🧠 Project Goals

- Understand video upload workflows with chunking  
- Implement **secure login & protected routes**  
- Practice FFmpeg processing for multiple resolutions  
- Store and serve content using **object storage** (MinIO)  
- Build a modern frontend with **React Router & React Query**  
- Serve videos via HLS with production-inspired practices  

---

### 📊 System Architecture Diagram

![MediaHub Architecture](./MediaHub.PNG)

---

### 🧱 Components

#### 🧩 Microservices

- **API Gateway**  
  - Single entry point for client requests  
  - Handles routing to appropriate services  
  - Uses Spring Cloud Gateway
- **Auth Service**  
  - Handles user signup & signin  
  - Issues JWT tokens stored in secure cookies
- **User-Profile Service**
  - Provides `/profile` endpoint for fetching users Info
    
- **Upload Service**  
  - Handles chunked video uploads  
  - Stores each chunk temporarily in MinIO  
  - Sends a message to RabbitMQ when upload completes

- **Store Service**  
  - Listens for upload events from RabbitMQ  
  - Merges video chunks  
  - Uses FFmpeg to generate HLS (.m3u8 + .ts)  
  - Uploads final segments back to MinIO

- **Stream Service**  
  - Serves HLS playlists and segments  
  - Handles secure playback via signed URLs  
  - Uses MinIO as object storage backend

#### 🗃️ Shared Infrastructure

- **MySQL**  
  - stores users, video metadata, and session info  

- **MinIO Storage**  
  - Stores chunked videos and final HLS segments
  - Store users profile and cover images 
  - Acts as an S3-compatible object store

- **RabbitMQ**  
  - Decouples `upload-service` and `store-service`  
  - Used for asynchronous event-driven communication

- **Redis (Azure Cache)**  
  - Caches frequently accessed data  
  - Can store temporary auth tokens or signed URLs

#### 🧭 Support Services

- **Eureka Naming Server**  
  - Service discovery and load balancing  
  - All services register themselves here

- **Centralized Config Server**  
  - Provides environment-based configuration  
  - Makes it easy to manage properties across services

---
#### 🖥️ Frontend

- **React 18** – modern SPA architecture  
- **React Router** – routing and navigation  
- **React Query** – data fetching & caching  
- **Tailwind CSS** – responsive styling  
- **Custom HLS Player** – using hls.js with resolution switching 

## 🗃️ MinIO Storage Structure

```
mediahub-videos/
├── upload-folder-storage/
│   └── {upload-id}/tmp/chunk_0, chunk_1, ...
└── stream-folder-storage/
    └── {video-id}/
        ├── master.m3u8
        ├── 144/
        │   ├── playlist.m3u8
        │   └── segment1.ts, segment2.ts ...
        ├── 240/
        ├── 360/
        ├── 480/
        ├── 720/
        └── 1080/
|
└── user-folder-storage/
    └── userId/ profile and cover images
```

> The original `.mp4` is not uploaded to save space. Only HLS files are served.
---

### 📦 Features

- ✅ Chunked video uploading
- ✅ HLS transcoding with FFmpeg
- ✅ Microservices-based modular architecture
- ✅ Scalable object storage with MinIO
- ✅ Video streaming via HLS
- ✅ Service discovery and config management
- ✅ Message-driven processing with RabbitMQ
- ✅ Distributed caching with Redis
- ✅ React frontend with routing & data fetching  
- ✅ Tailwind CSS for modern responsive UI

---

### ⚙️ Technologies Used

#### **Backend**
- Java 17 + Spring Boot  
- Spring Cloud (Gateway, Eureka, Config Server)  
- Spring Security (JWT + Cookie Auth)  
- MySQL  
- MinIO  
- RabbitMQ  
- Redis  
- FFmpeg  

#### **Frontend**
- React 18  
- React Router  
- React Query  
- Tailwind CSS  
- hls.js  

---

### 🔧 Start Services
1. **Start RabbitMQ and MinIO using Docker Compose**:
```bash
docker-compose -f docker-compose.dev.yml up
```

2. **Make MinIO bucket public (for dev streaming)**:
```bash
mc alias set local http://localhost:9000 minioadmin minioadmin
mc policy set public local/mediahub-videos
```

3. **Run Upload Service**
```bash
cd upload-service
mvn spring-boot:run
```

4. **Run Store Service**
```bash
cd store-service
mvn spring-boot:run
```

---

## 🔐 Production Considerations

In real-world deployments:

- Use **CDN + Authentication Proxy** in front of MinIO
- Serve content via signed URLs
- Use different buckets for uploads vs. stream storage if needed
- Store original videos in cold storage if required
- Add retry policies and error handling on queue consumers

---

## 📺 Example HLS Integration

```js
const hls = new Hls();
hls.loadSource("https://cdn.example.com/stream-folder-storage/{video-id}/master.m3u8");
hls.attachMedia(videoElement);
```

> Ensure all `playlist.m3u8` and `.ts` segment URLs inside `master.m3u8` are relative.

---

## 📂 Multi-Version Code

This repo has two main implementations:

- `/disk-version` — older version using file system only
- `/object-storage-version` — current version using MinIO


---

## 👨‍💻 Author

**Ahmed Ramadan** — For educational purposes, built with passion for learning distributed systems, video processing, and backend architecture.

---

## ⭐ Acknowledgements

- YouTube for inspiration
- FFmpeg project
- MinIO community
- Spring Boot ecosystem




