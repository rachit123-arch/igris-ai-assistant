package com.igris;

import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.context.ConfigurableApplicationContext;

@SpringBootApplication
public class Main {

    public static void main(String[] args) throws Exception {
        ConfigurableApplicationContext context = SpringApplication.run(Main.class, args);

        WhisperListener listener = new WhisperListener();
        CommandParser brain = new CommandParser();
        ActionExecutor executor = new ActionExecutor();
        VoiceSpeaker speaker = new VoiceSpeaker();
        OllamaBrain ollamaBrain = new OllamaBrain();

        System.out.println("Igris ready hai! Bolna shuru karo.");
        speaker.speak("Hello! Main Igris hoon, aapka assistant.");

        while (true) {
            String heardText = listener.listen();
            System.out.println("Suna: " + heardText);

            if (heardText.isEmpty()) continue;
            if (heardText.toLowerCase().contains("stop") || heardText.toLowerCase().contains("bye")) {
                System.out.println("Igris: Alvida!");
                speaker.speak("Alvida! Phir milte hain.");
                break;
            }

            String intent = brain.parse(heardText);
            String response = intent.equals("UNKNOWN")
                    ? ollamaBrain.askOllama(heardText)
                    : executor.execute(intent, heardText);

            System.out.println("Igris: " + response);
            speaker.speak(response);
        }
    }
}