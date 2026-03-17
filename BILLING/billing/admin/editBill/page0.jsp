<%@ page language="java" contentType="text/html; charset=UTF-8" pageEncoding="UTF-8"%>
<%@ page language="java" import= "java.util.*"%>
<%@ page language="java" import= "java.util.*,java.text.*" %>
<jsp:useBean id="bill" class="billing.billingBean" />
<jsp:useBean id="prod" class="product.productBean" />
<%
    String fromDate = request.getParameter("fromDate");  
    String toDate   = request.getParameter("toDate");
    int userId = Integer.parseInt(request.getParameter("userId"));
    int typeId = 0; 
    int modeId = 0; 
    
    //int modeId = Integer.parseInt(request.getParameter("mode"));
    /*String typeParam = request.getParameter("type");
    int typeId = 0; // default
    if (typeParam != null && !typeParam.isEmpty()) {
        typeId = Integer.parseInt(typeParam);
    }*/
    

%>
<!DOCTYPE html>
<html lang="en">
<head>
    
    <meta charset="UTF-8">
    <title>Sales Report</title>
<%@ include file="/assets/common/head.jsp" %>
</head>
<body > 
<!--%@ include file="../menu/reportMenu.jsp" %-->
    <%@ include file="/assets/navbar/navbar.jsp" %>

<div class="container mt-4 table-wrapper">
<p><strong>Collection Report From:</strong> <%= fromDate %> - <%= toDate %></p>

<table class="table table-bordered table-striped mt-3" style="font-size: 12px;">
    <thead class="table-dark">
        <tr>
            <th>S.No</th>
            <th>Bill No</th>
            <th>Total</th>
            <th>Discount</th>
            <th>Payable</th>
            <th>Paid</th>
            <% if(modeId !=2) { %><th>cash</th><%}%>
            <% if(modeId !=1) { %><th>Bank</th><% } %>
            <th>Balance</th>
            <th>Pending Balance</th>
            <% if(modeId !=1) { %><th>Mode</th><% } %>
            <th>Date</th>
            <th>Time</th>
            <th>Biller</th>
            <th>Action</th>
        </tr>
    </thead>
    <tbody>
        <%
        Vector vec = bill.getsalesCashBankReport(fromDate,toDate,modeId,typeId,userId);
        double finTotal=0.0;
        double finDiscount=0.0;
        double finPayable=0.0; 
        double finPaid=0.0;
        double finCash=0.0;
        double finBank=0.0;
        double finBalance=0.0;
        double finCurBalance=0.0;
        for(int i=0;i< vec.size();i++)
		{
            Vector row		= (Vector)vec.elementAt(i);
            int billId		= Integer.parseInt(row.elementAt(8).toString());  
            double totalAmt   = Double.parseDouble(row.elementAt(1).toString());
            double discount    = Double.parseDouble(row.elementAt(2).toString());
            double payable     = Double.parseDouble(row.elementAt(3).toString());
            double paid        = Double.parseDouble(row.elementAt(4).toString());
            double cash       = Double.parseDouble(row.elementAt(10).toString());
            double bank       = Double.parseDouble(row.elementAt(11).toString());
            double Balance       = Double.parseDouble(row.elementAt(12).toString());
            double curBalance       = Double.parseDouble(row.elementAt(13).toString());
            finTotal+=totalAmt;
            finDiscount+=discount;  
            finPayable+=payable;
            finPaid+=paid;
            finCash+=cash;
            finBank+=bank;
            finBalance+=Balance;
            finCurBalance+=curBalance;
            


        %>
        <tr>
            <td><%=i+1%></td>
            <td><%=row.elementAt(0)%></td>
            <td><%=row.elementAt(1)%></td>
            <td><%=row.elementAt(2)%></td>
            <td><%=row.elementAt(3)%></td>
            <td><%=row.elementAt(4)%></td>
            <% if(modeId !=2) { %><td><%=row.elementAt(10)%></td><%}%>
            <% if(modeId !=1) { %><td><%=row.elementAt(11)%></td><%}%>
            <td><%=row.elementAt(12)%></td>
            <td><%=row.elementAt(13)%></td>
            <% if(modeId !=1) { %><td><%=row.elementAt(9)%></td><%}%>
            <td><%=row.elementAt(5)%></td>
            <td><%=row.elementAt(6)%></td>
            <td><%=row.elementAt(7)%></td>
            <td>
                
                <a href="cancel.jsp?billId=<%=billId%>" class="btn btn-sm btn-edit" style="background-color:hsl(0, 86%, 89%); color:#000000;">Cancel</a>
            </td>
        </tr>
        <%
    
}
        %>
        <tr class="table-secondary">
            <td colspan="2"><strong>Grand Total</strong></td>
            <td><strong><%=String.format("%.2f", finTotal)%></strong></td>
            <td><strong><%=String.format("%.2f", finDiscount)%></strong></td>
            <td><strong><%=String.format("%.2f", finPayable)%></strong></td>
            <td><strong><%=String.format("%.2f", finPaid)%></strong></td>
            <% if(modeId !=2) { %><td><strong><%=String.format("%.2f", finCash)%></strong></td><%}%>
            <% if(modeId !=1) { %><td><strong><%=String.format("%.2f", finBank)%></strong></td><%}%>
            <td><strong><%=finBalance%></strong></td>
            <td><strong><%=finCurBalance%></strong></td>
            <% if(modeId !=1) { %><td></td><%}%>
            <td></td>
            <td></td>
            <td></td>
            <td></td>
            
        </tr>
    </tbody>
