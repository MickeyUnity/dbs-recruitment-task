package me.cyz.demo.application.service;

import lombok.RequiredArgsConstructor;
import me.cyz.demo.domain.githubrepo.entity.GithubRepo;
import me.cyz.demo.domain.githubrepo.service.GithubRepoCacheService;
import me.cyz.demo.domain.githubrepo.service.GithubRepoService;
import org.springframework.stereotype.Service;

@Service
@RequiredArgsConstructor
public class GithubRepoAppService {
    private final GithubRepoService githubRepoService;

    private final GithubRepoCacheService githubRepoCacheService;

    public GithubRepo getGithubRepo(String owner, String repo, boolean useCache) {
        if (useCache) {
            GithubRepo fromCache = githubRepoCacheService.getFromCache(owner, repo);
            if (fromCache != null) {
                return fromCache;
            }
        }
        GithubRepo githubRepo = githubRepoService.getGithubRepo(owner, repo);
        if (githubRepo != null) {
            // save to cache
            githubRepoCacheService.saveToCache(githubRepo);
        }
        return githubRepo;
    }
}
