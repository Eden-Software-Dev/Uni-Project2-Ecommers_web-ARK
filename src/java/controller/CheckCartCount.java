package controller;

import com.google.gson.Gson;
import com.google.gson.JsonObject;
import hibernate.Cart;
import hibernate.HibernateUtil;
import hibernate.Product;
import hibernate.User;
import java.io.IOException;
import java.io.PrintWriter;
import java.util.ArrayList;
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
@WebServlet(name = "CheckCartCount", urlPatterns = {"/CheckCartCount"})
public class CheckCartCount extends HttpServlet {

    @Override
    protected void doGet(HttpServletRequest request, HttpServletResponse response) throws ServletException, IOException {
        JsonObject responseObject = new JsonObject();
        responseObject.addProperty("status", Boolean.FALSE);
        Gson gson = new Gson();

        Session session = HibernateUtil.getSessionFactory().openSession();

        HttpSession ses = request.getSession();

        if (ses != null) {
            if (ses.getAttribute("user") != null) {
                User user = (User) ses.getAttribute("user");
                Criteria c1 = session.createCriteria(Cart.class);
                c1.add(Restrictions.eq("user", user));

                if (!c1.list().isEmpty()) {
                    List<Cart> cartList = c1.list();
                    responseObject.addProperty("count", String.valueOf(cartList.size()));
                } else {
                    responseObject.addProperty("count", "0");
                }

            } else {
                if (ses.getAttribute("sesCart") != null) {
                    ArrayList<Cart> sessionList = (ArrayList<Cart>) ses.getAttribute("sesCart");
                    responseObject.addProperty("count", String.valueOf(sessionList.size()));
                } else {
                    responseObject.addProperty("count", "0");
                }

            }
        } else {
            responseObject.addProperty("count", "0");
        }

        responseObject.addProperty("status", Boolean.TRUE);

        response.setContentType("application/json");
        response.getWriter().write(gson.toJson(responseObject));
    }
}
