package me.cyz.demo.interfaces.dto;

import lombok.Data;

@Data
public class GithubRepoDetailDto {
    private String fullName;
    private String description;
    private String cloneUrl;
    private Integer stars;
    private String createdAt;
}
