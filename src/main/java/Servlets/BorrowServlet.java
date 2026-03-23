package Servlets;

import Database.Database;
import jakarta.servlet.http.HttpServlet;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;

import java.io.IOException;
import java.io.PrintWriter;
import java.sql.*;

public class BorrowServlet extends HttpServlet {
    private Connection conn = Database.getInstance().getConnection();

    @Override
    protected void doGet(HttpServletRequest req, HttpServletResponse resp) throws IOException {
        resp.setContentType("text/html;charset=UTF-8");
        PrintWriter out = resp.getWriter();

        out.println("""
            <!DOCTYPE html>
            <html lang='en'>
            <head>
                <meta charset='UTF-8'>
                <title>Borrowings </title>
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
                 <h2>Borrowed Books</h2>
                <button class='nav-button' onclick="window.location.href='books'">Books</button>
                <button class='nav-button' onclick="window.location.href='members'">Members</button>
                <button class='nav-button' onclick="window.location.href='borrow'">Borrowings</button>

                  <p></p>         
                  <p></p>    
                  <p></p>    
                  <p></p>    
                           
            """);


        out.println("<table border='1'>");
        out.println("<tr><th>Book Code</th><th>Book Title</th><th>Member id</th><th>member name</th><th>borrow Date</th></tr>");
        try {
            String query = "SELECT b.code AS book_code, b.title, m.id AS member_id, m.name, br.borrow_date, br.return_date " +
                    "FROM borrowings br " +
                    "JOIN books b ON br.book_code = b.code " +
                    "JOIN members m ON br.member_id = m.id";
            ResultSet rs = conn.createStatement().executeQuery(query);

            while (rs.next()) {
                out.printf("<tr><td>%d</td><td>%s</td><td>%d</td><td>%s</td><td>%s</td></tr>",
                        rs.getInt("book_code"),
                        rs.getString("title"),
                        rs.getInt("member_id"),
                        rs.getString("name"),
                        rs.getDate("borrow_date"),
                         "");
            }

        } catch (SQLException e) {
            out.println("<tr><td colspan='5'>Error: " + e.getMessage() + "</td></tr>");
        }

        out.println("<h3>Borrow a Book</h3>");
        out.println("<form method='POST' action='/borrow'>");
        out.println("Book Code: <input type='number' name='book_code' required><br>");
        out.println("Member ID: <input type='number' name='member_id' required><br>");
        out.println("<input type='submit' value='Borrow'>");
        out.println("</form>");

        out.println("<h3>Return a Book</h3>");
        out.println("<form method='POST' action='/borrow/return'>");
        out.println("Book Code: <input type='number' name='book_code' required><br>");
        out.println("member id: <input type='number' name='member_id' required><br>");
        out.println("<input type='submit' value='Return'>");
        out.println("</form>");
        out.println("</table>");
        out.println("</body></html>");

    }

    @Override
    protected void doPost(HttpServletRequest req, HttpServletResponse resp) throws IOException {

        try {
            if (req.getPathInfo() != null && req.getPathInfo().equals("/return")) {
                returnBook(req,resp);
            } else {
                borrowBook(req,resp);
            }
        } catch (SQLException e) {
            resp.setStatus(422);
            resp.getWriter().write(e.getMessage());
        }
    }

    private void borrowBook(HttpServletRequest req,HttpServletResponse resp) throws SQLException, IOException {
        int bookCode = Integer.parseInt(req.getParameter("book_code"));
        int memberId = Integer.parseInt(req.getParameter("member_id"));

        try {
            String checkSql = "SELECT * FROM borrowings WHERE book_code = ? AND return_date IS NULL";
            PreparedStatement checkPs = conn.prepareStatement(checkSql);
            checkPs.setString(1, String.valueOf(bookCode));
            ResultSet rs = checkPs.executeQuery();

            if (rs.next()) {
                resp.setContentType("text/html");
                resp.getWriter().println("<h3>This book is already borrowed</h3>");
                return;
            }
            String sql = "INSERT INTO borrowings (book_code, member_id, borrow_date) VALUES (?, ?, ?)";
            PreparedStatement ps = conn.prepareStatement(sql);
            ps.setString(1, String.valueOf(bookCode));
            ps.setInt(2, memberId);
            ps.setDate(3, Date.valueOf(java.time.LocalDate.now()));
            ps.executeUpdate();
            resp.sendRedirect("/borrow");

        } catch (SQLException | IOException e) {
            resp.setContentType("text/html");
            resp.getWriter().println("<h3>Error: " + e.getMessage() + "</h3>");
            e.printStackTrace();
        }


    }

    private void returnBook(HttpServletRequest req,HttpServletResponse resp) throws SQLException, IOException {
        int bookCode = Integer.parseInt(req.getParameter("book_code"));
        int member_id  =Integer.parseInt(req.getParameter("member_id"));
        try {
             String sql = "DELETE FROM borrowings WHERE book_code = ? AND member_id = ?";
            PreparedStatement ps = conn.prepareStatement(sql);
            ps.setInt(2, member_id);
            ps.setString(1, String.valueOf(bookCode));

            int rowsUpdated = ps.executeUpdate();

            if (rowsUpdated == 0) {
                resp.setContentType("text/html");
                resp.getWriter().println("<h3>No borrowed book found to return</h3>");
                return;
            }
            resp.sendRedirect("/borrow");
        } catch (SQLException e) {
            resp.setContentType("text/html");
            resp.getWriter().println("<h3>Error: " + e.getMessage() + "</h3>");
            e.printStackTrace();
        }


    }
}
