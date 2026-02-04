# ✈️ JetChat Application

![Java](https://img.shields.io/badge/Java-24-blue)
![Maven](https://img.shields.io/badge/Maven-Multi--Module-orange)
![Architecture](https://img.shields.io/badge/Architecture-Client--Server-success)
![Status](https://img.shields.io/badge/Status-Completed-brightgreen)
![License](https://img.shields.io/badge/License-ITI-green)
> A full-featured **desktop chat application** built with **Java, JavaFX, RMI, and Maven**, following clean architecture, modern UI principles, and client–server communication.
---

## 📌 Table of Contents

* [Overview](#-overview)
* [Features](#-features)
* [System Architecture](#-system-architecture)
* [Project Structure](#-project-structure)
* [Module Responsibilities](#-module-responsibilities)
* [Technology Stack](#-technology-stack)
* [UI & Design](#-ui--design)
* [Screenshots](#-screenshots)
* [Database Design](#-database-design)
* [Design Patterns & Principles](#-design-patterns--principles)
* [Multithreading & Performance](#-multithreading--performance)
* [Security](#-security)
* [Installation & Run](#-installation--run)
* [Configuration](#-configuration)
* [Testing](#-testing)
* [Known Limitations](#-known-limitations)
* [Future Enhancements](#-future-enhancements)
* [Team Members](#-team-members)
* [License](#-license)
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
|   ├── db.properties/
|   ├── smtp_config.properties/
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
| **server** | Business logic, RMI services, database access  |
| **common** | Shared models, DTOs, enums, utilities          |

---

## 🛠 Technology Stack

| Category      | Technology           |
| ------------- | -------------------- |
| Language      | Java 17              |
| UI            | JavaFX + CSS         |
| Communication | Java RMI             |
| Build Tool    | Maven (Multi-Module) |
| Database      | MySQL                |
| Persistence   | JDBC                 |
| Configuration | XML                  |
| Testing       | JUnit                |

---

## 🎨 UI & Design

The UI is designed to be **clean, modern, and user-friendly**, using **JavaFX CSS styling**.

### 🎨 Color Palette

| Usage      | Color     |
| ---------- | --------- |
| Primary    | `#2D9CDB` |
| Secondary  | `#56CCF2` |
| Background | `#F9FAFB` |
| Accent     | `#27AE60` |
| Error      | `#EB5757` |
| Text       | `#333333` |

---

## 🖼 Screenshots

> 📁 Place screenshots inside the `/screenshots` directory.

### 🔐 Login Screen

![Login](screenshots/login.png)

### 🏠 Main Chat Screen

![Main](screenshots/main_chat.png)

### 👥 Contacts & Status

![Contacts](screenshots/contacts.png)

### 💬 Chat Conversation

![Chat](screenshots/chat.png)

---

## 🗄 Database Design

The database is designed to ensure:

* Data consistency
* Offline message delivery
* Fast retrieval of user and message data

### 📊 Database Schema Diagram

![Database Schema](screenshots/database_schema.png)

### 🗃 Design Decisions

* Phone number used as the unique identifier
* Messages stored separately for offline delivery
* Status handled independently for scalability
* Indexed user and message tables for performance

---

## 🧠 Design Patterns & Principles

### Design Patterns

* MVC (Client UI Architecture)
* DAO Pattern (Database Access)
* Singleton (Database Connection Management)
* Observer (Status & message notifications)
* Factory Pattern (Message creation)

### Principles

* SOLID principles
* Separation of concerns
* Loose coupling & high cohesion

---
## 📦 Third-Party Libraries

The project uses the following third-party libraries to improve performance, maintainability, and development efficiency:

| Library | Purpose |
|------|--------|
| **HikariCP** | High-performance JDBC connection pooling for efficient database access |
| **MapStruct** | Compile-time mapping between DTOs and entities |
| **MySQL Connector/J** | JDBC driver for MySQL database connectivity |
| **JUnit** | Unit testing framework |
| **SLF4J / Logback** | Application logging and debugging |

### 🔍 Why These Libraries?

- **HikariCP** ensures fast and reliable database connections under concurrent server load.
- **MapStruct** eliminates boilerplate mapping code and improves type safety.
- **SLF4J / Logback** provides structured and configurable logging.
- **JUnit** ensures system reliability through automated testing.
---

## ⚡ Multithreading & Performance

* Server handles multiple clients using multithreaded RMI services
* Database connections managed using connection pooling
* UI updates executed on JavaFX Application Thread
* Offline messages processed asynchronously

---

## 🔐 Security

* Encrypted communication between client and server
* Secure password handling
* Controlled RMI access
* Input validation and error handling

---

## ▶ Installation & Run

### Prerequisites

* Java 17 or higher
* Maven
* MySQL Server

### Build Project

```bash
mvn clean install
```

### Run Server

```bash
java -jar server/target/server.jar
```

### Run Client

```bash
java -jar client/target/client.jar
```

---

## ⚙ Configuration

* Database: `db.properties`
* RMI: `rmi-config.xml`
* Application settings stored in XML files

---

## 🧪 Testing

* Unit tests written using JUnit
* DAO and service layers tested independently
* Maven Surefire used for test execution

---

## ⚠ Known Limitations

* Voice and video chat not implemented
* Desktop-only application
* Requires local RMI registry

---

## 🚀 Future Enhancements

* Voice & video calls
* Emoji and sticker support
* Chatbot integration
* Desktop installer
* Cloud deployment

---

## 👩‍💻 Team Members

* **Reem Mohy**
* *(Add other members if applicable)*

---
