package controller;

import com.google.gson.Gson;
import com.google.gson.JsonObject;
import hibernate.Category;
import hibernate.HibernateUtil;
import hibernate.Product;
import hibernate.ProductHasCategory;
import java.io.IOException;
import java.util.ArrayList;
import java.util.List;
import javax.servlet.ServletException;
import javax.servlet.annotation.WebServlet;
import javax.servlet.http.HttpServlet;
import javax.servlet.http.HttpServletRequest;
import javax.servlet.http.HttpServletResponse;
import javax.servlet.http.HttpSession;
import model.ProductWithCategories;
import org.hibernate.Criteria;
import org.hibernate.Session;
import org.hibernate.criterion.Restrictions;

/**
 *
 * @author madus
 */
@WebServlet(name = "AdminLoadProducts", urlPatterns = {"/AdminLoadProducts"})
public class AdminLoadProducts extends HttpServlet {

    @Override
    protected void doGet(HttpServletRequest request, HttpServletResponse response) throws ServletException, IOException {
        JsonObject responseObject = new JsonObject();
        responseObject.addProperty("status", false);
        Gson gson = new Gson();
        HttpSession ses = request.getSession();
        Session session = HibernateUtil.getSessionFactory().openSession();
        ArrayList<ProductWithCategories> productList = new ArrayList<>();

        if (ses.getAttribute("admin") != null) {
            Criteria c1 = session.createCriteria(Product.class);

            List<Product> products = c1.list();
            for (Product product : products) {

                ArrayList<Category> categoryList = new ArrayList<>();
                
                Criteria c2 = session.createCriteria(ProductHasCategory.class);
                c2.add(Restrictions.eq("product", product));
                List<ProductHasCategory> hasCategorys = c2.list();
                
                for (ProductHasCategory productHasCategory : hasCategorys) {
                    categoryList.add(productHasCategory.getCategory());
                }
                productList.add(new ProductWithCategories(product, categoryList));
            }

            responseObject.add("productList", gson.toJsonTree(productList));
            responseObject.addProperty("status", true);
        } else {
            responseObject.addProperty("message", "1");
        }

        String responseText = gson.toJson(responseObject);
        response.setContentType("application/json");
        response.getWriter().write(responseText);
    }
}
