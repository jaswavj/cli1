<%@ page language="java" contentType="text/html; charset=UTF-8" pageEncoding="UTF-8"%>
<%@page language="java" import="java.util.*" %>
<jsp:useBean id="user" class="user.userBean" />
<%
Integer uids = (Integer) session.getAttribute("userId");

String userNameForDisplay = user.getUserName(uids);
Vector vecPer = user.getUserPermission(uids);
Set<Integer> permissions = new HashSet<Integer>();

for (int i = 0; i < vecPer.size(); i++) {
    Vector cat = (Vector) vecPer.get(i);
    int modId = Integer.parseInt(cat.elementAt(0).toString()); 
    permissions.add(modId);
}
%>

<nav class="navbar navbar-expand-lg navbar-dark custom-navbar fixed-top">
  <div class="container-fluid">
    <a class="navbar-brand fw-bold" href="/billing/billing/billing.jsp">JASXBILL</a>

    <button class="navbar-toggler" type="button" data-bs-toggle="collapse"
            data-bs-target="#navbarMenu" aria-controls="navbarMenu"
            aria-expanded="false" aria-label="Toggle navigation">
      <span class="navbar-toggler-icon"></span>
    </button>

    <div class="collapse navbar-collapse" id="navbarMenu">
      <ul class="navbar-nav me-auto mb-2 mb-lg-0">
        <li class="nav-item">
          <a class="nav-link active" aria-current="page"
             href="/billing/billing/billing.jsp">Billing</a>
        </li>

        <% if (permissions.contains(2)) { %>
        <li class="nav-item dropdown">
          <a class="nav-link dropdown-toggle" href="#" id="productDropdown"
             role="button" data-bs-toggle="dropdown" aria-expanded="false">
            Item Management
          </a>
          <ul class="dropdown-menu">
            <li><a class="dropdown-item" href="/billing/product/master/category/category.jsp">Income Category</a></li>
            <li><a class="dropdown-item" href="/billing/product/master/brands/brands.jsp">Department</a></li>
            <li><a class="dropdown-item" href="/billing/product/master/product/product.jsp">Add Item</a></li>
          </ul>
        </li>
        <% } %>

        

        <% if (permissions.contains(6)) { %>
        <li class="nav-item dropdown">
          <a class="nav-link dropdown-toggle" href="#" id="accreportDropdown"
             role="button" data-bs-toggle="dropdown" aria-expanded="false">
            Account Reports
          </a>
          <ul class="dropdown-menu">
            <li><a class="dropdown-item" href="/billing/reports/salesMode/page.jsp">Collection Report</a></li>
            <li><a class="dropdown-item" href="/billing/reports/sales/page.jsp">Collection Report by Category</a></li>
            <li><a class="dropdown-item" href="/billing/reports/salesByDept/page.jsp">Collection Report by Department</a></li>
            <li><a class="dropdown-item" href="/billing/reports/salesByItem/page.jsp">Collection Report by Item</a></li>
            <li><a class="dropdown-item" href="/billing/reports/dayAccount/page.jsp">Day Collection Account</a></li>
            <li><a class="dropdown-item" href="/billing/reports/graph/graph.jsp">Collection Graph</a></li>
            <li><a class="dropdown-item" href="/billing/reports/dueCollection/page.jsp">Balance Collection Report</a></li>

          </ul>
        </li>
        <% } %>

        

        <% if (permissions.contains(4)) { %>
        <li class="nav-item dropdown">
          <a class="nav-link dropdown-toggle" href="#" id="adminDropdown"
             role="button" data-bs-toggle="dropdown" aria-expanded="false">
            Admin
          </a>
          <ul class="dropdown-menu">
            <li><a class="dropdown-item" href="/billing/admin/userCreate/page.jsp">Create User</a></li>
            <li><a class="dropdown-item" href="/billing/admin/permission/page.jsp">Give module Permission</a></li>
            <li><a class="dropdown-item" href="/billing/admin/changePassword/changePassword.jsp">Change Password</a></li>
            <li><a class="dropdown-item" href="/billing/admin/editBill/page.jsp">Edit/Cancel bill</a></li>
          </ul>
        </li>
        <% } %>

        <% if (permissions.contains(7)) { %>
        <li class="nav-item dropdown">
          <a class="nav-link dropdown-toggle" href="#" id="adminRepDropdown"
             role="button" data-bs-toggle="dropdown" aria-expanded="false">
            Admin Report
          </a>
          <ul class="dropdown-menu">
            <li><a class="dropdown-item" href="/billing/admin/report/cancelBill/page.jsp">Cancel Bills</a></li>
          </ul>
        </li>
        <% } %>
      </ul>
      <ui class=" px-3" style="color: #f3e5f5;"><i class="fa-solid fa-user"></i> <%=userNameForDisplay%></ui>
      
      <a href="/billing/index.jsp" onclick="parent.closeMenuFrame()"
         class="btn btn-light btn-sm rounded-pill px-3"><i class="fa-solid fa-arrow-right-from-bracket"></i> Logout</a>
    </div>
  </div>
</nav>

<style>
/* Dark Violet Gradient Navbar */
.custom-navbar {
    background: linear-gradient(135deg, #2e0249, #570a57, #a91079);
    box-shadow: 0 4px 12px rgba(0,0,0,0.4);
}
.navbar-brand {
    font-weight: bold;
    letter-spacing: 1px;
}
.nav-link {
    color: #fff !important;
    transition: all 0.3s ease;
}
.nav-link:hover {
    color: #ffd700 !important; /* gold hover */
}
.dropdown-menu {
    border-radius: 10px;
    box-shadow: 0 4px 12px rgba(0,0,0,0.2);
}
.dropdown-item:hover {
    background-color: #f3e5f5;
    color: #4a148c;
}
body {
    padding-top: 40px; /* Adjust this value based on the height of your navbar */
}
</style>


