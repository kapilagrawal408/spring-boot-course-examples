# Spring_Boot_Security_First_Example

The Spring Boot application that demonstrates a basic example of spring security and filters.

###### Spring Boot Version: 4.1.1

## What this app demonstrates
- Default username and password in the spring security
- Form based login in the Spring-boot
- Session and cookie mechanism

## Prerequisites
- Java 17 or higher.
- Maven is included via the Maven Wrapper; no separate Maven installation is needed.
- Browser to hit the URLs

## Running
- Import this project into the Spring-Tool-Suite (STS) and run as spring boot application (Alt + Shift + X, B)
- or Simply run the commands

```
mvnw.cmd clean spring-boot:run
```

The application.properties file is

```
spring.application.name=Spring_Boot_Security_First_Example
server.servlet.context-path=/api/v1
```

## Output
Run this application and check console, you will find that password there

![Password by Spring](docs/images/1_default_password.png)

Open browser and hit URL http://localhost:8080/api/v1/hello/welcome, because in spring all urls are login protected exception for /login and /logout so it will redrect to the login page

![login page](docs/images/2_login.png)

Also, press F12 in the browser to open the developer tool, click on the storage and you will find the cookies before login

![Cookies before login](docs/images/3_cookies_no_login.png)

Now enter the username 'user' and password from console, click "Sign In"; upon successful login the http://localhost:8080/api/v1/hello/welcome is here

![login success](docs/images/4_post_login.png)

Again, press F12 in the browser to open the developer tool, click on the storage and you will find the updated cookie after login

![cookies after login](docs/images/5_cookies_post_login.png)

Now hit the logout URL http://localhost:8080/api/v1/logout

![The logout request](docs/images/6_logout.png)

click on the logout button, will take you to the login page again

![logout successful](docs/images/7_logout_done.png)

Again, press F12 in the browser to open the developer tool, click on the storage and you will find the updated cookie after login

![cookies after login](docs/images/8_cookies_post_logout.png)