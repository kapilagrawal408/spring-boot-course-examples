# Spring_Boot_Security_Fifth_Example_A

The Spring Boot application that demonstrates roles and authorities along with custom authentication provider and creating exception that prevent user login due to account status rather than invalid username-password combination.

###### Spring Boot Version: 4.1.1

## What this app demonstrates
- Writing AuthenticationProvider and Exception for login failed other than invalid username-password cobination
- Demonstration roles and authorities
- Admin registration (if not regitered already) at application startup

Here is public URL
POST http://localhost:8080/api/v1/register

Tip: Once a user is registered it has default role "ROLE_TEMP_USER" once the user is approved by admin then the role is changed to "ROLE_PERM_USER" then only user will be able to login. Proper response in case of failed login due to improper account status is covered in next part of the same example which is 28-Spring_Boot_Security_Fifth_Example_B. Both examples uses the same database.

Here are URL for logged in user/admin
GET http://localhost:8080/api/v1/admin/profile

Here are URL for admin
GET http://localhost:8080/api/v1/admin/pending-users
POST http://localhost:8080/api/v1/admin/users/{id}/approve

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
spring.application.name=Spring_Boot_Security_Fifth_Example_A

server.servlet.context-path=/api/v1

spring.datasource.url=jdbc:mysql://localhost:3306/${DB_NAME:Spring_Boot_Security_Fifth_Example}
spring.datasource.username=${DB_USER:root}
spring.datasource.password=${DB_PASSWORD:root}

spring.jpa.show-sql=true
spring.jpa.hibernate.ddl-auto=update
```

## Output
![The startup of application](docs/images/1_on_startup.png)



POST http://localhost:8080/api/v1/register

Request Body

```
{
	"email": "kapil@example.com",
	"password": "1234",
	"confirmPassword": "1234",
	"name": "kapil"
}
```

Output

```
{
	"id": 2,
	"email": "kapil@example.com",
	"name": "kapil",
	"role": "ROLE_TEMP_USER"
}
```

![The entry in table](docs/images/2_register.png)

Now try to make login using username: kapil@example.com and password: 1234 then try to access GET http://localhost:8080/api/v1/profile you will get 302 for /profile too which means login is failed because of ROLE_TEMP_USER.

Now login with the admin account POST http://localhost:8080/api/v1/login

![The admin login](docs/images/3_admin_login.png)

Now GET http://localhost:8080/api/v1/admin/pending-users

![The pending profiles](docs/images/4_pending_profiles.png)

Now to approve user
POST http://localhost:8080/api/v1/admin/users/2/approve

![The user approval](docs/images/5_approve_user.png)

Now logout the account POST http://localhost:8080/api/v1/logout

Again login with the username: kapil@example.com and password: 1234

![The user logged in](docs/images/6_user_login.png)

Now try to access profile section GET http://localhost:8080/api/v1/profile

![The user approval](docs/images/7_profile.png)
