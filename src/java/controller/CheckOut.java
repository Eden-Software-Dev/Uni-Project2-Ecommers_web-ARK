package controller;

import com.google.gson.Gson;
import com.google.gson.JsonObject;
import hibernate.Address;
import hibernate.Cart;
import hibernate.City;
import hibernate.DeliveryFee;
import hibernate.HibernateUtil;
import hibernate.OrderItem;
import hibernate.OrderStatus;
import hibernate.Orders;
import hibernate.Product;
import hibernate.User;
import java.io.IOException;
import java.text.DecimalFormat;
import java.util.Date;
import java.util.List;
import javax.servlet.ServletException;
import javax.servlet.annotation.WebServlet;
import javax.servlet.http.HttpServlet;
import javax.servlet.http.HttpServletRequest;
import javax.servlet.http.HttpServletResponse;
import model.PayHere;
import model.Util;
import org.hibernate.Criteria;
import org.hibernate.Session;
import org.hibernate.SessionFactory;
import org.hibernate.Transaction;
import org.hibernate.criterion.Restrictions;

/**
 *
 * @author madus
 */
@WebServlet(name = "CheckOut", urlPatterns = {"/CheckOut"})
public class CheckOut extends HttpServlet {

    private static final int SELECTOR_DEFAULT_VALUE = 0;
    private static final int ORDER_PENDING = 1;
    private static final int WITHIN_KALUTARA = 2;
    private static final int OUT_OF_KALUTARA = 1;

    @Override
    protected void doPost(HttpServletRequest request, HttpServletResponse response) throws ServletException, IOException {
        Gson gson = new Gson();
        JsonObject requJsonObject = gson.fromJson(request.getReader(), JsonObject.class);

        boolean isCurrentAddress = requJsonObject.get("diffAddrChecked").getAsBoolean();
        String addrId = requJsonObject.get("addrId").getAsString();
        String firstName = requJsonObject.get("firstName").getAsString();
        String lastName = requJsonObject.get("lastName").getAsString();
        String provinceSelect = requJsonObject.get("provinceSelect").getAsString();
        String districtSelect = requJsonObject.get("districtSelect").getAsString();
        String citySelect = requJsonObject.get("citySelect").getAsString();
        String lineOne = requJsonObject.get("line1").getAsString();
        String lineTwo = requJsonObject.get("line2").getAsString();
        String mobile1 = requJsonObject.get("mobile1").getAsString();
        String mobile2 = requJsonObject.get("mobile2").getAsString();

        SessionFactory sf = HibernateUtil.getSessionFactory();
        Session s = sf.openSession();
        Transaction tr = s.beginTransaction();

        JsonObject responseObject = new JsonObject();
        responseObject.addProperty("status", false);
        User user = (User) request.getSession().getAttribute("user");

        if (user == null) {
            responseObject.addProperty("message", "Session expired! Please log in again");
        } else {
            if (!isCurrentAddress) {
                Criteria c1 = s.createCriteria(Address.class);
                c1.add(Restrictions.eq("id", Integer.valueOf(addrId)));
                if (c1.list().isEmpty()) {
                    responseObject.addProperty("message", "Somthing went wrong. Address not found.");
                } else {
                    Address address = (Address) c1.list().get(0);
                    processCheckout(s, tr, user, address, responseObject);
                }
            } else {
                if (firstName.isEmpty()) {
                    responseObject.addProperty("message", "First Name is required.");
                } else if (lastName.isEmpty()) {
                    responseObject.addProperty("message", "Last Name is required.");
                } else if (!Util.isInteger(citySelect)) {
                    responseObject.addProperty("message", "Invalid city");
                } else if (Integer.parseInt(citySelect) == CheckOut.SELECTOR_DEFAULT_VALUE) {
                    responseObject.addProperty("message", "Invalid city");
                } else {
                    City city = (City) s.get(City.class, Integer.valueOf(citySelect));
                    if (city == null) {
                        responseObject.addProperty("message", "Invalid city name");
                    } else {
                        if (lineOne.isEmpty()) {
                            responseObject.addProperty("message", "Address line one is required");
                        } else if (lineTwo.isEmpty()) {
                            responseObject.addProperty("message", "Address line two is required");
                        } else if (mobile1.isEmpty()) {
                            responseObject.addProperty("message", "Your postal code is required");
                        } else if (!Util.isCodeValid(mobile1)) {
                            responseObject.addProperty("message", "Invalid postal code number");
                        } else {
                            Address address = new Address();
                            address.setFirstName(firstName);
                            address.setLastName(lastName);
                            address.setLine1(lineOne);
                            address.setCity(city);
                            address.setMobile1(mobile1);
                            address.setUser(user);

                            if (!lineTwo.isEmpty()) {
                                address.setLine2(lineTwo);
                            }
                            if (!mobile2.isEmpty()) {
                                address.setMobile1(mobile2);
                            }
                            s.save(address);

                            processCheckout(s, tr, user, address, responseObject);
                        }
                    }
                }
            }
        }

        response.setContentType("application/json");
        String toJson = gson.toJson(responseObject);
        response.getWriter().write(toJson);
    }

