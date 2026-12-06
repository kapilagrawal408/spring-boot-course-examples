# Spring_Boot_Security_Sixth_Example_A

This is an example of authorities and roles using a Bank Branch Operations such that this example is to make someone understand why authorities exists and role change is not always the right solution. This is first part, the second part is 30-Spring_Boot_Security_Sixth_Example_B

We have two actors:
1.	Employees: Bank staff who log into the system. Subjected to authentication and authorization.
2.	Customers: Account holders. Subject to operational actions (KYC verification status).
__*Note: Customers are the resources employees operate on. Customers do not use this application. All customers and accounts will be created using command line runner, our endpoint will just play with the permissions.*__

Schema
| # | table-name            | column-name                                                |
|---|-----------------------|------------------------------------------------------------|
| 1 | employees             | id, email, password, name, account_status, hierarchy_level |
| 2 | customers             | id, name, email, kyc_status                                |
| 3 | roles_and_authorities | id, name                                                   |
| 4 | employee_authorities  | employee_id, authority_id                                  |
|---|-----------------------|------------------------------------------------------------|

Common actions allowed for all accounts:
1.	Read own profile
2.	View all Customers or View Customers by id

These are gated by .authenticated() not by any authority.

| **Permission**             | **Meaning**                                                                                                                                    |
|----------------------------|------------------------------------------------------------------------------------------------------------------------------------------------|
| VIEW_ EMPLOYEES            | The allow to view list of all employees or of a specific employee by id.                                                                       |
| VERIFY_KYC                 | The sensitive one, mark a customer's KYC as verified and lift the account hold or make it Overdue                                              |
| SUSPEND_RESTORE_ACCOUNT    | Suspension is for an employee who is on leave for long period of time like paternity/maternity or sabbatical leave then to restore the account |
| EXPIRE_ACCOUNT             | Mark an account expired (like employee retires, left the organization or expired), once done can’t be restored                                 |
| GRANT_REVOKE_AUTHORITY     | Grant/revoke authorities on other employees                                                                                                    |
|----------------------------|------------------------------------------------------------------------------------------------------------------------------------------------|

The hierarchy has three Levels
| **Hierarchy Level** | **Role Name** | **Meaning**                                                                                              |
|---------------------|---------------|----------------------------------------------------------------------------------------------------------|
| 1                   | ROLE_TELLER   | No direct permission, can only perform baseline actions yet direct authority can be granted per employee |
| 2                   | ROLE_MANAGER  | VERIFY_KYC, VIEW_ EMPLOYEES                                                                              |
| 3                   | ROLE_ADMIN    | VERIFY_KYC, VIEW_ EMPLOYEES, SUSPEND_RESTORE_ACCOUNT, GRANT_REVOKE_AUTHORITY, EXPIRE_ACCOUNT             |
|---------------------|---------------|----------------------------------------------------------------------------------------------------------|

Seed Data (Customers Only)
| **Name**   | **KYC status** |
|------------|----------------|
| Mr. Sharma | OVERDUE        |
| Ms. Iyer   | VERIFIED       |
| Mr. Khan   | OVERDUE        |
|------------|----------------|

Seed Data (Employees)
| **Employee**     | **Role Authority** | **Full List of Direct Permissions**                                                                 | **Status**                       |
|------------------|--------------------|-----------------------------------------------------------------------------------------------------|----------------------------------|
| admin@bank.com   | ROLE_ADMIN         | VERIFY_KYC<br>VIEW_EMPLOYEES<br>SUSPEND_RESTORE_ACCOUNT<br>GRANT_REVOKE_AUTHORITY<br>EXPIRE_ACCOUNT | ACTIVE                           |
| manager@bank.com | ROLE_MANAGER       | VERIFY_KYC<br>VIEW_EMPLOYEES                                                                        | ACTIVE                           |
| teller1@bank.com | ROLE_TELLER        | None                                                                                                | ACTIVE                           |
| teller2@bank.com | ROLE_TELLER        | None                                                                                                | ACTIVE                           |
| teller3@bank.com | ROLE_TELLER        | None                                                                                                | SUSPENDED<br>(Not able to login) |
|------------------|--------------------|-----------------------------------------------------------------------------------------------------|----------------------------------|

The delegation scenario (the reason grant/revoke exist):
RBI mandates all accounts complete KYC within 45 days. The branch has one manager (manager@bank.com) who can normally verify KYC. There are 200 pending customers and one manager. The admin (admin@bank.com) needs help.
Solution: grant VERIFY_KYC directly to a specific teller (teller2@bank.com) for the duration of the drive. The teller's role stays ROLE_TELLER. Their permissions temporarily include VERIFY_KYC. The Sequence is

1.	teller2@bank.com → PUT /customers/{id}/kyc → 403 (back to baseline)
2.	admin@bank.com → POST /admin/employees/{id-of-teller2@bank.com}/grant/VERIFY_KYC
3.	teller2@bank.com → PUT /customers/{id}/kyc → 200 OK (now works)
4.	admin@bank.com → POST /admin/employees/{id-of-teller2@bank.com}/revoke/VERIFY_KYC
5.	teller2@bank.com → PUT /customers/{id}/kyc → 403 (back to baseline)

