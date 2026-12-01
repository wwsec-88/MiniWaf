package org.example.miniwaf.model.entity;

import lombok.Data;

@Data
public class CertInfo {
    private Integer certId;
    private String fileName;
    private String filePath;
    private Long fileSize;
    private Long createdAt;
}


