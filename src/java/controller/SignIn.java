package controller;

import com.google.gson.Gson;
import com.google.gson.JsonObject;
import hibernate.HibernateUtil;
import hibernate.User;
import java.io.IOException;
import javax.servlet.ServletException;
import javax.servlet.annotation.WebServlet;
import javax.servlet.http.HttpServlet;
import javax.servlet.http.HttpServletRequest;
import javax.servlet.http.HttpServletResponse;
import javax.servlet.http.HttpSession;
import org.hibernate.Criteria;
import org.hibernate.Session;
import org.hibernate.criterion.Restrictions;

@WebServlet(name = "SignIn", urlPatterns = {"/SignIn"})
public class SignIn extends HttpServlet {

    @Override
    protected void doPost(HttpServletRequest request, HttpServletResponse response)
            throws ServletException, IOException {
        response.addHeader("Access-Control-Allow-Origin", "*");

        Gson gson = new Gson();
        JsonObject userData = gson.fromJson(request.getReader(), JsonObject.class);

        String email = userData.get("email").getAsString();
        String password = userData.get("password").getAsString();

        JsonObject responseJson = new JsonObject();
        responseJson.addProperty("status", false);

        if (email.isEmpty()) {
            responseJson.addProperty("message", "please enter your Email");
            System.out.println("ELSE");
        } else if (password.isEmpty()) {
            responseJson.addProperty("message", "please enter your Password");
        } else {
            Session session = HibernateUtil.getSessionFactory().openSession();

            Criteria criteria = session.createCriteria(User.class);
            criteria.add(Restrictions.eq("email", email));
            criteria.add(Restrictions.eq("password", password));

            if (criteria.list().isEmpty()) {
                responseJson.addProperty("message", "Invalid User Credentials");
            } else {
                User user = (User) criteria.list().get(0);
                if (user.getUser_status().getStatus().equalsIgnoreCase("Active")) {
                    HttpSession ses = request.getSession();
                    responseJson.addProperty("status", true);
                    responseJson.addProperty("message", "Login Success");

                    ses.setAttribute("user", user);
                    session.close();
                } else {
                    responseJson.addProperty("message", "User Account Deactivated!");
                }
            }

        }
        String responseText = gson.toJson(responseJson);
        response.getWriter().write(responseText);
    }
}
