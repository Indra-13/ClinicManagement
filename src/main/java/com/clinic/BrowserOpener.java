package com.clinic;
 
import org.springframework.boot.context.event.ApplicationReadyEvent;
import org.springframework.context.ApplicationListener;
import org.springframework.stereotype.Component;
import java.io.IOException;
 
@Component
public class BrowserOpener implements ApplicationListener<ApplicationReadyEvent> {
 
    @Override
    public void onApplicationEvent(ApplicationReadyEvent event) {
        String url = "https://localhost:9091/";
        try {
           
            new ProcessBuilder("cmd", "/c", "start", url).start();
            System.out.println("Successfully opened landing page in your default browser.");
        } catch (IOException e) {
            System.err.println("Failed to launch Windows browser gateway: " + e.getMessage());
        }
    }
}