<%@ page language="java" contentType="text/html; charset=UTF-8" pageEncoding="UTF-8"%>
<%@ page language="java" import= "java.util.*"%>
<jsp:useBean id="prod" class="product.productBean" />
<%


%>
<!DOCTYPE html>
<html lang="en">
<head> 
    <meta charset="UTF-8">
    <title>Category - Billing App</title>
    <meta name="viewport" content="width=device-width, initial-scale=1">
    <!-- Bootstrap CSS -->
    <%@ include file="/assets/common/head.jsp" %>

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
        .table td, .table th {
            vertical-align: middle;
        }
        .btn-edit, .btn-delete {
            margin: 0 2px;
        }
        

    </style>
    
</head>
<body onload="document.form.opregInput.focus();">
<%
String msg = request.getParameter("msg");
String type = request.getParameter("type"); // success / danger / warning
%>

<% if (msg != null) { %>
<div class="alert alert-<%= (type != null ? type : "info") %> alert-dismissible fade show mt-3" role="alert">
  <%= msg %>
  <button type="button" class="btn-close" data-bs-dismiss="alert" aria-label="Close"></button>
</div>
<% } %>

    <%@ include file="/assets/navbar/navbar.jsp" %>
    <!-- Top Navbar -->


    <div class="container mt-4 ">
        <h3>Category  Management</h3>
        
        <!-- Add Category Form -->
        <div class="card mb-4">
            <div class="card-body">
                <form action="category1.jsp" method="post" class="row g-3">
                    <div class="col-md-6 input-outline">
                        <input type="text" name="catName" class="form-control" placeholder="" required><label >Category Name</label>
                    </div>
                    
                    <div class="col-md-12">
                        <button type="submit" class="btn btn-primary">Add Category</button>
                    </div>
                </form>
            </div>
        </div>

        <!-- Product List Table -->
        
        <div class="card">
            <div class="card-body">
                <h5>Category List</h5>

                <table class="table table-bordered" >
                    <thead class="table-primary">
                        <tr>
                            <th>#</th>
                            <th>Name</th>
                            <th>Functions</th>
                        </tr>
                    </thead>
                    <tbody>

                        <%
                            
                            Vector vec = prod.getCategoryName();
                            for (int i = 0; i < vec.size(); i++) {
                                Vector vec1 = (Vector) vec.get(i); // inner vector (row)
                                String categoryName =vec1.elementAt(0).toString();
                                int categoryId			= Integer.parseInt(vec1.elementAt(1).toString());


                        %>
                        <tr>
                            <td><%=i+1%></td>
                            <td><%=categoryName%></td>
                            <td>
                                <a href="editCategory.jsp?categoryName=<%=categoryName%>&categoryId=<%=categoryId%>" class="btn btn-primary btn-sm btn-edit">Edit</a>
                                 
                            </td>
                        </tr>
                        <%
                    }
                        %>
                        <%-- Dynamic rows will come here --%>
                    </tbody>
                </table>
            </div>
        </div>
    </div>
</div>
    <!-- Bootstrap JS -->

</body>
</html>
