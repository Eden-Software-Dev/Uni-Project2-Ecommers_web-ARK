package controller;

import com.google.gson.Gson;
import com.google.gson.JsonObject;
import hibernate.Category;
import hibernate.HibernateUtil;
import hibernate.Language;
import java.io.IOException;
import java.util.List;
import javax.servlet.ServletException;
import javax.servlet.annotation.WebServlet;
import javax.servlet.http.HttpServlet;
import javax.servlet.http.HttpServletRequest;
import javax.servlet.http.HttpServletResponse;
import org.hibernate.Criteria;
import org.hibernate.Session;

/**
 *
 * @author madus
 */
@WebServlet(name = "LoadOptions", urlPatterns = {"/LoadOptions"})
public class LoadOptions extends HttpServlet {

    @Override
    protected void doGet(HttpServletRequest request, HttpServletResponse response)
            throws ServletException, IOException {
        JsonObject responseJson = new JsonObject();
        responseJson.addProperty("status", false);
        Session session = HibernateUtil.getSessionFactory().openSession();

        Criteria c1 = session.createCriteria(Category.class);
        List<Category> categoryList = c1.list();
        
        Criteria c2 = session.createCriteria(Language.class);
        List<Language> languageList = c2.list();
        
        session.close();

        Gson gson = new Gson();
        responseJson.add("categoryList", gson.toJsonTree(categoryList));
        responseJson.add("languageList", gson.toJsonTree(languageList));
        responseJson.addProperty("status", true);

        String responseText = gson.toJson(responseJson);
        response.setContentType("application/json");
        response.getWriter().write(responseText);
    }
}
