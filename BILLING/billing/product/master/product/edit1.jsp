<%@page language="java" import="java.util.*" %>
<jsp:useBean id="prod" class="product.productBean" />

<%
Integer userId     = (Integer) session.getAttribute("userId");
String newProduct  = request.getParameter("productName");
String prodCode    = request.getParameter("prodCode");

int productId      = Integer.parseInt(request.getParameter("productId"));
int categoryId     = Integer.parseInt(request.getParameter("categoryId"));
int brandId        = Integer.parseInt(request.getParameter("brandId"));

double mrp         = Double.parseDouble(request.getParameter("mrp"));
double cost        = Double.parseDouble(request.getParameter("cost"));
double discValue   = Double.parseDouble(request.getParameter("discValue"));
int discType       = Integer.parseInt(request.getParameter("discType"));

try {
    int prodId = prod.checkTheProductNameExistId(newProduct, productId);
    int codeId = prod.checkTheProductCodeExistId(prodCode, productId);

    if (prodId != 0) {
        response.sendRedirect("product.jsp?msg=Product+name+already+exists!&type=warning");
        return;
    }

    if (codeId != 0) {
        response.sendRedirect("product.jsp?msg=Product+code+already+exists!&type=warning");
        return;
    }

    prod.editProduct(productId, newProduct, prodCode, categoryId, brandId,
                     mrp, cost, discValue, discType, userId);

    response.sendRedirect("product.jsp?msg=Product+updated+successfully!&type=success");

} catch (Exception e) {
    response.sendRedirect(
        "product.jsp?msg=Error+occurred+while+updating+product:+"
        + java.net.URLEncoder.encode(e.getMessage(), "UTF-8")
        + "&type=danger"
    );
}
%>

<html>
<head>
    <meta charset="UTF-8">
    <title>Category - Billing App</title>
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
<p align="center"><b><font size="6" face="Garamond" color="#000080">Successfully Added .&nbsp; .&nbsp; .&nbsp; .</font></b></p>

<p align="center"><font size="6"><b>&nbsp;&nbsp;&nbsp;&nbsp;&nbsp;&nbsp;&nbsp;&nbsp;&nbsp;&nbsp;&nbsp;&nbsp;&nbsp;&nbsp;&nbsp;&nbsp;&nbsp;&nbsp;&nbsp;&nbsp;&nbsp;&nbsp;&nbsp;&nbsp;&nbsp;&nbsp;&nbsp;
</b></font><font face="Batang"><a class=mainlevel href="category.jsp">Back</a></font></p>



</body>

</html>