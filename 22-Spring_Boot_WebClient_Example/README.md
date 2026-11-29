# Spring_Boot_WebClient_Example

The Twenty-second Spring Boot application. It demonstrates use of WebClient to communicate with other application.

###### Spring Boot Version: 4.1.1

## What this app demonstrates
- Use of WebClient and WebClient.Builder
- Comparison of blocking and non-blocking request

## Prerequisites
- Java 17 or higher.
- Maven is included via the Maven Wrapper; no separate Maven installation is needed.
- Postman to hit API endpoint

## Running
- Import this project into the Spring-Tool-Suite (STS) and run as spring boot application (Alt + Shift + X, B)
- or Simply run the commands

```
mvnw.cmd clean spring-boot:run
```

The application.properties file is

```
spring.application.name=Spring_Boot_WebClient_Example
base.url:https://httpbin.org
jsonplaceholder.url: https://jsonplaceholder.typicode.com

springdoc.api-docs.path: /api-docs
springdoc.swagger-ui.url: /api-docs
springdoc.swagger-ui.operationsSorter: method
```

## Output
GET http://localhost:8080/api/comparison/blocking

OUTPUT

```
RestClient (Blocking) finished 3 requests in 9.544 seconds
```



GET http://localhost:8080/api/comparison/non-blocking

OUTPUT

```
WebClient (Non-Blocking) finished 3 requests in 4.559 seconds
```



GET http://localhost:8080/api/comparison

OUTPUT

```
[
 {
   "id": 1,
   "userId": 1,
   "title": "sunt aut facere repellat provident occaecati excepturi optio reprehenderit",
   "body": "quia et suscipit\nsuscipit recusandae consequuntur expedita et cum\nreprehenderit molestiae ut ut quas totam\nnostrum rerum est autem sunt rem eveniet architecto"
 },
     ...
]
```



GET http://localhost:8080/api/comparison/1

OUTPUT

```
{
    "id": 1,
    "userId": 1,
    "title": "sunt aut facere repellat provident occaecati excepturi optio reprehenderit",
    "body": "quia et suscipit\nsuscipit recusandae consequuntur expedita et cum\nreprehenderit molestiae ut ut quas totam\nnostrum rerum est autem sunt rem eveniet architecto"
}
```


    
GET http://localhost:8080/api/comparison/999

OUTPUT

```
{
    "detail": "Post with ID 999 was not found on the external server.",
    "instance": "/api/comparison/999",
    "status": 404,
    "title": "Resource Not Found"
}
```



POST http://localhost:8080/api/comparison

Request body

```
{
	"userId": 1,
  "title": "Spring Boot Training Notes",
  "body": "Created via WebClient."
}
```
    
OUTPUT

```
{
  "id": 101,
  "userId": 1,
  "title": "Spring Boot Training Notes",
  "body": "Created via WebClient."
}
```



PUT http://localhost:8080/api/comparison/1

Request body

```
{
  "userId": 1,
  "title": "Updated Title",
  "body": "Updated body."
}
```
    
OUTPUT

```
{
    "id": 1,
    "userId": 1,
    "title": "Updated Title",
    "body": "Updated body."
}
```



PATCH http://localhost:8080/api/comparison/1/title?title=Patched+Title

OUTPUT

```
{
    "id": 1,
    "userId": 1,
    "title": "Patched Title",
    "body": "quia et suscipit\nsuscipit recusandae consequuntur expedita et cum\nreprehenderit molestiae ut ut quas totam\nnostrum rerum est autem sunt rem eveniet architecto"
}
```



DELETE http://localhost:8080/api/comparison/1

OUTPUT

```
status 204 (No Content)
```


For http://localhost:8080/swagger-ui/index.html#/client-comparison-controller/getPostById
![Swagger output](./docs/images/swagger.png)