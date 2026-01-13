import com.github.tomakehurst.wiremock.WireMockServer
import com.github.tomakehurst.wiremock.client.WireMock.*
import com.github.tomakehurst.wiremock.core.WireMockConfiguration.options
import org.assertj.core.api.Assertions.assertThat
import org.atipera.atipera.AtiperaApplication
import org.atipera.atipera.GitHubApiRestClient
import org.atipera.atipera.GithubUserNotFoundException
import org.atipera.atipera.Service
import org.junit.jupiter.api.AfterEach
import org.junit.jupiter.api.BeforeEach
import org.junit.jupiter.api.Test
import org.junit.jupiter.api.assertThrows
import org.springframework.boot.test.context.SpringBootTest
import org.springframework.test.context.ActiveProfiles
import org.springframework.util.StopWatch
import org.springframework.web.client.HttpClientErrorException

@SpringBootTest(classes = [AtiperaApplication::class])
@ActiveProfiles("test")
class GitHubServiceHappyPathIT {

    private lateinit var wireMock: WireMockServer
    private lateinit var service: Service

    @BeforeEach
    fun setUp() {
        wireMock = WireMockServer(options().dynamicPort())
        wireMock.start()

        configureFor("localhost", wireMock.port())

        val client = GitHubApiRestClient(
            baseUrl = wireMock.baseUrl()
        )

        service = Service(client)
    }

    @AfterEach
    fun tearDown() {
        wireMock.stop()
    }

    @Test
    fun `should return non-fork repositories with branches and commit sha`() {
        stubFor(
            get(urlEqualTo("/users/john/repos"))
                .willReturn(
                    okJson(
                        """
                        [
                          {
                            "name": "repo1",
                            "fork": false,
                            "owner": { "login": "john" }
                          },
                          {
                            "name": "repo2",
                            "fork": true,
                            "owner": { "login": "john" }
                          }
                        ]
                        """
                    )
                )
        )

        stubFor(
            get(urlEqualTo("/repos/john/repo1/branches"))
                .willReturn(
                    okJson(
                        """
                        [
                          {
                            "name": "main",
                            "commit": { "sha": "abc123" }
                          },
                          {
                            "name": "dev",
                            "commit": { "sha": "def456" }
                          }
                        ]
                        """
                    )
                )
        )

        // when
        val result = service.getRepositories("john")

        // then
        assertThat(result).hasSize(1)

        val repo = result.single()
        assertThat(repo.name).isEqualTo("repo1")
        assertThat(repo.owner.login).isEqualTo("john")

        assertThat(repo.branches)
            .extracting<String> { it.commit.sha }
            .containsExactly("abc123", "def456")
    }

    @Test
    fun `404 - github user not found`() {
        wireMock.stubFor(
            get(urlEqualTo("/users/unknown/repos"))
                .willReturn(aResponse().withStatus(404))
        )

        val exception = assertThrows<GithubUserNotFoundException> {
            service.getRepositories("unknown")
        }

        assertThat(exception.message).contains("unknown")
    }

    @Test
    fun `401 - unauthorized access`() {
        wireMock.stubFor(
            get(urlEqualTo("/users/john/repos"))
                .willReturn(aResponse().withStatus(401))
        )

        val exception = assertThrows<HttpClientErrorException.Unauthorized> {
            service.getRepositories("john")
        }

        assertThat(exception.statusCode.value()).isEqualTo(401)
    }

    @Test
    fun `should fetch branches in parallel and finish in about 2 seconds`() {
        // given
        stubFor(
            get(urlEqualTo("/users/john/repos"))
                .willReturn(
                    aResponse()
                        .withFixedDelay(1000)
                        .withHeader("Content-Type", "application/json")
                        .withBody(
                            """
                        [
                          { "name": "repo1", "fork": false, "owner": { "login": "john" } },
                          { "name": "repo2", "fork": false, "owner": { "login": "john" } },
                          { "name": "repo3", "fork": true,  "owner": { "login": "john" } }
                        ]
                        """
                        )
                )
        )

        stubFor(
            get(urlEqualTo("/repos/john/repo1/branches"))
                .willReturn(
                    aResponse()
                        .withFixedDelay(1000)
                        .withHeader("Content-Type", "application/json")
                        .withBody(
                            """
                        [
                          { "name": "main", "commit": { "sha": "abc123" } }
                        ]
                        """
                        )
                )
        )

        stubFor(
            get(urlEqualTo("/repos/john/repo2/branches"))
                .willReturn(
                    aResponse()
                        .withFixedDelay(1000)
                        .withHeader("Content-Type", "application/json")
                        .withBody(
                            """
                        [
                          { "name": "main", "commit": { "sha": "def456" } }
                        ]
                        """
                        )
                )
        )

        val stopWatch = StopWatch()
        stopWatch.start()

        // when
        val result = service.getRepositories("john")

        stopWatch.stop()
        val duration = stopWatch.totalTimeMillis

        // then — funkcjonalnie
        assertThat(result).hasSize(2)

        // then — liczba requestów
        verify(3, getRequestedFor(urlMatching(".*")))

        // then — czas (dowód równoległości)
        assertThat(duration)
            .isGreaterThanOrEqualTo(2000)
            .isLessThan(2500)
    }

}