    private void processCheckout(Session s,
            Transaction tr,
            User user,
            Address address,
            JsonObject responseObject) {

        try {

            OrderStatus orderStatus = (OrderStatus) s.get(OrderStatus.class, CheckOut.ORDER_PENDING);
            DeliveryFee withInKalutara = (DeliveryFee) s.get(DeliveryFee.class, CheckOut.WITHIN_KALUTARA);
            DeliveryFee outOfKalutara = (DeliveryFee) s.get(DeliveryFee.class, CheckOut.OUT_OF_KALUTARA);

            Orders orders = new Orders();
//            orders.setAddress(address);////////////////////////SET ADDRESS
            orders.setDate(new Date());
            orders.setUser(user);
            orders.setOrderStatus(orderStatus);

            if (address.getCity().getDistrict().getName().equalsIgnoreCase("Kalutara")) {
                orders.setDeliveryFee(withInKalutara);
            } else {
                orders.setDeliveryFee(outOfKalutara);
            }

            Criteria c1 = s.createCriteria(Cart.class);
            c1.add(Restrictions.eq("user", user));
            List<Cart> cartList = c1.list();

            double amount = 0;
            String items = "";

            for (Cart cart : cartList) {
                amount += cart.getQty() * cart.getProduct().getPrice();
            }

            orders.setTotal(amount);
            int orderId = (int) s.save(orders);

            for (Cart cart : cartList) {

                items += cart.getProduct().getTitle() + " x " + cart.getQty() + ", ";

                OrderItem orderItems = new OrderItem();
                Product product = cart.getProduct();
                orderItems.setOrder(orders);
                orderItems.setProduct(product);
                orderItems.setQty(cart.getQty());

                s.save(orderItems);

                //update product qty
                product.setQty(product.getQty() - cart.getQty());
                s.update(product);

                // delete cart item
                s.delete(cart);
            }

            tr.commit();

            //PayHere process
            String merahantID = "1225552";
            ////ID
            String merchantSecret = "NjAxNDYyMDczMTI0MDkzNjQzNTMwNTUzNzEwNjA2ODk0MzY0OTg=";
            ////Secret
            String orderID = "#000" + orderId;
            String currency = "LKR";
            String formattedAmount = new DecimalFormat("0.00").format(amount);
            String merchantSecretMD5 = PayHere.generateMD5(merchantSecret);

            String hash = PayHere.generateMD5(merahantID + orderID + formattedAmount + currency + merchantSecretMD5);

            JsonObject payHereJson = new JsonObject();
            payHereJson.addProperty("sandbox", true);
            payHereJson.addProperty("merchant_id", merahantID);

            payHereJson.addProperty("return_url", "");
            payHereJson.addProperty("cancel_url", "");
            payHereJson.addProperty("notify_url", "https://53e811d1c873.ngrok-free.app/ARK/VerifyPayments");

            payHereJson.addProperty("order_id", orderID);
            payHereJson.addProperty("items", items);
            payHereJson.addProperty("amount", formattedAmount);
            payHereJson.addProperty("currency", currency);
            payHereJson.addProperty("hash", hash);

            payHereJson.addProperty("first_name", user.getFirst_name());
            payHereJson.addProperty("last_name", user.getLast_name());
            payHereJson.addProperty("email", user.getEmail());

            payHereJson.addProperty("phone", address.getMobile1());
            payHereJson.addProperty("address", address.getLine1() + ", " + address.getLine2());
            payHereJson.addProperty("city", address.getCity().getName());
            payHereJson.addProperty("country", "Sri Lanka");

            responseObject.addProperty("status", true);
            responseObject.addProperty("message", "Cechkout completed. Order ID: " + orderID);
            responseObject.add("payhereJson", new Gson().toJsonTree(payHereJson));

        } catch (Exception e) {
            tr.rollback();
        }
    }

}
