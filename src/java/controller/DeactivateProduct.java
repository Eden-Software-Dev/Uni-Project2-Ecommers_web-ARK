package controller;

import com.google.gson.Gson;
import com.google.gson.JsonObject;
import hibernate.HibernateUtil;
import hibernate.Product;
import hibernate.ProductStatus;
import java.io.IOException;
import javax.servlet.ServletException;
import javax.servlet.annotation.WebServlet;
import javax.servlet.http.HttpServlet;
import javax.servlet.http.HttpServletRequest;
import javax.servlet.http.HttpServletResponse;
import model.Util;
import org.hibernate.Criteria;
import org.hibernate.Session;
import org.hibernate.criterion.Restrictions;

/**
 *
 * @author madus
 */
@WebServlet(name = "DeactivateProduct", urlPatterns = {"/DeactivateProduct"})
public class DeactivateProduct extends HttpServlet {

    @Override
    protected void doGet(HttpServletRequest request, HttpServletResponse response) throws ServletException, IOException {
        JsonObject responseObject = new JsonObject();
        responseObject.addProperty("status", Boolean.FALSE);
        Gson gson = new Gson();

        String productId = request.getParameter("id");

        if (productId.isEmpty()) {
            responseObject.addProperty("message", "Something went wrong. Try again.");
        } else if (!Util.isInteger(productId)) {
                responseObject.addProperty("message", "Something went wrong. Try again.");
        } else {
            Session session = HibernateUtil.getSessionFactory().openSession();
            Criteria c1 = session.createCriteria(Product.class);
            Criteria c2 = session.createCriteria(ProductStatus.class);
            c2.add(Restrictions.eq("status", "Deactive"));

            ProductStatus status = (ProductStatus) c2.list().get(0);

            c1.add(Restrictions.eq("id", Integer.valueOf(productId)));
            if (c1.list().isEmpty()) {
                responseObject.addProperty("message", "Something went wrong. Product not Found!");
            } else {
                Product product = (Product) c1.list().get(0);
                product.setProductStatus(status);
                session.update(product);
                session.beginTransaction().commit();
                session.close();

                responseObject.addProperty("status", true);
                responseObject.addProperty("message", "Product Deactivated!");
            }

        }
        
        response.setContentType("application/json");
        response.getWriter().write(gson.toJson(responseObject));
    }
}
