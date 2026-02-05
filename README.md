# ✈️ JetChat Application

![Java](https://img.shields.io/badge/Java-24-blue)
![Maven](https://img.shields.io/badge/Maven-Multi--Module-orange)
![Architecture](https://img.shields.io/badge/Architecture-Client--Server-success)
![Status](https://img.shields.io/badge/Status-Completed-brightgreen)
![License](https://img.shields.io/badge/License-ITI-green)
> A full-featured **desktop chat application** built with **Java, JavaFX, RMI, and Maven**, following clean architecture, modern UI principles, and client–server communication.
---

## 📌 Table of Contents

- [Overview](#-overview)
- [Features](#-features)
- [System Architecture](#-system-architecture)
- [Project Structure](#-project-structure)
- [Module Responsibilities](#-module-responsibilities)
- [Technology Stack](#-technology-stack)
- [Real-Time Messaging & Notifications (RMI Callback)](#-real-time-messaging--notifications-rmi-callback)
- [Design Patterns](#-design-patterns)
- [Third-Party Libraries](#-third-party-libraries)
- [Multithreading & Performance](#-multithreading--performance)
- [UI & Design](#-ui--design)
- [Screenshots](#-screenshots)
- [Run our Code](#-run-our-code)
- [Configuration](#-configuration)
- [Future Enhancements](#-future-enhancements)
- [Application Installation](#-application-installation)
- [Demo Video](#-demo-video)
- [Team Members](#-team-members)

---

## 📖 Overview

This project is a **desktop-based chat application** that enables real-time and offline communication between users using a **client–server model**.

The system is designed with a **multi-module Maven structure** and uses **Java RMI** for communication, ensuring scalability, maintainability, and clean separation of concerns.

---

## ✨ Features

### 👤 Client Side

* User registration & login using phone number
* Online / Offline / Busy / Away status
* Contact management
* One-to-one chat
* Group chat
* Text messages
* Offline message delivery
* File transfer
* Real-time notifications
* Sign out & exit support with available session 

### 🖥 Server Side

* Start / stop server service
* User authentication & management
* Track online and offline users
* Server-wide announcements
* User statistics (gender, country, usage)
* Persistent storage of users, contacts, and messages

---

## 🧱 System Architecture

The application follows a **Client–Server Architecture** using **Java RMI**.

<img width="1201" height="352" alt="Screenshot 2026-02-04 153703" src="https://github.com/user-attachments/assets/0573b175-bf01-47ba-a06f-cc78e3b122e1" />

A shared **Common Module** is used to store shared data like: interfaces, DTOs, enums, and utilities.

---

## 📂 Project Structure

```
ChatApplication/
│
├── client/
|   ├── java/
|   |    └── module-info.java
|   |    ├── controller/
|   |    ├── network/
|   |    ├── service/
|   |    ├── util/
|   |    └── ClientMain.java
|   |
│   ├── resources/
|   |    ├── fxml/
|   |    ├── styles/
|   |    ├── images/
|   |
│   ├── pom.xml
|   
├── server/
|   ├── java/
|   |    └── module-info.java
|   |    ├── config/
|   |    ├── controller/
|   |    ├── dao/
|   |    ├── mapper/
|   |    ├── model/
|   |    ├── service/
|   |    ├── util/
|   |    └── ServerMain.java
|   |
│   ├── resources/
|   |    ├── fxml/
|   |    ├── styles/
|   |    ├── images/
|   |    ├── sql/
|   |    ├── db.properties
|   |    ├── smtp_config.properties
|   |
│   ├── pom.xml
|   
├── common/
|   ├── java/
|   |    └── module-info.java
|   |    ├── dto/
|   |    ├── enums/
|   |    ├── rmi/
|   |    ├── util/
│   ├── pom.xml
│
├── pom.xml
```

---

## 📦 Module Responsibilities

| Module     | Responsibility                                 |
| ---------- | ---------------------------------------------- |
| **client** | JavaFX UI, user interaction, client-side logic |
| **server** | Business logic, RMI services, database access and javaFX UI for admin user |
| **common** | Shared models, DTOs, enums, utilities          |

---

## 🛠 Technology Stack

| Category      | Technology           |
| ------------- | -------------------- |
| Language      | Java 24              |
| UI            | JavaFX + FXML + CSS  |
| Communication | Java RMI             |
| Build Tool    | Maven (Multi-Module) |
| Database      | MySQL                |
| Persistence   | JDBC                 |
| Configuration | XML                  |
| Testing       | JUnit                |

---

## 🔔 Real-Time Messaging & Notifications (RMI Callback)

The application supports **real-time messaging and notifications** using a **callback-based communication model** built on **Java RMI**.

Instead of clients continuously polling the server for updates, the system uses **server-to-client callbacks**, enabling instant message delivery and status updates.

### 🔄 Callback Flow
```
Client Login
     ↓
Register Client Callback (RMI)
     ↓
Server Stores Callback Reference
     ↓
Event Occurs (Message / Status Change)
     ↓
Server Invokes Client Callback
     ↓
Client Updates UI Instantly
```

### 💬 Supported Real-Time Events

* Incoming private messages
* Group chat messages
* Contact online / offline status
* Status mode changes (Available / Busy / Away)
* Server announcements
* Notifications for new messages
---

## 🧠 Design Patterns
* MVC 
* DAO Pattern 
* Singleton
* Observer 
* Factory Pattern
---

## 📦 Third-Party Libraries

The project uses the following third-party libraries to improve performance, maintainability, and development efficiency:

| Library               | Purpose                                                                               |
| --------------------- | ------------------------------------------------------------------------------------- |
| **HikariCP**          | High-performance JDBC connection pooling for efficient and scalable database access   |
| **MapStruct**         | Compile-time mapping between DTOs and entities, reducing boilerplate code             |
| **MySQL Connector/J** | JDBC driver for MySQL database connectivity                                           |
| **Jakarta Mail**      | Sending email notifications and invitations (e.g. contact invitations, system emails) |
| **jBCrypt**           | Secure password hashing and verification using the BCrypt algorithm                   |
| **JUnit**             | Unit testing framework for validating business logic and services                     |

---

## ⚡ Multithreading & Performance

* Server handles multiple clients using multithreaded RMI services
* Database connections managed using connection pooling
* UI updates executed on JavaFX Application Thread
* Sending messages processed asynchronously

## 🎨 UI & Design

The UI is designed to be **clean, modern, and user-friendly**, using **JavaFX CSS styling**.

## 🖼 Screenshots

### 🔐 Login Screen
<img width="1487" height="628" alt="Untitled design" src="https://github.com/user-attachments/assets/6170c056-b764-40bb-8bf3-60339947918e" />

---

### 🏠 Main Chat Screen
<img width="1769" height="629" alt="Untitled design (1)" src="https://github.com/user-attachments/assets/fd4ff31b-b8cd-494f-9d86-2e612fd7b3ae" />

---

### 📊 Database Schema Diagram
<img width="1487" height="628" alt="drawSQL-image-export-2026-02-04" src="https://github.com/user-attachments/assets/93f96044-7159-4b10-bb8c-0b53c9041122" />

### 🔗 DrawSQL Link 
https://drawsql.app/teams/reem-mohy/diagrams/chat-app

---
## ▶ Run our Code

### Prerequisites

* Java 24 or higher
* Maven
* MySQL Server

### Build Project

```bash
mvn clean install
```

### Run Server

```bash
java -jar server/target/server-1.0-SNAPSHOT.jar
```

### Run Client

```bash
java -jar client/target/client-1.0-SNAPSHOT.jar
```

---

## ⚙ Configuration

* Database: `db.properties`
* SMTP: `smtp_config.properties`
---

## 🚀 Future Enhancements

* Voice & video calls
* Enhance user experience more for our UI
* Chatbot integration
* Desktop installer
* Cloud deployment

---
## ⬇️ Application Installation
Refere to this document to be able to use our app 

https://drive.google.com/file/d/1S-76UNxCnhfjoA7eDixnebY7Gfbk-5vG/view?usp=sharing

---
## 📽️ Demo Video
https://drive.google.com/drive/folders/1jI8Dmm_rdy2YAywLxIVukIUCek8omo49?usp=sharing

---
## 👩‍💻 Team Members

* **Ali Mohamed**
* **Ahmed Ayman**
* **Ibrahim Gad**
* **Reem Mohy**
* **Yousef Abdallah**
---
