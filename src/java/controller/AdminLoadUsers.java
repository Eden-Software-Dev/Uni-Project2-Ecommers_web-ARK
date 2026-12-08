package controller;

import com.google.gson.Gson;
import com.google.gson.JsonObject;
import hibernate.HibernateUtil;
import hibernate.User;
import java.io.IOException;
import java.util.List;
import javax.servlet.ServletException;
import javax.servlet.annotation.WebServlet;
import javax.servlet.http.HttpServlet;
import javax.servlet.http.HttpServletRequest;
import javax.servlet.http.HttpServletResponse;
import javax.servlet.http.HttpSession;
import org.hibernate.Criteria;
import org.hibernate.Session;

/**
 *
 * @author madus
 */
@WebServlet(name = "AdminLoadUsers", urlPatterns = {"/AdminLoadUsers"})
public class AdminLoadUsers extends HttpServlet {

    @Override
    protected void doPost(HttpServletRequest request, HttpServletResponse response) throws ServletException, IOException {
        JsonObject responseObject = new JsonObject();
        responseObject.addProperty("status", false);
        Gson gson = new Gson();
        HttpSession ses = request.getSession();
        Session session = HibernateUtil.getSessionFactory().openSession();

        if (ses.getAttribute("admin") != null) {
            Criteria c = session.createCriteria(User.class);
            List<User> userList = c.list();
            responseObject.add("userList", gson.toJsonTree(userList));
            responseObject.addProperty("status", true);
        } else {
            responseObject.addProperty("message", 405);
        }

        String responseText = gson.toJson(responseObject);
        response.setContentType("application/json");
        response.getWriter().write(responseText);
    }
}
