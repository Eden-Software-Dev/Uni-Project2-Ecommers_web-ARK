package controller;

import com.google.gson.Gson;
import com.google.gson.JsonArray;
import com.google.gson.JsonElement;
import com.google.gson.JsonObject;
import hibernate.Category;
import hibernate.HibernateUtil;
import hibernate.Product;
import hibernate.ProductHasCategory;
import hibernate.ProductStatus;
import java.io.IOException;
import java.util.HashSet;
import java.util.List;
import java.util.Set;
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
@WebServlet(name = "AdvancedSearch", urlPatterns = {"/AdvancedSearch"})
public class AdvancedSearch extends HttpServlet {

    @Override
    protected void doPost(HttpServletRequest request, HttpServletResponse response) throws ServletException, IOException {
        JsonObject responseObject = new JsonObject();
        responseObject.addProperty("status", Boolean.FALSE);
        Gson gson = new Gson();
        Session session = HibernateUtil.getSessionFactory().openSession();
        JsonObject data = gson.fromJson(request.getReader(), JsonObject.class);
        boolean status = false;

        JsonArray selectedCategories = data.get("selectedCategory").getAsJsonArray();
        String priceRange = data.get("priceRange").getAsString();
        int pageCount = data.get("pageCount").getAsInt();
        String sort = data.get("sortBy").getAsString();

        if (priceRange.isEmpty()) {
            responseObject.addProperty("message", "Something went wrong. Invalid request.");
        } else {
            String getprice = priceRange.replace("Rs.", "");
            String[] price = getprice.split(" - ");
            String minPrice = price[0].trim();
            String maxPrice = price[1].trim();

            Criteria c1 = session.createCriteria(ProductHasCategory.class);

            if (selectedCategories.size() != 0) {
                for (JsonElement category : selectedCategories) {
                    //get Each Category

                    Criteria c2 = session.createCriteria(Category.class);
                    c2.add(Restrictions.eq("id", category.getAsInt()));
                    c1.add(Restrictions.in("category", c2.list()));
                    status = true;
                }
            }

            if (Util.isInteger(minPrice) && Util.isInteger(maxPrice)) {
                if (Integer.parseInt(minPrice) < Integer.parseInt(maxPrice)) {
                    //get products base on price range
                    Criteria c3 = session.createCriteria(Product.class);
                    c3.add(Restrictions.ge("price", Double.valueOf(minPrice)));
                    c3.add(Restrictions.le("price", Double.valueOf(maxPrice)));

                    Criteria c4 = session.createCriteria(ProductStatus.class);
                    ProductStatus productStatus = (ProductStatus) c4.list().get(0);
                    c3.add(Restrictions.eq("productStatus", productStatus));

                    if (sort.equals("1")) {
                        c3.addOrder(Order.desc("id"));
                    } else if (sort.equals("2")) {
                        c3.addOrder(Order.asc("price"));
                    } else if (sort.equals("3")) {
                        c3.addOrder(Order.desc("price"));
                    }

                    if (data.has("firstResult")) {

                        int maxResult = 12;
                        System.out.println(pageCount);
                        if (pageCount == 1) {
                            maxResult = 12;
                        } else if (pageCount == 2) {
                            maxResult = 24;
                        } else if (pageCount == 3) {
                            maxResult = 48;
                        }
                        int firstResult = data.get("firstResult").getAsInt();
                        c3.setFirstResult(firstResult);
                        c3.setMaxResults(maxResult);
                    }

                    List<Product> products = c3.list();

                    if (!products.isEmpty()) {
                        c1.add(Restrictions.in("product", products));
                        status = true;
                    } else {
                        c1.add(Restrictions.sqlRestriction("1=0"));
                        status = false;
                        responseObject.addProperty("message", "No Products Founds!");
                    }
                } else {
                    responseObject.addProperty("message", "Something went wrong. Invalid request.");
                }
            } else {
                responseObject.addProperty("message", "Something went wrong. Invalid request.");
            }

            if (status) {
                List<ProductHasCategory> productHasCategoryList = c1.list();
                ///Check if their has products
            if (productHasCategoryList.size() != 0) {
                    Set<Product> productList = new HashSet<>(); //eleminate duplicate products
                    for (ProductHasCategory productHasCategory : productHasCategoryList) {
                        productList.add(productHasCategory.getProduct());
                    }
                    responseObject.addProperty("allProductCount", productList.size());
                    responseObject.add("productList", gson.toJsonTree(productList));
                    responseObject.addProperty("status", true);
                } else {
                    responseObject.addProperty("message", "No Products Founds!");
                }
            }
        }
        session.close();
        response.setContentType("application/json");
        response.getWriter().write(gson.toJson(responseObject));
    }
}
