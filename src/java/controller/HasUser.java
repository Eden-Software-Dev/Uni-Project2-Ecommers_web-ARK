package controller;

import com.google.gson.Gson;
import com.google.gson.JsonObject;
import java.io.IOException;
import javax.servlet.ServletException;
import javax.servlet.annotation.WebServlet;
import javax.servlet.http.HttpServlet;
import javax.servlet.http.HttpServletRequest;
import javax.servlet.http.HttpServletResponse;
import javax.servlet.http.HttpSession;

/**
 *
 * @author madus
 */
@WebServlet(name = "HasUser", urlPatterns = {"/HasUser"})
public class HasUser extends HttpServlet {

    @Override
    protected void doGet(HttpServletRequest request, HttpServletResponse response) throws ServletException, IOException {
        JsonObject responseObject = new JsonObject();
        responseObject.addProperty("status", Boolean.FALSE);

        HttpSession ses = request.getSession(false);
        if (ses != null && ses.getAttribute("user") != null) {
            responseObject.addProperty("status", true);
        }
        
        response.setContentType("application/json");
        response.getWriter().write(new Gson().toJson(responseObject));
    }
}
