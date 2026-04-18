package com.example.demo.exam6;

import com.example.demo.common.FileUploader;
import com.example.demo.common.Metadata;
import com.example.demo.common.MetadataService;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Component;
import org.springframework.transaction.support.TransactionTemplate;

import java.io.File;
import java.util.concurrent.CompletableFuture;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;
import java.util.function.Function;

@Component
@RequiredArgsConstructor
public class AsyncFileUploadProcessor {

    private final MetadataService metadataService;
    private final FileUploader fileUploader;
    private final TransactionTemplate transactionTemplate;
    private final ExecutorService executorService = Executors.newFixedThreadPool(5);

    public <T> CompletableFuture<T> uploadFile(File file, Function<Long, T> callback) {
        return CompletableFuture
                .supplyAsync(() -> {
                    // 1. Metadata 생성
                    Metadata data = Metadata.builder()
                            .path("testPath")
                            .build();
                    metadataService.createMetadata(data);

                    // 2. 파일 업로드
                    fileUploader.upload(file);

                    return data.getId();
                }, executorService)
                .thenApply(dataId -> transactionTemplate.execute(status -> callback.apply(dataId)));
    }
}
