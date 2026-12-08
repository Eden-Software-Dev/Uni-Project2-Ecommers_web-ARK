package controller;

import com.google.gson.Gson;
import com.google.gson.JsonObject;
import hibernate.Category;
import hibernate.HibernateUtil;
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
import org.hibernate.criterion.Order;
import org.hibernate.criterion.Restrictions;

/**
 *
 * @author madus
 */
@WebServlet(name = "LoadShopProducts", urlPatterns = {"/LoadShopProducts"})
public class LoadShopProducts extends HttpServlet {

    @Override
    protected void doGet(HttpServletRequest request, HttpServletResponse response) throws ServletException, IOException {
        JsonObject responseObject = new JsonObject();
        responseObject.addProperty("status", Boolean.FALSE);
        Gson gson = new Gson();

        String categoryId = request.getParameter("idc");

        Session session = HibernateUtil.getSessionFactory().openSession();
        Criteria c1 = session.createCriteria(Product.class);

        if (categoryId.equals("0")) {
            c1.addOrder(Order.desc("id"));
            List<Product> productList = c1.list();
            for (Product product : productList) {
                if (product.getProductStatus().getStatus().equals("Deactive")) {
                    productList.remove(product);
                }
            }
            responseObject.add("productList", gson.toJsonTree(productList));
            responseObject.addProperty("status", true);

        } else {
            if (!Util.isInteger(categoryId)) {
                responseObject.addProperty("message", "404");
            } else {

                Criteria c2 = session.createCriteria(Category.class);
                c2.add(Restrictions.eq("id", Integer.valueOf(categoryId)));
                if (c2.list().isEmpty()) {
                    responseObject.addProperty("message", "no category");
                } else {
                    Category category = (Category) c2.list().get(0);
                    Criteria c3 = session.createCriteria(ProductHasCategory.class);
                    c3.add(Restrictions.eq("category", category));
                    c3.addOrder(Order.desc("id"));

                    if (c3.list().isEmpty()) {
                        responseObject.addProperty("message", "No Products available");
                    } else {
                        List<ProductHasCategory> productList = c3.list();
                        for (ProductHasCategory productHasCategory : productList) {
                            ///////CHECK
                            if (productHasCategory.getProduct().getProductStatus().getStatus().equals("Deactive")) {
                                productList.remove(productHasCategory);
                            }
                        }
                        responseObject.add("productList", gson.toJsonTree(productList));
                        responseObject.addProperty("status", true);
                    }
                }
            }
        }
        session.close();
        response.setContentType("application/json");
        String responseText = gson.toJson(responseObject);
        response.getWriter().write(responseText);
    }
}
