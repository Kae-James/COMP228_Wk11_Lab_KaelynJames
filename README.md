# COMP228 Week 11 Lab - ATM Banking Simulator - Campus Bank

Kaelyn James

Centennial College

Java Programming (COMP228)

Professor Vivek Ahuja

3 December 2026

This lab assignment is a JavaFX ATM where the user can log in, see the balance, deposit, withdraw, view transaction history and run concurrency tests. Every database operation runs on a background thread so the window never freezes. Each deposit or withdrawal is one database transaction that locks the account row ("SELECT ... FOR UPDATE"). All data is fictional.

## Setup (manual JavaFX and JDBC setup)

1. Create the database. In MySQL Workbench, open and run "database/campus_atm_db.sql". It creates "campus_atm_db", the "accounts" and "transactions" tables, and two sample accounts. Run it again any time to reset the balances.

2. Check the database settings in "src/main/java/com/kj/week12/dao/DatabaseConnection.java".
   - Host is "localhost" on port "3306"
   - Database is "campus_atm_db"
   - User is "root"
   - Password is "class123" (change it to your MySQL password)

3. Import the project into Eclipse with File - Import - Existing Projects into Workspace. The source folder is "src/main/java".

4. Check Build Path. The JavaFX SDK jars go on the Modulepath, and the MySQL Connector/J jar goes on the Classpath.

5. Run "com.kj.week12.MainApp" (Run As - Java Application).

"pom.xml" is included only to match the suggested project structure, but the project runs without Maven.

## Software versions

- Java (JDK) 25
- JavaFX SDK 25.0.5
- MySQL Server 8.0
- MySQL Connector/J 26.10.0
- Eclipse IDE for Java Developers

## Database configuration

The connection settings are in "src/main/java/com/kj/week12/dao/DatabaseConnection.java".

- Connection address is "jdbc:mysql://localhost:3306/campus_atm_db"
- Database server is MySQL 8.0
- Host is "localhost"
- Port is "3306"
- Database name is "campus_atm_db"
- User is "root"
- Password is "class123" (change it to your own MySQL password before running)
- JDBC driver is MySQL Connector/J 26.10.0, added to the Classpath

The database script "database/campus_atm_db.sql" creates two tables.

- "accounts" stores the account number, customer name, PIN hash and balance for each account
- "transactions" stores every deposit and withdrawal with its type, amount, resulting balance and date and time

Each deposit or withdrawal runs as one database transaction that locks the account row with "SELECT ... FOR UPDATE", then commits only if every step works, or rolls back if anything fails.

## Sample test accounts

- Alex Janes, account number "1001234567", PIN "1234", starting balance $500.00
- Jordan Birbel, account number "1009876543", PIN "5678", starting balance $250.00

PINs are never stored. The database keeps only a SHA-256 hash of each PIN. "PinHasher" turns the typed PIN into the same hash, and the login query compares hashes.

## Concurrency test

1. Log in as "1001234567" with PIN "1234" (balance $500.00).

2. Type an amount more than half the balance, for example "300".

3. Click "Concurrency Test". Two threads, ATM-1 and ATM-2, both try to withdraw $300.00 at the same time.

4. Expected result is a popup that shows the starting balance, both requests, one success, one "Insufficient funds" failure, and a final balance of $200.00. The balance never goes negative.

"AtmService.process()" pauses for 1.5 seconds ("Thread.sleep(1500)") while the row is locked. This makes "Processing..." visible and shows the second ATM waiting for the lock.