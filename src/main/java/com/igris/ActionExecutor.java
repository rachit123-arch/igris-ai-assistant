package com.igris;

import java.net.URLEncoder;
import java.time.LocalTime;
import java.util.List;
import java.util.Random;

public class ActionExecutor {

    private final Random random = new Random();

    private final List<String> jokes = List.of(
            "Teacher ne poocha 5 minus 5 kya hota hai? Bachcha bola sir aap bhi na, kabhi kabhi bahut philosophical baatein karte ho.",
            "Mera dost software engineer hai, usne apni shaadi bhi if-else statement se plan ki thi.",
            "Ek insaan doctor ke paas gaya, bola sir mujhe bhoolne ki bimari hai. Doctor bola kab se hai ye problem? Woh bola, kaunsi problem?"
    );

    private final List<String> facts = List.of(
            "Octopus ke teen dil hote hain aur khoon neela hota hai.",
            "Honey kabhi kharab nahi hota — hazaaron saal purani honey bhi khaane layak paayi gayi hai.",
            "Ek din mein insaan ka dil roughly ek lakh baar dhadakta hai."
    );

    private final List<String> motivations = List.of(
            "Har chhota kadam tumhe manzil ke aur kareeb le jaata hai. Bas chalte raho.",
            "Aaj ka din mushkil ho sakta hai, lekin tum usse zyada strong ho.",
            "Consistency talent se zyada important hai. Roz thoda thoda karte raho."
    );

    // Browser/website kholne ka reliable tarika
    private void openUrl(String url) throws Exception {
        Runtime.getRuntime().exec(new String[]{"cmd", "/c", "start", url});
    }

    public String execute(String intent, String originalText) throws Exception {
        switch (intent) {
            case "GET_NAME":
                return "Mera naam Igris hai, main tumhara personal assistant hoon.";

            case "GET_TIME":
                return "Abhi time hai " + LocalTime.now().toString();

            case "OPEN_BROWSER":
                openUrl("https://www.google.com");
                return "Browser khol raha hoon";

            case "WEB_SEARCH":
                String query = originalText.toLowerCase().replace("search", "").trim();
                openUrl("https://www.google.com/search?q=" + URLEncoder.encode(query, "UTF-8"));
                return "Search kar raha hoon: " + query;

            case "PLAY_SONG":
                String songName = originalText.toLowerCase()
                        .replace("play", "").replace("gaana", "").replace("song", "").replace("bajao", "").trim();
                openUrl("https://www.youtube.com/results?search_query=" + URLEncoder.encode(songName, "UTF-8"));
                return songName.isEmpty() ? "Gaana chala raha hoon" : songName + " chala raha hoon";

            case "OPEN_NOTEPAD":
                Runtime.getRuntime().exec("notepad.exe");
                return "Notepad khol raha hoon";

            case "OPEN_CALCULATOR":
                Runtime.getRuntime().exec("calc.exe");
                return "Calculator khol raha hoon";

            case "OPEN_CHROME":
                Runtime.getRuntime().exec("cmd /c start chrome");
                return "Chrome khol raha hoon";

            case "OPEN_WHATSAPP":
                Runtime.getRuntime().exec("cmd /c start whatsapp:");
                return "WhatsApp khol raha hoon";

            case "OPEN_YOUTUBE":
                openUrl("https://www.youtube.com");
                return "YouTube khol raha hoon";

            case "OPEN_GMAIL":
                openUrl("https://mail.google.com");
                return "Gmail khol raha hoon";

            case "OPEN_WHATSAPP_WEB":
                openUrl("https://web.whatsapp.com");
                return "WhatsApp Web khol raha hoon";

            case "OPEN_INSTAGRAM":
                openUrl("https://www.instagram.com");
                return "Instagram khol raha hoon";

            case "TELL_JOKE":
                return jokes.get(random.nextInt(jokes.size()));

            case "TELL_FACT":
                return facts.get(random.nextInt(facts.size()));

            case "MOTIVATE":
                return motivations.get(random.nextInt(motivations.size()));

            default:
                return "Sorry, samajh nahi paya. Phir se try karo.";
        }
    }
}