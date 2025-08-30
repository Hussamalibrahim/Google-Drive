package com.google.drive.GoogleDrive;

import com.google.api.client.googleapis.javanet.GoogleNetHttpTransport;
import com.google.api.client.json.gson.GsonFactory;
import com.google.api.services.drive.Drive;
import com.google.api.services.drive.DriveScopes;
import com.google.auth.http.HttpCredentialsAdapter;
import com.google.auth.oauth2.GoogleCredentials;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.core.io.Resource;
import java.io.IOException;
import java.security.GeneralSecurityException;
import java.util.Collections;

@Slf4j
@Configuration
@SuppressWarnings("unused")
public class GoogleDriveConfig {

    @Value("${google.service-account.key}")
    private Resource credentialsFile;

    @Value("${google.drive.folder.id}")
    private String folderId;


    @Bean
    public Drive drive() throws IOException, GeneralSecurityException {
        log.info(STR."Loading credentials from: \{credentialsFile.getURL()}");

        GoogleCredentials credentials = GoogleCredentials.fromStream(
                credentialsFile.getInputStream()
        ).createScoped(
                Collections.singleton(DriveScopes.DRIVE)
        );

        log.info("Credentials created, attempting refresh...");
        credentials.refreshIfExpired();
        log.info("Credentials refreshed successfully");

        return new Drive.Builder(
                GoogleNetHttpTransport.newTrustedTransport(),
                GsonFactory.getDefaultInstance(),
                new HttpCredentialsAdapter(credentials))
                .setApplicationName("DriveAPI-SpringBoot")
                .build();
    }

    @Bean
    public String driveFolderId() {
        return folderId;
    }
}