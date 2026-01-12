package org.atipera.atipera

data class RepositoryDto(
    val name: String,
    val owner: GithubOwner,
    val fork: Boolean,
    val branches: List<BranchDto>?

)

data class GithubOwner(
    val login: String
)

data class BranchDto(
    val name: String,
    val commit: CommitDto
) {
    val lastCommitSha: String
        get() = commit.sha
}

data class CommitDto(
    val sha: String
)

data class ErrorResponseDto(
    val status: Int,
    val message: String
)