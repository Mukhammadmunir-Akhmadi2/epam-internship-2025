# EPAM Internship Project – Serverless Application

This repository contains the **Serverless application** developed during the **EPAM Internship**, where I worked as a **Team Lead and Backend Developer**.

The project demonstrates building a production-ready serverless architecture on **AWS** using **Java**, **React**, and modern cloud-native services.

---

## 🚀 Project Overview

The project was designed and developed in a **team environment**, following clean architecture and cloud best practices.

### 🔑 Key Features

* **Serverless Backend with AWS Syndicate**

  * **AWS Lambda** – core backend business logic
  * **Amazon API Gateway** – RESTful API endpoints
  * **Amazon DynamoDB** – NoSQL database with custom schema design
  * **Amazon Cognito** – user authentication & authorization
  * **Amazon SQS** – asynchronous messaging for reporting workflows
  * **Amazon EventBridge (Cron)** – scheduled reporting every Monday
  * **Amazon S3** – static website hosting

* **Backend Enhancements**
  * **FitnessHandler** - main business logic (user management, workouts, feedback, coach availability)
  * **OpenAPI Spec (`f56mqsv2hd_oas_v3.json`)** – generated & managed via Swagger
  * **DTOs and endpoint management** – handled with Regex-based routing
  * **Dagger** – dependency injection for clean, modular design
  * **Reporting System** –

    * `ReportHandler` → aggregates, cleans up, and stores data
    * `ReportSender` → sends weekly reports via SMS

* **Frontend (React + Vite + Sass)**

  * Built with **React 19** and **Vite** for blazing-fast development
  * Styled using **Sass** and **TailwindCSS**
  * State management with **Zustand**
  * UI powered by **Ant Design**

---

## 🛠️ Tech Stack

### Backend

* **Java** (with AWS Syndicate)
* **AWS Lambda, API Gateway, DynamoDB, Cognito, SQS, EventBridge, S3**
* **Dagger (DI)**
* **Swagger / OpenAPI**
* **Regex-based endpoint selection**

### Frontend

* **React 19** + **Vite**
* **Sass**
* **Zustand** for state management
* **Ant Design (antd)**
* **React Query** for data fetching
* **Axios** for API calls

---

## 📂 Project Structure

```bash
epam_internship-2025/serverless/
│── backend_fitness_app/        # AWS Syndicate-based serverless backend
│   ├── jsrc/       # AWS Lambda functions
│   ├── export/       # OpenAPI (Swagger) spec
│   └── ...
│
│── gym-app(frontend)/          # React + Vite frontend app
│   ├── src/
│   ├── public/
│   └── ...
│
└── README.md          # Project documentation
```

---

## 📊 My Role & Contributions

As **Team Lead & Backend Developer**, I was responsible for:

* Designing and setting up the **entire AWS Serverless architecture**
* Implementing **Lambda functions** for product management, reporting, and authentication
* Designing **DynamoDB schemas** and integrating async workflows with **SQS**
* Managing **API Gateway + Cognito** integration
* Generating and maintaining the **Swagger OpenAPI spec**
* Leading team collaboration, resolving blockers, and ensuring code quality

---

## 📅 Reporting Feature Flow

```mermaid
flowchart TD
  A[EventBridge (CRON every Monday)] --> B[ReportSender Lambda]
  B -->|Send SMS| C[Users]

  D[SQS Queue] --> E[ReportHandler Lambda]
  E --> F[DynamoDB - Reports Table]
  E --> G[Clean/Aggregate Data]
```

---

## 📦 Frontend Dependencies

```json
"dependencies": {
  "@ant-design/v5-patch-for-react-19": "^1.0.3",
  "@tanstack/react-query": "^5.69.0",
  "antd": "^5.24.3",
  "axios": "^1.8.3",
  "react": "^19.0.0",
  "react-datepicker": "^8.2.0",
  "react-dom": "^19.0.0",
  "react-icons": "^5.5.0",
  "react-router-dom": "^7.3.0",
  "sass": "^1.85.1",
  "tailwind-merge": "^3.0.2",
  "tailwindcss": "^4.0.14",
  "zustand": "^5.0.3"
}
```

---

## 🌍 Deployment

* **Frontend** deployed via **S3 + CloudFront**
* **Backend** deployed with **AWS Syndicate**

---

## 🤝 Team Collaboration

This was a **team project**, developed collaboratively during the EPAM Internship.

* My role: **Team Lead & Backend Developer**
* I guided backend design, architecture decisions, and ensured integration across the stack.

---

## 📜 License

This project was built for **EPAM Internship Training**. Not intended for production use.
