package me.cyz.demo.domain.githubrepo.repository.dao;

import com.baomidou.mybatisplus.annotation.TableField;
import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableName;
import lombok.Data;

import java.util.Date;

@Data
@TableName("github_repo_cache")
public class GithubRepoCacheDao {
    @TableId("id")
    private Long id;

    @TableField("full_name")
    private String fullName;

    @TableField("description")
    private String description;

    @TableField("clone_url")
    private String cloneUrl;

    @TableField("stars")
    private int stars;

    @TableField("created_at")
    private String createdAt;

    @TableField("created_date")
    private Date createdDate;
}
