package model;

import javax.servlet.Filter;
import java.io.IOException;
import javax.servlet.FilterChain;
import javax.servlet.ServletException;
import javax.servlet.ServletRequest;
import javax.servlet.ServletResponse;
import javax.servlet.annotation.WebFilter;
import javax.servlet.http.HttpServletRequest;
import javax.servlet.http.HttpServletResponse;
import javax.servlet.http.HttpSession;

/**
 *
 * @author madus
 */
@WebFilter(urlPatterns = {"/admin-dashboard.html"})
public class AdminSigninFilter implements Filter{

    @Override
    public void doFilter(ServletRequest request, ServletResponse response, FilterChain chain) throws IOException, ServletException {
        
        HttpServletResponse resp = (HttpServletResponse) response;
        HttpServletRequest req = (HttpServletRequest) request;
        
        HttpSession session = req.getSession(false);
        
        if (session!=null && session.getAttribute("admin")!=null) {
            chain.doFilter(request, response);
        }else{
            resp.sendRedirect("admin-sign-in.html");
        }
    }
    
}
