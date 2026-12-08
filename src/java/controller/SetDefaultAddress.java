package controller;

import com.google.gson.Gson;
import com.google.gson.JsonObject;
import hibernate.Address;
import hibernate.HibernateUtil;
import hibernate.User;
import java.io.IOException;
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
@WebServlet(name = "SetDefaultAddress", urlPatterns = {"/SetDefaultAddress"})
public class SetDefaultAddress extends HttpServlet {

    private static final int SET_DEFAULT = 1;
    private static final int SET_NOT_DEFAULT = 0;

    @Override
    protected void doGet(HttpServletRequest request, HttpServletResponse response) throws ServletException, IOException {
        JsonObject responseObject = new JsonObject();
        responseObject.addProperty("status", Boolean.FALSE);
        Gson gson = new Gson();
        String addrId = request.getParameter("id");

        HttpSession ses = request.getSession(false);

        if (ses == null && ses.getAttribute("user") == null) {
            responseObject.addProperty("message", "Session Expired. Please Login.");
        } else {
            User user = (User) ses.getAttribute("user");

            if (addrId.isEmpty()) {
                responseObject.addProperty("message", "Something went wrong. Please try again.");
            } else if (!Util.isInteger(addrId)) {
                responseObject.addProperty("message", "Something went wrong. Please try again.");
            } else {

                Session session = HibernateUtil.getSessionFactory().openSession();
                Criteria c1 = session.createCriteria(Address.class);
                c1.add(Restrictions.eq("id", Integer.valueOf(addrId)));
                if (c1.list().isEmpty()) {
                    responseObject.addProperty("message", "Something went wrong. Please try again.");
                } else {
                    Address address = (Address) c1.list().get(0);
                    if (address.getUser().getId() != user.getId()) {
                        responseObject.addProperty("message", "Unauthorized Access.");
                    } else {

                        if (address.getAddrDefault() != SetDefaultAddress.SET_DEFAULT) {

                            Criteria c2 = session.createCriteria(Address.class);
                            c2.add(Restrictions.eq("user", user));
                            c2.add(Restrictions.eq("addrDefault", SetDefaultAddress.SET_DEFAULT));

                            if (c2.list().isEmpty()) {
                                address.setAddrDefault(SetDefaultAddress.SET_DEFAULT);
                                session.update(address);
                            } else {
                                Address defaultAddress = (Address) c2.list().get(0);
                                defaultAddress.setAddrDefault(SetDefaultAddress.SET_NOT_DEFAULT);
                                session.merge(defaultAddress);

                                address.setAddrDefault(SetDefaultAddress.SET_DEFAULT);
                                session.update(address);
                            }
                            session.beginTransaction().commit();
                            session.close();
                        }
                        responseObject.addProperty("status", true);
                        responseObject.addProperty("message", address.getTitle() + " set as Default Address");
                    }
                }
            }
        }
        response.setContentType("application/json");
        String responseText = gson.toJson(responseObject);
        response.getWriter().write(responseText);
    }
}
