package com.example.demo.common;

import org.springframework.stereotype.Component;

import java.io.File;
import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;

@Component
public class FileUploader {

    private static final Path STORAGE_DIR = Paths.get(
            "src", "main", "java", "com", "example", "demo", "storage"
    );

    public boolean upload(File file){
        System.out.println("파일 업로드 시작");
        try {
            Files.createDirectories(STORAGE_DIR);
            Path target = STORAGE_DIR.resolve("helloworld.txt");
            Files.writeString(target, "hello world");
            System.out.println("파일 생성 완료: " + target.toAbsolutePath());
        } catch (IOException e) {
            System.out.println("파일 업로드 실패: " + e.getMessage());
            return false;
        }
        System.out.println("파일 업로드 완료");
        return true;
    }

    public boolean download(){
        System.out.println("파일 다운로드 시작");
        // do something
        System.out.println("파일 다운로드 완료");
        return true;
    }
}
