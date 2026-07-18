package com.igris;
import java.io.*;
import java.net.*;
import org.json.JSONObject;
import javax.sound.sampled.*;

public class VoiceSpeaker {

    public void speak(String text) throws Exception {
        File audioFile = requestSpeech(text);
        playAudioSilently(audioFile);
    }

    private File requestSpeech(String text) throws Exception {
        URL url = new URL("http://localhost:5000/speak");
        HttpURLConnection conn = (HttpURLConnection) url.openConnection();
        conn.setRequestMethod("POST");
        conn.setDoOutput(true);
        conn.setRequestProperty("Content-Type", "application/json; utf-8");

        JSONObject json = new JSONObject();
        json.put("text", text);

        try (OutputStream os = conn.getOutputStream()) {
            byte[] input = json.toString().getBytes("utf-8");
            os.write(input, 0, input.length);
        }

        int responseCode = conn.getResponseCode();

        if (responseCode != 200) {
            BufferedReader reader = new BufferedReader(new InputStreamReader(conn.getErrorStream()));
            StringBuilder errorResponse = new StringBuilder();
            String line;
            while ((line = reader.readLine()) != null) {
                errorResponse.append(line);
            }
            throw new Exception("TTS server error: " + errorResponse.toString());
        }

        File outputFile = new File("igris_response.wav");
        try (InputStream is = conn.getInputStream();
             FileOutputStream fos = new FileOutputStream(outputFile)) {
            byte[] buffer = new byte[4096];
            int bytesRead;
            while ((bytesRead = is.read(buffer)) != -1) {
                fos.write(buffer, 0, bytesRead);
            }
        }

        return outputFile;
    }

    private void playAudioSilently(File audioFile) throws Exception {
        AudioInputStream audioStream = AudioSystem.getAudioInputStream(audioFile);
        Clip clip = AudioSystem.getClip();
        clip.open(audioStream);
        clip.start();

        // Audio khatam hone tak wait karo
        Thread.sleep(clip.getMicrosecondLength() / 1000 + 200);
        clip.close();
        audioStream.close();
    }
}