package com.example.demo.exam1;

import com.example.demo.common.*;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.io.File;

@Service
@RequiredArgsConstructor
public class Exam1Service {

    private final MetadataRepository repository;
    private final FileUploader fileUploader;
    private final BoardRepository boardRepository;

    @Transactional
    public String uploadFile(File file){

        // 메타데이터 생성
        Metadata data = Metadata.builder().path("/testPath").build();
        repository.save(data);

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
