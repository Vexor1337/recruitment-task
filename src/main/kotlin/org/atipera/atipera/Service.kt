package org.atipera.atipera

import org.springframework.stereotype.Service

@Service
class Service(private val client: GitHubApiRestClient) {

    fun getRepositories(username: String): List<RepositoryDto> {
        val repos = client.getUserRepositories(username)
            .filter { !it.fork }

        return repos.map { repo ->
            val branches = client.getBranches(repo.owner.login, repo.name)
            repo.copy(branches = branches)
        }
    }
    }
