package me.cyz.demo.domain.githubrepo.repository.facade;

import me.cyz.demo.domain.githubrepo.entity.GithubRepo;

import java.util.Date;

public interface GithubRepoCacheRepository {
    void saveRepoCache(GithubRepo githubRepo);

    GithubRepo getCache(String owner, String repo, Date earliestDate);
}
