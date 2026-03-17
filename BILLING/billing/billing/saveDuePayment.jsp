<%@ page language="java" contentType="text/html; charset=UTF-8" pageEncoding="UTF-8"%>
<%@ page import="java.util.*, javax.servlet.http.*" %>
<jsp:useBean id="bill" class="billing.billingBean" />
<%
int uid = (Integer) session.getAttribute("userId");
int billId = Integer.parseInt(request.getParameter("billId"));
double payNow = Double.parseDouble(request.getParameter("payNow")); 
int mode = Integer.parseInt(request.getParameter("mode"));
int bankOption = Integer.parseInt(request.getParameter("bankOption"));


bill.saveDuePayment(billId, payNow, mode, bankOption,uid);
response.sendRedirect("balanceCollection.jsp");
%>