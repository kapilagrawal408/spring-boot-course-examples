# Spring_Boot_Security_Fourth_Example

The Spring Boot application that demonstrates creating user in the database.

###### Spring Boot Version: 4.1.1

## What this app demonstrates
- Creating separate classes for entity, principals and DTOs.
- Using Password Encoder and Authentication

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
spring.application.name=Spring_Boot_Security_Fourth_Example

server.servlet.context-path=/api/v1

spring.datasource.url=jdbc:mysql://localhost:3306/${DB_NAME:Spring_Boot_Security_Fourth_Example}
spring.datasource.username=${DB_USER:root}
spring.datasource.password=${DB_PASSWORD:root}

spring.jpa.show-sql=true
spring.jpa.hibernate.ddl-auto=update
```

## Output

POST http://localhost:8080/api/v1/job_applicant/register

Request Body

```
{
  "name": "kapil",
  "email": "kapil@example.com",
  "password": "1234",
  "confirmPassword": "1234",
  "xPer": 75.25,
  "xiiPer": 78.25,
  "gradPer": 81.25,
  "pgPer": 84.25,
  "address": "Jaipur, Rajasthan",
  "phoneNo": 9865321245
}
```

Output

```
status: 201
{
  "name": "kapil",
  "email": "kapil@example.com",
  "xPer": 75.25,
  "xiiPer": 78.25,
  "gradPer": 81.25,
  "pgPer": 84.25,
  "address": "Jaipur, Rajasthan",
  "phoneNo": 9865321245
}
```

![Record after register](docs/images/1_register.png)

Now make login

POST http://localhost:8080/api/v1/login

![Record after register](docs/images/2_login.png)

Now GET http://localhost:8080/api/v1/job_applicant/view_profile

Output

```
status: 200
{
 "id": 1,
	"name": "kapil",
 "email": "kapil@example.com",
 "xPer": 75.25,
 "xiiPer": 78.25,
 "gradPer": 81.25,
 "pgPer": 84.25,
 "address": "Jaipur, Rajasthan",
 "phoneNo": 9865321245
}
```

PATCH http://localhost:8080/api/v1/job_applicant/change_password

Request Body

```
{
	"oldPassword": "1234", 
	"newPassword": "4321", 
	"confirmPassword": "4321" 
}
```

Output

```
Password Change Successfully, please login again
```

![Record after register](docs/images/3_update.png)

To logout

http://localhost:8080/api/v1/logout