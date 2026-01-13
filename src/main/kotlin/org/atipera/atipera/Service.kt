package org.atipera.atipera

import org.springframework.stereotype.Service
import java.util.concurrent.CompletableFuture
import java.util.concurrent.Executors

@Service
class Service(
    private val client: GitHubApiRestClient
) {

    private val executor = Executors.newFixedThreadPool(4)

    fun getRepositories(username: String): List<RepositoryDto> {
        val repositories = client.getUserRepositories(username)
            .filter { !it.fork }

        val futures = repositories.map { repo ->
            CompletableFuture.supplyAsync(
                {
                    val branches = client.getBranches(repo.owner.login, repo.name)
                    repo.copy(branches = branches)
                },
                executor
            )
        }

        return futures.map { it.join() }
    }
}