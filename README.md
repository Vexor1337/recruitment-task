# GitHub Repositories API

A REST API built with Spring Boot and Kotlin that returns all non‑fork GitHub repositories for a given user, including branch details.  
The API uses the official GitHub REST API v3: https://developer.github.com/v3

## Features

- Returns all **non‑fork** public repositories for a given GitHub username
- For each repository:
  - Repository name
  - Owner login
  - List of branches with:
    - Branch name
    - Last commit SHA
- Returns a structured **404 JSON response** when the GitHub user does not exist

## Authorization 

This API communicates with GitHub, which enforces strict rate limits for unauthenticated requests. To avoid hitting rate limits, you should provide a **GitHub Personal Access Token**. The token must be passed in the `Authorization` header.

## Example
```http

GET http://localhost:8080/get?username=Vexor1337
Accept: application/json
Authorization: token *your_token*
```
## Endpoint

### GET `/get?username={username}`

#### Successful Response (200)

```json
[
  {
    "repositoryName": "example-repo",
    "ownerLogin": "octocat",
    "branches": [
      {
        "name": "main",
        "lastCommitSha": "a94f5374fce5ed..."
      }
    ]
  }
]
```
## User Not Found (404)
```json
{
  "status": 404,
  "message": "GitHub user 'someUser' not found"
}
```
## Controller Example

```kotlin
@RestController
@RequestMapping("/get")
class Controller(private val service: Service) {

    @GetMapping
    fun getRepositoriesByUsername(@RequestParam username: String): List<RepositoryDto> =
        service.getRepositories(username)
}
```

## Running the Application
```gradle
Build
./gradlew build

Run
./gradlew bootRun
```

## Technologies
-Kotlin

-Spring Boot
