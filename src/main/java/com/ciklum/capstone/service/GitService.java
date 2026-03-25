package com.ciklum.capstone.service;

import org.eclipse.jgit.api.Git;
import org.springframework.stereotype.Service;

import java.io.File;
import java.nio.file.Files;
import java.nio.file.Path;

@Service
public class GitService {

    public String cloneOrResolvePath(String repoUrlOrPath) throws Exception {
        if (repoUrlOrPath == null || repoUrlOrPath.trim().isEmpty()) {
            throw new IllegalArgumentException("URL or Path cannot be empty.");
        }

        if (repoUrlOrPath.startsWith("http://") || repoUrlOrPath.startsWith("https://")) {
            Path tempDir = Files.createTempDirectory("capstone_repo_");
            System.out.println("Cloning remote repository to: " + tempDir.toAbsolutePath());
            Git.cloneRepository()
                    .setURI(repoUrlOrPath)
                    .setDirectory(tempDir.toFile())
                    .call()
                    .close();
            return tempDir.toAbsolutePath().toString();
        } else {
            // Treat as local path
            File localFile = new File(repoUrlOrPath);
            if (!localFile.exists() || !localFile.isDirectory()) {
                throw new IllegalArgumentException("Local path does not exist or is not a directory: " + repoUrlOrPath);
            }
            return localFile.getAbsolutePath();
        }
    }
}
