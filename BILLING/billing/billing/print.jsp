<%@ page language="java" contentType="text/html; charset=UTF-8"%>
<%@ page language="java" import="java.util.*"%>

<jsp:useBean id="bill" class="billing.billingBean" />
<%
String billNo = request.getParameter("billNo");
if(billNo == null || billNo.trim().isEmpty()){
    out.print("Error: Missing bill number");
    return;
}

double extradisc = bill.getExtraDisc(billNo);
String cusName=bill.getCusName(billNo);

double paid = bill.getPaidTotal(billNo);
String numPaid=bill.getNumPaid(paid);
double balance = bill.getbalanceTotal(billNo);
String billDate = bill.getBillDate(billNo);
Vector<Vector<Object>> billDetails = bill.getBillDetailsUsingNo(billNo);

double totalAmount = 0;
double totalDiscount = 0;
double finalPaid = 0;
double totalItemAmount = 0;
for(Vector<Object> prod : billDetails){
    totalAmount += Double.parseDouble(prod.get(4).toString());
    totalDiscount += Double.parseDouble(prod.get(3).toString());
    totalItemAmount += Double.parseDouble(prod.get(2).toString());
}
finalPaid = totalAmount - extradisc;
%>
<!doctype html>
<html lang="en">
<head>
<meta charset="utf-8">
<title>Bill Print</title>

<style>
/* ======== Reset & Base ======== */
* {
  margin: 0;
  padding: 0;
  box-sizing: border-box;
}
body {
  font-family: Arial, sans-serif;
  font-size: 16px;    /* universal size */
  background: #fff;
  color: #000;
  line-height: 1.4;
  margin: 0;
  padding: 0;
  font-weight: bold;
}

/* ======== Page Layout ======== */
.a4page {
  width: 210mm;
  min-height: 148.5mm;
  padding: 10mm;
  margin: auto;
  border: 1px solid #000;
}

/* ======== Hospital Header ======== */
.header-box {
  border: 1px solid #000;
  padding: 10px;
  margin-bottom: 12px;
  text-align: center;
}
.header-box h1 {
  font-size: 26px;
  margin-bottom: 4px;
}
.header-box p {
  margin: 2px 0;
  font-weight: bold;
}

/* ======== Patient & Bill Info ======== */
.info-table {
  width: 100%;
  margin-bottom: 5px;
}
.info-table td {
  padding: 2px 0;
}

/* ======== Receipt Title ======== */
.receipt-title {
  text-align: center;
  font-size: 16px;
  font-weight: bold;
  margin: 10px 0;
  padding: 4px 0;
}

/* ======== Product Table ======== */
table {
  width: 100%;
  border-collapse: collapse;
  margin-top: 5px;
}
th, td {
  padding: 5px;
  text-align: left;
}
th {
  border-bottom: 1px dashed #000;
}
tbody td {
  border-bottom: 1px dashed #ccc;
}

/* ======== Totals ======== */
.totals {
  margin-top: 10px;
  text-align: right;
  font-weight: bold;
}

/* ======== Receipt Footer ======== */
.receipt {
  margin-top: 15px;
}
.signature {
  margin-top: 40px;
  text-align: right;
}

/* ======== Footer Line ======== */
hr {
  margin: 1px 0 1px 0;
  border: none;
  border-top: 1px solid #000;
}
.footer {
  text-align: center;
  font-style: italic;
}

/* ======== Print Settings ======== */
@media print {
  @page {
    size: A4;
    margin: 0;
  }
  .a4page {
    border: none;
  }
}
.info-table, 
.info-table td, 
.info-table th {
  border: none !important;
  outline: none !important;
  box-shadow: none !important;
}

</style>
</head>
<body>
<div class="a4page">

  <!-- Hospital Header -->
  <div class="header-box">
    <h1>SAI DHEETSHA HEART CARE HOSPITAL</h1>
    <p>No:590-A, & 590-B, Main Road, Near Bhavani Bus Stand,</p>
	<p>Off. Mettur Road, Bhavani - 638302.</p>
    <p>Phone - 96290 22201 , 75388 33386</p>
  </div>

  <!-- Patient & Bill Info -->
  <table class="info-table" style="border-collapse: collapse; width: 100%;">
    <tr>
      <td width="50%"><b>Patient Name:</b> <%=cusName%></td>
      <td width="50%" style="text-align:right;"><b>Bill Date/Time:</b> <%=billDate%></td>
    </tr>
  </table>
  <table class="info-table" style="border-collapse: collapse; width: 100%;">
    <tr>
      <td width="40%"><b>Bill No:</b> <%=billNo%></td>
      <td width="60%"> <b>RECEIPT</b></td>
    </tr>
  </table>
<hr>
  <!-- Receipt Title -->
  <div class="receipt-title"></div>

  <!-- Product Table -->
  <table class="info-table" style="border-collapse: collapse; width: 100%;">
    <thead>
      <tr>
        <th>S.No</th>
        <th></th>
        <th>Price</th>
        <!--th>Qty</th>
        <th>Price</th>
        <th>Total</th-->
      </tr>
    </thead>
    <tbody>
    <%
      int count = 1;
      for(Vector<Object> prod : billDetails){
    %>
      <tr>
        <td><%= count++ %></td>
        <td><%= prod.get(0) %></td>
        <td><%= prod.get(2) %></td>
        <!--td><%= prod.get(1) %></td>
        <td><%= prod.get(2) %></td>
        <td><%= prod.get(4) %></td-->
      </tr>
    <%
      }
    %>
    </tbody>
  </table>

  <!-- Totals -->
  <div class="totals">
    Total: <%= totalItemAmount %><br>
    <% if (totalDiscount != 0) { %>
      Item Discount: <%= totalDiscount %><br>
    <% } %>
    <% if (extradisc != 0) { %>
      Extra Discount: <%= extradisc %><br>
    <% } %>
    Grand Total: <%= finalPaid %><br>
    Paid: <%= paid %><br>
    <% if (extradisc != 0) { %>
    Balance: <%= balance %>
    <% } %>
  </div>

  <!-- Receipt & Signature -->
  <div class="receipt">
    <p>Received sum of <%= numPaid %></p>
    <div class="signature">
      ___________________<br>
      Authorized Sign
    </div>
  </div>
  <div class="footer">Get Well Soon.</div>

  <hr>

</div>

<script>
  window.onload = function () {
    window.print();
  };
  window.onafterprint = function () {
    setTimeout(function () {
      if (window.opener && !window.opener.closed) {
        window.opener.location.reload();
      }
      window.close();
    }, 300);
  };
</script>
</body>
</html>
