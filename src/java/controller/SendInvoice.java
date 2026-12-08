package controller;

import hibernate.DeliveryFee;
import hibernate.HibernateUtil;
import hibernate.OrderItem;
import hibernate.Orders;
import java.io.IOException;
import java.util.List;
import javax.servlet.ServletException;
import javax.servlet.annotation.WebServlet;
import javax.servlet.http.HttpServlet;
import javax.servlet.http.HttpServletRequest;
import javax.servlet.http.HttpServletResponse;
import model.Mail;
import org.hibernate.Criteria;
import org.hibernate.Session;
import org.hibernate.criterion.Restrictions;

/**
 *
 * @author madus
 */
@WebServlet(name = "SendInvoice", urlPatterns = {"/SendInvoice"})
public class SendInvoice extends HttpServlet {

    @Override
    protected void doGet(HttpServletRequest request, HttpServletResponse response)throws ServletException, IOException {
        Session session = HibernateUtil.getSessionFactory().openSession();
        String id = request.getParameter("id");
        
        Orders order = (Orders) session.get(Orders.class, Integer.parseInt(id));
        
        Criteria c = session.createCriteria(OrderItem.class);
        c.add(Restrictions.eq("order", order));
        List<OrderItem> orderItem = c.list();
        String email = order.getUser().getEmail();
        
        final double deliveryFee = order.getDeliveryFee().getPrice();
        final double subTotal = order.getTotal();
        final double total = subTotal + deliveryFee;
        String productDetails = "";
        
        for (OrderItem orderItem1 : orderItem) {
            productDetails += "\n" +
"          <tr> \n" +
"           <td>"+orderItem1.getProduct().getId()+"</td> \n" +
"            <td>"+orderItem1.getProduct().getTitle()+"</td> \n" +
"            <td>"+orderItem1.getProduct().getPrice()+"</td> \n" +
"            <td>"+orderItem1.getQty()+"</td> \n" +
"            <td>Rs. "+(orderItem1.getProduct().getPrice()*orderItem1.getQty())+"</td> \n" +
"          </tr>\n";
            
        }
        final String productList = productDetails;
        
        new Thread(new Runnable() {
                    @Override
                    public void run() {
                        Mail.sendMail(email, "ARK | INVOICE", ""
                                + "<!DOCTYPE html>\n" +
"<html lang=\"en\">\n" +
"<head>\n" +
"  <meta charset=\"utf-8\">\n" +
"  <meta name=\"viewport\" content=\"width=device-width, initial-scale=1\">\n" +
"  <title>Invoice</title>\n" +
"  <style>\n" +
"    body { font-family: Arial, sans-serif; background: #f4f6f8; margin: 0; padding: 0; }\n" +
"    .container { max-width: 1000px; margin: auto; background: #fff; border-radius: 8px; overflow: hidden; box-shadow: 0 2px 6px rgba(0,0,0,0.1); }\n" +
"    .header { background: #0f172a; color: #fff; padding: 20px; }\n" +
"    .header h1 { margin: 0; font-size: 24px; }\n" +
"    .section { padding: 20px; }\n" +
"    table { width: 100%; border-collapse: collapse; margin-top: 20px; }\n" +
"    th, td { padding: 12px; border: 1px solid #e5e7eb; font-size: 14px; }\n" +
"    th { background: #f1f5f9; text-align: left; }\n" +
"    .summary td { border: none; }\n" +
"    .summary tr td:last-child { text-align: right; }\n" +
"    .total { font-weight: bold; font-size: 16px; }\n" +
"  </style>\n" +
"</head>\n" +
"<body>\n" +
"  <div class=\"container\">\n" +
"    <div class=\"header\">\n" +
"      <h1>Invoice #"+id+"</h1>\n" +
"      <div>Date: "+order.getDate()+"</div>\n" +
"    </div>\n" +
"    <div class=\"section\">\n" +
"      <h3>Bill To</h3>\n" +
"      <p>"+order.getUser().getFirst_name()+" "+order.getUser().getLast_name()+"<br>Email: "+email+"</p>\n" +
"      <h3>Products</h3>\n" +
"      <table>\n" +
"        <thead>\n" +
"          <tr>\n" +
"            <th>Product ID</th>\n" +
"            <th>Title</th>\n" +
"            <th>Price</th>\n" +
"            <th>Quantity</th>\n" +
"            <th>Amount</th>\n" +
"          </tr>\n" +
"        </thead>\n" +
"        <tbody>\n"+ productList +"</tbody>\n" +
"      </table>\n" +
"      <table class=\"summary\">\n" +
"        <tr>\n" +
"          <td>Subtotal:</td>\n" +
"          <td>Rs. "+subTotal+"</td>\n" +
"        </tr>\n" +
"        <tr>\n" +
"          <td>Delivery Fee:</td>\n" +
"          <td>Rs. "+deliveryFee+"</td>\n" +
"        </tr>\n" +
"        <tr class=\"total\">\n" +
"          <td>Total:</td>\n" +
"          <td>Rs. "+total+"</td>\n" +
"        </tr>\n" +
"      </table>\n" +
"    </div>\n" +
"  </div>\n" +
"</body>\n" +
"</html>");
                    }
                }).start();
    }
}
