package com.example.demo.exam5;

import com.example.demo.common.*;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.io.File;

@Service
@RequiredArgsConstructor
public class Exam5Service {

    private final BoardRepository boardRepository;

    @Transactional
    public String uploadFile(File file, Long dataId) {

        // busy wait 5초
        long end = System.currentTimeMillis() + 5_000;
        while (System.currentTimeMillis() < end) {
            // busy wait
        }

        if (file == null) {
            throw new RuntimeException();
        }
        boardRepository.save(Board.builder().attachmentId(dataId).build());

        return "OK";
    }
}
