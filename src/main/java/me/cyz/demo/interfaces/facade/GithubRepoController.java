package me.cyz.demo.interfaces.facade;

import lombok.RequiredArgsConstructor;
import me.cyz.demo.application.service.GithubRepoAppService;
import me.cyz.demo.domain.githubrepo.entity.GithubRepo;
import me.cyz.demo.interfaces.assembler.GithubRepoAssembler;
import me.cyz.demo.interfaces.dto.GithubRepoDetailDto;
import org.apache.commons.lang3.StringUtils;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequiredArgsConstructor
public class GithubRepoController {
    private final GithubRepoAppService githubRepoAppService;

    @GetMapping("/repositories/{owner}/{repository-name}")
    public ResponseEntity<GithubRepoDetailDto> getGithubRepositoryDetail(@PathVariable("owner") String owner,
                                                                         @PathVariable("repository-name") String repositoryName,
                                                                         @RequestParam(value = "use-cache", required = false, defaultValue = "true") boolean useCache) {
        // validate params
        if (StringUtils.isAnyBlank(owner, repositoryName)) {
            throw new IllegalArgumentException("owner and repository name cannot be blank");
        }
        if (owner.contains("/") || repositoryName.contains("/")) {
            throw new IllegalArgumentException("owner and repository name may not contain '/'");
        }

        // get and respond
        GithubRepo githubRepo = githubRepoAppService.getGithubRepo(owner, repositoryName, useCache);
        if (githubRepo == null) {
            return ResponseEntity.notFound().build();
        }
        return ResponseEntity.ok(GithubRepoAssembler.toGithubRepoDetailDto(githubRepo));
    }
}
