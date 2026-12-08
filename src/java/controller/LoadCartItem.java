package controller;

import com.google.gson.Gson;
import com.google.gson.JsonObject;
import hibernate.Address;
import hibernate.Cart;
import hibernate.DeliveryFee;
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
import org.hibernate.criterion.Order;
import org.hibernate.criterion.Restrictions;

/**
 *
 * @author madus
 */
@WebServlet(name = "LoadCartItem", urlPatterns = {"/LoadCartItem"})
public class LoadCartItem extends HttpServlet {

    private static final int DEFAULT_ADDR = 1;

    @Override
    protected void doGet(HttpServletRequest request, HttpServletResponse response) throws ServletException, IOException {
        JsonObject responseObject = new JsonObject();
        responseObject.addProperty("status", Boolean.FALSE);
        Gson gson = new Gson();

        HttpSession ses = request.getSession(false);
        Session session = HibernateUtil.getSessionFactory().openSession();

        if (ses != null) {
            if (ses.getAttribute("user") != null) {//user has db cart
                User user = (User) ses.getAttribute("user");
                Criteria c1 = session.createCriteria(Cart.class);
                c1.add(Restrictions.eq("user", user));
                c1.addOrder(Order.desc("id"));

                Criteria c2 = session.createCriteria(Address.class);
                c2.add(Restrictions.eq("user", user));
                c2.add(Restrictions.eq("addrDefault", LoadCartItem.DEFAULT_ADDR));
                Criteria c3 = session.createCriteria(DeliveryFee.class);
                if (!c2.list().isEmpty()) {
                    Address address = (Address) c2.list().get(0);
                    if (address.getCity().getDistrict().getName().equalsIgnoreCase("kalutara")) {
                        responseObject.add("deliveryFee", gson.toJsonTree(c3.list().get(1)));
                    } else {
                        responseObject.add("deliveryFee", gson.toJsonTree(c3.list().get(0)));
                    }
                    responseObject.add("address", gson.toJsonTree(address));
                } else {
                    responseObject.add("deliveryFee", gson.toJsonTree(c3.list().get(1)));
                }

                if (!c1.list().isEmpty()) {
                    List<Cart> cartList = c1.list();
                    responseObject.add("cartList", gson.toJsonTree(cartList));
                    responseObject.addProperty("count", cartList.size());
                    responseObject.addProperty("hasUser", true);
                    responseObject.addProperty("status", true);
                }
            } else {//user has session cart
                if (ses.getAttribute("sesCart") != null) {
                    List<Cart> cartList = (List<Cart>) ses.getAttribute("sesCart");
                    responseObject.add("cartList", gson.toJsonTree(cartList));
                    Criteria c4 = session.createCriteria(DeliveryFee.class);
                    responseObject.add("deliveryFee", gson.toJsonTree(c4.list().get(1)));
                    responseObject.addProperty("count", cartList.size());
                    responseObject.addProperty("hasUser", false);
                    responseObject.addProperty("status", true);
                }
            }
        }
        session.close();
        response.setContentType("application/json");
        String responseText = gson.toJson(responseObject);
        response.getWriter().write(responseText);
    }
}
