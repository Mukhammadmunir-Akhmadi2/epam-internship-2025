# EPAM Internship Project  

This repository contains the **EPAM Internship Project**, developed as part of a collaborative internship program.  
The project was built in **two main phases**:  

1. **Serverless Architecture** – implemented with AWS Lambda, AWS Syndicate, and supporting AWS services.  
2. **Microservices Migration** – migrated to Spring Boot microservices, deployed with Kubernetes and CI/CD.  

I contributed as **Team Lead** and **Backend Developer**, focusing on backend architecture, AWS integrations, and migration strategy.  

---

## 📂 Repository Structure  

```bash
epam_internship-project/
│
├── serverless/       # Initial AWS serverless implementation
│   ├── backend_fitness_app # Business logic (users, workouts, feedbacks) and Aggregation, cleanup, reporting
|   ├── gym-app  # React + Vite + Sass application
│
├── microservices/    # Migration to Spring Boot + Kubernetes
│   ├── backend-fitness-app # Fitness backend with JWT auth
│   ├── report-handler  # Report generator with scheduler & email
|   └── frontend/         # React + Vite + Sass application

````

## 🚀 Project Evolution

### 1️⃣ Serverless Phase

* Developed with **AWS Syndicate** in Java
* AWS Lambda + API Gateway for APIs
* AWS DynamoDB for storage
* SQS for async messaging (reporting pipeline)
* EventBridge rules for scheduled reporting
* AWS Cognito for authentication
* Swagger/OpenAPI (`f56mqsv2hd_oas_v3.json`) for documentation

### 2️⃣ Microservices Phase

* Migrated to **Spring Boot** (Fitness Service & Report Service)
* Replaced Cognito with **Spring Security + JWT**
* SQS still used for async messaging
* Report Service migrated from EventBridge to `@Scheduled` jobs
* Reports sent with Thymeleaf templates via **AWS SES/SMS**
* CI/CD automation with **GitHub Actions + KubeRocketCI**
* Deployment on **Kubernetes**

---

## 🛠️ Technologies

* **Backend (Serverless)**: Java, AWS Lambda, S3, DynamoDB, SQS, EventBridge, Cognito, Syndicate
* **Backend (Microservices)**: Spring Boot, Spring Security (JWT), AWS SDK, DynamoDB, SQS, Thymeleaf
* **Frontend**: React, Vite, Sass, Ant Design, Zustand
* **CI/CD & Deployment**: GitHub Actions, KubeRocketCI, Kubernetes

---

## 📖 Subproject Documentation

* [Serverless Phase](./serverless/README.md)
* [Microservices Phase](./microservices/README.md)
* [Frontend](./microservices/frontend-app//README.md)

---

## 🧑‍🤝‍🧑 Team & Contributions

* Developed in a **team setting** with collaboration across backend, frontend, and QA.
* My responsibilities:

  * Team lead (backend focus)
  * AWS infrastructure setup
  * DynamoDB schema design
  * Backend architecture (serverless & microservices)
  * CI/CD pipelines & migration planning

---

## 📌 Status

✅ Serverless phase complete
✅ Microservices migration completed & deployed on Kubernetes
🚀 Future work: Extend features, improve observability, optimize scaling
