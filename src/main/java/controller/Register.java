package controller;

import model.UserIO;
import model.Product;
import model.User;
import jakarta.servlet.ServletContext;
import jakarta.servlet.ServletException;
import jakarta.servlet.annotation.WebServlet;
import jakarta.servlet.http.*;
import util.CookieUtil;

import java.io.IOException;

@WebServlet("/register")
public class Register extends HttpServlet {
    @Override
    public void doPost(HttpServletRequest request, HttpServletResponse response)
            throws ServletException, IOException {
        String url = "/WEB-INF/view/index.jsp";
        String action = request.getParameter("action");

        if (action == null)
            action = "join";

        if (action.equals("join")) {
            url = "/WEB-INF/view/index.jsp";
        } else if (action.equals("register")) {
            HttpSession session = request.getSession();
            String email = request.getParameter("email");
            String firstName = request.getParameter("firstName");
            String lastName = request.getParameter("lastName");

            User user = new User(email, firstName, lastName);
            session.setAttribute("user", user);

            Product product = (Product) session.getAttribute("product");
            if (product == null) {
                url = "/WEB-INF/view/index.jsp";
            } else {
                UserIO userIO = new UserIO();
                ServletContext sc = getServletContext();
                String path = sc.getRealPath("/WEB-INF/EmailList.json");
                userIO.add(user, path);

                CookieUtil cookieUtil = new CookieUtil();
                int maxAge = 60 * 60 * 24 * 365 * 3;
                cookieUtil.addCookie(response, "userEmail", email, maxAge);
                cookieUtil.addCookie(response, "firstNameCookie", firstName, maxAge);

                url = "/WEB-INF/view/" + product.getProductCode() + "_download.jsp";
            }
        }
        getServletContext()
                .getRequestDispatcher(url)
                .forward(request, response);
    }

}
