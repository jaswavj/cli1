<%@ page language="java" contentType="text/html; charset=UTF-8" pageEncoding="UTF-8"%>
<%@ page language="java" import= "java.util.*"%>
<%@ page language="java" import= "java.util.*,java.text.*" %>
<jsp:useBean id="bill" class="billing.billingBean" />
<jsp:useBean id="prod" class="product.productBean" />
<%
    String fromDate = request.getParameter("fromDate");  
    String toDate   = request.getParameter("toDate");
    int brandId = Integer.parseInt(request.getParameter("categoryId"));

    // Just for demo - print selected dates
%>
<!DOCTYPE html>
<html lang="en">
<head>
    
    <meta charset="UTF-8">
    <title>Billing Report</title>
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

<div class="container mt-4 ">
<p><strong>Collection Report From:</strong> <%= fromDate %> - <%= toDate %></p>

<table class="table table-bordered table-striped mt-3" style="font-size: 12px;">
    <thead class="table-dark">
        <tr>
            <th>S.No</th>
            <th>Bill No</th>
            <th>Item Name</th>
            <th>Qty</th>
            <th>Price</th>
            <th>Discount</th>
            <th>Total</th>
            <th>Paid</th>
            <th>Balance</th>
            <th>Pending balance</th>
            <th>Category</th>
            <th>Brand</th>
            <th>Date</th>
            <th>Time</th>
            <th>Biller</th>
        </tr>
    </thead>
    <tbody>
        <%
        Vector vec = bill.getSalesReportByBrand(fromDate,toDate,brandId);
        double grandTotal=0;
        double grandPrice=0;
        double grandDiscount=0;
        double finPaid=0.0;
        double finBalance=0.0;
        double finCurBalance=0.0;
        for(int i=0;i< vec.size();i++)
		{
            Vector row		= (Vector)vec.elementAt(i);
            int billId		= Integer.parseInt(row.elementAt(8).toString());
            double price    = Double.parseDouble(row.elementAt(2).toString());  
            double total    = Double.parseDouble(row.elementAt(4).toString());
            double discount = Double.parseDouble(row.elementAt(3).toString());
            double paid       = Double.parseDouble(row.elementAt(12).toString());
            double balance    = Double.parseDouble(row.elementAt(13).toString());
            double curBalance = Double.parseDouble(row.elementAt(14).toString());
            grandTotal     += total;
            grandPrice     += price;
            grandDiscount  += discount;   
            finPaid+=paid;
            finBalance+=balance;
            finCurBalance+=curBalance; 
           


        %>
        <tr>
            <td><%=i+1%></td>
            <td><a href="/billing/billDetailUsingBillId.jsp?billId=<%=billId%>" class="btn  btn-sm btn-edit" style="background-color:hsl(222, 86%, 89%); color:#000000;"><%=row.elementAt(0)%></a></td>
            <td><%=row.elementAt(9)%></td>
            <td><%=row.elementAt(1)%></td>
            <td><%=row.elementAt(2)%></td>
            <td><%=row.elementAt(3)%></td>
            <td><%=row.elementAt(4)%></td>
            <td><%=row.elementAt(12)%></td>
            <td><%=row.elementAt(13)%></td>
            <td><%=row.elementAt(14)%></td>
            <td><%=row.elementAt(10)%></td>
            <td><%=row.elementAt(11)%></td>
            <td><%=row.elementAt(5)%></td>
            <td><%=row.elementAt(6)%></td>
            <td><%=row.elementAt(7)%></td>
        </tr>
        <%
    
}
        %>
        <tr class="table-secondary">
            <td colspan="4" class="text-end"><strong>Grand Total:</strong></td>
            <td><strong><%=String.format("%.2f", grandPrice)%></strong></td>
            <td><strong><%=String.format("%.2f", grandDiscount)%></strong></td>
            <td><strong><%=String.format("%.2f", grandTotal)%></strong></td>
            <td><strong><%=String.format("%.2f", finPaid)%></strong></td>
            <td><strong><%=String.format("%.2f", finBalance)%></strong></td>
            <td><strong><%=String.format("%.2f", finCurBalance)%></strong></td>
            <td colspan="5"></td>
    </tbody>
</table>
</div>
</body>
</html>
