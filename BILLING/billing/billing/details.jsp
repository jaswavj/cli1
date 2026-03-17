<%@ page language="java" contentType="text/html; charset=UTF-8"%>
<%@ page import="java.util.*" %>
<jsp:useBean id="bill" class="billing.billingBean" />

<%
String code = request.getParameter("code");

// Fetch product details: [id, name, mrp, discount]
Vector getDet = bill.getProductUsingCode(code);

int productId = Integer.parseInt(getDet.get(0).toString());        // prod_id
String name = (String) getDet.get(1);      // product name
String mrp = String.valueOf(getDet.get(2)); 
String discount = String.valueOf(getDet.get(3));
int batchId = Integer.parseInt(getDet.get(4).toString());

String json = "{\"id\":\"" + productId + "\","
             + "\"name\":\"" + name + "\","
             + "\"mrp\":\"" + mrp + "\","
             + "\"discount\":\"" + discount + "\","
             + "\"batchId\":\"" + batchId + "\"}";
out.print(json);
%>
