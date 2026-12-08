package controller;

import com.google.gson.Gson;
import com.google.gson.JsonObject;
import hibernate.Address;
import hibernate.HibernateUtil;
import hibernate.User;
import java.io.IOException;
import javax.servlet.ServletException;
import javax.servlet.annotation.MultipartConfig;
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
@MultipartConfig
@WebServlet(name = "EditAddress", urlPatterns = {"/EditAddress"})
public class EditAddress extends HttpServlet {

    @Override
    protected void doPost(HttpServletRequest request, HttpServletResponse response)throws ServletException, IOException {
        JsonObject responseObject = new JsonObject();
        responseObject.addProperty("status", Boolean.FALSE);
        Gson gson = new Gson();
        
        String addrId = request.getParameter("addrId");
        HttpSession ses = request.getSession(false);
        
        if (ses == null && ses.getAttribute("user") == null) {
            responseObject.addProperty("message", "Session Expired. Please Login.");
        } else {
            Session session = HibernateUtil.getSessionFactory().openSession();
            User user = (User) ses.getAttribute("user");
            
            if (addrId.isEmpty()) {
                responseObject.addProperty("message", "Something went wrong. Please try again.");
            } else if (!Util.isInteger(addrId)) {
                responseObject.addProperty("message", "Something went wrong. Please try again.");
            } else {
                
                Criteria c1 = session.createCriteria(Address.class);
                c1.add(Restrictions.eq("id", Integer.valueOf(addrId)));
                if (c1.list().isEmpty()) {
                    responseObject.addProperty("message", "Something went wrong. Please try again.");
                } else {
                    Address address = (Address) c1.list().get(0);
                    if (address.getUser().getId() != user.getId()) {
                        responseObject.addProperty("message", "Unauthorized Access.");
                    } else {
                        
                        responseObject.add("address", gson.toJsonTree(address));
                        responseObject.addProperty("status", true);
                    }
                }
            }
        }
        
        response.setContentType("application/json");
        String responseText = gson.toJson(responseObject);
        response.getWriter().write(responseText);
    }
}
