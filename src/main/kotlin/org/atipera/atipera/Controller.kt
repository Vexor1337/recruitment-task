package org.atipera.atipera

import org.springframework.web.bind.annotation.GetMapping
import org.springframework.web.bind.annotation.RequestMapping
import org.springframework.web.bind.annotation.RequestParam
import org.springframework.web.bind.annotation.RestController

@RestController
@RequestMapping("/get")
class Controller(private val service: Service) {

    @GetMapping
    fun getRepositoriesByUsername(@RequestParam username: String) : List<RepositoryDto> = service.getRepositories(username)


}