package com.example.multichannelorderintegration.config;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;

import org.apache.sshd.server.SshServer;
import org.apache.sshd.server.keyprovider.SimpleGeneratorHostKeyProvider;
import org.apache.sshd.sftp.server.SftpSubsystemFactory;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

@Configuration
public class SftpServerConfig {

    @Value("${sftp.server.port}")
    private int port;

    @Value("${sftp.server.username}")
    private String username;

    @Value("${sftp.server.password}")
    private String password;

    @Value("${sftp.server.directory}")
    private String directory;

    @Bean(initMethod = "start", destroyMethod = "stop")
    public SshServer embeddedSftpServer() throws IOException {

        Path basePath = Path.of(directory);
        Files.createDirectories(basePath);

        Files.createDirectories(basePath.resolve("incoming"));
        Files.createDirectories(basePath.resolve("processed"));
        Files.createDirectories(basePath.resolve("error"));

        SshServer server = SshServer.setUpDefaultServer();

        server.setHost("localhost");
        server.setPort(port);

        server.setKeyPairProvider(
            new SimpleGeneratorHostKeyProvider(
                basePath.resolve("hostkey.ser")
            )
        );

        server.setPasswordAuthenticator(
            (user, pass, session) ->
                username.equals(user) && password.equals(pass)
        );

        server.setSubsystemFactories(
            java.util.List.of(new SftpSubsystemFactory.Builder().build())
        );

        server.setFileSystemFactory(
            new org.apache.sshd.common.file.virtualfs.VirtualFileSystemFactory(
                basePath
            )
        );

        return server;
    }
}
