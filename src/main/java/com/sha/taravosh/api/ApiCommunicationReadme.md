# API-to-API Communication Learning Example

This example runs the same Spring application as two separate processes:

- **Provider** on port `8081`: exposes book data.
- **Consumer** on port `8080`: calls the provider using `RestClient` and `WebClient`, and calls JSONPlaceholder using `WebClient`.

## Start both services

Terminal 1:

```sh
mvn spring-boot:run -Dspring-boot.run.arguments="--spring.profiles.active=provider --server.port=8081"
```

Terminal 2:

```sh
mvn spring-boot:run -Dspring-boot.run.arguments="--spring.profiles.active=consumer --server.port=8080"
```

## Try it

Provider directly:

```sh
curl http://localhost:8081/api/provider/books
curl http://localhost:8081/api/provider/books/2
```

Consumer through `RestClient`:

```sh
curl http://localhost:8080/api/learning/rest-client/books
curl http://localhost:8080/api/learning/rest-client/books/2
```

Consumer through `WebClient`:

```sh
curl http://localhost:8080/api/learning/web-client/books
curl http://localhost:8080/api/learning/web-client/books/2
```

External API through `WebClient`:

```sh
curl http://localhost:8080/api/learning/external/users/1
```

## Concepts demonstrated

- HTTP provider and consumer services
- JSON request/response mapping
- `RestClient` synchronous API calls
- `WebClient` reactive API calls used in blocking MVC controllers
- Base URL configuration
- Spring profiles and separate ports
- 404 propagation from the provider
- Calling an external third-party API

