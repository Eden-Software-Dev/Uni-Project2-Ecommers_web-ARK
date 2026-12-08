package controller;

import com.google.gson.Gson;
import com.google.gson.JsonObject;
import hibernate.HibernateUtil;
import hibernate.Language;
import hibernate.Product;
import hibernate.ProductHasCategory;
import java.io.IOException;
import java.util.List;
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
@WebServlet(name = "LoadSingleProduct", urlPatterns = {"/LoadSingleProduct"})
public class LoadSingleProduct extends HttpServlet {

    @Override
    protected void doGet(HttpServletRequest request, HttpServletResponse response) throws ServletException, IOException {
        JsonObject responseObject = new JsonObject();
        responseObject.addProperty("status", false);
        Gson gson = new Gson();
        String productId = request.getParameter("id");

        if (Util.isInteger(String.valueOf(productId))) {
            Session session = HibernateUtil.getSessionFactory().openSession();
            Product product = (Product) session.get(Product.class, Integer.valueOf(productId));
            if (product == null) {
                responseObject.addProperty("message", "404");
            } else {
                
                Criteria c = session.createCriteria(ProductHasCategory.class);
                c.add(Restrictions.eq("product", product));
                List<ProductHasCategory> categoryList = c.list();

                try {
                    if (product.getProductStatus().getStatus().equals("Active")) {
                        responseObject.add("product", gson.toJsonTree(product));
                        responseObject.add("categoryList", gson.toJsonTree(categoryList));
                        responseObject.addProperty("status", true);
                    }
                } catch (Exception e) {
                    responseObject.addProperty("message","404");
                }
            }

        } else {
            responseObject.addProperty("message", "404");
        }
        String reponseText = gson.toJson(responseObject);
        response.setContentType("application/json");
        response.getWriter().write(reponseText);
    }
}
