package controller;

import com.google.gson.Gson;
import com.google.gson.JsonObject;
import hibernate.Admin;
import hibernate.HibernateUtil;
import java.io.IOException;
import java.io.PrintWriter;
import javax.servlet.ServletException;
import javax.servlet.annotation.WebServlet;
import javax.servlet.http.HttpServlet;
import javax.servlet.http.HttpServletRequest;
import javax.servlet.http.HttpServletResponse;
import org.hibernate.Criteria;
import org.hibernate.Session;
import org.hibernate.criterion.Restrictions;

/**
 *
 * @author madus
 */
@WebServlet(name = "AdminSignIn", urlPatterns = {"/AdminSignIn"})
public class AdminSignIn extends HttpServlet {

    @Override
    protected void doPost(HttpServletRequest request, HttpServletResponse response)
            throws ServletException, IOException {
        Gson gson = new Gson();
        Session session = HibernateUtil.getSessionFactory().openSession();

        JsonObject adminData = gson.fromJson(request.getReader(), JsonObject.class);

        String username = adminData.get("username").getAsString();
        String password = adminData.get("password").getAsString();

        JsonObject responseObject = new JsonObject();
        responseObject.addProperty("status", false);

        if (username.isEmpty()) {
            responseObject.addProperty("message", "Enter Username");
        } else if (password.isEmpty()) {
            responseObject.addProperty("message", "Enter Password");
        } else {
            Criteria criteria = session.createCriteria(Admin.class);
            criteria.add(Restrictions.eq("username", username));
            criteria.add(Restrictions.eq("password", password));

            if (!criteria.list().isEmpty()) {
                Admin admin = (Admin) criteria.list().get(0);
                responseObject.addProperty("status", true);
                responseObject.addProperty("message", "Admin Login Success!");
                request.getSession().setAttribute("admin", admin);
                session.close();
            } else {
                responseObject.addProperty("message", "Invalid Credentials");
            }
        }
        String responseText = gson.toJson(responseObject);
        response.setContentType("application/json");
        response.getWriter().write(responseText);
    }
}
