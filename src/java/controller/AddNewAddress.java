package controller;

import com.google.gson.Gson;
import com.google.gson.JsonObject;
import hibernate.Address;
import hibernate.City;
import hibernate.HibernateUtil;
import hibernate.User;
import java.io.IOException;
import java.util.List;
import javax.servlet.ServletException;
import javax.servlet.annotation.WebServlet;
import javax.servlet.http.HttpServlet;
import javax.servlet.http.HttpServletRequest;
import javax.servlet.http.HttpServletResponse;
import javax.servlet.http.HttpSession;
import model.Util;
import org.hibernate.Criteria;
import org.hibernate.Session;
import org.hibernate.criterion.Restrictions;

/**
 *
 * @author madus
 */
@WebServlet(name = "AddNewAddress", urlPatterns = {"/AddNewAddress"})
public class AddNewAddress extends HttpServlet {

    private static final int SET_DEFAULT = 0;

    @Override
    protected void doPost(HttpServletRequest request, HttpServletResponse response) throws ServletException, IOException {
        JsonObject responseObject = new JsonObject();
        responseObject.addProperty("status", Boolean.FALSE);
        Gson gson = new Gson();

        JsonObject data = gson.fromJson(request.getReader(), JsonObject.class);

        String title = data.get("addrTitle").getAsString();
        String firstName = data.get("firstName").getAsString();
        String lastName = data.get("lastName").getAsString();
        String mobile1 = data.get("mobile1").getAsString();
        String mobile2 = data.get("mobile2").getAsString();//optional
        String line1 = data.get("line1").getAsString();
        String line2 = data.get("line2").getAsString();//optional
        String cityId = data.get("city").getAsString();
        String districtId = data.get("district").getAsString();
        String provinceId = data.get("province").getAsString();

        HttpSession ses = request.getSession(false);
        if (ses == null && ses.getAttribute("user") == null) {
            responseObject.addProperty("message", "Session Expired. Please Login.");
        } else {
            Session session = HibernateUtil.getSessionFactory().openSession();
            User user = (User) ses.getAttribute("user");

            if (title.isEmpty()) {
                responseObject.addProperty("message", "Address Title is required");
            } else if (firstName.isEmpty()) {
                responseObject.addProperty("message", "First Name is required");
            } else if (lastName.isEmpty()) {
                responseObject.addProperty("message", "Last Name is required");
            } else if (mobile1.isEmpty()) {
                responseObject.addProperty("message", "Mobile Number 1 is required");
            } else if (!Util.isMobileValid(mobile1)) {
                responseObject.addProperty("message", "Invalid Mobile Number 1");
            } else if (line1.isEmpty()) {
                responseObject.addProperty("message", "Address Line 1 is required");
            } else if (provinceId.equals("0")) {
                responseObject.addProperty("message", "Select a Province");
            } else if (!Util.isInteger(provinceId)) {
                responseObject.addProperty("message", "Select a Province");
            } else if (districtId.equals("0")) {
                responseObject.addProperty("message", "Select a District");
            } else if (!Util.isInteger(districtId)) {
                responseObject.addProperty("message", "Select a District");
            } else if (cityId.equals("0")) {
                responseObject.addProperty("message", "Select a City");
            } else if (!Util.isInteger(cityId)) {
                responseObject.addProperty("message", "Select a District");
            } else {

                Criteria c1 = session.createCriteria(Address.class);
                c1.add(Restrictions.eq("user", user));

                if (c1.list().size() < 3) {
                    List<Address> addrList = c1.list();
                    boolean proceed = true;
                    for (Address addr : addrList) {
                        if (addr.getTitle().equals(title)) {
                            responseObject.addProperty("message", "this Address Title adredy used");
                            proceed = false;
                            break;
                        }
                    }
                    if (proceed) {
                        Address address = new Address();
                        address.setTitle(title);
                        address.setFirstName(firstName);
                        address.setLastName(lastName);
                        address.setMobile1(mobile1);
                        address.setMobile2(mobile2);
                        address.setLine1(line1);
                        address.setLine2(line2);

                        Criteria c2 = session.createCriteria(City.class);
                        c2.add(Restrictions.eq("id", Integer.valueOf(cityId)));
                        City city = (City) c2.list().get(0);
                        address.setCity(city);
                        address.setUser(user);
                        address.setAddrDefault(AddNewAddress.SET_DEFAULT);
                        session.save(address);
                        session.beginTransaction().commit();
                        session.close();

                        responseObject.addProperty("message", "New Address Added.");
                        responseObject.addProperty("status", true);
                    }
                } else {
                    responseObject.addProperty("message", "Maximum 3 Addresess only");
                }

            }
        }

        response.setContentType("application/json");
        String responseText = gson.toJson(responseObject);
        response.getWriter().write(responseText);
    }
}
