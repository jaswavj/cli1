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
        <h2 class="mb-4">Balance Collection Report</h2>
        <table class="table table-striped table-bordered">
            <thead class="table-dark">
                <tr>
                    <th>S.No</th>
                    <th>Bill No</th>
                    <th>Customer name</th>
                    <th>Balance</th>
                    <th>Paid</th>
                    <th>Final Balance</th>
                    <th>Mode</th>
                    <th>User</th>
                    <th>Date</th>
                    <th>Time</th>
                    
                </tr>
            </thead>
            <tbody>
                <%
                Vector list = bill.getDueCollection(fromDate, toDate);
                if (list != null && !list.isEmpty()) {
                    for (int i = 0; i < list.size(); i++) {
                        Vector row = (Vector) list.get(i);
                        
                %>
                <tr>
                    <td><%=i+1%></td>
                    <td><%=row.elementAt(0)%></td>
                    <td><%=row.elementAt(1)%></td>
                    <td><%=row.elementAt(2)%></td>
                    <td><%=row.elementAt(3)%></td>
                    <td><%=row.elementAt(4)%></td>
                    <td><%=row.elementAt(5)%></td>
                    <td><%=row.elementAt(6)%></td>
                    <td><%=row.elementAt(7)%></td>
                    <td><%=row.elementAt(8)%></td>
                    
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
