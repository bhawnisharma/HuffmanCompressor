package util;

import jakarta.servlet.http.HttpServletResponse;
import java.io.IOException;
import java.util.List;
import model.CodeEntry;
import model.CompressionRecord;
import model.User;

public class JsonUtil {

    public static String quote(String s) {
        StringBuilder sb = new StringBuilder("\"");
        for (char c : s.toCharArray()) {
            if (c == '"' || c == '\\') {
                sb.append('\\').append(c);
            } else if (c == '\n') {
                sb.append("\\n");
            } else if (c == '\r') {
                sb.append("\\r");
            } else if (c == '\t') {
                sb.append("\\t");
            } else if (c < 32) {
                sb.append(String.format("\\u%04x", (int) c));
            } else {
                sb.append(c);
            }
        }
        return sb.append('"').toString();
    }

    public static void send(HttpServletResponse resp, int status, String json) throws IOException {
        resp.setStatus(status);
        resp.setContentType("application/json;charset=UTF-8");
        resp.getWriter().print(json);
    }

    public static void error(HttpServletResponse resp, int status, String message) throws IOException {
        send(resp, status, "{\"error\":" + quote(message) + "}");
    }

    public static String user(User u) {
        return "{\"name\":" + quote(u.getName()) + ",\"email\":" + quote(u.getEmail()) + "}";
    }

    public static String codes(List<CodeEntry> entries) {
        StringBuilder sb = new StringBuilder("[");
        for (CodeEntry e : entries) {
            if (sb.length() > 1) sb.append(",");
            sb.append("{\"symbol\":").append(quote(e.getSymbol()))
              .append(",\"frequency\":").append(e.getFrequency())
              .append(",\"code\":").append(quote(e.getHuffmanCode())).append("}");
        }
        return sb.append("]").toString();
    }

    public static String record(CompressionRecord r) {
        String date = r.getCreatedAt() == null ? "" : r.getCreatedAt().toString().substring(0, 16);
        String codes = r.getCodeEntries() == null ? "[]" : codes(r.getCodeEntries());
        return "{\"id\":" + r.getId()
                + ",\"text\":" + quote(r.getOriginalText())
                + ",\"bits\":" + quote(r.getEncodedBits())
                + ",\"originalBits\":" + r.getOriginalBits()
                + ",\"compressedBits\":" + r.getCompressedBits()
                + ",\"savedPercent\":" + Math.round(r.getSavedPercent() * 100) / 100.0
                + ",\"createdAt\":" + quote(date)
                + ",\"codes\":" + codes + "}";
    }
}
