package controller;

import com.google.gson.Gson;
import com.google.gson.JsonObject;
import hibernate.Category;
import hibernate.HibernateUtil;
import hibernate.Language;
import hibernate.Product;
import hibernate.ProductHasCategory;
import hibernate.ProductStatus;
import java.io.File;
import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.StandardCopyOption;
import javax.servlet.ServletException;
import javax.servlet.annotation.MultipartConfig;
import javax.servlet.annotation.WebServlet;
import javax.servlet.http.HttpServlet;
import javax.servlet.http.HttpServletRequest;
import javax.servlet.http.HttpServletResponse;
import javax.servlet.http.HttpSession;
import javax.servlet.http.Part;
import model.Util;
import org.hibernate.Criteria;
import org.hibernate.Session;
import org.hibernate.criterion.Restrictions;

/**
 *
 * @author madus
 */
@MultipartConfig
@WebServlet(name = "ProductRegister", urlPatterns = {"/ProductRegister"})
public class ProductRegister extends HttpServlet {

    private static final int ACTIVE_PRODUCT = 1;

    @Override
    protected void doPost(HttpServletRequest request, HttpServletResponse response) throws ServletException, IOException {
        JsonObject responseJson = new JsonObject();
        responseJson.addProperty("status", false);
        Session session = HibernateUtil.getSessionFactory().openSession();
        Gson gson = new Gson();

        HttpSession ses = request.getSession(false);

//        if (ses != null || ses.getAttribute("admin") != null) {
//            responseJson.addProperty("message", "Session Expired. Please Login");
//        } else {
        String title = request.getParameter("title");
        String author = request.getParameter("author");
        String price = request.getParameter("price");
        String qty = request.getParameter("qty");
        String description = request.getParameter("description");
        String languageId = request.getParameter("language");
        String categories = request.getParameter("categories");

        String[] categoryList = categories.split(",");
        
        Part part1 = request.getPart("image1");
        Part part2 = request.getPart("image2");
        Part part3 = request.getPart("image3");
        Part part4 = request.getPart("image4");

        if (title.isEmpty()) {
            responseJson.addProperty("message", "Please enter Book Tile");
        } else if (author.isEmpty()) {
            responseJson.addProperty("message", "Please enter Author Name");
        } else if (price.isEmpty()) {
            responseJson.addProperty("message", "Please enter the Price");
        } else if (!Util.isDouble(price)) {
            responseJson.addProperty("message", "Invalid Price");
        } else if (Integer.parseInt(price) < 0) {
            responseJson.addProperty("message", "Invalid Price");
        } else if (qty.isEmpty()) {
            responseJson.addProperty("message", "Please enter the Quantity");
        } else if (!Util.isInteger(qty)) {
            responseJson.addProperty("message", "Invalid Quantity");
        } else if (Integer.parseInt(qty) < 0) {
            responseJson.addProperty("message", "Invalid Quantity");
        } else if (categoryList[0].equals("")) {
            responseJson.addProperty("message", "Please Select least a 1 Category");
        } else if (languageId.equals("0")) {
            responseJson.addProperty("message", "Please Select a Language");
        } else if (!Util.isInteger(languageId)) {
            responseJson.addProperty("message", "Invalid Language");
        } else if (description.isEmpty()) {
            responseJson.addProperty("message", "Please Enter Book Description");
        } else if (part4 == null) {
            responseJson.addProperty("message", "Please Select 4 images");
        } else {
            boolean isCategoryOk = true;
            for (int i = 0; i < categoryList.length; i++) {
                if (!Util.isInteger(categoryList[i])) {
                    responseJson.addProperty("message", "Invalid Category");
                    isCategoryOk = false;
                }
            }

            if (isCategoryOk) {

                Product product = new Product();
                product.setTitle(title);
                product.setAuthor(author);
                product.setPrice(Double.parseDouble(price));
                product.setQty(Integer.parseInt(qty));
                product.setDescription(description);

                Language language = new Language();
                language.setId(Integer.parseInt(languageId));
                product.setLanguage(language);

                ProductStatus productStatus = new ProductStatus();
                productStatus.setId(ProductRegister.ACTIVE_PRODUCT);
                product.setProductStatus(productStatus);

                int id = (int) session.save(product);

                ProductHasCategory productHasCategory = new ProductHasCategory();

                for (String category :categoryList) {
                    Criteria cat = session.createCriteria(Category.class);
                    cat.add(Restrictions.eq("id", Integer.valueOf(category)));
                    productHasCategory.setCategory((Category) cat.list().get(0));
                    productHasCategory.setProduct(product);
                    session.save(productHasCategory);
                }

                //image uploading
                String appPath = getServletContext().getRealPath("");
                String newPath = appPath.replace("build" + File.separator + "web", "web" + File.separator + "img" + File.separator + "product-img");

                File productFolder = new File(newPath, String.valueOf(id));
                productFolder.mkdir();

                File file1 = new File(productFolder, "image1.png");
                Files.copy(part1.getInputStream(), file1.toPath(), StandardCopyOption.REPLACE_EXISTING);

                File file2 = new File(productFolder, "image2.png");
                Files.copy(part2.getInputStream(), file2.toPath(), StandardCopyOption.REPLACE_EXISTING);

                File file3 = new File(productFolder, "image3.png");
                Files.copy(part3.getInputStream(), file3.toPath(), StandardCopyOption.REPLACE_EXISTING);

                File file4 = new File(productFolder, "image4.png");
                Files.copy(part4.getInputStream(), file4.toPath(), StandardCopyOption.REPLACE_EXISTING);

                session.beginTransaction().commit();
                responseJson.addProperty("message", "New Product Added!");
                responseJson.addProperty("status", true);

            }
        }
//        }
        String responseText = gson.toJson(responseJson);
        response.setContentType("application/json");
        response.getWriter().write(responseText);
    }
}
