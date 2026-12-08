# Spring_Boot_Security_Sixth_Example_B

This example is in continuation of the previous one which is of authorities and roles using a Bank Branch Operations. This application shows how to prevent Self-revocation, Self-expiry, Self-suspension, maintaining authority by Hierarchy and Last-admin protection using the resource level authorization. The actors, database table, roles and authorities are same as for the previous example. **This time we have two admin instead of one.**

###### Spring Boot Version: 4.1.1

## What this app demonstrates
- Resource level authorization

## Prerequisites
- Java 17 or higher.
- Maven is included via the Maven Wrapper; no separate Maven installation is needed.
- Postman with "Automatically follow redirects" turned off
- MySql

## Running
- Import this project into the Spring-Tool-Suite (STS) and run as spring boot application (Alt + Shift + X, B)
- or Simply run the commands

```
SET DB_USER=your-mysql-username
SET DB_PASSWORD=your-mysql-password
SET DB_NAME=your-database-name
mvnw.cmd clean spring-boot:run
```

The application.properties file is

```
spring.application.name=Spring_Boot_Security_Sixth_Example_A

server.servlet.context-path=/api/v1

spring.datasource.url=jdbc:mysql://localhost:3306/${DB_NAME:Spring_Boot_Security_Sixth_Example}
spring.datasource.username=${DB_USER:root}
spring.datasource.password=${DB_PASSWORD:root}

spring.jpa.show-sql=true
spring.jpa.hibernate.ddl-auto=update
```

## Output

Once the application is started, we have following entries in the database tables

mysql> SELECT * FROM customers;
| id | email | kyc_status | name |
|---:|---|---|---|
| 1 | iyer@example.com | VERIFIED | Ms. Iyer |
| 2 | sharma@example.com | OVERDUE | Mr. Sharma |
| 3 | khan@example.com | OVERDUE | Mr. Khan |
3 rows in set (0.00 sec)

mysql> SELECT * FROM employees;
| id | account_status | email | hierarchy_level | name | password |
|---:|---|---|---:|---|---|
| 1 | ACTIVE | first_admin@bank.com | 3 | first_bank_admin | $2a$10$XW/PZ0rivwZ4S3whIO70BuBpAJqt.oqAk9tAXwt/GAuh4DiDEzLNK |
| 2 | ACTIVE | second_admin@bank.com | 3 | second_bank_admin | $2a$10$XW/PZ0rivwZ4S3whIO70BuBpAJqt.oqAk9tAXwt/GAuh4DiDEzLNK |
| 3 | ACTIVE | manager@bank.com | 2 | bank_manager | $2a$10$XW/PZ0rivwZ4S3whIO70BuBpAJqt.oqAk9tAXwt/GAuh4DiDEzLNK |
| 4 | ACTIVE | teller1@bank.com | 1 | bank_teller1 | $2a$10$XW/PZ0rivwZ4S3whIO70BuBpAJqt.oqAk9tAXwt/GAuh4DiDEzLNK |
| 5 | ACTIVE | teller2@bank.com | 1 | bank_teller2 | $2a$10$XW/PZ0rivwZ4S3whIO70BuBpAJqt.oqAk9tAXwt/GAuh4DiDEzLNK |
| 6 | SUSPENDED | teller3@bank.com | 1 | bank_teller3 | $2a$10$XW/PZ0rivwZ4S3whIO70BuBpAJqt.oqAk9tAXwt/GAuh4DiDEzLNK |
6 rows in set (0.00 sec)

mysql> SELECT * FROM roles_and_authorities ORDER BY id;
| id | name |
|---:|---|
| 1 | ROLE_TELLER |
| 2 | ROLE_MANAGER |
| 3 | ROLE_ADMIN |
| 4 | VIEW_EMPLOYEES |
| 5 | VERIFY_KYC |
| 6 | SUSPEND_RESTORE_ACCOUNT |
| 7 | EXPIRE_ACCOUNT |
| 8 | GRANT_REVOKE_AUTHORITY |
8 rows in set (0.00 sec)

mysql> SELECT * FROM employee_authorities ORDER BY employee_id, authority_id;
| employee_id | authority_id |
|---:|---:|
| 1 | 3 |
| 1 | 4 |
| 1 | 5 |
| 1 | 6 |
| 1 | 7 |
| 1 | 8 |
| 2 | 3 |
| 2 | 4 |
| 2 | 5 |
| 2 | 6 |
| 2 | 7 |
| 2 | 8 |
| 3 | 2 |
| 3 | 4 |
| 3 | 5 |
| 4 | 1 |
| 5 | 1 |
| 6 | 1 |
18 rows in set (0.00 sec)

POST http://localhost:8080/api/v1/login
![login by first admin](docs/images/1_login.png)

Now try to expire other admin
PATCH http://localhost:8080/api/v1/admin/employees/2/expire
![expire second admin by first admin](docs/images/2_expire_other_admin.png)

Now try to suspend other admin
![suspend second admin by first admin](docs/images/3_suspend_other_admin.png)

Now try to suspend itself
![The first admin suspends itself](docs/images/4_expire_itself.png)