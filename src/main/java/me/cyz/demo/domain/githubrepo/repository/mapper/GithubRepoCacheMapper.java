package me.cyz.demo.domain.githubrepo.repository.mapper;

import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import me.cyz.demo.domain.githubrepo.repository.dao.GithubRepoCacheDao;
import org.apache.ibatis.annotations.Mapper;

@Mapper
public interface GithubRepoCacheMapper extends BaseMapper<GithubRepoCacheDao> {
}
