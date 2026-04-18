package com.example.demo.exam2;

import com.example.demo.common.*;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.io.File;

@Service
@RequiredArgsConstructor
public class Exam2Service {

    private final MetadataService metadataService;
    private final FileUploader fileUploader;
    private final BoardRepository boardRepository;

    @Transactional
    public String uploadFile(File file){

        // busy wait 5초
        long end = System.currentTimeMillis() + 5_000;
        while (System.currentTimeMillis() < end) {
            // busy wait
        }

        // 메타데이터 생성
        Metadata data = Metadata.builder().path("/testPath").build();
        metadataService.createMetadata(data);

        // 파일 업로드
        fileUploader.upload(file);

        // 예외 발생!
        if(file == null){
            throw new RuntimeException();
        }
        boardRepository.save(Board.builder().attachmentId(data.getId()).build());

        return "OK";
    }
}
