# Spring_Boot_Security_Third_Example

The Spring Boot application that demonstrates creating in memory user.

###### Spring Boot Version: 4.1.1

## What this app demonstrates
- Creating In memory users
- Using Password Encoder
- Using @AuthenticationPrincipal annotation and Authentication
- Using code to logout user once senstice state change like password change is performed

## Prerequisites
- Java 17 or higher.
- Maven is included via the Maven Wrapper; no separate Maven installation is needed.
- Postman with "Automatically follow redirects" turned off

## Running
- Import this project into the Spring-Tool-Suite (STS) and run as spring boot application (Alt + Shift + X, B)
- or Simply run the commands

```
mvnw.cmd clean spring-boot:run
```

The application.properties file is

```
spring.application.name=Spring_Boot_Security_Third_Example
server.servlet.context-path=/api/v1
```

## Output
GET http://localhost:8080/api/v1/my_user/public

Output

```
Hello! Everybody is welcomed here (No cookie is there)
```

GET http://localhost:8080/api/v1/my_user/welcome

![Welcome page but no login: status 302](docs/images/1_welcome.png)

POST http://localhost:8080/api/v1/login

![login attempt](docs/images/2_login.png)

*The cookie is changes i.e. authentication successful*

GET http://localhost:8080/api/v1/my_user/welcome
![Welcome page post sucessful login](docs/images/3_welcome.png)

PATCH http://localhost:8080/api/v1/my_user/change_password
![Change Password failed](docs/images/4_change_password.png)

again PATCH http://localhost:8080/api/v1/my_user/change_password
![Change password success](docs/images/5_change_password.png)

GET http://localhost:8080/api/v1/my_user/welcome
![Post change password](docs/images/6_welcome.png)