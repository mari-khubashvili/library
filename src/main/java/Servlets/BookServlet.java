package Servlets;

import Database.Database;
import jakarta.servlet.RequestDispatcher;
import jakarta.servlet.ServletException;
import jakarta.servlet.annotation.WebServlet;
import jakarta.servlet.http.HttpServlet;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;

import java.io.IOException;
import java.io.PrintWriter;
import java.sql.*;

@WebServlet("/books/*")
public class BookServlet extends HttpServlet {
    Connection conn = Database.getInstance().getConnection();


    @Override
    protected void doGet(HttpServletRequest req, HttpServletResponse resp) throws IOException, ServletException {
        resp.setContentType("text/html");
        PrintWriter out = resp.getWriter();
        out.println("""
            <!DOCTYPE html>
            <html lang='en'>
            <head>
                <meta charset='UTF-8'>
                <title>Books </title>
                <style>
                    body { font-family: Arial; background-color: #f5f5f5; padding: 20px; }
                    .container { max-width: 900px; margin: auto; }
                    .nav-button { margin-right: 10px; padding: 8px 15px; }
                    .data-table { width: 100%; border-collapse: collapse; margin-top: 20px; }
                    .data-table th, .data-table td { border: 1px solid #999; padding: 10px; }
                    .data-table th { background-color: #eee; }
                    form { margin-top: 20px; }
                    input { margin-right: 10px; padding: 5px; }
                    button { padding: 5px 10px; }
                </style>
            </head>
            <body>
            <div class='container'>
                <h1>Books </h1>

                <button class='nav-button' onclick="window.location.href='books'">Books</button>
                <button class='nav-button' onclick="window.location.href='members'">Members</button>
                <button class='nav-button' onclick="window.location.href='borrow'">Borrowings</button>
                
                 <h2>Add Book</h2>
                <form method='post' action='/books'>
                    <input name='code' placeholder='Code'/>
                    <input name='title' placeholder='Title'/>
                    <input name='author' placeholder='Author'/>
                    <button>Add</button>
                </form>
                             
                  <p></p>         
                  <p></p>    
                  <p></p>    
                  <p></p>    
                             
            </div>
            </body>
            </html>
        """);



        String path = req.getPathInfo();

        if (path == null || path.equals("/")) {
            try {
                ResultSet rs = conn.createStatement().executeQuery("SELECT * FROM books");
                out.println("<table border='1' style='border-collapse: collapse; width: 100%;'>");
                out.println("<thead><tr><th>Code</th><th>Title</th><th>Author</th></tr></thead>");
                out.println("<tbody>");
                while (rs.next()) {
                    out.println("<tr>");
                    out.println("<td>" + rs.getInt("code") + "</td>");
                    out.println("<td>" + rs.getString("title") + "</td>");
                    out.println("<td>" + rs.getString("author") + "</td>");
                    out.println("</tr>");
                }
                out.println("</tbody></table>");


            } catch (SQLException e) {
                resp.setStatus(500);
            }
        }


    }

    @Override
    protected void doPost(HttpServletRequest req, HttpServletResponse resp) throws  IOException {
        try {
            PreparedStatement ps = conn.prepareStatement(
                    "INSERT INTO books VALUES (?, ?, ?)"
            );

            ps.setInt(1, Integer.parseInt(req.getParameter("code")));
            ps.setString(2, req.getParameter("title"));
            ps.setString(3, req.getParameter("author"));

            ps.executeUpdate();
            resp.sendRedirect(req.getContextPath() + "/books");

        } catch (SQLException e) {
            resp.setStatus(422);
            resp.getWriter().write("Book with this code already exists");
        }
    }

    @Override
    protected void doPut(HttpServletRequest req, HttpServletResponse resp) throws IOException {
        resp.setContentType("text/html");
        PrintWriter out = resp.getWriter();

        try {
            String path = req.getPathInfo();

            int bookCode = Integer.parseInt(path.substring(1));

            String title = req.getParameter("title");
            String author = req.getParameter("author");

            if (title == null || author == null) {
                resp.setStatus(HttpServletResponse.SC_BAD_REQUEST);
                out.println("{\"error\": \"Missing parameters\"}");
                return;
            }

            String sql = "UPDATE books SET title = ?, author = ? WHERE code = ?";
            PreparedStatement ps = conn.prepareStatement(sql);
            ps.setString(1, title);
            ps.setString(2, author);
            ps.setString(3,String.valueOf(bookCode));

            int updated = ps.executeUpdate();
            if (updated > 0) {
                out.println("{\"message\": \"Book updated successfully\"}");
            } else {
                resp.setStatus(HttpServletResponse.SC_NOT_FOUND);
                out.println("{\"error\": \"Book not found\"}");
            }

        } catch (Exception e) {
            resp.setStatus(HttpServletResponse.SC_INTERNAL_SERVER_ERROR);
            out.println("{\"error\": \"" + e.getMessage() + "\"}");
        }
    }

    @Override
    protected void doDelete(HttpServletRequest req, HttpServletResponse resp) throws  IOException {
        PrintWriter out = resp.getWriter();
        try {
            int bookCode = Integer.parseInt(req.getPathInfo().substring(1));

            String sql = "DELETE FROM books WHERE code=?";
            PreparedStatement ps = conn.prepareStatement(sql);
            ps.setString(1, String.valueOf(bookCode));

            int deleted = ps.executeUpdate();

            if (deleted > 0) {
                out.println("{\"message\": \"Book deleted successfully\"}");
            } else {
                resp.setStatus(HttpServletResponse.SC_NOT_FOUND);
                out.println("{\"error\": \"Book not found\"}");
            }

        } catch (Exception e) {
            resp.setStatus(422);
        }
    }
    @Override
    public void destroy() {
        try { if (conn != null) conn.close(); } catch (SQLException ignored) {}
    }
}
