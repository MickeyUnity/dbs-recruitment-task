package me.cyz.demo.domain.githubrepo.repository.persistence;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import lombok.RequiredArgsConstructor;
import me.cyz.demo.domain.githubrepo.entity.GithubRepo;
import me.cyz.demo.domain.githubrepo.repository.dao.GithubRepoCacheDao;
import me.cyz.demo.domain.githubrepo.repository.facade.GithubRepoCacheRepository;
import me.cyz.demo.domain.githubrepo.repository.mapper.GithubRepoCacheMapper;
import org.springframework.stereotype.Component;

import java.util.Date;

@Component
@RequiredArgsConstructor
public class GithubRepoCacheRepositoryImpl implements GithubRepoCacheRepository {
    private final GithubRepoCacheMapper githubRepoCacheMapper;

    @Override
    public void saveRepoCache(GithubRepo githubRepo) {
        GithubRepoCacheDao githubRepoCacheDao = new GithubRepoCacheDao();
        githubRepoCacheDao.setFullName(githubRepo.getFullName());
        githubRepoCacheDao.setDescription(githubRepo.getDescription());
        githubRepoCacheDao.setCloneUrl(githubRepo.getCloneUrl());
        githubRepoCacheDao.setStars(githubRepo.getStars());
        githubRepoCacheDao.setCreatedAt(githubRepo.getCreatedAt());
        githubRepoCacheMapper.insert(githubRepoCacheDao);
    }

    @Override
    public GithubRepo getCache(String owner, String repo, Date earliestDate) {
        LambdaQueryWrapper<GithubRepoCacheDao> queryWrapper = new LambdaQueryWrapper<>();
        if (earliestDate != null) {
            // ignore results earlier than earliestDate (similar to expiration of cache)
            queryWrapper.ge(GithubRepoCacheDao::getCreatedDate, earliestDate);
        }

        // find the latest cache for target repo full name
        queryWrapper.eq(GithubRepoCacheDao::getFullName, owner + "/" + repo)
                .orderByDesc(GithubRepoCacheDao::getCreatedDate)
                .last("limit 1");
        GithubRepoCacheDao githubRepoCacheDao = githubRepoCacheMapper.selectOne(queryWrapper);
        if (githubRepoCacheDao == null) {
            return null;
        }
        GithubRepo githubRepo = new GithubRepo();
        githubRepo.setFullName(githubRepoCacheDao.getFullName());
        githubRepo.setDescription(githubRepoCacheDao.getDescription());
        githubRepo.setCloneUrl(githubRepoCacheDao.getCloneUrl());
        githubRepo.setStars(githubRepoCacheDao.getStars());
        githubRepo.setCreatedAt(githubRepoCacheDao.getCreatedAt());
        return githubRepo;
    }
}
