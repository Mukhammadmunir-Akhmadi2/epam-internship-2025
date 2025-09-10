# EPAM Internship Project – Microservices Migration

This folder contains the **Microservices Migration Sprint**, where we refactored and migrated the original **Serverless application** into a **Spring Boot microservices architecture**, deployed with **KubeRocketCI**.

---

## 🚀 Migration Overview

The migration goal was to move from **AWS Serverless (Lambda + Syndicate)** to a **microservices-based backend**, while keeping the **business logic and AWS integrations** intact.

The migration was driven by:

* Reducing **boilerplate code** (no regex endpoint selection anymore)
* Achieving **cleaner architecture** with **Spring + SOLID principles**
* Adding **JWT-based security** for more fine-grained access control
* Preparing services for **scalable deployment on Kubernetes**

---

## 🔑 Key Changes

### Backend (Spring Boot Microservices)

* **FitnessHandler → Fitness Service**

  * Migrated to a **Spring Boot service** with proper REST controllers
  * No need for manual endpoint selection (Spring Dispatcher handles routing)
  * Business logic remains the same:

    * User management
    * Workout scheduling & management
    * Feedback system
    * Coach availability management
  * Integrated **JWT authentication (Spring Security)** for secure API access

* **ReportHandler → Reporting Service**

  * Built as a separate **Spring Boot microservice**
  * Listens to **AWS SQS** for reporting events
  * Aggregates & cleans up data, then stores in **DynamoDB**
  * Uses **Spring @Scheduled** annotation instead of AWS EventBridge
  * Sends weekly reports to **admin emails via AWS SES/SMS**
  * Improved reports with **Thymeleaf templates** for rich, user-friendly emails

* **AWS Services** still in use:

  * **DynamoDB** – main database
  * **SQS** – async messaging
  * **SES/SMS** – reporting and notifications

### Frontend (React + Vite + Sass)

* No major changes, only **updated API endpoints** to match the new Spring Boot services.

### Deployment (CI/CD)

* All microservices deployed to **KubeRocketCI** (Kubernetes CI/CD automation).
* Integrated GitHub for automated builds and deployments.

---

## ⚙️ Tech Stack

| Layer          | Technologies                                                              |
| -------------- | ------------------------------------------------------------------------- |
| **Frontend**   | React, Vite, Sass, Ant Design, Zustand                                    |
| **Backend**    | Spring Boot, Spring Security (JWT), AWS SDK, Dagger (in serverless phase) |
| **Database**   | AWS DynamoDB                                                              |
| **Messaging**  | AWS SQS                                                                   |
| **Reporting**  | Spring Scheduler, AWS SES/SMS, Thymeleaf                                  |
| **CI/CD**      | GitHub Actions, KubeRocketCI                                              |
| **Deployment** | Kubernetes (KubeRocketCI)                                                 |

---

## 📂 Project Structure

```bash
epam_internship-project/
│── serverless/          # Original AWS Lambda + Syndicate implementation
│── microservices/       # Migration Sprint - Spring Boot Microservices
│   ├── backend-fitness-app/   # FitnessHandler migrated to Spring Boot
│   ├── report-handler/    # ReportHandler migrated to Spring Boot
│   └── frontend-app    # React + Vite frontend
└── README.md
```

---

## 📅 My Role in Migration

* Generated backend skeleton with **Codeme AI** using the OpenAPI spec from the serverless phase.
* Cleaned up project structure & prepared for business logic migration.
* Migrated **FitnessHandler** → Spring Boot service with JWT security.
* Migrated **ReportHandler** → Spring Boot microservice with scheduled jobs.
* Replaced **AWS EventBridge** with **Spring @Scheduled**.
* Added **Thymeleaf templates** for more user-friendly reporting emails.
* Guided the team in applying **Clean Code & SOLID principles** during migration.
* Integrated CI/CD with **KubeRocketCI + GitHub Actions**.

---

## 🌍 Deployment

* **Backend**: deployed as microservices to Kubernetes via **KubeRocketCI**
* **Frontend**: still deployed via S3 + CloudFront
