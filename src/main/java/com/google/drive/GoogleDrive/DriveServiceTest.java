package com.google.drive.GoogleDrive;

import com.google.api.client.http.InputStreamContent;
import com.google.api.services.drive.Drive;
import com.google.api.services.drive.model.File;
import lombok.extern.slf4j.Slf4j;
import org.jetbrains.annotations.NotNull;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;
import org.springframework.web.multipart.MultipartFile;
import java.io.ByteArrayOutputStream;
import java.io.IOException;
import java.util.Collections;
import java.util.List;

@Slf4j
@Service
public class DriveServiceTest {

    @Autowired
    private Drive drive;
    @Value("${google.drive.folder.id}")
    private String folderId;


    public String uploadFile(@NotNull MultipartFile file) throws IOException {

        File fileMetadata = new File();
        fileMetadata.setName(file.getOriginalFilename());
        fileMetadata.setParents(Collections.singletonList(folderId));

        InputStreamContent mediaContent = new InputStreamContent(
                file.getContentType(),
                file.getInputStream()
        );


        return drive.files()
                .create(fileMetadata, mediaContent)
                .setFields("id, webViewLink")
                .execute()
                .getId();
    }

    public List<File> listFiles() throws IOException {
        try {
            log.info("Attempting to list files in folder: {}", folderId);

            String query = String.format("'%s' in parents", folderId);

            log.info("Using query: {}", query);

            // files to return new files and list because there a list of files
            List<File> files = drive.files()
                    .list()
                    //to know were the file should take it
                    .setQ(query)
                    .setFields("files(id, name, webViewLink, mimeType)")
                    .execute()
                    .getFiles();

            log.info("Found {} files", files.size());
            return files;
        } catch (Exception e) {
            log.error("Error listing files: {}", e.getMessage());
            throw e;
        }
    }

    public byte[] downloadFile(String fileId) throws IOException {
        ByteArrayOutputStream outputStream = new ByteArrayOutputStream();
        drive.files().get(fileId).executeMediaAndDownloadTo(outputStream);
        return outputStream.toByteArray();
    }
}