<%@ page language="java" contentType="text/html; charset=UTF-8" pageEncoding="UTF-8"%>
<%@ page import="java.util.*, javax.servlet.http.*" %>
<%
Integer uid = (Integer) session.getAttribute("userId");
//out.print(uid);

    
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
/* keep the sticky header below navbar but above table body */
thead.sticky-top th {
  top: 56px;            /* adjust to your navbar height */
  background: #fff;     /* keep text visible */
  z-index: 100;         /* lower than dropdown */
}

/* ensure dropdown is above everything */
.navbar .dropdown-menu {
  z-index: 1050;        /* higher than sticky header */
}



</style>
</head>
<body>
    <div class="container-fluid h-100 d-flex flex-column">

        <!-- Navbar -->
        <%@ include file="/assets/navbar/navbar.jsp" %>

        <!-- Top Inputs -->
        <div class="card flex-shrink-0 m-2">
            <div class="card-body">
                <div class="row g-2 mb-2">
                    <div class="col-4 input-outline"><input type="text" id="customerName" class="form-control" placeholder=""><label > Customer Name </label></div>
                    <div class="col-4 input-outline"><input type="text" id="customerPhn" placeholder="" class="form-control"><label > Customer ph no </label></div>
                    
                    <div class="col-2">
                            <button 
                            class="btn btn-outline-violet btn-sm w-100"
                            onclick="window.location.href='balanceCollection.jsp';">
                            <i class="fa-solid fa fa-bell"></i> BALANCE COLLECTION
                            </button>
                    </div>
                </div>
                <div class="row g-2">
                    <div class="col-2 input-outline"><input type="text" id="productCode" class="form-control" placeholder=""><label> Code </label></div>
                    <div class="col-2 input-outline"><input type="text" id="productName" name="productName" class="form-control" placeholder=""><label> Item </label></div>
                    <div class="col-2 input-outline"><input type="number" id="productQty" class="form-control" placeholder="" value="1" min="1"><label> Qty </label></div>
                    <div class="col-2 input-outline"><input type="number" id="productPrice" class="form-control" placeholder="" min="0"><label> Price </label></div>
                    <div class="col-2 input-outline"><input type="text" id="productDiscount" class="form-control only-numbers" placeholder="" value="0" oninput="setDefaultValue(this);"><label> Discount in Rs </label></div>
                    <div class="col-1 ms-auto">
                        <div class="row">
                            <button class="btn btn-outline-violet btn-sm"  onclick="addProduct()">
                                <i class="fa-regular fas fa-plus-square"></i> Add
                            </button>
                        </div>
                    </div>
                </div>
            </div>
        </div>

        <!-- Scrollable Table -->
        <div class="flex-grow-1 overflow-auto m-2">
            <table class="table table-bordered table-sm mb-0 ">
    <thead>
        <tr>
            <th>#</th>
            <th>Code</th>
            <th>Item</th>
            <th >Qty</th>
            <th>Price</th>
            <th>Discount</th>
            <th>Total</th>
            <th>Action</th>
        </tr>
    </thead>
    <tbody id="billBody">
        <!-- Rows go here -->
    </tbody>
</table>
        </div>

        <!-- Fixed Totals -->
        <div class="card flex-shrink-0 m-2">
            <div class="card-body ">
                
                <div class="row g-2 justify-content-evenly">
                    <div class="col-1">
                        <div class="row input-outline">
                            <input type="text" class="form-control only-numbers red-text" id="priceTotal" value="0" readonly>
                            <label>Price Total</label>
                        </div>
                    </div>
                    <div class="col-1">
                        <div class="row input-outline">
                            <input type="text" class="form-control only-numbers red-text" id="discountTotal" value="0" readonly>
                            <label>Product Discount</label>
                        </div>
                    </div>
                    <div class="col-1">
                        <div class="row input-outline">
                           <input type="text" class="form-control only-numbers red-text" id="grandTotal" value="0" readonly>
                            <label>Grand Total</label>
                        </div>
                    </div>
                    <div class="col-1">
                        <div class="row input-outline">
                            <input type="text" class="form-control only-numbers red-text" id="finalDiscount" value="0"
                            oninput="setDefaultValue(this); updatePayableAmount();">
                        <label>Extra Discount</label>
                        </div>
                    </div>
                    <div class="col-1">
                        <div class="row input-outline">
                            <input type="text" class="form-control only-numbers red-text" id="payableAmount" value="0" readonly>
                            <label>Payable Amount</label>
                        </div>
                    </div>
                    <div class="col-1">
                        <div class="row">
                            <select name="mode" id="mode" class="form-select" required>
                                <option value="1">Cash</option>
                                <option value="2">Bank</option>
                                <option value="3">Mixed</option>
                            </select>
                        </div>
                    </div>
                    <div class="col-1">
                        <div class="row">
                            <select name="type" id="type" class="form-select" required>
                                <option value="1">UPI</option>
                                <option value="2">Debit Card</option>
                                <option value="3">Credit card</option>
                                <option value="4">Net Banking</option>
                                <option value="5">Wallet</option>
                            </select>
                        </div>
                    </div>
                    <div class="col-1">
                        <div class="row input-outline">
                            <input type="text" class="form-control only-numbers red-text" id="paid" value="0" ">
                            <label>Cash Paid</label>
                        </div>
                    </div>
                    <div class="col-1">
                        <div class="row input-outline">
                            <input type="text" class="form-control only-numbers red-text" id="bankPaid" value="0" ">
                            <label>Bank paid</label>
                        </div>
                    </div>
                    <div class="col-1">
                        <div class="row input-outline">
                            <input type="text" class="form-control only-numbers red-text" id="balance" value="0" >
                            <label>Balance</label>
                        </div>
                    </div>
                    
                </div>
                <br>
                <div class="row g-2 justify-content-evenly">
                    <div class="col-2">
                        <div class="row">
                            <button id="saveBillBtn" class="btn btn-outline-violet btn-sm" onclick="saveBill()">
                                <i class="fa-regular fa-floppy-disk"></i> SAVE BILL
                            </button>
                        </div>
                    </div>
                    
                    <div class="col-2">
                        <div class="row">
                            <button class="btn btn-outline-violet btn-sm" onclick="printBill()">
                                <i class="fa-solid fa-print"></i> PRINT BILL 
                                
                            </button>
                            
                        </div>
                    </div>
                    <div class="col-2">
                        <div class="row">
                            <button type="button" class="btn btn-sm btn-outline-violet" onclick="window.location.reload()">
                                <i class="fa-regular fas fa fa-refresh"></i> NEW BILL
                            </button>
                        </div>
                    </div>
                    
                    <div class="col-2">
                        <div class="row">
                            <button class="btn btn-outline-violet btn-sm w-100" data-bs-toggle="modal" data-bs-target="#duplicateBillModal" >
                                <i class="fa-solid fa fa-address-book"></i> DUPLICATE BILL 
                            </button>
                        </div>
                    </div>
                    <div class="col-2">
                    <div class="text-center p-2 border rounded bg-light">
                        <div id="billNoSpan" class="fs-8 fw-bold text-danger mt-1 "></div>
                    </div>
                    </div>
                </div>
            </div>
        </div>

    </div>
<!-- Modals -->
<%@ include file="duplicateBillModal.jsp" %>
<!--modals-->
<script src="billing.js"></script>
</body>
</html>
    

