package com.igris;

import java.io.*;
import java.net.*;
import org.json.JSONObject;

public class OllamaBrain {

    public String askOllama(String userMessage) throws Exception {
        URL url = new URL("http://localhost:11434/api/generate");
        HttpURLConnection conn = (HttpURLConnection) url.openConnection();
        conn.setRequestMethod("POST");
        conn.setDoOutput(true);
        conn.setRequestProperty("Content-Type", "application/json");

        JSONObject body = new JSONObject();
        body.put("model", "llama3.2:1b");
        body.put("prompt", "Tum 'Igris' naam ke ek personal voice assistant ho. Bahut chhota jawab do, max 1-2 sentences. User ne poocha: " + userMessage);
        body.put("stream", false);

        JSONObject options = new JSONObject();
        options.put("num_predict", 60);
        options.put("num_ctx", 512);
        body.put("options", options);

        body.put("keep_alive", "10m");

        try (OutputStream os = conn.getOutputStream()) {
            byte[] input = body.toString().getBytes("utf-8");
            os.write(input, 0, input.length);
        }

        int responseCode = conn.getResponseCode();
        InputStream is = (responseCode == 200) ? conn.getInputStream() : conn.getErrorStream();

        BufferedReader reader = new BufferedReader(new InputStreamReader(is, "utf-8"));
        StringBuilder response = new StringBuilder();
        String line;
        while ((line = reader.readLine()) != null) {
            response.append(line);
        }
        reader.close();

        JSONObject json = new JSONObject(response.toString());

        if (json.has("error")) {
            throw new Exception("Ollama error: " + json.getString("error"));
        }

        return json.getString("response").trim();
    }
}