package servlet;

import dao.CompressionDAO;
import jakarta.servlet.annotation.WebServlet;
import jakarta.servlet.http.HttpServlet;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import jakarta.servlet.http.HttpSession;
import lab.InvalidInputException;
import lab.LabEngine;
import model.CompressionRecord;
import model.User;
import util.JsonUtil;

import java.io.File;
import java.io.FileInputStream;
import java.io.IOException;
import java.io.OutputStream;
import java.util.List;

/**
 * Java Lab endpoint. Registered with @WebServlet so web.xml stays exactly as it was.
 * Login is checked here by hand because AuthFilter is mapped in web.xml.
 *
 *   GET  /lab?op=insights | threads | export
 *   POST /lab  op=analyze | batch | pipeline
 */
@WebServlet("/lab")
public class LabServlet extends HttpServlet {

    private final CompressionDAO dao = new CompressionDAO();

    @Override
    protected void doGet(HttpServletRequest req, HttpServletResponse resp) throws IOException {
        User user = currentUser(req);
        if (user == null) {
            JsonUtil.error(resp, 401, "Please log in first.");
            return;
        }
        String op = String.valueOf(req.getParameter("op"));
        try {
            switch (op) {
                case "insights":
                    JsonUtil.send(resp, 200, LabEngine.insights(dao.getAllRecords(user.getId())));
                    break;
                case "threads":
                    JsonUtil.send(resp, 200, LabEngine.threadStates());
                    break;
                case "export":
                    export(resp, dao.getAllRecords(user.getId()));
                    break;
                default:
                    JsonUtil.error(resp, 400, "Unknown operation.");
            }
        } catch (Exception e) {
            e.printStackTrace();
            JsonUtil.error(resp, 500, "Lab failed: " + e.getMessage());
        }
    }

    @Override
    protected void doPost(HttpServletRequest req, HttpServletResponse resp) throws IOException {
        req.setCharacterEncoding("UTF-8");
        if (currentUser(req) == null) {
            JsonUtil.error(resp, 401, "Please log in first.");
            return;
        }
        String op = String.valueOf(req.getParameter("op"));
        String text = req.getParameter("text");
        try {
            switch (op) {
                case "analyze":
                    JsonUtil.send(resp, 200, LabEngine.analyze(text));
                    break;
                case "batch":
                    JsonUtil.send(resp, 200, LabEngine.batch(LabEngine.splitLines(text)));
                    break;
                case "pipeline":
                    JsonUtil.send(resp, 200, LabEngine.pipeline(LabEngine.splitLines(text)));
                    break;
                default:
                    JsonUtil.error(resp, 400, "Unknown operation.");
            }
        } catch (InvalidInputException e) {             // checked custom exception
            JsonUtil.error(resp, 400, e.getMessage());
        } catch (RuntimeException e) {                   // unchecked exception
            e.printStackTrace();
            JsonUtil.error(resp, 500, "Lab failed: " + e.getMessage());
        }
    }

    /** Writes a CSV with FileWriter, then streams it back with a byte stream (FileInputStream). */
    private void export(HttpServletResponse resp, List<CompressionRecord> records) throws IOException {
        File file = LabEngine.writeCsv(records);
        try (FileInputStream in = new FileInputStream(file)) {
            resp.setContentType("text/csv;charset=UTF-8");
            resp.setHeader("Content-Disposition", "attachment; filename=\"huffman-history.csv\"");
            resp.setContentLengthLong(file.length());
            OutputStream out = resp.getOutputStream();
            byte[] buf = new byte[4096];
            int n;
            while ((n = in.read(buf)) != -1) {
                out.write(buf, 0, n);
            }
            out.flush();
        } finally {
            file.delete();
        }
    }

    private User currentUser(HttpServletRequest req) {
        HttpSession session = req.getSession(false);
        return session == null ? null : (User) session.getAttribute("user");
    }
}
