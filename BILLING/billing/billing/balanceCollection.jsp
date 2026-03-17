<%@ page language="java" contentType="text/html; charset=UTF-8" pageEncoding="UTF-8"%>
<%@ page import="java.util.*, javax.servlet.http.*" %>
<jsp:useBean id="bill" class="billing.billingBean" />
<%

Vector billList = bill.getDueBills();
    
%>
<!DOCTYPE html>
<html lang="en">
<head>
    <meta charset="UTF-8">
    <title>Billing - Billing App</title>
    <meta name="viewport" content="width=device-width, initial-scale=1">
    <%@ include file="/assets/common/head.jsp" %>
    <style>
    .red-text {
        color: red !important;
        
    }
</style>
</head>
<body>
    <div class="container-fluid h-100 d-flex flex-column">

        <!-- Navbar -->
        <%@ include file="/assets/navbar/navbar.jsp" %>

<div class="container mt-4">
  <h4 class="mb-3">Billing Details</h4>

  <div class="table-responsive">
    <table class="table table-bordered table-striped align-middle">
      <thead class="table-primary">
        <tr>
          <th scope="col">S.No</th>
          <th scope="col">Bill No</th>
          <th scope="col">Name</th>
          <th scope="col">Phone Number</th>
          <th scope="col" class="text-end">Total</th>
          <th scope="col" class="text-end">Paid</th>
          <th scope="col" class="text-end">Balance</th>
           <th scope="col" class="text-end">Pending Balance</th>
          <th scope="col" >Date</th>
          <th scope="col" >Time</th>
          <th scope="col" >Biller</th>
          <th scope="col" >Action</th>
        </tr>
      </thead>
      <tbody>
        <%
            for (int i = 0; i < billList.size(); i++) {
                Vector row = (Vector) billList.get(i);
                
                
                String name  = row.get(0).toString();
                String phno  = row.get(1).toString();
                String payable   = row.get(2).toString();
                String paid   = row.get(3).toString();
                String Balance   = row.get(4).toString();
                String currentBalance   = row.get(10).toString();
                String date   = row.get(5).toString();
                String time   = row.get(6).toString();
                String uname   = row.get(7).toString();
                String billNo   = row.get(8).toString();
                int billId		= Integer.parseInt(row.elementAt(9).toString());

            %>
        <tr>
          <td><%=i+1%></td>
            <td><a href="/billing/billDetailUsingBillId.jsp?billId=<%=billId%>" class="btn  btn-sm btn-edit" style="background-color:hsl(222, 86%, 89%); color:#000000;"><%=billNo%></a></td>
          <td><%=name%></td>
          <td><%=phno%></td>
          <td class="text-end"><%=payable%></td>
          <td class="text-end"><%=paid%></td>
          <td class="text-end"><%=Balance%></td>
          <td class="text-end <%= (Double.parseDouble(currentBalance) > 0) ? "red-text" : "" %>"><%=currentBalance%></td>
          <td class="text-end"><%=date%></td>
          <td class="text-end"><%=time%></td>
          <td class="text-end"><%=uname%></td>
          <td class="text-center">
            <a href="payBalance.jsp?billId=<%=billId%>"
            class="btn btn-sm btn-outline-primary">
            Pay Balance
          </a>
          </td>
        </tr>
        <%
    }
        %>
        
      </tbody>
    </table>
  </div>
</div>

        
<script src="billing.js"></script>
</body>
</html>
    

