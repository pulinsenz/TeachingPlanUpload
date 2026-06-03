package com.yupi.teachingplanuploadbackend.config;

import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Component;

import javax.annotation.PostConstruct;
import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;

@Component
public class UploadPathConfig {

    @Value("${app.upload.dir:./uploads}")
    private String uploadDir;

    private Path uploadBaseDir;

    @PostConstruct
    public void init() throws IOException {
        Path path = Paths.get(uploadDir);
        if (!path.isAbsolute()) {
            path = Paths.get(System.getProperty("user.dir")).resolve(path);
        }
        this.uploadBaseDir = path.toAbsolutePath().normalize();
        Files.createDirectories(this.uploadBaseDir);
    }

    public Path getUploadBaseDir() {
        return uploadBaseDir;
    }
}
