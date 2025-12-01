//package restaurant.system.controller;
//
//
//
//import java.io.IOException;
//
////import javax.servlet.ServletException;
////import javax.servlet.annotation.WebServlet;
////import javax.servlet.http.HttpServlet;
////import javax.servlet.http.HttpServletRequest;
////import javax.servlet.http.HttpServletResponse;
////import javax.servlet.http.HttpSession;
//
//import restaurant.system.model.User;
//import restaurant.system.service.UserService;
//
//@WebServlet("/auth")
//public class AuthServlet extends HttpServlet {
//    /**
//	 * 
//	 */
//	private static final long serialVersionUID = 1L;
//	private UserService userService = new UserService();
//
//    protected void doPost(HttpServletRequest request, HttpServletResponse response)
//            throws ServletException, IOException {
//       
//        String action = request.getParameter("action");
//       
//        if ("login".equals(action)) {
//            String username = request.getParameter("username");
//            String password = request.getParameter("password");
//           
//            User user = userService.login(username, password);
//           
//            if (user != null) {
//                // Store user in session
//                HttpSession session = request.getSession();
//                session.setAttribute("user", user);
//               
//                // Redirect based on role
//                switch (user.getRole()) {
//                    case "admin":
//                        response.sendRedirect("admin/dashboard.jsp");
//                        break;
//                    case "staff":
//                        response.sendRedirect("staff/orders.jsp");
//                        break;
//                    default:
//                        response.sendRedirect("menu.jsp");
//                }
//            } else {
//                request.setAttribute("error", "Invalid username or password");
//                request.getRequestDispatcher("login.jsp").forward(request, response);
//            }
//        }
//        else if ("register".equals(action)) {
//            User newUser = new User();
//            newUser.setUsername(request.getParameter("username"));
//            newUser.setPassword(request.getParameter("password"));
//            newUser.setFullName(request.getParameter("fullName"));
//            newUser.setEmail(request.getParameter("email"));
//            newUser.setPhone(request.getParameter("phone"));
//           
//            if (userService.register(newUser)) {
//                response.sendRedirect("login.jsp?registered=true");
//            } else {
//                request.setAttribute("error", "Registration failed. Username may be taken.");
//                request.getRequestDispatcher("register.jsp").forward(request, response);
//            }
//        }
//    }}
////
