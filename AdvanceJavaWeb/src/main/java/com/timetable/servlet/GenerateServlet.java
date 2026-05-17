package com.timetable.servlet;

import java.io.IOException;
import java.io.PrintWriter;
import java.sql.Connection;
import java.sql.PreparedStatement;
import java.util.ArrayList;
import java.util.Collections;
import java.util.List;

import com.timetable.db.DBConnection;

import jakarta.servlet.ServletException;
import jakarta.servlet.annotation.WebServlet;
import jakarta.servlet.http.*;

@WebServlet("/GenerateServlet")
public class GenerateServlet extends HttpServlet {

    protected void doPost(HttpServletRequest request,
                          HttpServletResponse response)
                          throws ServletException, IOException {

        HttpSession session = request.getSession();

        List<String[]> dataList = (List<String[]>) session.getAttribute("dataList");

        if (dataList == null) {
            dataList = new ArrayList<>();
        }

        String action = request.getParameter("action");

        // ================= ADD =================
        if ("add".equals(action)) {

            String subject = request.getParameter("subject");
            String faculty = request.getParameter("faculty");

            if (!subject.isEmpty() && !faculty.isEmpty()) {
                dataList.add(new String[]{subject, faculty});
            }

            session.setAttribute("dataList", dataList);
            response.sendRedirect("index.jsp");
        }

        // ================= GENERATE =================
        else if ("generate".equals(action)) {
        	
        	 if (dataList == null || dataList.isEmpty()) {

        	        response.setContentType("text/html");

        	        PrintWriter out = response.getWriter();

        	        out.println("<html><body>");
        	        out.println("<h2>Please add subjects first!</h2>");
        	        out.println("<a href='index.jsp'>Back</a>");
        	        out.println("</body></html>");

        	        return;
        	    }

            response.setContentType("text/html");
            PrintWriter out = response.getWriter();

            Connection con = null;

            try {
                // ✅ SINGLE DB CONNECTION
                con = DBConnection.getConnection();

                if (con == null) {
                    System.out.println("❌ DB CONNECTION FAILED");
                } else {
                    System.out.println("✅ DB CONNECTED");
                    con.setAutoCommit(true);
                }

                // UI START
                out.println("<html><head>");
                out.println("<style>");
                out.println("table { border-collapse: collapse; width: 100%; }");
                out.println("th, td { border: 1px solid black; padding: 10px; text-align: center; }");
                out.println("th { background-color: #4CAF50; color: white; }");
                out.println("td { background-color: #f2f2f2; }");
                out.println("</style>");
                out.println("</head><body>");

                out.println("<h2>Weekly Timetable</h2>");

                String[] days = {
                    "Monday","Tuesday","Wednesday",
                    "Thursday","Friday","Saturday"
                };

                out.println("<table>");

                // HEADER
                out.println("<tr>");
                out.println("<th>Day</th>");
                out.println("<th>9-10</th>");
                out.println("<th>10-11</th>");
                out.println("<th>11-11:15</th>");
                out.println("<th>11:15-12:15</th>");
                out.println("<th>12:15-1:15</th>");
                out.println("<th>1:15-2:15</th>");
                out.println("<th>2:15-3:15</th>");
                out.println("<th>3:15-4:15</th>");
                out.println("</tr>");

                for (int i = 0; i < days.length; i++) {

                    List<String[]> dayList = new ArrayList<>(dataList);
                    Collections.shuffle(dayList);

                    int index = 0;
                    String prevSubject = "";

                    out.println("<tr>");
                    out.println("<td>" + days[i] + "</td>");

                    for (int j = 1; j <= 8; j++) {

                        // ☕ TEA BREAK
                        if (j == 3) {
                            if (i == 0) {
                                out.println("<td rowspan='6'><b>T<br>E<br>A<br><br>B<br>R<br>E<br>A<br>K</b></td>");
                            }
                            continue;
                        }

                        // 🍱 LUNCH BREAK
                        if (j == 6) {
                            if (i == 0) {
                                out.println("<td rowspan='6'><b>L<br>U<br>N<br>C<br>H<br><br>B<br>R<br>E<br>A<br>K</b></td>");
                            }
                            continue;
                        }

                        if (dayList.isEmpty()) {
                            out.println("<td>-</td>");
                            continue;
                        }

                        String[] entry = dayList.get(index % dayList.size());
                        String subject = entry[0];
                        String faculty = entry[1];

                        // Avoid repeat
                        if (subject.equals(prevSubject)) {
                            Collections.shuffle(dayList);
                            entry = dayList.get(0);
                            subject = entry[0];
                            faculty = entry[1];
                        }

                        boolean isLab = subject.toLowerCase().contains("lab");

                        boolean canPlaceLab =
                                isLab &&
                                j < 8 &&
                                j != 2 &&
                                j != 5 &&
                                (j + 1) != 3 &&
                                (j + 1) != 6;

                        if (canPlaceLab) {

                            out.println("<td style='background:#FFD580;font-weight:bold;'>"
                                    + subject + " (" + faculty + ")</td>");

                            saveToDB(con, days[i], "Slot " + j, subject, faculty);

                            out.println("<td style='background:#FFD580;font-weight:bold;'>"
                                    + subject + " (" + faculty + ")</td>");

                            saveToDB(con, days[i], "Slot " + (j + 1), subject, faculty);

                            System.out.println("Inserted LAB: " + subject + " on " + days[i]);

                            prevSubject = subject;
                            index++;
                            j++;
                        }

                        else {

                            out.println("<td>" + subject + " (" + faculty + ")</td>");

                            saveToDB(con, days[i], "Slot " + j, subject, faculty);

                            System.out.println("Inserted: " + subject + " on " + days[i]);

                            prevSubject = subject;
                            index++;
                        }
                    }

                    out.println("</tr>");
                }

                out.println("</table>");
                out.println("<br><a href='index.jsp'>Back</a>");
                out.println("</body></html>");

            } catch (Exception e) {
                System.out.println("🔥 ERROR OCCURRED:");
                e.printStackTrace();
            }

            finally {
                try {
                    if (con != null) con.close();
                } catch (Exception e) {
                    e.printStackTrace();
                }
            }
        }
    }

    private void saveToDB(Connection con, String day, String slot,
                          String subject, String faculty) {

        try {
            PreparedStatement ps = con.prepareStatement(
                "INSERT INTO timetable(day, slot, subject, faculty) VALUES (?, ?, ?, ?)"
            );

            ps.setString(1, day);
            ps.setString(2, slot);
            ps.setString(3, subject);
            ps.setString(4, faculty);

            int rows = ps.executeUpdate();

            System.out.println("DB Inserted rows = " + rows);

        } catch (Exception e) {
            System.out.println("❌ DB INSERT ERROR:");
            e.printStackTrace();
        }
    }
}