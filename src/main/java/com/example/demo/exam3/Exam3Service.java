package com.example.demo.exam3;

import com.example.demo.common.*;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.io.File;

@Service
@RequiredArgsConstructor
public class Exam3Service {

    private final MetadataService metadataService;
    private final FileUploader fileUploader;
    private final BoardRepository boardRepository;

    // → A Connection Pool
    @Transactional
    public String uploadFile(File file) {

        // busy wait 5초
        long end = System.currentTimeMillis() + 5_000;
        while (System.currentTimeMillis() < end) {
            // busy wait
        }

        // REQUIRES_NEW → B Connection Pool
        Metadata data = Metadata.builder().path("testPath").build();
        metadataService.createMetadata(data);

        fileUploader.upload(file);


        if (file == null) {
            throw new RuntimeException("File is null!");
        }
        boardRepository.save(Board.builder().attachmentId(data.getId()).build());

        return "OK";
    }
}
