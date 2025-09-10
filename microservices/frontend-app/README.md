<p align="center"> 
               <img src="./images/Icon.svg" alt="EnergyX Logo" width="80px" height="80px">
</p>
                            
<h1 align="center"> EnergyX fitness application </h1>

<h5 align="center"><a href="https://www.epam.com/">EPAM educational internship program</a> (Spring 2025) </h5>



![Rainbow Gradient Line](https://raw.githubusercontent.com/andreasbm/readme/master/assets/lines/rainbow.png)

### 📚 Table of Contents

- [📌 About the Project](#about-the-project)  
- [📁 Folders Description](#folders-description)  
- [🚀 Demo](#demo)  
- [🧰 Prerequisites](#prerequisites)  
- [🧪 Usage](#usage)  
- [🌟 Main Features](#main-features)  
- [🛠️ Installation](#installation)  
- [💻 Technologies Used](#technologies-used)  
- [🔌 API Integration](#api-integration)  
- [📜 License](#license)  
- [🙌 Acknowledgments](#acknowledgments)

![Rainbow Gradient Line](https://raw.githubusercontent.com/andreasbm/readme/master/assets/lines/rainbow.png)

### About the Project

**EnergyX** is a fitness application designed to bridge the gap between users and coaches. The app allows users to:
- Browse available workouts  
- Book sessions with coaches  
- Track workout progress  

Coaches can manage their workouts and monitor users’ activity. Whether you're a user looking for workouts or a coach overseeing clients, EnergyX provides an intuitive and powerful platform for your fitness goals.

![Rainbow Gradient Line](https://raw.githubusercontent.com/andreasbm/readme/master/assets/lines/rainbow.png)

## Folders Description

#### Api Folder:
This folder contains functions and services responsible for making API calls using tools like Axios. It helps isolate your network logic from the UI, making the app easier to maintain and test.

#### Component Folder:
These contain reusable UI elements like buttons, modals, cards, and inputs. Components are usually small, self-contained, and used across multiple pages to keep your code DRY and modular.

#### Pages Folder:
Each folder here represents a full page or route in your application, such as Login, Dashboard, or Profile. These files combine multiple components and handle the main logic, layout, and structure of the page.

#### Store:
The store manages global state for the application,  using library  Zustand. It centralizes data like the current user, authentication status, or app settings so different parts of the app can access and update it consistently.

#### Helper / Utility Folder:
This folder includes general-purpose functions and utilities like formatting dates, validation logic, or constants. These are independent of UI and can be used anywhere in the app to reduce duplication and keep code organized.

![Rainbow Gradient Line](https://raw.githubusercontent.com/andreasbm/readme/master/assets/lines/rainbow.png)

### Demo

🔗 **Live Demo Link (if available)** – _Coming Soon_

![Rainbow Gradient Line](https://raw.githubusercontent.com/andreasbm/readme/master/assets/lines/rainbow.png)

### Prerequisites

Before running this project, make sure you have:

- IDE: VS Code / WebStorm / IntelliJ / Atom  
- Node.js (version 20+)  
- NPM  
- Git  

![Rainbow Gradient Line](https://raw.githubusercontent.com/andreasbm/readme/master/assets/lines/rainbow.png)

### Installation

```bash
1. Clone the repository:
   git clone https://git.epam.com/epm-edai/project-runs/run-6/team-3/serverless/fitness-app.git

2. Navigate to the project folder:
   cd gym-app

3. Install dependencies:
   npm install

4. Start the development server:
   npm run dev
```

![Rainbow Gradient Line](https://raw.githubusercontent.com/andreasbm/readme/master/assets/lines/rainbow.png)

### Usage

- **Home Page** – Acts as the landing page, introducing the app and guiding users to explore workouts and coaches  
  > _Scenario_: A new visitor opens the app and is welcomed with a clean homepage. From here, they can decide whether to explore workouts, view available coaches, or sign up to start booking sessions.

![alt text](images/Home.jpg)




- **Available Workouts** – Displays a list of workout slots filtered by date, time, and coach; users can book sessions here  
  > _Scenario_: After logging in, a user goes to the "Available Workouts" section, selects a preferred date and time, and books a cardio session with Coach Jane.

![alt text](images/Available.jpg)




- **Coaches Page** – Lists all registered coaches with brief bios; users can view profiles and select a preferred coach  
  > _Scenario_: A user who prefers strength training browses the "Coaches" page, filters by specialization, and clicks on Coach Mike's profile to see more details and book a session.

![alt text](images/Coaches.jpg)





- **Workouts Page** – Displays workout cards with booking options and statuses (pending, completed, feedback, etc.)  
  > _Scenario_: A logged-in user visits the "Workouts" page to track progress. They see one upcoming workout, one awaiting feedback, and one already completed.

![alt text](images/Workouts.jpg)





- **Coach Profile Page** – Each coach's profile includes personal info, available workouts, and downloadable certificates  
  > _Scenario_: On the "Coaches" page, a user selects a coach to view their profile, checks available dates, downloads a certificate, and proceeds to book a session.

![alt text](images/Coaches%20-%20Coach%20profile.jpg)



⚠️ *Note: The app currently does not support responsive design.*

![Rainbow Gradient Line](https://raw.githubusercontent.com/andreasbm/readme/master/assets/lines/rainbow.png)

### Main Features

- User Registration & Login – Create, sign in, and manage accounts  
- Workout Booking – Book sessions with coaches  
- Coach Profiles – Coaches manage their assigned workouts  
- Workout Tracking – Monitor user progress and assign new workouts  
- Workout Cards – Workouts grouped by status (scheduled, finished, waiting for feedback, cancelled)  
- Giving feedback and Grade for Trainer – Write, grade the session passed with coach  

![Rainbow Gradient Line](https://raw.githubusercontent.com/andreasbm/readme/master/assets/lines/rainbow.png)

### Technologies Used

- React 6 – Component-based UI building  
- SCSS – Styling for clean and consistent design  
- NPM – Dependency management  
- Vite – Fast build and dev environment  
- Zustand – Lightweight state management  
- React Router – Page navigation  
- React Hooks – Functional component logic  
- Git – Version control  

![Rainbow Gradient Line](https://raw.githubusercontent.com/andreasbm/readme/master/assets/lines/rainbow.png)

### API Integration

The EnergyX app communicates with a backend serverless API to handle:

#### Endpoints

**User Authentication**  
- `POST /auth/signup` – Register new users  
- `POST /auth/sign-in` – Authenticate and receive token  


**Workouts**  
- `GET /workouts/available` – Fetch available workouts  
- `POST /workouts` – Book a workout with a coach  

**Coaches**  
- `GET /coaches` – Retrieve all coaches  
- `GET /coaches/{coachId}` – Get individual coach data  

**Feedbacks**  
- `GET /coaches/{coachId}/feedbacks` – Retrieve feedback  
- `POST /feedbacks` – Submit new feedback  
  

### Authentication

EnergyX uses **JWT (JSON Web Tokens)** for secure communication. Tokens are stored in the browser and attached to all protected requests.

### API Documentation

📘 *For full API documentation, check the [API Docs](http://cs2-api-ui-hoster-dev1.s3-website.eu-west-3.amazonaws.com/index.html).*


![Rainbow Gradient Line](https://raw.githubusercontent.com/andreasbm/readme/master/assets/lines/rainbow.png)

### License

This project is licensed under the **MIT License** – see the LICENSE file for details.

### Acknowledgments

- React – For efficient and modular UI building  
- Zustand – For simple state management  
- Vite – For ultra-fast development  
- Ant Design – For elegant UI components  

