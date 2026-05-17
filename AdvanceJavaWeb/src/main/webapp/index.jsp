<%@ page import="java.util.*" %>
<%
    List<String[]> dataList = (List<String[]>) session.getAttribute("dataList");
    if (dataList == null) {
        dataList = new ArrayList<>();
    }
%>

<html>
<head>
<title>Timetable Generator</title>

<style>

* {
    margin: 0;
    padding: 0;
    box-sizing: border-box;
    font-family: 'Segoe UI';
}

/* 🌈 Background */
body {
    background: linear-gradient(135deg, #667eea, #764ba2);
    min-height: 100vh;
}

/* 🔝 Navbar */
.navbar {
    background: rgba(255,255,255,0.1);
    backdrop-filter: blur(10px);
    color: white;
    padding: 15px;
    text-align: center;
    font-size: 22px;
    font-weight: bold;
    letter-spacing: 1px;
}

/* 📦 Card */
.container {
    width: 400px;
    margin: 80px auto;
    padding: 30px;
    border-radius: 20px;

    background: rgba(255,255,255,0.15);
    backdrop-filter: blur(15px);
    box-shadow: 0 8px 30px rgba(0,0,0,0.3);

    text-align: center;
    color: white;
    animation: fadeIn 1s ease;
}

/* ✨ Animation */
@keyframes fadeIn {
    from {opacity: 0; transform: translateY(20px);}
    to {opacity: 1; transform: translateY(0);}
}

/* 📝 Inputs */
input {
    width: 90%;
    padding: 12px;
    margin: 10px 0;
    border-radius: 10px;
    border: none;
    outline: none;
}

/* 🎯 Buttons */
button {
    padding: 10px 20px;
    margin: 10px;
    border-radius: 10px;
    border: none;
    cursor: pointer;
    font-weight: bold;
    transition: 0.3s;
}

/* ➕ Add Button */
.add-btn {
    background: #00c853;
    color: white;
}

/* ⚡ Generate Button */
.gen-btn {
    background: #ff9800;
    color: white;
}

/* Hover */
button:hover {
    transform: scale(1.05);
    opacity: 0.9;
}

/* 📊 Table */
.table-container {
    width: 80%;
    margin: 30px auto;
    animation: fadeIn 1s ease;
}

table {
    width: 100%;
    border-collapse: collapse;
    background: white;
    border-radius: 10px;
    overflow: hidden;
}

th {
    background: #4CAF50;
    color: white;
    padding: 10px;
}

td {
    padding: 8px;
    text-align: center;
}

tr:nth-child(even) {
    background: #f2f2f2;
}

</style>
</head>

<body>

<div class="navbar">
    Smart Timetable Generator
</div>

<div class="container">

    <h2>Enter Subject Details</h2>

    <form action="GenerateServlet" method="post">

        <input type="text" name="subject" placeholder=" Subject Name" required><br>
        <input type="text" name="faculty" placeholder="Faculty Name" required><br>

        <button type="submit" name="action" value="add" class="add-btn"> Add</button>
        <button type="submit" name="action" value="generate" class="gen-btn"> Generate</button>

    </form>

</div>

<% if (!dataList.isEmpty()) { %>

<div class="table-container">

<table>
    <tr>
        <th>Subject</th>
        <th>Faculty</th>
    </tr>

    <% for (String[] row : dataList) { %>
    <tr>
        <td><%= row[0] %></td>
        <td><%= row[1] %></td>
    </tr>
    <% } %>

</table>

</div>

<% } %>

</body>
</html>