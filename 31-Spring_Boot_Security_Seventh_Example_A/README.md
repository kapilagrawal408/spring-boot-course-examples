# Spring_Boot_Security_Seventh_Example_A

This example is to demonstrate use of cors configuration in spring boot. 

###### Spring Boot Version: 4.1.1

## What this app demonstrates
- Configuring the CORS request, setting origin, methods, allowed headers and max-age.
- Using GET and POST request with CORS. 

## Prerequisites
- Java 17 or higher.
- Maven is included via the Maven Wrapper; no separate Maven installation is needed.
- VS code to run the HTML file on the live server at port number 5500
- Web browser

The application.properties file is

```
spring.application.name=Spring_Boot_Security_Seventh_Example_A
server.servlet.context-path=/api/v1

logging.level.org.springframework.web.cors=DEBUG
logging.level.org.springframework.security.web.access=DEBUG
```

## Running
This code has to be run for two times, the first time for profile `no_cors_configuration`

```
SET SPRING_PROFILES_ACTIVE=no_cors_configuration
mvnw.cmd clean spring-boot:run
```

now open the same project in the VS code, go to cors/index.html file and lauch the same file with the live server. The opened web page will be http://127.0.0.1:5500/cors/index.html. In my case the page is opened in firefox

1.	press F12 → go to Network tab.
2.	Click the gear icon ⚙️ → check "Persist Logs".
3.	Filter by XHR.
![cors setting in firefox](docs/images/1_no_cors.png)
4.	Hit “GET /products” button:
![cors setting in firefox](docs/images/2_no_cors.png)

You see one request (no OPTIONS) → this is a simple request.
Under Response Headers, there is no Access-Control-Allow-Origin.
![cors setting in firefox](docs/images/3_no_cors.png)

Open the Console tab → you see:

![cors setting in firefox](docs/images/4_no_cors.png)

5.	The server DID respond (Status 200, JSON visible in Response tab), but the browser hid it from JavaScript.
6.	Click POST /products → same behavior. Note: still a simple request (no OPTIONS), still blocked on the response side.

now stop the spring application (no need to relauch live server on vs code). Its time to run the same application for the second time for profile `with_cors_configuration`

```
SET SPRING_PROFILES_ACTIVE=with_cors_configuration
mvnw.cmd clean spring-boot:run
```

Hit "GET /products" button in web browser: Now javascript is allowed to read the response.
![cors setting in firefox](docs/images/5_cors.png)
![cors setting in firefox](docs/images/6_cors.png)

Hit the “POST /products” button
![cors setting in firefox](docs/images/7_cors.png)
![cors setting in firefox](docs/images/8_cors.png)