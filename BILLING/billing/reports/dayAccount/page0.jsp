<%@ page language="java" contentType="text/html; charset=UTF-8" pageEncoding="UTF-8"%>
<%@ page language="java" import= "java.util.*"%>
<%@ page language="java" import= "java.util.*,java.text.*" %>
<jsp:useBean id="bill" class="billing.billingBean" />
<jsp:useBean id="prod" class="product.productBean" />
<%
    String fromDate = request.getParameter("fromDate");  
    String toDate   = request.getParameter("toDate");
    Vector vec = prod.getCategoryName();

%>
<!DOCTYPE html>
<html lang="en">
<head>
    
    <meta charset="UTF-8">
    <title>Sales Report</title>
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
<body >
<!--%@ include file="../menu/reportMenu.jsp" %-->
    <%@ include file="/assets/navbar/navbar.jsp" %>

<div class="container mt-4">
  <p><strong>Account Report From:</strong> <%= fromDate %> - <%= toDate %></p>

  <table class="table table-bordered table-striped mt-3">
    <thead class="table-dark">
      <tr>
        <th>Category Name</th>
        
        <th>Collection</th>
        
      </tr>
    </thead>
    <tbody>
      <%
      double grandTotal = 0;
        for (int i = 0; i < vec.size(); i++) {
            Vector row = (Vector) vec.get(i);
            String categoryName = row.get(0).toString();
            String categoryId   = row.get(1).toString();
            int categoryIdInt = Integer.parseInt(categoryId);

            
            double salesAmount = bill.getSalesByCategory(categoryIdInt, fromDate, toDate); 
            grandTotal += salesAmount;
            
      %>
        <tr>
          <td><%= categoryName %></td>
          <td ><a href="details.jsp?categoryId=<%=categoryIdInt%>&fromDate=<%=fromDate%>&toDate=<%=toDate%>" class="btn  btn-sm btn-edit" style="background-color:hsl(222, 100%, 96%); color:#000000;"><%= salesAmount %></a></td>
          
        </tr>
      <%
        }
      %>
        <tr>
          <th colspan="1" class="text-end">Collection Total</th>
          <th><%= grandTotal %></th>
        </tr>
    </tbody>
  </table>
  <table class="table table-bordered table-striped mt-3">
    <thead class="table-dark">
      <tr>
        <th>Payment Method</th>
        <th>Amount</th>
        
      </tr>
    </thead>
    <tbody>
      <%
        double cashAmount = bill.getSalesCashTotal( fromDate, toDate);
        double bankAmount = bill.getSalesBankTotal( fromDate, toDate);
        double balanceAmount = bill.getSalesBalanceTotal( fromDate, toDate);
        double DiscAmount = bill.getSalesDiscountTotal( fromDate, toDate);
        double totalPaid  = cashAmount + bankAmount+balanceAmount+DiscAmount;
      %>
        <tr>
          <td>Cash</td>
          <td><%=cashAmount%></td>
        </tr>
        <tr>
          <td>Bank</td>
          <td><%=bankAmount%></td>
        </tr>
        <tr>
          <td>Disount</td>
          <td><%=DiscAmount%></td>
        </tr>
        <tr>
          <td>Due</td>
          <td><%=balanceAmount%></td>
        </tr>
        <tr>
          <th class="text-end"> Total</th>
          <th><%=totalPaid %></th>
        </tr>
        
    </tbody>
  </table>
  <table class="table table-bordered table-striped mt-3">
    <thead class="table-dark">
      <tr>
        <th>Due Collection</th>
        <th>Amount</th>
        
      </tr>
    </thead>
    <tbody>
      <%
        double cashDueAmount = bill.getDueCashTotal( fromDate, toDate);
        double bankDueAmount = bill.getDueBankTotal( fromDate, toDate);
        double totalDuePaid  = cashDueAmount + bankDueAmount;
      %>
        <tr>
          <td>Cash</td>
          <td><%=cashDueAmount%></td>
        </tr>
        <tr>
          <td>Bank</td>
          <td><%=bankDueAmount%></td>
        </tr>
        
        <tr>
          <th class="text-end"> Total</th>
          <th><%=totalDuePaid %></th>
        </tr>
        
    </tbody>
  </table>
</div>
<div class="text-center my-3">
  <div class="alert alert-info d-inline-block px-4 py-2 rounded">
    <strong>Total Difference:</strong> <%= (grandTotal - totalPaid) %>
  </div>
</div>
</body>
</html>
