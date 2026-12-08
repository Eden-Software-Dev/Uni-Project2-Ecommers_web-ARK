package controller;

import com.google.gson.Gson;
import com.google.gson.JsonObject;
import hibernate.Cart;
import hibernate.HibernateUtil;
import hibernate.Product;
import hibernate.User;
import java.io.IOException;
import java.util.ArrayList;
import javax.servlet.ServletException;
import javax.servlet.annotation.WebServlet;
import javax.servlet.http.HttpServlet;
import javax.servlet.http.HttpServletRequest;
import javax.servlet.http.HttpServletResponse;
import javax.servlet.http.HttpSession;
import model.Util;
import org.hibernate.Criteria;
import org.hibernate.Session;
import org.hibernate.Transaction;
import org.hibernate.criterion.Restrictions;

/**
 *
 * @author madus
 */
@WebServlet(name = "AddToCart", urlPatterns = {"/AddToCart"})
public class AddToCart extends HttpServlet {

    @Override
    protected void doGet(HttpServletRequest request, HttpServletResponse response) throws ServletException, IOException {
        JsonObject responseObject = new JsonObject();
        responseObject.addProperty("status", Boolean.FALSE);
        Gson gson = new Gson();
        String productId = request.getParameter("pId");
        String qty = request.getParameter("qty");
        String isInCart = request.getParameter("isInCart");

        if (!Util.isInteger(productId)) {
            responseObject.addProperty("message", "Invalid Product");
        } else if (!Util.isInteger(qty)) {
            responseObject.addProperty("message", "Invalid Quantity");
        } else {
            Session session = HibernateUtil.getSessionFactory().openSession();
            Product product = (Product) session.get(Product.class, Integer.valueOf(productId));
            Transaction tr = session.beginTransaction();

            if (product == null) {
                responseObject.addProperty("message", "Product not found!");
            } else {//HAS PRODUCT
                User user = (User) request.getSession().getAttribute("user");
                if (user != null) { /////HAS USER -> ADD TO DB
                    Criteria c1 = session.createCriteria(Cart.class);
                    c1.add(Restrictions.eq("user", user));
                    c1.add(Restrictions.eq("product", product));
                    if (c1.list().isEmpty()) {
                        if (Integer.parseInt(qty) <= product.getQty()) {
                            Cart cart = new Cart();
                            cart.setQty(Integer.parseInt(qty));
                            cart.setUser(user);
                            cart.setProduct(product);

                            session.save(cart);
                            tr.commit();
                            responseObject.addProperty("status", true);
                            responseObject.addProperty("message", "Item added to Cart.");
                        } else {
                            responseObject.addProperty("message", "Insufficient Item quantity!");
                        }
                    } else {
                        Cart cart = (Cart) c1.list().get(0);
                        int newQty;
                        if (isInCart.equals("true")) {
                            newQty = Integer.parseInt(qty);
                        } else {
                            newQty = cart.getQty() + Integer.parseInt(qty);
                        }
                        if (newQty <= product.getQty()) {
                            cart.setQty(newQty);
                            session.update(cart);
                            tr.commit();
                            responseObject.addProperty("status", true);
                            responseObject.addProperty("message", "Cart Item quantity updated.");
                        } else {
                            responseObject.addProperty("message", "Insufficient Item quantity!");
                        }
                    }
                } else {/////NO USER -> ADD TO SESSION CART
                    HttpSession ses = request.getSession();
                    if (ses.getAttribute("sesCart") == null) {
                        if (Integer.parseInt(qty) <= product.getQty()) {
                            ArrayList<Cart> sesCarts = new ArrayList<>();
                            Cart cart = new Cart();
                            cart.setQty(Integer.parseInt(qty));
                            cart.setUser(null);
                            cart.setProduct(product);
                            sesCarts.add(cart);
                            ses.setAttribute("sesCart", sesCarts);
                            responseObject.addProperty("status", true);
                            responseObject.addProperty("message", "Item added to the cart.");
                        } else {
                            responseObject.addProperty("message", "Insufficient Item quantity!");
                        }
                    } else {
                        ArrayList<Cart> sessionList = (ArrayList<Cart>) ses.getAttribute("sesCart");
                        Cart foundedCart = null;
                        for (Cart cart : sessionList) {
                            if (cart.getProduct().getId() == product.getId()) {
                                foundedCart = cart;
                                sessionList.remove(cart);
                                break;
                            }
                        }
                        if (foundedCart != null) {
                            int newQty;
                            if (isInCart.equals("true")) {
                                newQty = Integer.parseInt(qty);
                            } else {
                                newQty = foundedCart.getQty() + Integer.parseInt(qty);
                            }
                            if (newQty <= product.getQty()) {
                                foundedCart.setUser(null);
                                foundedCart.setQty(newQty);
                                sessionList.add(foundedCart);
                                responseObject.addProperty("status", true);
                                responseObject.addProperty("message", "Cart Item quantity updated");
                            } else {
                                foundedCart.setUser(null);//////////
                                sessionList.add(foundedCart);////////////
                                responseObject.addProperty("message", "Insufficient Item quantity!");
                            }
                        } else {
                            if (Integer.parseInt(qty) <= product.getQty()) {
                                foundedCart = new Cart();
                                foundedCart.setQty(Integer.parseInt(qty));
                                foundedCart.setUser(null);
                                foundedCart.setProduct(product);
                                sessionList.add(foundedCart);
                                responseObject.addProperty("status", true);
                                responseObject.addProperty("message", "Item added to the cart");
                            } else {
                                foundedCart = new Cart();//////////////
                                foundedCart.setUser(null);//////////////////
                                foundedCart.setProduct(product);///////////////
                                sessionList.add(foundedCart);////////////////
                                responseObject.addProperty("message", "Insufficient Item quantity!");
                            }

                        }
                    }
                }
            }

        }
        response.setContentType("application/json");
        response.getWriter().write(gson.toJson(responseObject));
    }

}
