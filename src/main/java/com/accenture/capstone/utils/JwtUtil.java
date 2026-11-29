package com.accenture.capstone.utils;

import org.springframework.stereotype.Component;
import javax.crypto.Mac;
import javax.crypto.spec.SecretKeySpec;
import java.nio.charset.StandardCharsets;
import java.time.Instant;
import java.util.Base64;

@Component
public class JwtUtil {
    private static final String SECRET = "HealthDekhoCapstoneSecretKey2026!!";
    private static final long EXPIRY_SEC = 86400; // 24h

    public String generate(String email) {
        String header = encode("{\"alg\":\"HS256\",\"typ\":\"JWT\"}");
        String payload = encode("{\"sub\":\"" + email + "\",\"exp\":" + (Instant.now().getEpochSecond() + EXPIRY_SEC) + "}");
        return header + "." + payload + "." + sign(header + "." + payload);
    }

    public String extractEmail(String token) {
        try {
            String[] parts = token.split("\\.");
            if (parts.length != 3 || !sign(parts[0] + "." + parts[1]).equals(parts[2])) return null;
            String json = new String(Base64.getUrlDecoder().decode(parts[1]), StandardCharsets.UTF_8);
            long exp = Long.parseLong(json.split("\"exp\":")[1].replaceAll("[^0-9]", ""));
            return Instant.now().getEpochSecond() < exp ? json.split("\"sub\":\"")[1].split("\"")[0] : null;
        } catch (Exception e) {
            return null;
        }
    }

    private String encode(String s) {
        return Base64.getUrlEncoder().withoutPadding().encodeToString(s.getBytes(StandardCharsets.UTF_8));
    }

    private String sign(String data) {
        try {
            Mac mac = Mac.getInstance("HmacSHA256");
            mac.init(new SecretKeySpec(SECRET.getBytes(StandardCharsets.UTF_8), "HmacSHA256"));
            return Base64.getUrlEncoder().withoutPadding().encodeToString(mac.doFinal(data.getBytes(StandardCharsets.UTF_8)));
        } catch (Exception e) { throw new RuntimeException(e); }
    }
}
