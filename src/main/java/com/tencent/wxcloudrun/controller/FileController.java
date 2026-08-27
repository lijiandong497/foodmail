package com.tencent.wxcloudrun.controller;

import com.tencent.wxcloudrun.model.StoredFile;
import com.tencent.wxcloudrun.service.FileService;
import org.springframework.http.HttpHeaders;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/api/files")
public class FileController {
  private final FileService fileService;

  public FileController(FileService fileService) {
    this.fileService = fileService;
  }

  @GetMapping("/{id}")
  public ResponseEntity<byte[]> get(@PathVariable String id) {
    StoredFile file = fileService.get(id);
    return ResponseEntity.ok()
        .contentType(MediaType.parseMediaType(file.getContentType()))
        .header(HttpHeaders.CACHE_CONTROL, "public, max-age=31536000")
        .body(file.getData());
  }
}
