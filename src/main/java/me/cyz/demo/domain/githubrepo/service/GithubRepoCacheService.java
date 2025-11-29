package me.cyz.demo.domain.githubrepo.service;

import lombok.RequiredArgsConstructor;
import me.cyz.demo.domain.githubrepo.entity.GithubRepo;
import me.cyz.demo.domain.githubrepo.repository.facade.GithubRepoCacheRepository;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.scheduling.concurrent.CustomizableThreadFactory;
import org.springframework.stereotype.Service;

import java.util.Date;
import java.util.concurrent.CompletableFuture;
import java.util.concurrent.LinkedBlockingQueue;
import java.util.concurrent.ThreadPoolExecutor;
import java.util.concurrent.TimeUnit;

@Service
@RequiredArgsConstructor
public class GithubRepoCacheService {
    private static final ThreadPoolExecutor EXECUTOR = new ThreadPoolExecutor(1, 1, 0, TimeUnit.SECONDS,
            new LinkedBlockingQueue<>(), new CustomizableThreadFactory("GithubRepoCacheService-"),
            new ThreadPoolExecutor.CallerRunsPolicy());

    private final GithubRepoCacheRepository githubRepoCacheRepository;

    /**
     * expiration time in seconds for github repo cache. 0 means caches never expire.
     */
    @Value("${cache.expiration:0}")
    private long expirationSeconds;

    public GithubRepo getFromCache(String owner, String repo) {
        Date expirationDate = expirationSeconds == 0
                ? null
                : new Date(System.currentTimeMillis() - expirationSeconds * 1000);
        return githubRepoCacheRepository.getCache(owner, repo, expirationDate);
    }

    public void saveToCache(GithubRepo githubRepo) {
        CompletableFuture.runAsync(() -> doSave(githubRepo), EXECUTOR);
    }

    private void doSave(GithubRepo githubRepo) {
        githubRepoCacheRepository.saveRepoCache(githubRepo);
    }
}