</table>
<p><strong>Due Collection Report From:</strong> <%= fromDate %> - <%= toDate %></p>

<table class="table table-bordered table-striped mt-3" style="font-size: 12px;">
   <thead class="table-dark">
    <tr>
        <th>S.No</th>
        <th>Bill No</th>
        <th>Customer Name</th>
        <th>Balance</th>
        <th>Cash Paid</th>
        <th>Bank Paid</th>
        <th>Mode</th>
        <th>Bank Option</th>
        <th>Date</th>
        <th>Time</th>
        <th>Biller</th>
    </tr>
</thead>
<tbody>
<%
    Vector dueDetails = bill.getDuePaidList(fromDate, toDate, userId);
    double totalCashPaid = 0.0;
    double totalBankPaid = 0.0;
    for (int j = 0; j < dueDetails.size(); j++) {
        Vector row = (Vector) dueDetails.elementAt(j);

        String cusName     = row.elementAt(0).toString();   // Customer
        String mode        = row.elementAt(4).toString();   // Cash / Bank
        String bank        = row.elementAt(5).toString();   // UPI / NEFT / etc.
        String date        = row.elementAt(6).toString();   // Date
        String time        = row.elementAt(7).toString();   // Time
        String userName    = row.elementAt(8).toString();   // Biller
        String billDisplay = row.elementAt(9).toString();   // Bill No

        double balance  = Double.parseDouble(row.elementAt(1).toString());
        double cashPaid = Double.parseDouble(row.elementAt(2).toString());
        double bankPaid = Double.parseDouble(row.elementAt(3).toString());
        int billId      = Integer.parseInt(row.elementAt(10).toString());

        totalCashPaid += cashPaid;
        totalBankPaid += bankPaid;
        double totalPaid = cashPaid + bankPaid;
%>
    <tr>
        <td><%= j + 1 %></td>
        <td><%= billDisplay %></td>
        <td><%= cusName %></td>
        <td><%= balance %></td>
        <td><%= cashPaid %></td>
        <td><%= bankPaid %></td>
        <td><%= mode %></td>
        <td><%= bank %></td>
        <td><%= date %></td>
        <td><%= time %></td>
        <td><%= userName %></td>
    </tr>
<%
    } // end for
%>
    <tr class="table-secondary">
        <td colspan="4"><strong>Grand Total</strong></td>
        <td><strong><%= String.format("%.2f", totalCashPaid) %></strong></td>
        <td><strong><%= String.format("%.2f", totalBankPaid) %></strong></td>
        <td colspan="5"></td>
    </tr>
</tbody>

</table>
</div>
</body>
</html>
