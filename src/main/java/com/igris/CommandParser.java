package com.igris;

public class CommandParser {

    public String parse(String text) {
        text = text.toLowerCase();

        if (text.contains("What is your name") || text.contains("who are you") || text.contains("tumhara naam kya hai"))
            return "GET_NAME";

        if (text.contains("time"))
            return "GET_TIME";

        if (text.contains("open") && text.contains("browser"))
            return "OPEN_BROWSER";

        if (text.contains("search"))
            return "WEB_SEARCH";

        if (text.contains("play") || text.contains("gaana") || text.contains("song") || text.contains("bajao"))
            return "PLAY_SONG";

        if ((text.contains("open") || text.contains("khol")) && text.contains("notepad"))
            return "OPEN_NOTEPAD";

        if ((text.contains("open") || text.contains("khol")) && text.contains("calculator"))
            return "OPEN_CALCULATOR";

        if ((text.contains("open") || text.contains("khol")) && text.contains("chrome"))
            return "OPEN_CHROME";

        if ((text.contains("open") || text.contains("khol")) && text.contains("whatsapp"))
            return "OPEN_WHATSAPP";

        // ---- Web shortcuts ----
        if ((text.contains("open") || text.contains("khol")) && text.contains("youtube"))
            return "OPEN_YOUTUBE";

        if ((text.contains("open") || text.contains("khol")) && text.contains("gmail"))
            return "OPEN_GMAIL";

        if ((text.contains("open") || text.contains("khol")) && text.contains("whatsapp web"))
            return "OPEN_WHATSAPP_WEB";

        if ((text.contains("open") || text.contains("khol")) && text.contains("instagram"))
            return "OPEN_INSTAGRAM";

        // ---- Fun commands ----
        if (text.contains("joke") || text.contains("chutkula"))
            return "TELL_JOKE";

        if (text.contains("fact") || text.contains("interesting"))
            return "TELL_FACT";

        if (text.contains("motivate") || text.contains("motivation"))
            return "MOTIVATE";

        return "UNKNOWN";
    }
}