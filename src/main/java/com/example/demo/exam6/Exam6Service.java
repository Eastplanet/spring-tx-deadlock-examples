package com.example.demo.exam6;

import com.example.demo.common.Board;
import com.example.demo.common.BoardRepository;
import com.example.demo.common.Metadata;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.io.File;
import java.util.concurrent.CompletableFuture;

@Service
@RequiredArgsConstructor
public class Exam6Service {

    private final AsyncFileUploadProcessor processor;
    private final BoardRepository boardRepository;

    @Transactional
    public CompletableFuture<String> uploadFile(File file) {

        // busy wait 5초
        long end = System.currentTimeMillis() + 5_000;
        while (System.currentTimeMillis() < end) {
            // busy wait
        }

        return processor.uploadFile(file, (dataId) -> {

            if(file == null) {
                throw new RuntimeException();
            }

            boardRepository.save(Board.builder().attachmentId(dataId).build());
            return "OK";
        });
    }
}
