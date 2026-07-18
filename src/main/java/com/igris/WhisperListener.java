package com.igris;

import java.io.*;
import java.net.*;
import javax.sound.sampled.*;
import org.json.JSONObject;

public class WhisperListener {

    private static final int SILENCE_THRESHOLD = 500;      // ye number adjust kar sakte ho
    private static final int SILENCE_DURATION_MS = 1500;   // 1.5 second chup rehne pe stop
    private static final int MAX_RECORDING_MS = 15000;      // max 15 second tak record karega

    public String listen() throws Exception {
        File audioFile = recordAudioWithSilenceDetection();
        String text = sendToWhisperServer(audioFile);
        audioFile.delete();
        return text;
    }

    private File recordAudioWithSilenceDetection() throws Exception {
        AudioFormat format = new AudioFormat(16000, 16, 1, true, false);
        DataLine.Info info = new DataLine.Info(TargetDataLine.class, format);
        TargetDataLine mic = (TargetDataLine) AudioSystem.getLine(info);
        mic.open(format);
        mic.start();

        System.out.println("Sun raha hoon... bolna shuru karo");

        ByteArrayOutputStream audioBuffer = new ByteArrayOutputStream();
        byte[] chunk = new byte[2048];

        long silenceStartTime = -1;
        long recordingStartTime = System.currentTimeMillis();
        boolean hasSpokenYet = false;

        while (true) {
            int bytesRead = mic.read(chunk, 0, chunk.length);
            audioBuffer.write(chunk, 0, bytesRead);

            // Volume calculate karo is chunk ka
            double volume = calculateVolume(chunk, bytesRead);

            long elapsed = System.currentTimeMillis() - recordingStartTime;

            if (volume > SILENCE_THRESHOLD) {
                // Awaaz aa rahi hai, bol rahe ho
                hasSpokenYet = true;
                silenceStartTime = -1; // silence timer reset
            } else {
                // Chup ho
                if (hasSpokenYet) {
                    if (silenceStartTime == -1) {
                        silenceStartTime = System.currentTimeMillis();
                    } else if (System.currentTimeMillis() - silenceStartTime > SILENCE_DURATION_MS) {
                        // Kaafi der se chup ho, recording stop karo
                        break;
                    }
                }
            }

            // Safety limit - max recording time
            if (elapsed > MAX_RECORDING_MS) {
                break;
            }
        }

        mic.stop();
        mic.close();

        // Raw audio bytes ko WAV file mein convert karke save karo
        File outputFile = new File("temp_audio.wav");
        byte[] audioBytes = audioBuffer.toByteArray();
        AudioInputStream audioInputStream = new AudioInputStream(
                new ByteArrayInputStream(audioBytes), format, audioBytes.length / format.getFrameSize());
        AudioSystem.write(audioInputStream, AudioFileFormat.Type.WAVE, outputFile);
        audioInputStream.close();

        return outputFile;
    }

    private double calculateVolume(byte[] audioData, int bytesRead) {
        long sum = 0;
        for (int i = 0; i < bytesRead - 1; i += 2) {
            // 16-bit little-endian sample banate hain
            short sample = (short) ((audioData[i + 1] << 8) | (audioData[i] & 0xff));
            sum += Math.abs(sample);
        }
        int sampleCount = bytesRead / 2;
        if (sampleCount == 0) return 0;
        return (double) sum / sampleCount;
    }

    private String sendToWhisperServer(File audioFile) throws Exception {
        String boundary = "----JarvisBoundary" + System.currentTimeMillis();
        URL url = new URL("http://localhost:5000/transcribe");
        HttpURLConnection conn = (HttpURLConnection) url.openConnection();
        conn.setRequestMethod("POST");
        conn.setDoOutput(true);
        conn.setRequestProperty("Content-Type", "multipart/form-data; boundary=" + boundary);

        try (OutputStream out = conn.getOutputStream();
             FileInputStream fis = new FileInputStream(audioFile)) {

            out.write(("--" + boundary + "\r\n").getBytes());
            out.write("Content-Disposition: form-data; name=\"audio\"; filename=\"audio.wav\"\r\n".getBytes());
            out.write("Content-Type: audio/wav\r\n\r\n".getBytes());

            byte[] buffer = new byte[4096];
            int bytesRead;
            while ((bytesRead = fis.read(buffer)) != -1) {
                out.write(buffer, 0, bytesRead);
            }

            out.write(("\r\n--" + boundary + "--\r\n").getBytes());
        }

        int responseCode = conn.getResponseCode();
        InputStream is = (responseCode == 200) ? conn.getInputStream() : conn.getErrorStream();

        BufferedReader reader = new BufferedReader(new InputStreamReader(is));
        StringBuilder response = new StringBuilder();
        String line;
        while ((line = reader.readLine()) != null) {
            response.append(line);
        }
        reader.close();

        JSONObject json = new JSONObject(response.toString());
        if (json.has("error")) {
            throw new Exception("Whisper server error: " + json.getString("error"));
        }
        return json.getString("text");
    }
}