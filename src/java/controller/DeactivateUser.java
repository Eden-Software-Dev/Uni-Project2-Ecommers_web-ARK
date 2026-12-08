package controller;

import com.google.gson.Gson;
import com.google.gson.JsonObject;
import hibernate.HibernateUtil;
import hibernate.User;
import hibernate.UserStatus;
import java.io.IOException;
import javax.servlet.ServletException;
import javax.servlet.annotation.WebServlet;
import javax.servlet.http.HttpServlet;
import javax.servlet.http.HttpServletRequest;
import javax.servlet.http.HttpServletResponse;
import model.Util;
import org.hibernate.Criteria;
import org.hibernate.Session;
import org.hibernate.criterion.Restrictions;

/**
 *
 * @author madus
 */
@WebServlet(name = "DeactivateUser", urlPatterns = {"/DeactivateUser"})
public class DeactivateUser extends HttpServlet {

    @Override
    protected void doGet(HttpServletRequest request, HttpServletResponse response) throws ServletException, IOException {
        JsonObject responseObject = new JsonObject();
        responseObject.addProperty("status", Boolean.FALSE);
        Gson gson = new Gson();

        String userId = request.getParameter("id");
        System.out.println(userId);

        if (userId.isEmpty()) {
            responseObject.addProperty("message", "Something went wrong. Try again.");
        } else if (!Util.isInteger(userId)) {
                responseObject.addProperty("message", "Something went wrong. Try again.");
        } else {
            Session session = HibernateUtil.getSessionFactory().openSession();
            Criteria c1 = session.createCriteria(User.class);
            Criteria c2 = session.createCriteria(UserStatus.class);
            c2.add(Restrictions.eq("status", "Deactive"));

            UserStatus status = (UserStatus) c2.list().get(0);

            c1.add(Restrictions.eq("id", Integer.valueOf(userId)));
            if (c1.list().isEmpty()) {
                responseObject.addProperty("message", "Something went wrong. User not Found!");
            } else {
                User user = (User) c1.list().get(0);
                user.setUser_status(status);
                session.update(user);
                session.beginTransaction().commit();
                session.close();

                responseObject.addProperty("status", true);
                responseObject.addProperty("message", "User Deactivated!");
            }

        }
        
        response.setContentType("application/json");
        response.getWriter().write(gson.toJson(responseObject));
    }
}
