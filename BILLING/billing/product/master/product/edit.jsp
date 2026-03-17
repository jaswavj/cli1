<%@ page language="java" contentType="text/html; charset=UTF-8"%>
<%@ page language="java" import="java.util.*"%>
<jsp:useBean id="prod" class="product.productBean" />
<%

	String productName	   = request.getParameter("productName");
	int productId 		   = Integer.parseInt(request.getParameter("productId").toString());
    String prodCode	   = request.getParameter("prodCode");
    String categ	   = request.getParameter("categ");
    String brandss	   = request.getParameter("brandss");
    double mrp 		   = Double.parseDouble(request.getParameter("mrp").toString());
    double cost 		   = Double.parseDouble(request.getParameter("cost").toString());
    double discount 		   = Double.parseDouble(request.getParameter("discount").toString());
	int discType 		   = Integer.parseInt(request.getParameter("discType").toString());
%>
<!DOCTYPE html>
<html lang="en">
<head>
    <meta charset="UTF-8">
    <title>Item - Billing App</title>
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
String type = request.getParameter("type");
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
                <form action="edit1.jsp" method="post" class="row g-3">
                <input type=hidden value="<%=productId%>" name="productId">
                    <div class="col-md-6 input-outline">
                        <input type="text" name="productName" class="form-control" value="<%=productName%>" placeholder="" required><label >Product Name</label>
                        
                    </div>
                    <div class="col-md-3 input-outline">
                        <input type="text" name="prodCode" class="form-control" value="<%=prodCode%>" placeholder="" required><label >Product Code</label>
                    </div>
                    <div class="col-md-3 input-outline">
                        <select name="categoryId" class="form-select" required>
                            <option value="">Select Category</option>
                            <%
                                Vector categories = prod.getCategoryName();
                                for (int i = 0; i < categories.size(); i++) {
                                    Vector cat = (Vector) categories.get(i);
                                    String categoryName = cat.elementAt(0).toString();
                                    String categoryId = cat.elementAt(1).toString();
                                    String selectedCat = "";
                                    if (categ != null && categ.equals(categoryName)) {
                                        selectedCat = "selected";
                                    }
                            %>
                                <option value="<%=categoryId%>" <%=selectedCat%>><%=categoryName%></option>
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
                                    String selectedBrand = "";
                                    if (brandss != null && brandss.equals(brandName)) {
                                        selectedBrand = "selected";
                                    }
                            %>
                                <option value="<%=brandId%>" <%=selectedBrand%>><%=brandName%></option>
                            <% } %>
                        </select>
                    </div>
                    
                    <div class="col-md-3 input-outline">
                        <input type="number" step="0.01"  name="cost" value="<%=cost%>" class="form-control" placeholder="" required><label >Cost Price</label>
                    </div>
                    <div class="col-md-3 input-outline">
                        <input type="number" step="0.01"  name="mrp" value="<%=mrp%>" class="form-control" placeholder="" required><label >mrp Price</label>
                    </div>
                    <div class="col-md-3 input-outline">
                    </div>
                    <div class="col-md-3 ">
                        <%
                        String discTypeParam = request.getParameter("discType");
                        int discTypes = 0;
                        if (discTypeParam != null && !discTypeParam.isEmpty()) {
                            try {
                                discTypes = Integer.parseInt(discTypeParam);
                            } catch (NumberFormatException e) {
                                discTypes = 0; // default
                            }
                        }
                        %>
                        <select class="form-control" id="discType" name="discType" onchange="handleDiscTypeChange(this)" required>
                            <option value="0" <%= (discTypes == 0 ? "selected" : "") %>>No Discount</option>
                            <option value="1" <%= (discTypes == 1 ? "selected" : "") %>>Rs</option>
                            <option value="2" <%= (discTypes == 2 ? "selected" : "") %>>Percentage</option>
                        </select>
                    </div>

                    <div class="col-md-3 input-outline">
                        <input type="text"  id="discValue"  name="discValue" value="<%=discount%>" class="form-control" value="0.00" required><label >Discount</label>
                    </div>
                    
                    <div class="col-md-12 input-outline">
                        <button type="submit" class="btn btn-primary">Update Item</button>
                    </div>
                </form>
            </div>
        </div>

        <!-- Product List Table -->
        
    </div>

    <!-- Bootstrap JS -->
    
    <script>
    function handleDiscTypeChange(select) {
        const discValueInput = document.getElementById('discValue');
        if (select.value === "0") {
            discValueInput.value = "0.00";
            discValueInput.readOnly  = true;
        } else {
            discValueInput.readOnly  = false;
            discValueInput.value = "";
        }
    }
</script>
</body>
</html>
