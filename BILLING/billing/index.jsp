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
  <!-- Bootstrap CSS -->
  <link href="dist/css/bootstrap.min.css" rel="stylesheet">
<link rel="stylesheet" href="/billing/dist/fonts/css/all.min.css">

<style>
    body, html {
      height: 100%;
      margin: 0;
      font-family: 'Segoe UI', sans-serif;
      background: linear-gradient(135deg, #667eea, #764ba2);
      position: relative;
      overflow: hidden;
    }

    /* Decorative blurred circles */
    body::before, body::after {
      content: '';
      position: absolute;
      border-radius: 50%;
      filter: blur(120px);
      opacity: 0.5;
      z-index: 0;
    }
    body::before {
      width: 400px; height: 400px;
      background: #ff6ec4;
      top: -100px; left: -100px;
    }
    body::after {
      width: 300px; height: 300px;
      background: #7873f5;
      bottom: -80px; right: -80px;
    }

    .login-container {
      height: 100vh;
      display: flex;
      position: relative;
      z-index: 1;
    }

    /* Left Panel */
    .left-panel {
      width: 50%;
      color: white;
      display: flex;
      align-items: center;
      justify-content: center;
      flex-direction: column;
      padding: 40px;
    }
    .left-content {
      text-align: center;
      opacity: 0;
      transform: translateX(-50px);
      animation: slideInContent 1s ease forwards;
    }
    .left-content h1 {
      font-size: 2.8rem;
      font-weight: bold;
    }
    .left-content p {
      font-size: 1.1rem;
      margin-top: 12px;
    }

    /* Right Panel (Login) */
    .right-panel {
      width: 50%;
      display: flex;
      align-items: center;
      justify-content: center;
    }

    /* Glassmorphism Login Card */
    .card {
      width: 100%;
      max-width: 400px;
      padding: 35px;
      border-radius: 1.2rem;
      background: rgba(255, 255, 255, 0.2);
      backdrop-filter: blur(15px);
      box-shadow: 0 8px 32px rgba(0,0,0,0.2);
      border: 1px solid rgba(255, 255, 255, 0.3);
      color: #fff;
    }

    .card h3 {
      font-weight: 600;
    }

    .form-label {
      color: #f1f1f1;
      font-weight: 500;
    }

    .form-control {
      border-radius: 0.6rem;
      border: none;
      padding: 12px;
    }

    .btn-custom {
      border-radius: 0.6rem;
      font-weight: 600;
      padding: 12px;
      transition: all 0.3s ease;
    }
    .btn-custom:hover {
      transform: translateY(-2px);
      box-shadow: 0 6px 15px rgba(0,0,0,0.2);
    }

    /* Keyframes */
    @keyframes slideInContent {
      to {
        transform: translateX(0);
        opacity: 1;
      }
    }

    /* Footer Styling */
    footer {
      position: absolute;
      bottom: 10px;
      width: 100%;
      background: linear-gradient(135deg, #667eea, #764ba2);
      color: #fff;
      padding: 5px 0;
      text-align: center;
      font-size: 0.9rem;
    }

    footer a {
      color: #fff;
      text-decoration: none;
      font-weight: 500;
    }

    footer a:hover {
      text-decoration: underline;
    }
    .error-message {
    color: white; /* White text for better contrast */
      background: linear-gradient(135deg, #667eea, #a24b5e);
    padding: 10px;
    border-radius: 8px; /* Rounded corners */
    font-weight: bold; /* Make text bold */
    margin-top: 10px;
    font-size: 14px; /* Adjust the font size */
  }

  .error-message a {
    color: white; /* White text for links if any */
  }

  .error-message:hover {
    background-color: #ff3333; /* Darker red on hover */
  }
  </style>
</head>
<body>
<div class="login-container">
  <!-- Left Panel -->
  <div class="left-panel">
    <div class="left-content">
      <h1>Welcome to JASXBILL Billing System</h1>
      <p><i class="fas fa-file-invoice-dollar"></i> Our billing software is designed to simplify and streamline your billing process. Whether you're managing a small shop or a large enterprise, our system allows you to generate invoices, track stock, manage products, and analyze sales, all from one place.</p>
      <p>Please enter your credentials to get started. If you do not have an account, contact your administrator to create one.</p>
    </div>
  </div>

  <!-- Right Panel -->
  <div class="right-panel">
    <div class="card">
      <h3 class="text-center mb-4">Login</h3>
      <form action="index.jsp" method="post" name="form" id="form">
        <div class="mb-3">
          <label for="username" class="form-label"><i class="fa-solid fa-user"></i> Username</label>
          <input type="text" class="form-control" id="username" name="username" placeholder="Enter username" required autofocus>
        </div>

        <div class="mb-3">
          <label for="password" class="form-label"><i class="fa-solid fa-key"></i> Password</label>
          <input type="password" class="form-control" id="password" name="password" placeholder="Enter password" required>
        </div>

        <% if (loginFailed) { %>
          <div class="text-center mb-3 error-message">
  Invalid username or password.Please try again.
</div>
        <% } %>

        <button type="submit" class="btn btn-primary w-100 btn-custom"><i class="fa-solid fa-right-to-bracket"></i> Login</button>
      </form>
    </div>
  </div>
</div>

<!-- Footer with Contact Details -->
<footer>
  <p>For service & support Contact Us: <a href="#"><i class="fa-solid fa-envelope"></i> jaswavj@gmail.com</a> | <i class="fa-solid fa-phone"></i> Phone: +91 9597451419</p>
</footer>

<!-- Bootstrap JS -->
<script src="dist/js/bootstrap.bundle.min.js"></script>
</body>
</html>
