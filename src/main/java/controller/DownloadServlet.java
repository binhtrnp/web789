package controller;

import model.ProductIO;
import model.UserIO;
import model.Product;
import model.User;
import jakarta.servlet.ServletException;
import jakarta.servlet.annotation.WebServlet;
import jakarta.servlet.http.*;
import util.CookieUtil;

import java.io.IOException;

@WebServlet("/download")
public class DownloadServlet extends HttpServlet {
    @Override
    public void doPost(HttpServletRequest request, HttpServletResponse response)
            throws ServletException, IOException {
        String url = "/WEB-INF/view/index.jsp";

        String action = request.getParameter("action");
        if (action == null)
            action = "join";

        if (action.equals("join")) {
            url = "/WEB-INF/view/index.jsp";
        } else if (action.equals("download")) {
            String productCode = request.getParameter("productCode");

            url = "/WEB-INF/view/" + productCode + "_download.jsp";
        }
        getServletContext()
                .getRequestDispatcher(url)
                .forward(request, response);
    }

    @Override
    public void doGet(HttpServletRequest request, HttpServletResponse response)
            throws ServletException, IOException {
        String url = "/WEB-INF/view/index.jsp";

        String action = request.getParameter("action");
        if (action == null)
            action = "join";

        if (action.equals("join")) {
            url = "/WEB-INF/view/download.jsp";
        } else if (action.equals("checkUser")) {
            url = checkUser(request, response);
        } else if (action.equals("viewCookies")) {
            url = "/WEB-INF/view/view_cookies.jsp";
        } else if (action.equals("deleteCookies")) {
            url = deleteCookies(request, response);
        }
        getServletContext().getRequestDispatcher(url).forward(request, response);
    }

    private String checkUser(HttpServletRequest request, HttpServletResponse response)
            throws ServletException, IOException {
        String productCode = request.getParameter("productCode");
        HttpSession session = request.getSession();
        Product product = ProductIO.getProduct(productCode);
        session.setAttribute("product", product);

        if (product == null) {
            return "/WEB-INF/view/index.jsp";
        }

        User user = (User) session.getAttribute("user");
        String url = "/WEB-INF/view/register.jsp";

        if (user == null) {
            Cookie[] cookies = request.getCookies();
            if (cookies != null) {
                for (Cookie cookie : cookies) {
                    if (cookie.getName().equals("userEmail")) {
                        String email = cookie.getValue();
                        if (email != null && !email.trim().isEmpty()) {
                            UserIO userIO = new UserIO();
                            String path = getServletContext().getRealPath("/WEB-INF/EmailList.json");
                            user = userIO.getUserByEmail(email, path);

                            if (user != null) {
                                session.setAttribute("user", user);
                                url = "/WEB-INF/view/" + product.getProductCode() + "_download.jsp";
                            }
                        }
                        break;
                    }
                }
            }
        } else {
            url = "/WEB-INF/view/" + product.getProductCode() + "_download.jsp";
        }
        return url;
    }

    private String deleteCookies(HttpServletRequest request, HttpServletResponse response) {
        Cookie[] cookies = request.getCookies();
        if (cookies != null) {
            CookieUtil cookieUtil = new CookieUtil();
            for (Cookie cookie : cookies) {
                if (!cookie.getName().equals("JSESSIONID")) {
                    cookieUtil.deleteCookie(response, cookie.getName());
                }
            }
        }
        return "/WEB-INF/view/delete_cookies.jsp";
    }
}
