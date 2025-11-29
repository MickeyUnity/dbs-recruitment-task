package me.cyz.demo.interfaces.facade;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.fasterxml.jackson.databind.JsonNode;
import me.cyz.demo.AbstractApplicationSpringContextTests;
import me.cyz.demo.domain.githubrepo.repository.dao.GithubRepoCacheDao;
import me.cyz.demo.domain.githubrepo.repository.mapper.GithubRepoCacheMapper;
import me.cyz.demo.util.TestUtils;
import org.apache.commons.lang3.StringUtils;
import org.mockserver.model.HttpRequest;
import org.mockserver.model.HttpResponse;
import org.skyscreamer.jsonassert.JSONAssert;
import org.skyscreamer.jsonassert.JSONCompareMode;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.web.client.TestRestTemplate;
import org.springframework.http.ResponseEntity;
import org.testng.Assert;
import org.testng.annotations.DataProvider;
import org.testng.annotations.Test;

public class GithubRepoControllerTest extends AbstractApplicationSpringContextTests {
    @Autowired
    private GithubRepoCacheMapper githubRepoCacheMapper;

    @DataProvider(name = "getGithubRepositoryDetail")
    public Object[][] data_getGithubRepositoryDetail() {
        return new Object[][]{
                {"01.success_no_cache"},
                {"02.success_use_cache"},
                {"03.success_not_use_cache"},
                {"04.fail_not_cound"}
        };
    }

    @Test(dataProvider = "getGithubRepositoryDetail")
    public void test_getGithubRepositoryDetail(String dir) throws Exception {
        // prepare params
        String baseDir = "test_data/GithubRepoControllerTest/test_getGithubRepositoryDetail/" + dir + "/";

        // read params
        String paramsString = TestUtils.readFile(baseDir + "params.json");
        JsonNode paramsJsonNode = objectMapper.readTree(paramsString);
        String owner = paramsJsonNode.get("owner").asText();
        String repo = paramsJsonNode.get("repository").asText();
        boolean useCache = paramsJsonNode.get("use_cache").asBoolean();
        int statusCode = paramsJsonNode.get("status_code").asInt();

        // mock response from github
        String responseBody = TestUtils.readFile(baseDir + "responseBody.json");
        mockServer.when(HttpRequest.request().withMethod("GET").withPath("/repos/spring-projects/spring-boot"))
                .respond(HttpResponse.response().withStatusCode(statusCode).withBody(responseBody));

        // prepare database
        String initSql = TestUtils.readFile(baseDir + "init.sql");
        executeSql(initSql);

        try {
            // execute api call
            String path = "http://localhost:8080/repositories/" + owner + "/" + repo;
            if (!useCache) {
                path = path + "?use_cache=false";
            }
            TestRestTemplate restTemplate = new TestRestTemplate();
            ResponseEntity<String> responseEntity = restTemplate.getForEntity(path, String.class);

            // check result
            // read results
            String resultString = TestUtils.readFile(baseDir + "result.json");
            JsonNode resultJsonNode = objectMapper.readTree(resultString);

            // check response
            int expectCode = resultJsonNode.get("status_code").asInt();
            Assert.assertEquals(responseEntity.getStatusCodeValue(), expectCode);

            String expectBody = TestUtils.readFile(baseDir + "resultBody.json");
            if (StringUtils.isBlank(expectBody)) {
                Assert.assertNull(responseEntity.getBody());
            } else {
                JSONAssert.assertEquals(expectBody, responseEntity.getBody(), JSONCompareMode.NON_EXTENSIBLE);
            }

            // check database
            LambdaQueryWrapper<GithubRepoCacheDao> queryWrapper = new LambdaQueryWrapper<>();
            queryWrapper.eq(GithubRepoCacheDao::getFullName, owner + "/" + repo);
            Long count = githubRepoCacheMapper.selectCount(queryWrapper);
            Long expectCount = resultJsonNode.get("count").asLong();
            Assert.assertEquals(count, expectCount);
        } finally {
            // rollback database
            String rollbackSql = TestUtils.readFile(baseDir + "rollback.sql");
            executeSql(rollbackSql);
        }
    }
}
