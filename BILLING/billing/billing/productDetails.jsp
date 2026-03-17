<%@ page language="java" contentType="application/json; charset=UTF-8"%>
<%@ page import="java.util.*" %>
<jsp:useBean id="bill" class="billing.billingBean" />

<%
String productName = request.getParameter("productName");

// Fetch product details: [id, name, mrp, discount, batchId]
Vector getDet = bill.getProductUsingName(productName);

if (getDet != null && !getDet.isEmpty()) {
    int productId = Integer.parseInt(getDet.get(0).toString());        // prod_id
    String code = (String) getDet.get(1);      // Code
    String mrp = String.valueOf(getDet.get(2)); 
    String discount = String.valueOf(getDet.get(3));
    int batchId = Integer.parseInt(getDet.get(4).toString());

    String json = "{\"id\":\"" + productId + "\","
                 + "\"code\":\"" + code + "\","
                 + "\"mrp\":\"" + mrp + "\","
                 + "\"discount\":\"" + discount + "\","
                 + "\"batchId\":\"" + batchId + "\"}";
    out.print(json);
} else {
    out.print("{\"error\":\"Product not found\"}");
}
%>
