package servlet;

import java.io.IOException;

import dao.UserDAO;
import jakarta.servlet.ServletException;
import jakarta.servlet.http.HttpServlet;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import model.User;
import util.JsonUtil;
import util.PasswordUtil;

public class SignupServlet extends HttpServlet {

    private final UserDAO dao = new UserDAO();

    @Override
    protected void doPost(HttpServletRequest req, HttpServletResponse resp)
            throws ServletException, IOException {

        req.setCharacterEncoding("UTF-8");
        String name = req.getParameter("name");
        String email = req.getParameter("email");
        String password = req.getParameter("password");

        if (name == null || name.trim().isEmpty()) {
            JsonUtil.error(resp, 400, "Please enter your name.");
            return;
        }
        if (email == null || !email.contains("@")) {
            JsonUtil.error(resp, 400, "Please enter a valid email.");
            return;
        }
        if (password == null || password.length() < 6) {
            JsonUtil.error(resp, 400, "Password must be at least 6 characters.");
            return;
        }

        name = name.trim();
        email = email.trim().toLowerCase();
        if (dao.findByEmail(email) != null) {
            JsonUtil.error(resp, 409, "This email is already registered.");
            return;
        }

        int id = dao.createUser(name, email, PasswordUtil.hash(password));
        if (id < 0) {
            JsonUtil.error(resp, 500, "Could not create the account.");
            return;
        }

        User user = new User(id, name, email, "");
        req.getSession().setAttribute("user", user);
        JsonUtil.send(resp, 200, JsonUtil.user(user));
    }
}
