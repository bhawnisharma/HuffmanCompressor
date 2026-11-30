package servlet;

import java.io.IOException;

import dao.CompressionDAO;
import jakarta.servlet.ServletException;
import jakarta.servlet.http.HttpServlet;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import model.User;
import util.JsonUtil;

public class DeleteServlet extends HttpServlet {

    private final CompressionDAO dao = new CompressionDAO();

    @Override
    protected void doPost(HttpServletRequest req, HttpServletResponse resp)
            throws ServletException, IOException {

        User user = (User) req.getSession().getAttribute("user");

        try {
            int id = Integer.parseInt(req.getParameter("id"));
            if (dao.deleteRecord(id, user.getId())) {
                JsonUtil.send(resp, 200, "{\"deleted\":true}");
            } else {
                JsonUtil.error(resp, 404, "Record not found, nothing deleted.");
            }
        } catch (NumberFormatException e) {
            JsonUtil.error(resp, 400, "Invalid record id.");
        }
    }
}
