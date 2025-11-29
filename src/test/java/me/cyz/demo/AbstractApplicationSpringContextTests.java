package me.cyz.demo;

import com.fasterxml.jackson.databind.ObjectMapper;
import org.apache.commons.lang3.StringUtils;
import org.apache.ibatis.session.SqlSession;
import org.apache.ibatis.session.SqlSessionFactory;
import org.mockserver.integration.ClientAndServer;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.test.context.ActiveProfiles;
import org.springframework.test.context.testng.AbstractTestNGSpringContextTests;
import org.testng.annotations.AfterMethod;
import org.testng.annotations.AfterSuite;
import org.testng.annotations.BeforeSuite;

import java.sql.Connection;
import java.sql.SQLException;
import java.sql.Statement;

@ActiveProfiles("test")
@SpringBootTest(webEnvironment = SpringBootTest.WebEnvironment.DEFINED_PORT)
public class AbstractApplicationSpringContextTests extends AbstractTestNGSpringContextTests {

    protected static final ObjectMapper objectMapper = new ObjectMapper();

    protected static ClientAndServer mockServer;

    @Autowired
    private SqlSessionFactory sqlSessionFactory;

    @BeforeSuite
    public void beforeSuite() {
        mockServer = ClientAndServer.startClientAndServer(8081);
    }

    @AfterSuite
    public void afterSuite() {
        mockServer.stop();
    }

    @AfterMethod
    public void afterMethod() {
        mockServer.reset();
    }

    protected void executeSql(String sql) throws SQLException {
        if (StringUtils.isBlank(sql)) {
            return;
        }
        try (SqlSession sqlSession = sqlSessionFactory.openSession();
             Connection connection = sqlSession.getConnection();
             Statement statement = connection.createStatement()) {
            statement.addBatch(sql);
            statement.executeBatch();
        }
    }
}
