# 🎓 Online Quiz App

An online quiz application built with **Java Servlets, JSP, JDBC, and MySQL**.  
This project demonstrates user authentication, role-based dashboards (Admin/User), and quiz management features.

---

## 🚀 Features
- User Registration & Login (with session management)
- Role-based dashboards:
  - **Admin**: Manage quizzes, manage users, manage admins.
  - **User**: Attempt quizzes, view results.
- Secure session handling
- Postgres database integration with DAO & Service layers
- MVC architecture (Controller → Service → DAO → Model → View)

---

## 🛠️ Tech Stack
- **Backend**: Java Servlets, JSP
- **Database**: Postgres
- **Server**: Apache Tomcat 10
- **Build Tool**: Maven
- **IDE**: IntelliJ IDEA 
-**DB**: neon database
- **host**- render
- **security**- java hikari cp.
---

## 📂 Project Structure

online-quiz-app/
├── src/main/java/com/quizapp/controller   # Servlets (Login, Register, Dashboard)

├── src/main/java/com/quizapp/service      # Business logic

├── src/main/java/com/quizapp/dao          # Database access (UserDAO, QuizDAO)

├── src/main/java/com/quizapp/model        # POJOs (User, Quiz, etc.)

├── src/main/java/com/quizapp/util         # DBConnection utility

├── src/main/webapp/WEB-INF/views          # JSP pages (auth, user, admin)

└── pom.xml                                # Maven dependencies

---

🤝 Contributing
Pull requests are welcome. For major changes, please open an issue first to discuss what you would like to change.

---

## 📸 Screenshots

### 📝Landing Page
<img width="1765" height="871" alt="image" src="https://github.com/user-attachments/assets/392cc9f3-efab-403d-b4de-88d36258c1e5" />

### 🔐 Login Page
<img width="950" height="742" alt="image" src="https://github.com/user-attachments/assets/5bb31b81-3c22-4eef-a730-c89182688322" />

### 📝 Registration Page
<img width="567" height="839" alt="image" src="https://github.com/user-attachments/assets/e8153159-9a41-4a26-a41b-34ee2a0de449" />

### 👤 User Dashboard
<img width="947" height="443" alt="image" src="https://github.com/user-attachments/assets/4483b29e-c253-4bdb-a7dd-89b5e70244b0" />

### 🛠️ Super Admin Dashboard
<img width="938" height="431" alt="image" src="https://github.com/user-attachments/assets/30a7cee2-02ee-4d1f-9897-8d592d64803d" />

### Semi admin Dashboard
<img width="935" height="439" alt="image" src="https://github.com/user-attachments/assets/1a8bb315-30da-4362-beca-55f649cc3b39" />

### quiz management view ###
<img width="934" height="420" alt="image" src="https://github.com/user-attachments/assets/97190e6e-eb17-4242-9ad8-22ab83fbd1ca" />

### result page ###
<img width="918" height="375" alt="image" src="https://github.com/user-attachments/assets/56310ea5-86ab-490f-883f-2d6ef5fae243" />

