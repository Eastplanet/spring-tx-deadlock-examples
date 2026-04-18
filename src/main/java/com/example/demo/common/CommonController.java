package com.example.demo.common;

import com.example.demo.exam1.Exam1Service;
import com.example.demo.exam2.Exam2Service;
import com.example.demo.exam3.Exam3Service;
import com.example.demo.exam4.Exam4Service;
import com.example.demo.exam5.Exam5Service;
import com.example.demo.exam5.ExamFacade;
import com.example.demo.exam6.Exam6Service;
import lombok.RequiredArgsConstructor;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RestController;

import java.util.concurrent.CompletableFuture;

@RestController
@RequiredArgsConstructor
public class CommonController {

    private final Exam1Service exam1Service;
    private final Exam2Service exam2Service;
    private final Exam3Service exam3Service;
    private final Exam4Service exam4Service;
    private final ExamFacade exam5Facade;
    private final Exam6Service exam6Service;

    @GetMapping("exam1")
    public String exam1(){
        try {
            return exam1Service.uploadFile(null);
        } catch (Exception e) {
            return "OK";
        }
    }

    @GetMapping("exam2")
    public String exam2(){
        try {
            return exam2Service.uploadFile(null);
        } catch (Exception e) {
            return "OK";
        }
    }

    @GetMapping("exam3")
    public String exam3(){
        try {
            return exam3Service.uploadFile(null);
        } catch (Exception e) {
            return "OK";
        }
    }

    @GetMapping("exam4")
    public String exam4(){
        try {
            return exam4Service.uploadFile(null);
        } catch (Exception e) {
            return "OK";
        }
    }

    @GetMapping("exam4/no-transaction")
    public String exam4NoTransaction(){
        return "OK";
    }

    @GetMapping("exam5")
    public String exam5(){
        try {
            return exam5Facade.uploadFile(null);
        } catch (Exception e) {
            return "OK";
        }
    }

    @GetMapping("exam6")
    public String exam6(){
        try {
            CompletableFuture<String> completableFuture = exam6Service.uploadFile(null);
            return completableFuture.join();
        } catch (Exception e) {
            return "OK";
        }
    }
}
