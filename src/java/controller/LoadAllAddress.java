package controller;

import com.google.gson.Gson;
import com.google.gson.JsonObject;
import hibernate.Address;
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
import org.hibernate.criterion.Restrictions;

/**
 *
 * @author madus
 */
@WebServlet(name = "LoadAllAddress", urlPatterns = {"/LoadAllAddress"})
public class LoadAllAddress extends HttpServlet {

    @Override
    protected void doPost(HttpServletRequest request, HttpServletResponse response) throws ServletException, IOException {
        JsonObject responseObject = new JsonObject();
        responseObject.addProperty("status", false);
        Gson gson = new Gson();
        
        Session session = HibernateUtil.getSessionFactory().openSession();
        HttpSession ses = request.getSession(false);

        if (ses == null && ses.getAttribute("user") == null) {
            responseObject.addProperty("message", "1");
        } else {
            User user = (User) ses.getAttribute("user");
            Criteria c1 = session.createCriteria(Address.class);
            c1.add(Restrictions.eq("user", user));

            List<Address> addressList = c1.list();
            responseObject.add("addressList", gson.toJsonTree(addressList));
            responseObject.addProperty("status", true);

        }
        response.setContentType("application/json");
        String responseText = gson.toJson(responseObject);
        response.getWriter().write(responseText);
    }
}
