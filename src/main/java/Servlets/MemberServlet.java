package Servlets;

import Database.Database;
import jakarta.servlet.ServletException;
import jakarta.servlet.http.HttpServlet;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import java.io.IOException;
import java.io.PrintWriter;
import java.sql.*;
import java.time.LocalDate;

public class MemberServlet extends HttpServlet {
    Connection conn = Database.getInstance().getConnection();

    @Override
    protected void doGet(HttpServletRequest req, HttpServletResponse resp) throws IOException {
        resp.setContentType("text/html;charset=UTF-8");
        PrintWriter out = resp.getWriter();

        out.println("""
            <!DOCTYPE html>
            <html lang='en'>
            <head>
                <meta charset='UTF-8'>
                <title>Members </title>
                <style>
                    body { font-family: Arial; background-color: #f5f5f5; padding: 20px; }
                    .container { max-width: 900px; margin: auto; }
                    .nav-button { margin-right: 10px; padding: 8px 15px; }
                    table { width: 100%; border-collapse: collapse; margin-top: 20px; }
                    th, td { border: 1px solid #999; padding: 10px; }
                    th { background-color: #eee; }
                    form { margin-top: 20px; }
                    input { margin-right: 10px; padding: 5px; }
                    button { padding: 5px 10px; }
                </style>
            </head>
            <body>
            <div class='container'>
                <h1>Members </h1>
                <button class='nav-button' onclick="window.location.href='books'">Books</button>
                <button class='nav-button' onclick="window.location.href='members'">Members</button>
                <button class='nav-button' onclick="window.location.href='borrow'">Borrowings</button>

                   <p></p>         
                  <p></p>    
                  <p></p>    
                  <p></p>    
                           
            """);


        out.println("<h2>All Members</h2>");
        out.println("<table border='1'><tr><th>ID</th><th>Name</th><th>Email</th><th>Join Date</th></tr>");

        try {
            Statement stmt = conn.createStatement();
            ResultSet rs = stmt.executeQuery("SELECT * FROM Members");
            while (rs.next()) {
                out.printf("<tr><td>%d</td><td>%s</td><td>%s</td><td>%s</td></tr>",
                        rs.getInt("id"),
                        rs.getString("name"),
                        rs.getString("email"),
                        rs.getDate("join_date"));
            }
        } catch (SQLException e) {
            e.printStackTrace(out);
        }

        out.println("</table>");


        out.println("<h3>Add Member</h3>");
        out.println("<form method='POST' action='/members'>");
        out.println("Name: <input type='text' name='name' required><br>");
        out.println("Email: <input type='email' name='email' required><br>");
        out.println("<input type='submit' value='Add Member'>");
        out.println("</form>");

        out.println("</body></html>");
    }

    @Override
    protected void doPost(HttpServletRequest req, HttpServletResponse resp) throws ServletException, IOException {
        String name = req.getParameter("name");
        String email = req.getParameter("email");

        try {
            PreparedStatement ps = conn.prepareStatement(
                    "INSERT INTO Members (name, email, join_date) VALUES (?, ?, ?)"
            );
            ps.setString(1, name);
            ps.setString(2, email);
            ps.setDate(3, Date.valueOf(LocalDate.now()));
            ps.executeUpdate();
        } catch (SQLException e) {
            throw new ServletException(e);

        }

        resp.sendRedirect(req.getContextPath() + "/members");
    }

    @Override
    protected void doPut(HttpServletRequest req, HttpServletResponse resp) throws ServletException, IOException {
        String pathInfo = req.getPathInfo();
        if (pathInfo == null || pathInfo.equals("/")) {
            resp.sendError(HttpServletResponse.SC_BAD_REQUEST, "Member ID missing");
            return;
        }
        int memberId = Integer.parseInt(pathInfo.substring(1));

        String name = req.getParameter("name");
        String email = req.getParameter("email");

        try {
            PreparedStatement ps = conn.prepareStatement(
                    "UPDATE Members SET name=?, email=? WHERE id=?"
            );
            ps.setString(1, name);
            ps.setString(2, email);
            ps.setInt(3, memberId);
            int updated = ps.executeUpdate();
            if (updated == 0) {
                resp.sendError(HttpServletResponse.SC_NOT_FOUND, "Member not found");
            }
            resp.getWriter().println("member updated");
        } catch (SQLException e) {
            throw new ServletException(e);
        }
    }

    @Override
    protected void doDelete(HttpServletRequest req, HttpServletResponse resp) throws ServletException, IOException {
        String pathInfo = req.getPathInfo();
        int memberId = Integer.parseInt(pathInfo.substring(1));

        try {
            PreparedStatement ps = conn.prepareStatement("DELETE FROM Members WHERE id=?");
            ps.setInt(1, memberId);
            int deleted = ps.executeUpdate();
            if (deleted == 0) {
                resp.sendError(HttpServletResponse.SC_NOT_FOUND, "Member not found");
            }
            resp.getWriter().println("member deleted");
        } catch (SQLException e) {
            throw new ServletException(e);
        }

    }
    @Override
    public void destroy() {
        try { if (conn != null) conn.close(); } catch (SQLException ignored) {}
    }
}

