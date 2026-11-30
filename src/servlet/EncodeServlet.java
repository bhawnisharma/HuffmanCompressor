package servlet;

import java.io.IOException;
import java.util.ArrayList;
import java.util.List;
import java.util.Map;

import algorithm.HuffmanEncoder;
import dao.CompressionDAO;
import jakarta.servlet.ServletException;
import jakarta.servlet.http.HttpServlet;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import model.CodeEntry;
import model.CompressionRecord;
import model.CompressionResult;
import model.User;
import util.JsonUtil;
import util.SymbolUtil;
import util.ValidationUtil;

public class EncodeServlet extends HttpServlet {

    private final HuffmanEncoder encoder = new HuffmanEncoder();
    private final CompressionDAO dao = new CompressionDAO();

    @Override
    protected void doPost(HttpServletRequest req, HttpServletResponse resp)
            throws ServletException, IOException {

        req.setCharacterEncoding("UTF-8");
        String text = req.getParameter("text");

        if (!ValidationUtil.isValidText(text)) {
            JsonUtil.error(resp, 400, "Please enter some text to encode.");
            return;
        }

        try {
            CompressionRecord rec = toRecord(encoder.encode(text));

            if ("save".equals(req.getParameter("action"))) {
                User user = (User) req.getSession().getAttribute("user");
                rec.setUserId(user.getId());
                int id = dao.insertRecord(rec);
                if (id < 0) {
                    JsonUtil.error(resp, 500, "Could not save the record.");
                } else {
                    JsonUtil.send(resp, 200, "{\"id\":" + id + "}");
                }
            } else {
                JsonUtil.send(resp, 200, JsonUtil.record(rec));
            }
        } catch (Exception e) {
            e.printStackTrace();
            JsonUtil.error(resp, 500, "Encoding failed: " + e.getMessage());
        }
    }

    private CompressionRecord toRecord(CompressionResult r) {
        CompressionRecord rec = new CompressionRecord();
        rec.setOriginalText(r.getOriginalText());
        rec.setEncodedBits(r.getEncodedBits());
        rec.setOriginalBits(r.getOriginalBits());
        rec.setCompressedBits(r.getCompressedBits());
        rec.setSavedPercent(r.getSavedPercent());

        List<CodeEntry> entries = new ArrayList<>();
        for (Map.Entry<Character, Integer> e : r.getFrequencyMap().entrySet()) {
            char ch = e.getKey();
            entries.add(new CodeEntry(SymbolUtil.toSymbolName(ch), e.getValue(), r.getCodeTable().get(ch)));
        }
        entries.sort((a, b) -> b.getFrequency() - a.getFrequency());
        rec.setCodeEntries(entries);
        return rec;
    }
}
