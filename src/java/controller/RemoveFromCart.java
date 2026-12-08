package controller;

import com.google.gson.Gson;
import com.google.gson.JsonObject;
import hibernate.Cart;
import hibernate.HibernateUtil;
import hibernate.User;
import java.io.IOException;
import java.util.ArrayList;
import java.util.List;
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
@WebServlet(name = "RemoveFromCart", urlPatterns = {"/RemoveFromCart"})
public class RemoveFromCart extends HttpServlet {

    @Override
    protected void doGet(HttpServletRequest request, HttpServletResponse response) throws ServletException, IOException {
        JsonObject responseObject = new JsonObject();
        responseObject.addProperty("status", Boolean.FALSE);
        Gson gson = new Gson();

        String cid = request.getParameter("cid");

        if (cid.isEmpty()) {
            responseObject.addProperty("message", "Invalid request");
        } else if (!Util.isInteger(cid)) {
            responseObject.addProperty("message", "Invalid request");
        } else {
            HttpSession ses = request.getSession(false);
            Session session = HibernateUtil.getSessionFactory().openSession();

            if (ses != null) {
                if (ses.getAttribute("user") != null) {
                    User user = (User) ses.getAttribute("user");
                    Criteria c1 = session.createCriteria(Cart.class);
                    c1.add(Restrictions.eq("user", user));
                    c1.add(Restrictions.eq("id", Integer.valueOf(cid)));
                    if (c1.list().isEmpty()) {
                        responseObject.addProperty("message", "Invalid request");
                    } else {
                        Cart cart = (Cart) c1.list().get(0);
                        session.delete(cart);
                        session.beginTransaction().commit();
                        session.close();
                        responseObject.addProperty("status", true);
                        responseObject.addProperty("message", "Item removed from Cart");
                    }
                } else {
                    if (ses.getAttribute("sesCart") != null) {
                        List<Cart> sesCarts = (List<Cart>) ses.getAttribute("sesCart");
                        for (Cart sesCart : sesCarts) {
                            if (sesCart.getId() == Integer.parseInt(cid)) {
                                sesCarts.remove(sesCart);
                                break;
                            }
                        }
                        ses.setAttribute("sesCart", sesCarts);
                        responseObject.addProperty("status", true);
                        responseObject.addProperty("message", "Item removed from Cart");
                    } else {
                        responseObject.addProperty("message", "Something  went wrong. Please try again later.");
                    }
                }
            } else {
                responseObject.addProperty("message", "Something  went wrong. Please try again later.");
            }
        }

        response.setContentType("application/json");
        String toJson = gson.toJson(responseObject);
        response.getWriter().write(toJson);
    }
}
