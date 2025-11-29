package me.cyz.demo.domain.githubrepo.entity;

import lombok.Getter;
import lombok.Setter;

@Getter
@Setter
public class GithubRepo {
    private String fullName;
    private String description;
    private String cloneUrl;
    private Integer stars;
    private String createdAt;
}