| Endpoint                                      | Access Rule                              | Purpose                                                                         |
|-----------------------------------------------|------------------------------------------|---------------------------------------------------------------------------------|
| GET /me                                       | .authenticated()                         | Self-scoped URL, no permission needed                                           |
| GET /customers/{id}                           | .authenticated()                         | Any logged-in employee                                                          |
| GET /customers                                | .authenticated()                         | Any logged-in employee                                                          |
|                                               |                                          |                                                                                 |
| PUT /customers/{id}/kyc                       | .hasAuthority("VERIFY_KYC")              | Change KYC status                                                               |
| GET /employees/{id}                           | .hasAuthority("VIEW_EMPLOYEES")          | See Particular Employee                                                         |
| GET /employees                                | .hasAuthority("VIEW_EMPLOYEES")          | See All Employee                                                                |
|                                               |                                          |                                                                                 |
| POST /admin/employees/{id}/grant/{authority}  | .hasAuthority("GRANT_REVOKE_AUTHORITY")  | Grant an authority to an employee                                               |
| POST /admin/employees/{id}/revoke/{authority} | .hasAuthority(“GRANT_REVOKE_AUTHORITY”)  | Revoke an authority from an employee                                            |
| PATCH /{id}/change_account_status/            | .hasAuthority(“SUSPEND_RESTORE_ACCOUNT”) | Change the account status of an employee from suspended to active or vice versa |
| PATCH /admin/employees/ {id}/expire           | .hasAuthority(“EXPIRE_ACCOUNT”)          | hasAuthority demo                                                               |
|-----------------------------------------------|------------------------------------------|---------------------------------------------------------------------------------|

###### Spring Boot Version: 4.1.1

## What this app demonstrates
- In this app, we will show proper messages in case of successful login, failed login or even when user has insufficient permissions to access the URLs.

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
+----+--------------------+------------+------------+
| id | email              | kyc_status | name       |
+----+--------------------+------------+------------+
|  1 | khan@example.com   | OVERDUE    | Mr. Khan   |
|  2 | iyer@example.com   | VERIFIED   | Ms. Iyer   |
|  3 | sharma@example.com | OVERDUE    | Mr. Sharma |
+----+--------------------+------------+------------+

mysql> SELECT * FROM employees;
+----+----------------+------------------+-----------------+--------------+--------------------------------------------------------------+
| id | account_status | email            | hierarchy_level | name         | password                                                     |
+----+----------------+------------------+-----------------+--------------+--------------------------------------------------------------+
|  1 | ACTIVE         | admin@bank.com   |               3 | bank_admin   | $2a$10$Sk7FpOIlO.REvR/1AFO0JeZpiMmFbkIM/.s5hbH7XqpMRNKMGndkS |
|  2 | ACTIVE         | manager@bank.com |               2 | bank_manager | $2a$10$Sk7FpOIlO.REvR/1AFO0JeZpiMmFbkIM/.s5hbH7XqpMRNKMGndkS |
|  3 | ACTIVE         | teller1@bank.com |               1 | bank_teller1 | $2a$10$Sk7FpOIlO.REvR/1AFO0JeZpiMmFbkIM/.s5hbH7XqpMRNKMGndkS |
|  4 | ACTIVE         | teller2@bank.com |               1 | bank_teller2 | $2a$10$Sk7FpOIlO.REvR/1AFO0JeZpiMmFbkIM/.s5hbH7XqpMRNKMGndkS |
|  5 | SUSPENDED      | teller3@bank.com |               1 | bank_teller3 | $2a$10$Sk7FpOIlO.REvR/1AFO0JeZpiMmFbkIM/.s5hbH7XqpMRNKMGndkS |
+----+----------------+------------------+-----------------+--------------+--------------------------------------------------------------+

mysql> SELECT * FROM roles_and_authorities ORDER BY id;
+----+-------------------------+
| id | name                    |
+----+-------------------------+
|  1 | ROLE_TELLER             |
|  2 | ROLE_MANAGER            |
|  3 | ROLE_ADMIN              |
|  4 | VIEW_EMPLOYEES          |
|  5 | VERIFY_KYC              |
|  6 | SUSPEND_RESTORE_ACCOUNT |
|  7 | EXPIRE_ACCOUNT          |
|  8 | GRANT_REVOKE_AUTHORITY  |
+----+-------------------------+


mysql> SELECT * FROM employee_authorities ORDER BY employee_id, authority_id;
+-------------+--------------+
| employee_id | authority_id |
+-------------+--------------+
|           1 |            3 |
|           1 |            4 |
|           1 |            5 |
|           1 |            6 |
|           1 |            7 |
|           1 |            8 |
|           2 |            2 |
|           2 |            4 |
|           2 |            5 |
|           3 |            1 |
|           4 |            1 |
|           5 |            1 |
+-------------+--------------+

