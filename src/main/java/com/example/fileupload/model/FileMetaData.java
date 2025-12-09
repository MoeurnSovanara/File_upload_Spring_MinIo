package com.example.fileupload.model;


import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@AllArgsConstructor
@NoArgsConstructor
@Builder
public class FileMetaData {
    private String fileName;
    private String fileType;
    private Long fileSize;
    private String fileUrl;
}
