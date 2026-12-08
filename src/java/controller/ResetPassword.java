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
import model.Util;
import org.hibernate.Criteria;
import org.hibernate.Session;
import org.hibernate.criterion.Restrictions;

/**
 *
 * @author madus
 */
@WebServlet(name = "ResetPassword", urlPatterns = {"/ResetPassword"})
public class ResetPassword extends HttpServlet {
    
    @Override
    protected void doPost(HttpServletRequest request, HttpServletResponse response) throws ServletException, IOException {
        response.addHeader("Access-Control-Allow-Origin", "*");
        JsonObject responseObject = new JsonObject();
        responseObject.addProperty("status", false);
        Gson gson = new Gson();
        JsonObject data = gson.fromJson(request.getReader(), JsonObject.class);
        
        String code = data.get("code").getAsString();
        String newPassword = data.get("newPassword").getAsString();
        
        HttpSession ses = request.getSession(false);
        if (ses.getAttribute("email") == null) {
            responseObject.addProperty("message", "Reset time out!");
        } else {
            String email = ses.getAttribute("email").toString();
            
            if (code.isEmpty()) {
                responseObject.addProperty("message", "Enter Verification Code");
            } else if (!Util.isCodeValid(code)) {
                responseObject.addProperty("message", "Enter Verification Code");
            } else if (newPassword.isEmpty()) {
                responseObject.addProperty("message", "Enter New Password");
            } else if (!Util.isPasswordValid(newPassword)) {
                responseObject.addProperty("message", "Invalid Password! Password must contains at least uppercase, lowercase,"
                        + "number, special character and length 8 - 12");
            } else {
                
                Session session = HibernateUtil.getSessionFactory().openSession();
                
                Criteria criteria = session.createCriteria(User.class);
                criteria.add(Restrictions.eq("email", email));
                criteria.add(Restrictions.eq("v_code", code));
                
                if (criteria.list().isEmpty()) {
                    responseObject.addProperty("message", "Invalid Verification Code");
                } else {
                    User user = (User) criteria.list().get(0);
                    user.setV_code("verify");
                    user.setPassword(newPassword);
                    
                    session.update(user);
                    session.beginTransaction().commit();
                    session.close();
                    
                    ses.setAttribute("user", user);
                    
                    responseObject.addProperty("status", true);
                    responseObject.addProperty("message", "Verification Successful");
                }
            }
        }
        
        String responseText = gson.toJson(responseObject);
        response.setContentType("application/json");
        response.getWriter().write(responseText);
    }
}
