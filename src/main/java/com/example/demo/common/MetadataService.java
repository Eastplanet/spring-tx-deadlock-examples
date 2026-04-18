package com.example.demo.common;

import lombok.AllArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import static org.springframework.transaction.annotation.Propagation.REQUIRES_NEW;

@Service
@AllArgsConstructor
public class MetadataService {

    private final MetadataRepository repository;

    @Transactional(propagation = REQUIRES_NEW)
    public Metadata createMetadata(Metadata metadata){
        return repository.save(metadata);
    }
}
