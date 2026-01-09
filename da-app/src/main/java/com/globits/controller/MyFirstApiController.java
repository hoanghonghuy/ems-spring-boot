package com.globits.controller;

import com.globits.dto.MyFirstApiDTO;
import com.globits.service.MyFirstApiService;

import java.io.BufferedReader;
import java.io.InputStreamReader;
import java.nio.charset.StandardCharsets;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.multipart.MultipartFile;

@RestController
public class MyFirstApiController {

    @Autowired
    private MyFirstApiService myFirstApiService;

    @GetMapping("/MyFirstApi")
    public String myFirstApi() {
        return myFirstApiService.getServiceString();
    }

    @PostMapping("/MyFirstApi")
    public MyFirstApiDTO createMyFirstApi(@RequestBody MyFirstApiDTO inputDto) {
        System.out.println("Received DTO: code= " + inputDto.getCode() + ", name= " + inputDto.getName() + ", age= " + inputDto.getAge());
        return inputDto;
    }

    @GetMapping("/greeting")
    public String greetUser(@RequestParam(value = "name", defaultValue = "Guest") String visitorName) {
        return "Hello, " + visitorName + "!";
    }

    @PostMapping("/greeting-post")
    public String greetUserPost(@RequestParam("name") String visitorName) {
        return "Hello from POST, " + visitorName + "!";
    }

    @GetMapping("/employee/{employeeId}")
    public String getEmployeeById(@PathVariable String employeeId) {
        return "Fetching information for employee with ID: " + employeeId;
    }

    @GetMapping("/employee/v2/{employeeId}")
    public String getEmployeeByIdV2(@PathVariable("employeeId") Long employeeId) {
        return "Fetching information for employee with numeric ID: " + employeeId;
    }

    @PostMapping("/no-annotation")
    public MyFirstApiDTO postWithoutAnnotation(MyFirstApiDTO inputDto) {
        System.out.println("No Annotation DTO: code=" + inputDto.getCode() + ", name=" + inputDto.getName() + ", age=" + inputDto.getAge());

        return inputDto;
    }

    @PostMapping("/upload")
    public String uploadFiles(@RequestParam("files") MultipartFile[] uploadedFiles) {
        if (uploadedFiles.length == 0) {
            return "Please select a file to upload.";
        }

        // vong lap xu ly tung file 
        for (MultipartFile file : uploadedFiles) {
            System.out.println("--- Processing file: " + file.getOriginalFilename() + "---");
            try (BufferedReader reader = new BufferedReader(new InputStreamReader(file.getInputStream(), StandardCharsets.UTF_8))) {
                String line;
                while ((line = reader.readLine()) != null) {
                    System.out.println(line);
                }
            } catch (Exception e) {
                System.out.println("Error processing file: " + e.getMessage());
                return "Error processing file: " + file.getOriginalFilename();
            }
        }
        return "Successfully processed " + uploadedFiles.length + "file(s)";
    }
}
