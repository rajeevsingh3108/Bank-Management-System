# 💳 Banking Application (Java Swing + JDBC + MySQL)

A desktop banking application built with **Java Swing** for the UI and **MySQL (JDBC)** for persistent storage.  
It allows users to **create accounts, log in, check balances, transfer money, and log transactions** securely.

---

## ✨ Features

- 🖥️ **Swing GUI** (Login, Registration, Dashboard)
- 🔐 **Account Management**
  - Create a new account (default balance ₹1000.00)
  - Login with username + passcode
- 💰 **Transactions**
  - Check balance
  - Transfer money between accounts (atomic, safe)
  - Records transaction logs (optional `txn` table)
- 🛡️ **Safe JDBC**
  - Prepared statements
  - Transactions with commit/rollback
  - Error handling with user-friendly messages
- 📦 Configurable DB via `db.properties`

---

## 🛠️ Tech Stack

| Technology | Usage                |
|------------|---------------------|
| Java       | JDK 11+             |
| Swing      | UI framework        |
| MySQL      | Database            |
| JDBC       | `mysql-connector-j-9.4.0.jar` |

---

## 📂 Project Structure

```
bank-swing/
├─ lib/
│   └─ mysql-connector-j-9.4.0.jar   # MySQL driver
├─ src/
│   └─ banking/
│       ├─ connection.java           # DB connection helper
│       ├─ Account.java              # Model
│       ├─ BankService.java          # Business logic
│       └─ BankApp.java              # Swing UI (main entry)
├─ db.properties                     # Optional DB config
└─ README.md
```

---

## 🗄️ Database Setup

```sql
CREATE DATABASE IF NOT EXISTS BANK;
USE BANK;

CREATE TABLE IF NOT EXISTS customer (
  ac_no INT NOT NULL AUTO_INCREMENT PRIMARY KEY,
  cname VARCHAR(45) UNIQUE,
  balance DECIMAL(12,2) NOT NULL DEFAULT 1000.00,
  pass_code INT NOT NULL
);

CREATE TABLE IF NOT EXISTS txn (
  id BIGINT NOT NULL AUTO_INCREMENT PRIMARY KEY,
  ts TIMESTAMP NOT NULL DEFAULT CURRENT_TIMESTAMP,
  sender_ac INT,
  receiver_ac INT,
  amount DECIMAL(12,2) NOT NULL,
  FOREIGN KEY (sender_ac) REFERENCES customer(ac_no),
  FOREIGN KEY (receiver_ac) REFERENCES customer(ac_no)
);
```

---

## ⚙️ Configuration

**Option 1: Hard-coded in `connection.java`:**
```java
String url  = "jdbc:mysql://127.0.0.1:3306/BANK?useSSL=false&allowPublicKeyRetrieval=true&serverTimezone=UTC";
String user = "root";
String pass = "YOUR_PASSWORD";
```

**Option 2: External file (`db.properties`):**
```properties
db.url=jdbc:mysql://127.0.0.1:3306/BANK?useSSL=false&allowPublicKeyRetrieval=true&serverTimezone=UTC
db.user=root
db.pass=YOUR_PASSWORD
```

---

## ▶️ Running the Application

1. **Clone or Download**
    ```bash
    git clone https://github.com/rajeevsingh3108/Bank-Management-System.git
    cd mini-banking-swing
    ```

2. **Add JDBC Driver**  
   Place `mysql-connector-j-9.4.0.jar` inside the `lib/` folder.

3. **Compile**
    ```bash
    rmdir /s /q out 2>nul
    mkdir out

    javac -encoding UTF-8 -d out src\banking\connection.java src\banking\BankService.java src\banking\Account.java src\banking\BankApp.java
    ```

4. **Run**
    ```bash
    java -cp "out;lib/*" banking.BankApp
    ```
---

## 🚀 Future Improvements

- Add mini statement view (last 10 transactions)
- Encrypt passcodes (BCrypt instead of plain int)
- Export transaction history (CSV/PDF)
- Add JUnit tests + H2 in-memory DB

---

## 👨‍💻 Developers 

- **Rajeev Singh**  
  📧 [singhrajeev2531@gmail.com]  
  🌐 [LinkedIn](https://www.linkedin.com/in/rajeevsingh3108/) · [GitHub](https://github.com/rajeevsingh3108)

- **Rajdeep Mishra**  
  📧 [mrajdeep952@gmail.com]  
  🌐 [LinkedIn](https://www.linkedin.com/in/rajdeep-mishra-349872244/) · [GitHub](https://github.com/deepcodesss)

---

## 📜 License

This project is licensed under the MIT License.  
Feel free to use, modify, and distribute it as per the license terms.

---
