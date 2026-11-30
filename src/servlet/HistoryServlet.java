package servlet;

import java.io.IOException;

import dao.CompressionDAO;
import jakarta.servlet.ServletException;
import jakarta.servlet.http.HttpServlet;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import model.CompressionRecord;
import model.User;
import util.JsonUtil;

public class HistoryServlet extends HttpServlet {

    private final CompressionDAO dao = new CompressionDAO();

    @Override
    protected void doGet(HttpServletRequest req, HttpServletResponse resp)
            throws ServletException, IOException {

        User user = (User) req.getSession().getAttribute("user");

        try {
            if ("/record".equals(req.getServletPath())) {
                CompressionRecord rec = dao.getRecordById(Integer.parseInt(req.getParameter("id")));
                if (rec == null || rec.getUserId() != user.getId()) {
                    JsonUtil.error(resp, 404, "Record not found.");
                } else {
                    JsonUtil.send(resp, 200, JsonUtil.record(rec));
                }
                return;
            }

            StringBuilder json = new StringBuilder("[");
            for (CompressionRecord r : dao.getAllRecords(user.getId())) {
                if (json.length() > 1) json.append(",");
                json.append(JsonUtil.record(r));
            }
            JsonUtil.send(resp, 200, json.append("]").toString());

        } catch (NumberFormatException e) {
            JsonUtil.error(resp, 400, "Invalid record id.");
        } catch (Exception e) {
            e.printStackTrace();
            JsonUtil.error(resp, 500, "Something went wrong: " + e.getMessage());
        }
    }
}
