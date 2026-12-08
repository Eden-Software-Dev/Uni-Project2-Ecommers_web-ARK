package controller;

import com.google.gson.Gson;
import com.google.gson.JsonObject;
import hibernate.City;
import hibernate.District;
import hibernate.HibernateUtil;
import hibernate.Province;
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
@WebServlet(name = "LoadPDC", urlPatterns = {"/LoadPDC"})
public class LoadPDC extends HttpServlet {

    @Override
    protected void doGet(HttpServletRequest request, HttpServletResponse response)
            throws ServletException, IOException {
        JsonObject responseJson = new JsonObject();
        responseJson.addProperty("status", false);
        
        Session session = HibernateUtil.getSessionFactory().openSession();
        
        Criteria c1 = session.createCriteria(Province.class);
        Criteria c2 = session.createCriteria(District.class);
        Criteria c3 = session.createCriteria(City.class);
        
        List<Province> provinceList = c1.list();
        List<District> districtList = c2.list();
        List<City> cityList = c3.list();
        
        Gson gson = new Gson();
        responseJson.add("provinceList", gson.toJsonTree(provinceList));
        responseJson.add("districtList", gson.toJsonTree(districtList));
        responseJson.add("cityList", gson.toJsonTree(cityList));
        
        session.close();
        responseJson.addProperty("status", true);
        String responseText = gson.toJson(responseJson);
        response.getWriter().write(responseText);
    }
}
