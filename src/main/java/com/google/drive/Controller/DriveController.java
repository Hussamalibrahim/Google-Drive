package com.google.drive.Controller;


import com.google.drive.GoogleDrive.DriveServiceTest;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpHeaders;
import org.springframework.ui.Model;
import org.springframework.http.ResponseEntity;
import org.springframework.stereotype.Controller;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.multipart.MultipartFile;

import java.io.IOException;

@SuppressWarnings("all")
@Controller
@RequestMapping("/api/drive")
public class DriveController {

    @Autowired
    private  DriveServiceTest driveService;



    @GetMapping("/files")
    public String listFiles(Model model) throws IOException {
        model.addAttribute("files", driveService.listFiles());
        return "drive/list";
    }

    @PostMapping("/upload")
    public String uploadFile(@RequestParam("file") MultipartFile file, Model model) {
        try {
            System.out.println(driveService.uploadFile(file));
            model.addAttribute("success", true);
        } catch (IOException e) {
            model.addAttribute("success", false);
            model.addAttribute("message", e.getMessage());
        }
        return "upload-result";
    }

    @GetMapping("/download/{fileId}")
    public ResponseEntity<byte[]> downloadFile(@PathVariable String fileId) {
        try {
            byte[] fileContent = driveService.downloadFile(fileId);
            return ResponseEntity.ok()
                    .header(HttpHeaders.CONTENT_DISPOSITION, "attachment")
                    .body(fileContent);
        } catch (IOException e) {
            return ResponseEntity.internalServerError().build();
        }
    }
}