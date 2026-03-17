<%@ page language="java" contentType="text/html; charset=UTF-8" pageEncoding="UTF-8"%>
<%@page language="java" import="java.util.*" %>
<jsp:useBean id="user" class="user.userBean" />
<%
Integer uid = (Integer) session.getAttribute("userId");
Vector vecPer = user.getUserPermission(uid);

 java.util.Set<Integer> permissions = new java.util.HashSet<Integer>();
int modId = 0;
for (int i = 0; i < vecPer.size(); i++) {
    Vector cat = (Vector) vecPer.get(i);
    modId = Integer.parseInt(cat.elementAt(0).toString());
    permissions.add(modId);
}

            
%>
<!DOCTYPE html>
<html lang="en">
<head>
    <meta charset="UTF-8">
    <title>Dashboard - Billing App</title>
    <meta name="viewport" content="width=device-width, initial-scale=1">
    <!-- Bootstrap CSS CDN -->
    <link href="dist/css/bootstrap.min.css" rel="stylesheet">
    <style>
        body {
            background: #f5f7fa;
        }
        .navbar {
            background-color: #4e73df;
        }
        .navbar-brand {
            color: #fff !important;
        }
        .card {
            border-radius: 15px;
            box-shadow: 0 6px 12px rgba(0,0,0,0.1);
            transition: transform 0.2s;
        }
        .card:hover {
            transform: scale(1.03);
        }
    </style>
</head>
<body>
    <!-- Top Navbar -->
    <nav class="navbar navbar-expand-lg navbar-dark">
        <div class="container-fluid">
            <a class="navbar-brand" href="#">Billing App</a>
            <div>
                <a href="/billing/index.jsp" class="btn btn-outline-light btn-sm">Logout</a>
            </div>
        </div>
    </nav>

    <div class="container my-4">
        <h3>
    Welcome, <%= session.getAttribute("username") %>! 
    <a href="/billing/admin/changePassword/changePassword.jsp" class="btn btn-sm btn-light" style="margin-left:10px;" >
        Change Password
    </a>
</h3>
        <div class="row mt-4">
            <!-- Billing -->
        <% if (permissions.contains(1)) { %>
            <div class="col-md-4 mb-3">
                <div class="card p-3 text-center">
                    <h5>Billing</h5>
                    <p>Create and manage invoices.</p>
                    <form action="billing/billing.jsp" method="post">
                        <input type="hidden" name="modId" value="1">
                        <button type="submit" class="btn btn-primary w-100" >Go</button>
                    </form>
                </div>
            </div>
        <%}%>
            <!-- Products -->
        <% if (permissions.contains(2)) { %>
            <div class="col-md-4 mb-3">
                <div class="card p-3 text-center">
                    <h5>Products</h5>
                    <p>Add, edit, or delete products.</p>
                    
                    <form action="../billing/product/menu/f.jsp" method="post">
                        <input type="hidden" name="modId" value="2">
                        <button type="submit" class="btn btn-success w-100" >Go</button>
                    </form>
                </div>
            </div>
        <%}%>
            <!-- Reports -->
        <% if (permissions.contains(3)) { %>
            <div class="col-md-4 mb-3">
                <div class="card p-3 text-center">
                    <h5>Reports</h5>
                    <p>View daily sales reports.</p>
                    
                    <form action="../billing/reports/menu/f.jsp" method="post">
                        <input type="hidden" name="modId" value="3">
                        <button type="submit" class="btn btn-warning w-100" >Go</button>
                    </form>
                </div>
            </div>
        <%}%>
        <% if (permissions.contains(4)) { %> 
            <div class="col-md-4 mb-3">
                <div class="card p-3 text-center">
                    <h5>Admin</h5>
                    <p>Give permission and access.</p>
                    <form action="../billing/admin/menu/f.jsp" method="post">
                        <input type="hidden" name="modId" value="4">
                        <button type="submit" class="btn btn-secondary w-100" >Go</button>
                    </form>
                </div>
            </div>
        <%}%>


        </div>
    </div>

    <!-- Bootstrap JS CDN -->
    <script src="dist/js/bootstrap.bundle.min.js"></script>
</body>
</html>
