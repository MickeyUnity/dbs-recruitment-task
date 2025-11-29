package me.cyz.demo.domain.githubrepo.service;

import com.fasterxml.jackson.databind.JsonNode;
import com.fasterxml.jackson.databind.ObjectMapper;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import me.cyz.demo.domain.githubrepo.entity.GithubRepo;
import org.apache.hc.client5.http.classic.methods.HttpGet;
import org.apache.hc.client5.http.impl.classic.CloseableHttpClient;
import org.apache.hc.client5.http.impl.classic.HttpClients;
import org.apache.hc.core5.http.*;
import org.apache.hc.core5.http.io.entity.EntityUtils;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;

import java.io.IOException;

@Slf4j
@Service
@RequiredArgsConstructor
public class GithubRepoService {
    private final ObjectMapper objectMapper;

    @Value("${github.api.host:https://api.github.com}")
    private String host;

    public GithubRepo getGithubRepo(String owner, String repo) {
        try (CloseableHttpClient httpClient = HttpClients.createDefault()) {
            HttpGet httpGet = new HttpGet(host + "/repos/" + owner + "/" + repo);
            httpGet.addHeader(HttpHeaders.ACCEPT, ContentType.APPLICATION_JSON.getMimeType());

            return httpClient.execute(httpGet, this::handleResponse);
        } catch (IOException e) {
            log.error("Get github repo error", e);
            return null;
        }
    }

    private GithubRepo handleResponse(ClassicHttpResponse response) throws IOException, ParseException {
        int status = response.getCode();

        if (status == HttpStatus.SC_OK) {
            String responseBody = EntityUtils.toString(response.getEntity());
            GithubRepo githubRepo = new GithubRepo();

            // extract requested fields from response body
            JsonNode jsonNode = objectMapper.readTree(responseBody);
            githubRepo.setFullName(jsonNode.get("full_name").asText());
            githubRepo.setDescription(jsonNode.get("description").asText());
            githubRepo.setCloneUrl(jsonNode.get("clone_url").asText());
            githubRepo.setStars(jsonNode.get("stargazers_count").asInt());
            githubRepo.setCreatedAt(jsonNode.get("created_at").asText());

            return githubRepo;
        }

        log.warn("Get github repo failed, status code: {}", status);
        return null;
    }
}
