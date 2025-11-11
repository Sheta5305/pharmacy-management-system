💊 Pharmacy Management System
📘 Overview

The Pharmacy Management System is a Java-based console application that provides an efficient way to manage medicines, users (pharmacists), and overall sales/revenue for a pharmacy.
It includes role-based access for both Owners and Users, and uses MySQL as the backend database for persistent storage.

This system enables:

Inventory management of medicines

User (pharmacist) management

Sales and revenue tracking

Expiry monitoring of medicines

Database integration via JDBC

⚙️ Tech Stack

Languages & Tools:

Java (JDK 8 or higher)

MySQL (Database)

JDBC (Java Database Connectivity)

IntelliJ IDEA / Eclipse (recommended IDE)

🧠 Features
👩‍⚕️ For Owner

Add, update, or remove users (pharmacists)

View total revenue generated across all users

Display all registered users and their sales data

Access full pharmacy inventory across users

💼 For Users (Pharmacists)

Add, update, remove, or search medicines

Buy and sell medicines with automatic revenue updates

View own sales revenue

Automatically track and display expired medicines

Manage personal inventory linked to their account

🧾 Database Integration

Medicines and users are stored in a MySQL database.

All CRUD (Create, Read, Update, Delete) operations are performed via JDBC.

Secure SQL operations using Prepared Statements.

🗂️ Database Schema
Table: users
Column Name	Type	Description
username	VARCHAR(50)	Primary key
password	VARCHAR(50)	User password
revenue	DOUBLE	Total revenue earned by user
Table: medicines
Column Name	Type	Description
id	INT (AUTO_INCREMENT)	Primary key
name	VARCHAR(100)	Medicine name
quantity	INT	Quantity in stock
price	DOUBLE	Price per unit
expiry_date	DATE	Expiry date of the medicine
username	VARCHAR(50)	Foreign key linked to users.username
🧩 Class Structure
Class	Description
Medicine	Represents a medicine with name, price, quantity, and expiry date
User	Represents a user with username, password, revenue, and medicine list
DatabaseConfig	Contains database connection logic using JDBC
MedicineDAO	Handles CRUD operations for medicines
UserDAO	Handles CRUD operations for users
Management	Core logic for managing users, medicines, and revenue
PharmacyManagementSystem	Main class providing console-based interaction
🚀 How to Run
Step 1: Setup Database

Create a MySQL database and tables:

CREATE DATABASE pharmacy_management;

USE pharmacy_management;

CREATE TABLE users (
    username VARCHAR(50) PRIMARY KEY,
    password VARCHAR(50),
    revenue DOUBLE
);

CREATE TABLE medicines (
    id INT AUTO_INCREMENT PRIMARY KEY,
    name VARCHAR(100),
    quantity INT,
    price DOUBLE,
    expiry_date DATE,
    username VARCHAR(50),
    FOREIGN KEY (username) REFERENCES users(username)
);

Step 2: Update Database Credentials

In the DatabaseConfig class, update your MySQL credentials:

private static final String URL = "jdbc:mysql://localhost:3306/pharmacy_management";
private static final String USER = "root";
private static final String PASSWORD = "your_password";

Step 3: Compile and Run

Run the project in your IDE or via terminal:

javac PharmacyManagementSystem.java
java PharmacyManagementSystem

🧭 Application Flow
Main Menu

1️⃣ Owner Login
2️⃣ User Login
3️⃣ Exit

Owner Menu

Manage Users

Show Total Revenue

Display Inventory

User Menu

Manage Medicines (Add, Update, Search, Remove, Expiry Check)

Buy/Sell Medicines

Display Revenue

📈 Example Usage

Owner Login:

Username: owner  
Password: password


Add New User:

Enter new username: john  
Enter new password: 1234


User Actions:

Enter username: john  
Enter password: 1234  
→ Add Medicine, Sell Medicine, View Revenue, etc.

🔒 Security Features

Secure SQL queries using Prepared Statements

Password-based login for both owner and users

User-level access control

📦 Future Enhancements

Add GUI (JavaFX or Swing) for better user experience

Include PDF billing system for sales

Add analytics for sales trends and inventory prediction

Implement email alerts for expiring medicines

👨‍💻 Author

Developed by: Dhurv
Language: Java
Database: MySQL
Purpose: Academic / Learning Project