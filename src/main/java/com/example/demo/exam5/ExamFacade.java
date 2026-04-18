package com.example.demo.exam5;

import com.example.demo.common.FileUploader;
import com.example.demo.common.Metadata;
import com.example.demo.common.MetadataService;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Propagation;
import org.springframework.transaction.annotation.Transactional;

import java.io.File;

@Service
@RequiredArgsConstructor
public class ExamFacade {

    private final MetadataService metadataService;
    private final FileUploader fileUploader;
    private final Exam5Service exam5Service;

    @Transactional(propagation = Propagation.NEVER)
    public String uploadFile(File file){

        Metadata data = Metadata.builder().path("testPath").build();
        metadataService.createMetadata(data);
        fileUploader.upload(file);
        exam5Service.uploadFile(file, data.getId());

        return "OK";
    }
}
