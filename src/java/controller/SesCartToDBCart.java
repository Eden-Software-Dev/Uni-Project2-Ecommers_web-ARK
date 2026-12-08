package controller;

import hibernate.Cart;
import hibernate.HibernateUtil;
import hibernate.Product;
import hibernate.User;
import java.io.IOException;
import java.util.ArrayList;
import javax.servlet.ServletException;
import javax.servlet.annotation.WebServlet;
import javax.servlet.http.HttpServlet;
import javax.servlet.http.HttpServletRequest;
import javax.servlet.http.HttpServletResponse;
import javax.servlet.http.HttpSession;
import org.hibernate.Criteria;
import org.hibernate.Session;
import org.hibernate.Transaction;
import org.hibernate.criterion.Restrictions;

/**
 *
 * @author madus
 */
@WebServlet(name = "SesCartToDBCart", urlPatterns = {"/SesCartToDBCart"})
public class SesCartToDBCart extends HttpServlet {

    @Override
    protected void doGet(HttpServletRequest request, HttpServletResponse response) throws ServletException, IOException {
        HttpSession ses = request.getSession();
        User user = (User) ses.getAttribute("user");

        if (user != null) {
            if (ses.getAttribute("sesCart") != null) {

                ArrayList<Cart> sessionCarts = (ArrayList<Cart>) ses.getAttribute("sesCart");
                if (!sessionCarts.isEmpty()) {
                    Session session = HibernateUtil.getSessionFactory().openSession();
                    Transaction tr = session.beginTransaction();

                    Criteria c1 = session.createCriteria(Cart.class);
                    c1.add(Restrictions.eq("user", user));
                    for (Cart sessionCart : sessionCarts) {
                        Product product = (Product) session.get(Product.class, sessionCart.getProduct().getId());
                        c1.add(Restrictions.eq("product", sessionCart.getProduct()));
                        if (c1.list().isEmpty()) {
                            sessionCart.setUser(user);
                            session.save(sessionCart);
                            tr.commit();
                        } else {
                            Cart dbCart = (Cart) c1.uniqueResult();
                            int newQty = sessionCart.getQty() + dbCart.getQty();
                            if (newQty <= product.getQty()) {
                                dbCart.setQty(newQty);
                                dbCart.setUser(user);
                                session.update(dbCart);
                                tr.commit();
                            }
                        }
                    }
                    request.getSession().setAttribute("sesCart", null);
                    session.close();
                }
            }
        }
        
    }
}
