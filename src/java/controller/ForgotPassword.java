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
import model.Mail;
import model.Util;
import org.hibernate.Criteria;
import org.hibernate.Session;
import org.hibernate.criterion.Restrictions;

/**
 *
 * @author madus
 */
@WebServlet(name = "ForgotPassword", urlPatterns = {"/ForgotPassword"})
public class ForgotPassword extends HttpServlet {

    @Override
    protected void doPost(HttpServletRequest request, HttpServletResponse response) throws ServletException, IOException {
        response.addHeader("Access-Control-Allow-Origin", "*");
        JsonObject responseObject = new JsonObject();
        responseObject.addProperty("status", false);
        Gson gson = new Gson();
        JsonObject data = gson.fromJson(request.getReader(), JsonObject.class);

        String email = data.get("email").getAsString();
        if (email.isEmpty()) {
            responseObject.addProperty("message", "Please Enter your Email");
        } else if (!Util.isEmailValid(email)) {
            responseObject.addProperty("message", "Invalid Email");
        } else {
            Session session = HibernateUtil.getSessionFactory().openSession();
            Criteria c = session.createCriteria(User.class);
            c.add(Restrictions.eq("email", email));

            if (c.list().isEmpty()) {
                responseObject.addProperty("message", "No Account found fron this Email");
            } else {
                User user = (User) c.list().get(0);
                
                final String code = Util.generateCode();
                user.setV_code(code);
                session.update(user);
                session.beginTransaction().commit();
                session.close();

                new Thread(new Runnable() {
                    @Override
                    public void run() {
                        Mail.sendMail(email, "Verificatio Code", "<h1>" + code + "</h1>");
                    }
                }).start();
                
                HttpSession ses = request.getSession();
                ses.setAttribute("email", email);
                System.out.println(email);
                
                responseObject.addProperty("message", "Reset code send to your Email address. Please Check.");
                responseObject.addProperty("status", true);
            }
        }
        String responseText = gson.toJson(responseObject);
        response.setContentType("application/json");
        response.getWriter().write(responseText);
    }
}
