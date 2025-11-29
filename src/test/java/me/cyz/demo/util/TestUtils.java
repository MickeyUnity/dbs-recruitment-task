package me.cyz.demo.util;

import org.apache.commons.io.IOUtils;
import org.springframework.core.io.ClassPathResource;

import java.io.IOException;
import java.io.InputStream;
import java.nio.charset.StandardCharsets;

public class TestUtils {
    public static String readFile(String classpath) throws IOException {
        ClassPathResource classPathResource = new ClassPathResource(classpath);
        try (InputStream inputStream = classPathResource.getInputStream()) {
            return IOUtils.toString(inputStream, StandardCharsets.UTF_8);
        }
    }
}
