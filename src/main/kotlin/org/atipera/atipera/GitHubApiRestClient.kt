package org.atipera.atipera

import org.springframework.beans.factory.annotation.Value
import org.springframework.http.HttpHeaders
import org.springframework.http.MediaType
import org.springframework.stereotype.Component
import org.springframework.web.client.HttpClientErrorException
import org.springframework.web.client.RestClient
import org.springframework.web.client.RestClient.builder
import org.springframework.web.client.body

@Component
class GitHubApiRestClient(
    @Value("\${github.api.base-url}")
    private val baseUrl: String

) {

    private val restClient: RestClient = builder()
        .baseUrl(baseUrl)
        .defaultHeader(HttpHeaders.ACCEPT, MediaType.APPLICATION_JSON_VALUE)
        .build()

    fun getUserRepositories(username: String): List<RepositoryDto> =
        try {
            restClient.get()
                .uri("/users/{username}/repos", username)
                .retrieve()
                .body<List<RepositoryDto>>() ?: emptyList()
        } catch (ex: HttpClientErrorException.NotFound) {
            throw GithubUserNotFoundException(username)
        }

    fun getBranches(owner: String, repo: String): List<BranchDto> =
        restClient.get()
            .uri("/repos/{owner}/{repo}/branches", owner, repo)
            .retrieve()
            .body<List<BranchDto>>() ?: emptyList()
}



