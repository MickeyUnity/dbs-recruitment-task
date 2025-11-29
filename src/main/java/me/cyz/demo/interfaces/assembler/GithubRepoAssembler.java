package me.cyz.demo.interfaces.assembler;

import me.cyz.demo.domain.githubrepo.entity.GithubRepo;
import me.cyz.demo.interfaces.dto.GithubRepoDetailDto;

public class GithubRepoAssembler {
    public static GithubRepoDetailDto toGithubRepoDetailDto(GithubRepo githubRepo) {
        GithubRepoDetailDto githubRepoDetailDto = new GithubRepoDetailDto();
        githubRepoDetailDto.setFullName(githubRepo.getFullName());
        githubRepoDetailDto.setDescription(githubRepo.getDescription());
        githubRepoDetailDto.setCloneUrl(githubRepo.getCloneUrl());
        githubRepoDetailDto.setStars(githubRepo.getStars());
        githubRepoDetailDto.setCreatedAt(githubRepo.getCreatedAt());
        return githubRepoDetailDto;
    }
}
