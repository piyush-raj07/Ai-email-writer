package com.email.writer.controller;


import com.email.writer.model.EmailRequest;
import com.email.writer.service.EmailGeneratroService;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.HashMap;
import java.util.Map;

@RestController
@CrossOrigin(origins = "*")
@RequestMapping("/api/email")
@Slf4j
public class EmailGeneratorController {

    @Autowired
    EmailGeneratroService emailGeneratroService;

    @PostMapping("/generate")
    public ResponseEntity<String> generateEmail(@RequestBody EmailRequest emailRequest){

        log.info("Email request hit");
        String emailresponse = emailGeneratroService.generateEmailReply(emailRequest);
        return ResponseEntity.ok(emailresponse);
    }

}
