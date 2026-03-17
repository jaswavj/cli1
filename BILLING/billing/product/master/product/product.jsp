<%@ page language="java" contentType="text/html; charset=UTF-8"%>
<%@ page language="java" import="java.util.*"%>
<jsp:useBean id="prod" class="product.productBean" />
<!DOCTYPE html>
<html lang="en">
<head>
    <meta charset="UTF-8">
    <title>Products - Billing App</title>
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
<body>
    <%@ include file="/assets/navbar/navbar.jsp" %>
<%
String msg = request.getParameter("msg");
String type = request.getParameter("type"); // success / warning / danger / info
%>

<% if (msg != null) { %>
<div class="alert alert-<%= (type != null ? type : "info") %> alert-dismissible fade show mt-3" role="alert">
  <%= msg %>
  <button type="button" class="btn-close" data-bs-dismiss="alert" aria-label="Close"></button>
</div>
<% } %>

    <div class="container mt-4">
        <h3>Item Management</h3>

        <!-- Add Product Form -->
        <div class="card mb-4">
            <div class="card-body">
                <h5>Add New Item</h5>
                <form action="product1.jsp" method="post" class="row g-3">
                    <div class="col-md-6 input-outline">
                        <input type="text" name="productName" class="form-control" placeholder="" required><label >Product Name</label>
                    </div>
                    <div class="col-md-3  input-outline">
                        <input type="text" name="productCode" class="form-control" placeholder="" required><label>Product Code</label>
                    </div>
                    <div class="col-md-3">
                        <select name="categoryId" class="form-select" required>
                            <option value="">Select Category</option>
                            <%
                                Vector categories = prod.getCategoryName();
                                for (int i = 0; i < categories.size(); i++) {
                                    Vector cat = (Vector) categories.get(i);
                                    String categoryName = cat.elementAt(0).toString();
                                    String categoryId = cat.elementAt(1).toString();
                            %>
                                <option value="<%=categoryId%>"><%=categoryName%></option>
                            <% } %>
                        </select>
                    </div>
                    <div class="col-md-3">
                        <select name="brandId" class="form-select" required>
                            <option value="">Select Brand</option>
                            <%
                                Vector brands = prod.getBrandsName();
                                for (int i = 0; i < brands.size(); i++) {
                                    Vector brand = (Vector) brands.get(i);
                                    String brandName = brand.elementAt(0).toString();
                                    String brandId = brand.elementAt(1).toString();
                            %>
                                <option value="<%=brandId%>"><%=brandName%></option>
                            <% } %>
                        </select>
                    </div>
                    
                    <div class="col-md-3  input-outline">
                        <input type="number" step="0.01"  name="cost" class="form-control" placeholder=" " required><label>Cost Price</label>
                    </div>
                    <div class="col-md-3 input-outline">
                        <input type="number" step="0.01"  name="mrp" class="form-control" placeholder=" " required><label>mrp Price</label>
                    </div>
                    <div class="col-md-3">
                        <select class="form-select" name="gst"  >
                            <option value="">Choose GST Percentage</option>
                            <option value="0">0</option>
                            <option value="5">5</option>
                            <option value="12">12</option>
                            <option value="18">18</option>
                            <option value="28">28</option>
                        </select>
                    </div>
                    <div class="col-md-3">
                        <select class="form-control" id="discType" name="discType" onchange="handleDiscTypeChange(this)" required>
                            <option value="0">Discount Type</option>
                            <option value="1">Rs</option>
                            <option value="2">Percentage</option>
                        </select>
                    </div>

                    <div class="col-md-3 input-outline">
                        <input type="text" id="discValue" name="discValue" class="form-control" value="0.00" disabled><label>Discount</label>
                    </div>
                    <div class="col-md-3 input-outline">
                        <input type="number" name="stock" class="form-control" placeholder="" value="0" ><label>Stock</label>
                    </div>
                    <div class="col-md-12">
                        <button type="submit" class="btn btn-primary">Add Item</button>
                    </div>
                </form>
            </div>
        </div>

        <!-- Product List Table -->
        <div class="card">
            <div class="card-body">
                <h5>Item List</h5>
                <table class="table table-bordered">
                    <thead class="table-primary">
                        <tr>
                            <th>#</th>
                            <th>Item Name</th>
                            <th>Code</th>
                            <th>Category</th>
                            <th>Brand</th>
                            <th>mrp</th>
                            <th>Discount</th>
                            <th>Stock</th>
                            <th>Added Stock</th>
                            <th>Func</th>
                        </tr>
                    </thead>
                    <tbody>
                        <%
                            Vector productList = prod.getAllProducts();
                            for (int i = 0; i < productList.size(); i++) {
                                Vector row = (Vector) productList.get(i);
                                String productName = row.elementAt(0).toString();
                                String prodCode = row.elementAt(1).toString();
                                int productId = Integer.parseInt(row.elementAt(8).toString());
                                String categ = row.elementAt(2).toString();
                                String brandss = row.elementAt(3).toString();
                                double mrp = Double.parseDouble(row.elementAt(4).toString());
                                double cost = Double.parseDouble(row.elementAt(9).toString());
                                int discType = Integer.parseInt(row.elementAt(10).toString());
                                double discount = Double.parseDouble(row.elementAt(11).toString());
                        %>
                        <tr>
                            <td><%=i+1%></td>
                            <td><%=row.elementAt(0)%></td>
                            <td><%=row.elementAt(1)%></td>
                            <td><%=row.elementAt(2)%></td>
                            <td><%=row.elementAt(3)%></td>
                            <td><%=row.elementAt(4)%></td>
                            <td><%=row.elementAt(5)%></td>
                            <td><%=row.elementAt(6)%></td>
                            <td><%=row.elementAt(7)%></td>
                            <td>
                                <a href="edit.jsp?productId=<%=productId%>&productName=<%=productName%>&prodCode=<%=prodCode%>&categ=<%=categ%>&brandss=<%=brandss%>&mrp=<%=mrp%>&discType=<%=discType%>&cost=<%=cost%>&discount=<%=discount%>" class="btn btn-primary btn-sm btn-edit">Edit</a>
                                
                            </td>
                        </tr>
                        <% } %>
                    </tbody>
                </table>
            </div>
        </div>
    </div>

    <!-- Bootstrap JS -->

    <script>
    function handleDiscTypeChange(select) {
        const discValueInput = document.getElementById('discValue');
        if (select.value === "0") {
            discValueInput.value = "0.00";
            discValueInput.disabled = true;
        } else {
            discValueInput.disabled = false;
            discValueInput.value = "";
        }
    }
</script>
</body>
</html>
