<%@page language="java" import="java.util.*" %>
<jsp:useBean id="prod" class="user.userBean" scope="session" />
<%
String submittedUser = request.getParameter("username");
String submittedPass = request.getParameter("password");

    boolean loginFailed = false;

    if (submittedUser != null && submittedPass != null) {
        Vector userAndPass = prod.getUserCredential(); // fetch from DB
        boolean matched = false;

        for (int i = 0; i < userAndPass.size(); i++) {
            Vector row = (Vector) userAndPass.get(i);
            String dbUser = row.elementAt(0).toString();
            String dbPass = row.elementAt(1).toString();
            int userId = Integer.parseInt(row.elementAt(2).toString());

            if (submittedUser.equals(dbUser) && submittedPass.equals(dbPass)) {
                // Success - Redirect to dashboard
                session.setAttribute("userId", userId);
                session.setAttribute("username", dbUser);
                response.sendRedirect("/billing/billing/app.jsp");
                return;
            }
        }

        loginFailed = true; // No match found
    }
%>


<!DOCTYPE html>
<html lang="en">
<head>
    <meta charset="UTF-8">
    <title>Login - Billing App</title>
    <meta name="viewport" content="width=device-width, initial-scale=1">
    <!-- Bootstrap CSS CDN -->
    <link href="dist/css/bootstrap.min.css" rel="stylesheet">
    <style>
        body {
            background: linear-gradient(135deg, #74ebd5, #ACB6E5);
            height: 100vh;
            display: flex;
            align-items: center;
            justify-content: center;
        }
        .login-card {
            background: white;
            border-radius: 15px;
            box-shadow: 0 8px 16px rgba(0,0,0,0.3);
            padding: 2rem;
            max-width: 400px;
            width: 100%;
        }
        .login-card h3 {
            text-align: center;
            margin-bottom: 1.5rem;
            color: #333;
        }
        .btn-primary {
            width: 100%;
            border-radius: 30px;
        }
        .form-control {
            border-radius: 30px;
        }
    </style>
</head>
<body>
    <div class="login-card">
        <h3>Billing App Login</h3>
        <form action="index.jsp" method="post"  name="form" id="form">
            <div class="mb-3">
                <label for="username" class="form-label">Username</label>
                <input type="text" class="form-control" id="username" name="username" placeholder="Enter username" required autofocus>
            </div>
            <div class="mb-3">
                <label for="password" class="form-label">Password</label>
                <input type="password" class="form-control" id="password" name="password" placeholder="Enter password" required>
            </div>
            <% if (loginFailed) { %>
                <div class="text-danger text-center mb-3">
                    Invalid username or password. Please try again.
                </div>
            <% } %>
            <button type="submit" class="btn btn-primary">Login</button>
        </form>
    </div>

    <!-- Bootstrap JS CDN -->
    <script src="dist/js/bootstrap.bundle.min.js"></script>
</body>
</html>
