# Spring_Boot_Security_Fifth_Example_B

This example is in continuation 27-Spring_Boot_Security_Fifth_Example_A of The Spring Boot application handling of failed authentication and failed authorization in an elegent way.

###### Spring Boot Version: 4.1.1

## What this app demonstrates
- Demonstrate AuthenticationFailureHandler and AccessDeniedHandler
- Rest of the points are same as for the 27-Spring_Boot_Security_Fifth_Example_A

Here is public URL
POST http://localhost:8080/api/v1/register

Tip: Once a user is registered it has default role "ROLE_TEMP_USER" once the user is approved by admin then the role is changed to "ROLE_PERM_USER" then only user will be able to login. This time proper response will be provided if login failes due to account status or if user try to access URL which is not allowed for him.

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
spring.application.name=Spring_Boot_Security_Fifth_Example_B

server.servlet.context-path=/api/v1

spring.datasource.url=jdbc:mysql://localhost:3306/${DB_NAME:Spring_Boot_Security_Fifth_Example}
spring.datasource.username=${DB_USER:root}
spring.datasource.password=${DB_PASSWORD:root}

spring.jpa.show-sql=true
spring.jpa.hibernate.ddl-auto=update
```

## Output
Admin already registered as we are using the same database of previous example

POST http://localhost:8080/api/v1/register

Request Body

```
{
	"email": "abc@example.com",
	"password": "1234",
	"confirmPassword": "1234",
	"name": "abc"
}
```

Output

```
{
	"id": 3,
	"email": "abc@example.com",
	"name": "abc",
	"role": "ROLE_TEMP_USER"
}
```

![The entry in table](docs/images/2_register.png)



Now try to make login using username: abc@example.com and password: 1234

POST http://localhost:8080/api/v1/login

![The failed user login](docs/images/3_user_login_failed.png)



GET http://localhost:8080/api/v1/profile

![The failed profile access](docs/images/4_profile_no_login.png)



Now login with the admin account POST http://localhost:8080/api/v1/login

![The admin login](docs/images/3_admin_login.png)



Now GET http://localhost:8080/api/v1/admin/pending-users

![The pending profiles](docs/images/5_pending_profiles.png)



Now to approve user
POST http://localhost:8080/api/v1/admin/users/3/approve

![The user approval](docs/images/6_approve.png)



Now logout the account POST http://localhost:8080/api/v1/logout

Let us making login with the admin account and approve this user and try to make login again, its successful

![Login Successful](docs/images/7_login_success.png)

Now let us try to access the /admin/pending-users from this account

![No access](docs/images/8_no_access.png)