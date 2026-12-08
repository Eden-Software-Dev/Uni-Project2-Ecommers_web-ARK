package controller;

import com.google.gson.Gson;
import com.google.gson.JsonObject;
import hibernate.HibernateUtil;
import hibernate.OrderStatus;
import hibernate.Orders;
import hibernate.User;
import java.io.IOException;
import java.util.Date;
import java.util.List;
import javax.servlet.ServletException;
import javax.servlet.annotation.WebServlet;
import javax.servlet.http.HttpServlet;
import javax.servlet.http.HttpServletRequest;
import javax.servlet.http.HttpServletResponse;
import org.hibernate.Criteria;
import org.hibernate.Session;
import org.hibernate.criterion.Restrictions;

/**
 *
 * @author madus
 */
@WebServlet(name = "LoadInfoBox", urlPatterns = {"/LoadInfoBox"})
public class LoadInfoBox extends HttpServlet {

    @Override
    protected void doGet(HttpServletRequest request, HttpServletResponse response) throws ServletException, IOException {
        JsonObject responseObject = new JsonObject();
        Gson gson = new Gson();
        Session session = HibernateUtil.getSessionFactory().openSession();

        Criteria c1 = session.createCriteria(User.class);
        int allUserCount = c1.list().size();
        responseObject.addProperty("allUserCount", allUserCount);

        c1.add(Restrictions.eq("reg_date", new Date()));
        int newUserCount = c1.list().size();
        responseObject.addProperty("newUserCount", newUserCount);

        Criteria c2 = session.createCriteria(Orders.class);

        Criteria c3 = session.createCriteria(OrderStatus.class);
        c3.add(Restrictions.eq("status", "pending"));

        c2.add(Restrictions.eq("orderStatus", c3.list().get(0)));
        int pendingOrderCount = c2.list().size();
        responseObject.addProperty("pendingOrderCount", pendingOrderCount);

        Criteria c4 = session.createCriteria(Orders.class);
        c4.add(Restrictions.eq("date", new Date()));

        double total = 0.00;
        if (!c4.list().isEmpty()) {
            List<Orders> orderList = c4.list();
            for (Orders order : orderList) {
                total += order.getTotal();
                System.out.println(order.getTotal());
            }
            System.out.println(total);
        }
        responseObject.addProperty("todaySale", total);

        response.setContentType("application/json");
        response.getWriter().write(gson.toJson(responseObject));
    }

}