Let us first hit the profile page without making login
GET http://localhost:8080/api/v1/me

![no access to profile page without login](docs/images/1_profile_access_no_login.png)



Make login with teller account that has no permissions i.e. can perform only baseline actions
POST http://localhost:8080/api/v1/login

![login with teller1 account](docs/images/2_login_teller1.png)



Now hit the profile page again
GET http://localhost:8080/api/v1/me

![After login teller1](docs/images/3_post_login.png)



Now see all customers (teller1 is logged-in)
GET http://localhost:8080/api/v1/customers

![View all customers](docs/images/4_all_customers.png)



Now view particular customers (teller1 is logged-in)
![View all customers](docs/images/5_particular_customers.png)



Changing the customer’s KYC status from telle1 account such that he don’t have permission
PUT http://localhost:8080/api/v1/customers/1/kyc

![failed kyc](docs/images/6_kyc_failed.png)



Logout from the teller account
POST http://localhost:8080/api/v1/logout
![logout teller1](docs/images/7_logout_teller1.png)



Login with the manager account
POST http://localhost:8080/api/v1/login
![Manager login](docs/images/8_manager_login.png)



Change the KYC status of a customer (manager logged-in)
![KYC change successfull](docs/images/9_change_kyc_success.png)

SHOW THE UPDATED RECORD HERE



Check details of a particular employee (manager logged-in)
GET http://localhost:8080/api/v1/employees/1
![KYC change successfull](docs/images/10_view_all_employees.png)



Check details of all employees (manager logged-in)
GET http://localhost:8080/api/v1/employees



Try to grant VERIFY_KYC permission to teller2@bank.com (manager logged-in)
![VERIFY_KYC permission to teller2](docs/images/12_change_kyc.png)



Logout the manager account
POST http://localhost:8080/api/v1/logout
![manager logout](docs/images/13_logout_manager.png)



Login with the admin account
![admin login](docs/images/14_admin_login.png)



Grant VERIFY_KYC permission to teller2@bank.com (admin account login)
![admin changes kyc status](docs/images/15_change_kyc.png)



Logout the admin account
POST http://localhost:8080/api/v1/logout
![admin logout](docs/images/16_admin_logout.png)



Login with teller2@bank.com account
POST http://localhost:8080/api/v1/login
![teller2 logout](docs/images/17_teller2_login.png)



Change the KYC status of a customer whose id is 1 to OVERDUE (teller2 account is logged in)
![change kyc status to overdue](docs/images/18_change_kyc.png)

SHOW THE UPDATED RECORD HERE



Logout the teller2@bank.com account
POST http://localhost:8080/api/v1/logout
![teller2 logged out](docs/images/19_teller2_logout.png)



Login with the admin account
POST http://localhost:8080/api/v1/login
![admin logged in](docs/images/20_admin_login.png)



Revoke the VERIFY_KYC status FROM teller2@bank.com account (admin account logged in)
POST http://localhost:8080/api/v1/admin/employees/4/revoke/VERIFY_KYC
![revoke kyc](docs/images/21_revoke_kyc_permission.png)



Logout the admin account
POST http://localhost:8080/api/v1/logout
![admin logged out](docs/images/22_admin_logout.png)



Login with teller2@bank.com account
POST http://localhost:8080/api/v1/login
![admin login](docs/images/23_teller2_login.png)



Change the KYC status of a customer whose id is 1 to VERIFIED (teller2 logged in)
PUT http://localhost:8080/api/v1/customers/1/kyc
![KYC change](docs/images/24_kyc_change.png)



Logout the teller2@bank.com account
POST http://localhost:8080/api/v1/logout
![teller2 logout](docs/images/25_teller2_logout.png)



Login the teller3@bank.com account
POST http://localhost:8080/api/v1/login
![teller3 login failed](docs/images/26_teller3_login.png)



Activate the account of teller3@bank.com
PATCH http://localhost:8080/api/v1/admin/employees/5/change_account_status
![change account status](docs/images/27_set_active.png)



Logout the admin account
POST http://localhost:8080/api/v1/logout
![admin logged out](docs/images/22_admin_logout.png)



Login with teller3@bank.com
POST http://localhost:8080/api/v1/login
![teller3 login](docs/images/28_teller3_login.png)



Logout the teller3@bank.com
POST http://localhost:8080/api/v1/logout
![admin logged out](docs/images/22_admin_logout.png)



Login the admin account again
POST http://localhost:8080/api/v1/login
![admin logged in](docs/images/20_admin_login.png)



Expire the teller2@bank.com account
PATCH http://localhost:8080/api/v1/admin/employees/4/expire
![expire teller4](docs/images/29_expire_teller2.png)



Logout the admin account
POST http://localhost:8080/api/v1/logout
![admin logout](docs/images/16_admin_logout.png)



Login with teller2@bank.com
POST http://localhost:8080/api/v1/login
![admin logout](docs/images/30_teller2_login.png)