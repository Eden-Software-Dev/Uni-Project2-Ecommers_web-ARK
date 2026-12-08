package controller;

import com.google.gson.Gson;
import com.google.gson.JsonObject;
import hibernate.User;
import hibernate.UserStatus;
import java.io.IOException;
import java.util.Date;
import javax.servlet.ServletException;
import javax.servlet.annotation.WebServlet;
import javax.servlet.http.HttpServlet;
import javax.servlet.http.HttpServletRequest;
import javax.servlet.http.HttpServletResponse;
import javax.servlet.http.HttpSession;
import model.Util;
import org.hibernate.Criteria;
import org.hibernate.Session;
import org.hibernate.criterion.Restrictions;

/**
 *
 * @author madus
 */
@WebServlet(name = "SignUp", urlPatterns = {"/SignUp"})
public class SignUp extends HttpServlet {

    @Override
    protected void doPost(HttpServletRequest request, HttpServletResponse response)
            throws ServletException, IOException {
        response.addHeader("Access-Control-Allow-Origin", "*");
        Gson gson = new Gson();
        
        JsonObject userJson = gson.fromJson(request.getReader(), JsonObject.class);
        
        String firstName = userJson.get("firstName").getAsString();
        String lastName = userJson.get("lastName").getAsString();
        String email = userJson.get("email").getAsString();
        String password = userJson.get("password").getAsString();
        
        JsonObject respJson = new JsonObject();
        respJson.addProperty("status", false);
        
        if (firstName.isEmpty()) {
            respJson.addProperty("message", "Please Enter First Name");
        } else if (lastName.isEmpty()) {
            respJson.addProperty("message", "Please Enter Last Name");
        }  else if (!Util.isEmailValid(email)) {
            respJson.addProperty("message", "Invalid Email!");
        } else if (!Util.isPasswordValid(password)) {
            respJson.addProperty("message", "Invalid Password! Password must contains at least uppercase, lowercase,"
                    + "number, special character and length 8 - 12");
        } else {
            
            Session session = hibernate.HibernateUtil.getSessionFactory().openSession();

            Criteria criteria = session.createCriteria(User.class);
            criteria.add(Restrictions.eq("email", email));

            if (!criteria.list().isEmpty()) {
                respJson.addProperty("message", "This Email already registerd!");
            } else {

                User user = new User();
                user.setFirst_name(firstName);
                user.setLast_name(lastName);
                user.setEmail(email);
                user.setPassword(password);
                user.setV_code("verify");
                user.setReg_date(new Date());
                UserStatus userStatus = new UserStatus();
                userStatus.setId(1);
                user.setUser_status(userStatus);

                session.save(user);
                session.beginTransaction().commit();
                
                HttpSession ses = request.getSession();
                ses.setAttribute("user", user);
                
                respJson.addProperty("status", true);
                respJson.addProperty("message", "Registration Success");
            }
            session.close();
        }

        String responseText = gson.toJson(respJson);
        response.setContentType("application/json");
        response.getWriter().write(responseText);
        
    }
}
