package controller;

import com.google.gson.Gson;
import com.google.gson.JsonObject;
import hibernate.HibernateUtil;
import hibernate.User;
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
import org.hibernate.Session;

/**
 *
 * @author madus
 */
@MultipartConfig
@WebServlet(name = "UpdateUserData", urlPatterns = {"/UpdateUserData"})
public class UpdateUserData extends HttpServlet {

    @Override
    protected void doPost(HttpServletRequest request, HttpServletResponse response) throws ServletException, IOException {
        JsonObject responseObject = new JsonObject();
        responseObject.addProperty("status", false);
        Gson gson = new Gson();

        String firstName = request.getParameter("firstName");
        String lastName = request.getParameter("lastName");
        Part userImage = request.getPart("image");

        HttpSession ses = request.getSession(false);
        if (ses != null && ses.getAttribute("user") != null) {

            if (firstName.isEmpty()) {
                responseObject.addProperty("message", "First Name connot be Empty");
            } else if (lastName.isEmpty()) {
                responseObject.addProperty("message", "Last Name connot be Empty");
            } else {

                User user = (User) ses.getAttribute("user");
                int id = user.getId();
                if (firstName.equals(user.getFirst_name()) && lastName.equals(user.getLast_name())) {
                    responseObject.addProperty("message", "No change Detect");
                } else {
                    user.setFirst_name(firstName);
                    user.setLast_name(lastName);

                    Session session = HibernateUtil.getSessionFactory().openSession();
                    session.update(user);
                    session.beginTransaction().commit();

                    session.close();
                    responseObject.addProperty("status", true);
                    responseObject.addProperty("message", "User Deatails Updated!");

                }

                //image uploading
                String appPath = getServletContext().getRealPath("");

                String newPath = appPath.replace("build" + File.separator + "web", "web" + File.separator + "img" + File.separator + "user-img");
                File productFolder = new File(newPath, String.valueOf(id));
                productFolder.mkdir();

                File file = new File(productFolder, "user.png");
                Files.copy(userImage.getInputStream(), file.toPath(), StandardCopyOption.REPLACE_EXISTING);
            }

        } else {
            responseObject.addProperty("message", "Session Expired");
        }
        String responseText = gson.toJson(responseObject);

        response.setContentType("application/json");
        response.getWriter().write(responseText);
    }
}
