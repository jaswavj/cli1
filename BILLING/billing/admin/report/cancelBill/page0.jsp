<%@ page language="java" contentType="text/html; charset=UTF-8" pageEncoding="UTF-8"%>
<%@ page language="java" import= "java.util.*"%>
<%@ page import="java.text.SimpleDateFormat, java.util.Date" %>
<%
String fromDate = request.getParameter("fromDate");
String toDate = request.getParameter("toDate");
%>
<jsp:useBean id="bill" class="billing.billingBean" />
<!DOCTYPE html>
<html lang="en">
<head>
    <meta charset="UTF-8">
    <meta name="viewport" content="width=device-width, initial-scale=1.0">
    <title>Purchase Report</title>
    <%@ include file="/assets/common/head.jsp" %>
</head>
<body>
        <%@ include file="/assets/navbar/navbar.jsp" %>

    <div class="container my-5">
        <h2 class="mb-4">Cancel Bill Report</h2>
        <table class="table table-striped table-bordered">
            <thead class="table-dark">
                <tr>
                    <th>S.No</th>
                    <th>Bill No</th>
                    <th>Total</th>
                    <th>paid</th>
                    <th>Cancel Reason</th>
                    <th>Cancel date</th>
                    <th>Cancel Time</th>
                    <th>Cancel User</th>
                    
                </tr>
            </thead>
            <tbody>
                <%
                Vector list = bill.getCancelBill(fromDate, toDate);
                if (list != null && !list.isEmpty()) {
                    for (int i = 0; i < list.size(); i++) {
                        Vector row = (Vector) list.get(i);
                        int billId = Integer.parseInt(row.elementAt(7).toString());
                %>
                <tr>
                    <td><%=i+1%></td>
                    <td><a href="/billing/billDetailUsingBillId.jsp?billId=<%=billId%>" class="btn btn-sm btn-edit" style="background-color:hsl(222, 86%, 89%); color:#000000;"><%=row.elementAt(0)%></a></td>
                    <td><%=row.elementAt(1)%></td>
                    <td><%=row.elementAt(2)%></td>
                    <td><%=row.elementAt(3)%></td>
                    <td><%=row.elementAt(4)%></td>
                    <td><%=row.elementAt(5)%></td>
                    <td><%=row.elementAt(6)%></td>
                    
                </tr>
                <%
                    }
                } 
                %>
                <!-- Add more rows as needed -->
            </tbody>
        </table>
    </div>

</body>
</html>
