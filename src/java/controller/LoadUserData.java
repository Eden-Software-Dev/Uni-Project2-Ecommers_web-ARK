package controller;

import com.google.gson.Gson;
import com.google.gson.JsonObject;
import hibernate.User;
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
@WebServlet(name = "LoadUserData", urlPatterns = {"/LoadUserData"})
public class LoadUserData extends HttpServlet {

    @Override
    protected void doGet(HttpServletRequest request, HttpServletResponse response) throws ServletException, IOException {
        JsonObject responseObject = new JsonObject();
        responseObject.addProperty("status", false);
        Gson gson = new Gson();

        HttpSession ses = request.getSession(false);
        if (ses != null && ses.getAttribute("user") != null) {
            responseObject.add("user", gson.toJsonTree((User) ses.getAttribute("user")));
            responseObject.addProperty("status", true);
        }
        String responseText = gson.toJson(responseObject);
        response.getWriter().write(responseText);
    }
}
