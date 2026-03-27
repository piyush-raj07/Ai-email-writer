package com.email.writer.service;

import com.email.writer.model.Content;
import com.email.writer.model.EmailRequest;
import com.email.writer.model.EmailRequestBody;
import com.email.writer.model.Parts;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;
import org.springframework.web.reactive.function.client.WebClient;
import tools.jackson.databind.JsonNode;
import tools.jackson.databind.ObjectMapper;

@Service
public class EmailGeneratroService {

    @Value("${gemini.api.url}")
    private  String geminiApiUrl;

    @Value("${gemini.api.key}")
    private String geminiApikey;


    private final WebClient WebClient;

    public EmailGeneratroService(WebClient webClient, org.springframework.web.reactive.function.client.WebClient webClient1) {
        WebClient = webClient1;

    }

    public String  generateEmailReply(EmailRequest emailRequest){
        //build the promt
        String promt= buildPromt(emailRequest);

        //craft request
        Parts parts = new Parts();
        parts.setText(promt);

        Content content=new Content();
        content.setParts(new Parts[]{ parts });

        Content[] contents=new Content[]{content};
        EmailRequestBody emailRequestBody=new EmailRequestBody();
        emailRequestBody.setContents(contents);

        //Do the request

        String response = WebClient.post()
                .uri(geminiApiUrl + "?key=" + geminiApikey)
                .header("Content-Type", "application/json")
                .bodyValue(emailRequestBody)
                .retrieve()
                .bodyToMono(String.class)
                .block();

        // return the response
        return  extractResponseContent(response);
    }

    private String extractResponseContent(String response) {

        try{
            ObjectMapper mapper=new ObjectMapper();
            JsonNode rootNode= mapper.readTree(response);

            return rootNode.path("candidates")
                    .get(0)
                    .path("content")
                    .path("parts")
                    .get(0)
                    .path("text")
                    .asString();

        }catch (Exception e){
            return "Error processing request"+ e.getMessage();
        }

    }

    private String buildPromt(EmailRequest emailRequest) {
        StringBuilder promt=new StringBuilder();
        promt.append("Generate a professional email reply for the hte following email content.. Please dont generate a subject reply  ");
        if(emailRequest.getTone() != null && emailRequest.getTone().isEmpty()){
            promt.append("Use a ").append(emailRequest.getTone()).append(" tone.");

        }
        promt.append("\n Original email: \n").append(emailRequest.getEmailContent());
        return promt.toString();
    }

}
