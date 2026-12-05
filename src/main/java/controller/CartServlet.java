package controller;

import jakarta.servlet.ServletException;
import jakarta.servlet.annotation.WebServlet;
import jakarta.servlet.http.HttpServlet;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import jakarta.servlet.http.HttpSession;
import model.Cart;
import model.LineProduct;
import model.Product;
import model.ProductIO;

import java.io.IOException;

@WebServlet("/cart")
public class CartServlet extends HttpServlet {
    private static final String CART_VIEW = "/WEB-INF/view/cart.jsp";

    @Override
    protected void doPost(HttpServletRequest request, HttpServletResponse response)
            throws ServletException, IOException {
        String action = request.getParameter("action");
        if (action == null) {
            action = "show";
        }

        HttpSession session = request.getSession();
        Cart cart = (Cart) session.getAttribute("cart");
        if (cart == null) {
            cart = new Cart();
        }

        String productCode = request.getParameter("productCode");

        switch (action) {
            case "add" -> {

                Product product = ProductIO.getProduct(productCode);
                if (product != null) {
                    cart.addProduct(new LineProduct(product, 1));
                }
            }
            case "update" -> {
                try {
                    int quantity = Integer.parseInt(request.getParameter("quantity").trim());
                    cart.updateQuantity(productCode, quantity);
                } catch (NumberFormatException | NullPointerException e) {
                }
            }
            case "remove" -> cart.removeProduct(productCode);
            default -> {
            }
        }

        session.setAttribute("cart", cart);
        getServletContext()
                .getRequestDispatcher(CART_VIEW)
                .forward(request, response);
    }

    @Override
    protected void doGet(HttpServletRequest request, HttpServletResponse response)
            throws ServletException, IOException {
        doPost(request, response);
    }
}
