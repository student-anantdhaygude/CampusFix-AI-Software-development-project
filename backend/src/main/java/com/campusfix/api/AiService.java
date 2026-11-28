package com.campusfix.api;

import org.springframework.beans.factory.annotation.Value;
import org.springframework.http.*;
import org.springframework.stereotype.Service;
import org.springframework.web.client.RestClient;
import java.util.*;

@Service
public class AiService {
    @Value("${openai.api.key:}") private String apiKey;
    private final RestClient client = RestClient.create();

    public Map<String,String> analyze(String text) {
        String category = classify(text);
        String suggestion = fallback(category);
        if (apiKey == null || apiKey.isBlank()) return result(category, suggestion, "fallback");
        try {
            Map<String,Object> body = Map.of(
                "model", "gpt-4.1-mini",
                "input", "You are a campus maintenance triage assistant. For this issue: " + text +
                    "\nReturn a concise practical suggested next action in 1-2 sentences. Do not claim the issue is fixed."
            );
            Map response = client.post().uri("https://api.openai.com/v1/responses")
                .header("Authorization", "Bearer " + apiKey)
                .contentType(MediaType.APPLICATION_JSON).body(body).retrieve().body(Map.class);
            String output = extractText(response);
            if (output != null && !output.isBlank()) suggestion = output;
            return result(category, suggestion, "openai");
        } catch (Exception ex) {
            return result(category, suggestion + " (AI service unavailable; fallback suggestion shown.)", "fallback");
        }
    }
    private String extractText(Map response) {
        if (response == null || !(response.get("output") instanceof List<?> output)) return null;
        for (Object item : output) if (item instanceof Map<?,?> map && map.get("content") instanceof List<?> content)
            for (Object part : content) if (part instanceof Map<?,?> p && "output_text".equals(p.get("type"))) return String.valueOf(p.get("text"));
        return null;
    }
    private String classify(String text) {
        String s = text.toLowerCase();
        if (contains(s,"wifi","internet","network","router")) return "NETWORK";
        if (contains(s,"electric","power","light","fan","switch")) return "ELECTRICAL";
        if (contains(s,"water","tap","leak","toilet","plumbing")) return "PLUMBING";
        if (contains(s,"projector","computer","keyboard","printer","lab")) return "EQUIPMENT";
        if (contains(s,"clean","garbage","dust","washroom")) return "CLEANLINESS";
        return "GENERAL";
    }
    private boolean contains(String s,String... words){for(String w:words)if(s.contains(w))return true;return false;}
    private String fallback(String c) {
        return switch(c) {
            case "NETWORK" -> "Ask the IT support team to check the access point, router status, and network connectivity in the reported area.";
            case "ELECTRICAL" -> "Refer this to campus electrical maintenance. Keep students away from exposed wires or damaged switches.";
            case "PLUMBING" -> "Notify the plumbing team and isolate the affected water supply if there is an active leak.";
            case "EQUIPMENT" -> "Ask the lab or equipment coordinator to inspect the device and record its asset details.";
            case "CLEANLINESS" -> "Forward the request to housekeeping and verify the affected room or facility.";
            default -> "Forward this report to the campus facilities team for inspection and an appropriate action plan.";
        };
    }
    private Map<String,String> result(String category,String suggestion,String source){return Map.of("category",category,"suggestion",suggestion,"source",source);}
}
