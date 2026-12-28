package com.ragchatbot.ragchatbot;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
public class TestController {
    @GetMapping("/api/health")
    public String heatlh() {
        return "Documind Backend is Running!";
    }
    
}
