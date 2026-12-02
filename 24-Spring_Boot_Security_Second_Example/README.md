# Spring_Boot_Security_Second_Example

The Spring Boot application that demonstrates writing configuration file for spring security

###### Spring Boot Version: 4.1.1

## What this app demonstrates
- Providing username and password in properties file
- Display list of filters
- Disable CSRF (As we are using postman)
- Allow url to be accessed publicly i.e. without login

## Prerequisites
- Java 17 or higher.
- Maven is included via the Maven Wrapper; no separate Maven installation is needed.
- Postman with "Automatically follow redirects" turned off

![To turn off `Automatically follow redirects`](docs/images/1_postman_redirect_off.png)

## Running
- Import this project into the Spring-Tool-Suite (STS) and run as spring boot application (Alt + Shift + X, B)
- or Simply run the commands

```
mvnw.cmd clean spring-boot:run
```

The application.properties file is

```
spring.application.name=Spring_Boot_Security_Second_Example
server.servlet.context-path=/api/v1
spring.security.user.name=kapil
spring.security.user.password=1234
logging.level.org.springframework.security.web.FilterChainProxy=DEBUG
```

## Output
GET http://localhost:8080/api/v1/hello/hi
![GET http://localhost:8080/api/v1/hello/hi](docs/images/2_hello_hi.png)

Take a look at the filters on the console
![filters](docs/images/2_1_filters.png)

GET http://localhost:8080/api/v1/hello/welcome
![GET http://localhost:8080/api/v1/hello/welcome](docs/images/3_welcome_hello.png)

*The cookie is with content JSESSIONID=F964483C47D115120CE10F9ABC8B065B; Path=/api/v1; HttpOnly;*

POST http://localhost:8080/api/v1/login
![POST http://localhost:8080/api/v1/login](docs/images/4_login.png)

*Now the cookie is with content JSESSIONID=1BEA836BD2473226EEC7686A0734704D; Path=/api/v1; HttpOnly; After a successful login, Postman's cookie jar replaces the pre-auth JSESSIONID with an authenticated one.*

GET http://localhost:8080/api/v1/hello/welcome
![GET http://localhost:8080/api/v1/hello/welcome](docs/images/5_welcome_hello.png)

POST http://localhost:8080/api/v1/logout
![POST http://localhost:8080/api/v1/logout](docs/images/6_logout.png)

GET http://localhost:8080/api/v1/hello/welcome
![GET http://localhost:8080/api/v1/hello/welcome](docs/images/7_welcome_hello.png)

*The cookies is with content JSESSIONID=868768BA242A4A5A0326DCB870E3C8B9; Path=/api/v1; HttpOnly;*