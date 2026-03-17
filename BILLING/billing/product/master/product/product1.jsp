<%@page language="java" import="java.util.*" %>
<jsp:useBean id="prod" class="product.productBean" />

<%
Integer userId = (Integer) session.getAttribute("userId");
String productName = request.getParameter("productName");
String categoryId = request.getParameter("categoryId");
String brandId = request.getParameter("brandId");
String productCode = request.getParameter("productCode");
double cost = Double.parseDouble(request.getParameter("cost"));
double mrp = Double.parseDouble(request.getParameter("mrp"));
String gstParam = request.getParameter("gst");
int gst = 0; // default value

if (gstParam != null && !gstParam.trim().isEmpty()) {
    try {
        gst = Integer.parseInt(gstParam);
    } catch (NumberFormatException e) {
        gst = 0; // or handle error appropriately
    }
}


int discType = Integer.parseInt(request.getParameter("discType"));
String discParam = request.getParameter("discValue");
double discValue = 0.00;

if (discParam != null && !discParam.trim().isEmpty()) {
    try {
        discValue = Double.parseDouble(discParam);
    } catch (NumberFormatException e) {
        discValue = 0.00;
    }
}

String stockParam = request.getParameter("stock");
int stock = 0; // default

if (stockParam != null && !stockParam.trim().isEmpty()) {
    try {
        stock = Integer.parseInt(stockParam);
    } catch (NumberFormatException e) {
        stock = 0; // or handle error
    }
}


try {
    int existingProdId = prod.checkTheProductNameExist(productName);
    int existingCodeId = prod.checkTheProductCodeExist(productCode);

    if (existingProdId != 0) {
        response.sendRedirect("product.jsp?msg=Product+name+already+exists!&type=warning");
        return;
    }

    if (existingCodeId != 0) {
        response.sendRedirect("product.jsp?msg=Product+code+already+exists!&type=warning");
        return;
    }

    prod.addProduct(
        productName,
        Integer.parseInt(categoryId),
        Integer.parseInt(brandId),
        productCode,
        cost,
        mrp,
        discType,
        discValue,
        stock,
        userId,
        gst
    );

    response.sendRedirect("product.jsp?msg=Product+added+successfully!&type=success");
} catch (Exception e) {
    response.sendRedirect(
        "product.jsp?msg=Error+occurred+while+adding+product:+"
        + java.net.URLEncoder.encode(e.getMessage(), "UTF-8")
        + "&type=danger"
    );
}
%>


<html>
<head>
    <meta charset="UTF-8">
    <title>Product - Billing App</title>
    <meta name="viewport" content="width=device-width, initial-scale=1">
    <!-- Bootstrap CSS -->
    <link href="../dist/css/bootstrap.min.css" rel="stylesheet">
</head>
<body>

    <p>&nbsp;</p>
    <p>&nbsp;</p>
    <p>&nbsp;</p>
    <p>&nbsp;</p>
    <p>&nbsp;</p>
    <p align="center"><b><font size="6" face="Garamond" color="#000080">
        Successfully Added Product . . . 
    </font></b></p>
    <table border="1">
        <tr>
            <td colspan="10">For checking the value from prev Page</td>
        </tr>
        <tr>
            <td>userId=<%=userId%></td>
            <td>productName=<%=productName%></td>
            <td>categoryId=<%=categoryId%></td>
            <td>brandId=<%=brandId%></td>
            <td>productCode=<%=productCode%></td>
            <td>cost=<%=cost%></td>
            <td>mrp=<%=mrp%></td>
            <td>discType=<%=discType%></td>
            <td>discValue=<%=discValue%></td>
            <td>stock=<%=stock%></td>
        </tr>
    </table>

    <p align="center">
        <font face="Batang"><a class=mainlevel href="products.jsp">Back</a></font>
    </p>
</body>
</html>
