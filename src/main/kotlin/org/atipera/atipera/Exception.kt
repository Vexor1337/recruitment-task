package org.atipera.atipera

import org.springframework.http.HttpStatus
import org.springframework.http.ResponseEntity
import org.springframework.web.bind.annotation.ExceptionHandler
import org.springframework.web.bind.annotation.RestControllerAdvice

@RestControllerAdvice
class Exception {

    @ExceptionHandler(GithubUserNotFoundException::class)
    fun handleNotFound(ex: GithubUserNotFoundException): ResponseEntity<ErrorResponseDto> =
        ResponseEntity.status(HttpStatus.NOT_FOUND)
            .body(
                ErrorResponseDto(
                    status = 404,
                    message = "GitHub user not found"
                ))
}

class GithubUserNotFoundException(username: String) :
    RuntimeException("GitHub user not found: $username")