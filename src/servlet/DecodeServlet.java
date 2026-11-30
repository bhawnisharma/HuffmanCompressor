package servlet;

import java.io.IOException;
import java.util.HashMap;
import java.util.Map;

import algorithm.HuffmanDecoder;
import dao.CompressionDAO;
import jakarta.servlet.ServletException;
import jakarta.servlet.http.HttpServlet;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import model.CodeEntry;
import model.CompressionRecord;
import model.User;
import util.JsonUtil;
import util.ValidationUtil;

public class DecodeServlet extends HttpServlet {

    private final HuffmanDecoder decoder = new HuffmanDecoder();
    private final CompressionDAO dao = new CompressionDAO();

    @Override
    protected void doPost(HttpServletRequest req, HttpServletResponse resp)
            throws ServletException, IOException {

        req.setCharacterEncoding("UTF-8");

        try {
            String bits;
            Map<Character, String> codeTable = new HashMap<>();
            String recordId = req.getParameter("recordId");

            if (recordId != null && !recordId.trim().isEmpty()) {
                User user = (User) req.getSession().getAttribute("user");
                CompressionRecord rec = dao.getRecordById(Integer.parseInt(recordId.trim()));
                if (rec == null || rec.getUserId() != user.getId()) {
                    JsonUtil.error(resp, 404, "Record not found.");
                    return;
                }
                bits = rec.getEncodedBits();
                for (CodeEntry ce : rec.getCodeEntries()) {
                    codeTable.put(symbolToChar(ce.getSymbol()), ce.getHuffmanCode());
                }
            } else {
                bits = req.getParameter("bits");
                if (bits != null) {
                    bits = bits.replaceAll("\\s", "");
                }
                if (!ValidationUtil.isValidBits(bits)) {
                    JsonUtil.error(resp, 400, "Bits must contain only 0 and 1.");
                    return;
                }
                codeTable = parseCodeTable(req.getParameter("codeTable"));
                if (codeTable.isEmpty()) {
                    JsonUtil.error(resp, 400, "Code table is empty. Write one entry per line, like A=0");
                    return;
                }
            }

            String decoded = decoder.decode(bits, codeTable);
            JsonUtil.send(resp, 200, "{\"text\":" + JsonUtil.quote(decoded) + "}");

        } catch (NumberFormatException e) {
            JsonUtil.error(resp, 400, "Invalid record id.");
        } catch (Exception e) {
            e.printStackTrace();
            JsonUtil.error(resp, 400, "Decoding failed: " + e.getMessage());
        }
    }

    private Map<Character, String> parseCodeTable(String text) {
        Map<Character, String> map = new HashMap<>();
        if (text == null) {
            return map;
        }
        for (String line : text.split("\\r?\\n")) {
            if (line.trim().isEmpty()) {
                continue;
            }
            int idx = line.lastIndexOf('=');
            if (idx <= 0) {
                throw new IllegalArgumentException("Invalid line: " + line);
            }
            String sym = line.substring(0, idx).trim();
            String code = line.substring(idx + 1).trim();
            if (!code.matches("[01]+")) {
                throw new IllegalArgumentException("Code must be 0/1 only: " + line);
            }
            map.put(symbolToChar(sym), code);
        }
        return map;
    }

    private char symbolToChar(String sym) {
        if ("SPACE".equals(sym)) return ' ';
        if ("NEWLINE".equals(sym)) return '\n';
        if ("TAB".equals(sym)) return '\t';
        if ("RETURN".equals(sym)) return '\r';
        if (sym != null && sym.length() == 1) return sym.charAt(0);
        throw new IllegalArgumentException("Unknown symbol: " + sym);
    }
}
