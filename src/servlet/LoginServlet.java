package servlet;

import java.io.IOException;

import dao.UserDAO;
import jakarta.servlet.ServletException;
import jakarta.servlet.http.HttpServlet;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import jakarta.servlet.http.HttpSession;
import model.User;
import util.JsonUtil;
import util.PasswordUtil;

public class LoginServlet extends HttpServlet {

    private final UserDAO dao = new UserDAO();

    @Override
    protected void doGet(HttpServletRequest req, HttpServletResponse resp)
            throws ServletException, IOException {

        HttpSession session = req.getSession(false);
        if (session != null && session.getAttribute("user") != null) {
            JsonUtil.send(resp, 200, JsonUtil.user((User) session.getAttribute("user")));
        } else {
            JsonUtil.error(resp, 401, "Not logged in.");
        }
    }

    @Override
    protected void doPost(HttpServletRequest req, HttpServletResponse resp)
            throws ServletException, IOException {

        req.setCharacterEncoding("UTF-8");
        String email = req.getParameter("email");
        String password = req.getParameter("password");

        User user = null;
        if (email != null && password != null) {
            user = dao.findByEmail(email.trim().toLowerCase());
        }
        if (user == null || !PasswordUtil.matches(password, user.getPasswordHash())) {
            JsonUtil.error(resp, 401, "Wrong email or password.");
            return;
        }

        HttpSession session = req.getSession();
        req.changeSessionId();
        session.setAttribute("user", user);
        JsonUtil.send(resp, 200, JsonUtil.user(user));
    }
}
