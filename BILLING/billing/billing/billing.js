let count = 0;
let grandTotal = 0;        // Total after discount
let subtotal = 0;          // Total before discount
let totalDiscount = 0;     // Total discount value
let prodTotal = 0;
        

function addProduct() {
    const code = document.getElementById("productCode").value.trim();
    const name = document.getElementById("productName").value.trim();
    const qty = parseInt(document.getElementById("productQty").value);
    const price = parseFloat(document.getElementById("productPrice").value);
    const discount = parseFloat(document.getElementById("productDiscount").value);

    if (code === "" || name === "" || isNaN(qty) || isNaN(price) || isNaN(discount)) {
        alert("Please enter valid product details!");
        return;
    }

    const productId = parseInt(document.getElementById("productCode").dataset.id || 0);
    const productBatch = parseInt(document.getElementById("productCode").dataset.batchId || 0);


    count++;

    const productSubtotal = qty * price;
    
    const productDiscount = discount * qty;
    const total = productSubtotal - productDiscount;

    prodTotal+=productSubtotal;
    
    subtotal += productSubtotal;
    totalDiscount += productDiscount;
    grandTotal += total;

    const row = `
        <tr id="row${count}" data-batch-id="${productBatch}">
            <td>${count}</td>
            <td data-id="${productId}">${code}</td> <!-- Product ID stored in data-id -->
            <td>${name}</td>
            <td>${qty}</td>
            <td>₹${price.toFixed(2)}</td>
            <td>₹${productDiscount.toFixed(2)}</td>
            <td>₹${total.toFixed(2)}</td>
            <td>
                <button class="btn btn-danger btn-sm" 
                    onclick="removeProduct(${count}, ${productSubtotal}, ${productDiscount}, ${total})">
                    Delete
                </button>
            </td>
        </tr>`;

    document.getElementById("billBody").insertAdjacentHTML("beforeend", row);

    updateTotals();
    updatePayableAmount();

    document.getElementById("productCode").value = "";
    document.getElementById("productCode").dataset.id = 0;
    document.getElementById("productName").value = "";
    document.getElementById("productQty").value = "1";
    document.getElementById("productPrice").value = "";
    document.getElementById("productDiscount").value = "0";
    $('#productName').prop('disabled', false);
    document.getElementById("productCode").focus();
}






       function removeProduct(rowId, rowSubtotal, rowDiscount, rowTotal) {
    document.getElementById(`row${rowId}`).remove();
    subtotal -= rowSubtotal;
    totalDiscount -= rowDiscount;
    grandTotal -= rowTotal;

    updateTotals();
    updatePayableAmount();
}
function updateTotals() {
    document.getElementById("priceTotal").value = subtotal.toFixed(2);
    document.getElementById("discountTotal").value = totalDiscount.toFixed(2);
    document.getElementById("grandTotal").value = grandTotal.toFixed(2);
}


function updatePayableAmount() {
    const discount = parseFloat(document.getElementById("finalDiscount").value) || 0;
    const payable = grandTotal - discount;
    document.getElementById("payableAmount").value = payable.toFixed(2);
    //document.getElementById("paid").value = payable.toFixed(2);
    updatePaymentFields(payable);
}

function updatePaymentFields(payable) {
    const modeSelect   = document.getElementById("mode");
    const paidInput    = document.getElementById("paid");
    const bankPaidInput= document.getElementById("bankPaid");
    const balanceInput = document.getElementById("balance");

    // First: remove any old listeners to avoid duplicates
    paidInput.oninput    = null;
    bankPaidInput.oninput= null;
    balanceInput.oninput = null;

    if (modeSelect.value === "1") {
        // --- Cash ---
        paidInput.disabled     = false;
        bankPaidInput.disabled = true;
        balanceInput.disabled  = true;

        paidInput.value    = payable.toFixed(2);
        bankPaidInput.value= "0";
        balanceInput.value = (payable - parseFloat(paidInput.value || 0)).toFixed(2);

        paidInput.oninput = function () {
            const paidVal = parseFloat(paidInput.value) || 0;
            balanceInput.value = (payable - paidVal).toFixed(2);
        };

    } else if (modeSelect.value === "2") {
        // --- Bank ---
        paidInput.disabled     = true;
        bankPaidInput.disabled = false;
        balanceInput.disabled  = true;

        paidInput.value    = "0";
        bankPaidInput.value= payable.toFixed(2);
        balanceInput.value = (payable - parseFloat(bankPaidInput.value || 0)).toFixed(2);

        // Only update balance from bank changes (never touch paid)
        bankPaidInput.oninput = function () {
            const bankVal = parseFloat(bankPaidInput.value) || 0;
            balanceInput.value = (payable - bankVal).toFixed(2);
        };

        balanceInput.oninput = function () {
            const balVal = parseFloat(balanceInput.value) || 0;
            balanceInput.value = balVal.toFixed(2); // keep what user typed
        };

    } else if (modeSelect.value === "3") {
        // --- Mixed ---
        paidInput.disabled     = false;
        bankPaidInput.disabled = false;
        balanceInput.disabled  = false;

        paidInput.value    = payable.toFixed(2);
        bankPaidInput.value= "0";
        balanceInput.value = "0";

        paidInput.oninput = function () {
            const paidVal = parseFloat(paidInput.value) || 0;
            const balVal  = parseFloat(balanceInput.value) || 0;
            bankPaidInput.value = (payable - paidVal - balVal).toFixed(2);
        };

        bankPaidInput.oninput = function () {
            const bankVal = parseFloat(bankPaidInput.value) || 0;
            const balVal  = parseFloat(balanceInput.value) || 0;
            paidInput.value = (payable - bankVal - balVal).toFixed(2);
        };

        balanceInput.oninput = function () {
            const balVal  = parseFloat(balanceInput.value) || 0;
            const bankVal = parseFloat(bankPaidInput.value) || 0;
            paidInput.value = (payable - bankVal - balVal).toFixed(2);
        };
    }
}

document.getElementById("mode").addEventListener("change", function () {
    const payable = parseFloat(document.getElementById("payableAmount").value) || 0;
    updatePaymentFields(payable);
});

function saveBill() {
    

    console.log("aa");  
    // Get customer name
    let customerName = document.getElementById("customerName").value.trim();
    let customerPhn = document.getElementById("customerPhn").value.trim();

    if (customerName === "") customerName = "-";
    if (customerPhn === "") customerPhn = "-";

    // Get totals
    const finalDiscount = parseFloat(document.getElementById("finalDiscount").value) || 0;    
    const payableAmount = parseFloat(document.getElementById("payableAmount").value) || 0;
    const grandTotal = parseFloat(document.getElementById("grandTotal").value) || 0;
    const priceTotal = parseFloat(document.getElementById("priceTotal").value) || 0;
    const discountTotal = parseFloat(document.getElementById("discountTotal").value) || 0;
    
    // Get payment details
    const mode = document.getElementById("mode").value;
    const type = document.getElementById("type") ? document.getElementById("type").value : "0";
    const cashPaid = parseFloat(document.getElementById("paid").value) || 0;
    const bankPaid = parseFloat(document.getElementById("bankPaid").value) || 0;
    
    const totalPaid = cashPaid + bankPaid;
    const balance = parseFloat(document.getElementById("balance").value) || 0;


    if (totalPaid > payableAmount) {
    alert("Paid amount exceeds payable amount!");
    return;
    }

    if (customerName == "-" && balance > 0) {
        alert("Please enter customer name for balance payment.");
        return;
    }
    if(totalPaid + balance != payableAmount){
        alert("Paid and Payable amount mismatch. Please check.");
        return;
    }
    const btn = document.getElementById("saveBillBtn"); // Your button
    btn.disabled = true;
    btn.innerText = "Saving..."; // Optional feedback
    

    if (priceTotal === 0) {
        alert("Empty Bill. Please Prepare Bill And Save.");
        btn.disabled = false;
        btn.innerHTML = '<i class="fa-regular fa-floppy-disk"></i> SAVE BILL';
        return;
    }

    // Collect products
    const rows = document.querySelectorAll("#billBody tr");
    let products = [];

    rows.forEach(row => {
        const cols = row.querySelectorAll("td");
        const id = parseInt(cols[1].dataset.id || 0);
        const qty = parseInt(cols[3].innerText) || 0;
        const price = parseFloat(cols[4].innerText.replace("₹","")) || 0;
        const discount = parseFloat(cols[5].innerText.replace("₹","")) || 0;
        const total = parseFloat(cols[6].innerText.replace("₹","")) || 0;
        const batchId = parseInt(row.dataset.batchId || 0);

        products.push({ id, qty, price, discount, total, batchId });
    });

    console.log("Products JSON:", JSON.stringify(products));

    // Send to server via AJAX
    $.ajax({
        url: "saveBill.jsp",
        type: "POST",
        data: {
            customerName,
            finalDiscount,
            payableAmount,
            grandTotal,
            priceTotal,
            discountTotal,
            customerPhn,
            mode,
            type,
            cashPaid,
            bankPaid,
            totalPaid,
            balance,
            products: JSON.stringify(products)
        },
        success: function(response) {
            var cleanResponse = response.trim();
            document.getElementById("billNoSpan").innerText = "Bill No - " + cleanResponse;


            btn.innerHTML = '<i class="fa-regular fa-floppy-disk"></i> SAVE BILL';
            

        },
        error: function() {
            alert("Error saving bill");
            btn.disabled = false;
            btn.innerHTML = '<i class="fa-regular fa-floppy-disk"></i> SAVE BILL';
        }
    });
}


document.getElementById("productQty").addEventListener("keydown", function(event) {
    if (event.key === "Enter") {
        event.preventDefault();
        addProduct();
    }
});

document.getElementById("productPrice").addEventListener("keydown", function(event) {
    if (event.key === "Enter") {
        event.preventDefault();
        addProduct();
    }
});

document.getElementById("productDiscount").addEventListener("keydown", function(event) {
    if (event.key === "Enter") {
        event.preventDefault();
        addProduct();
    }
});



document.getElementById("productCode").addEventListener("keydown", function (e) {
    if (e.key === "Tab" || e.key === "Enter") {  // Tab OR Enter
        e.preventDefault();

        const code = this.value.trim();
        if (code === "") return;

        fetchProductDetails(code);
    }
});

function fetchProductDetails(code) {
    $.ajax({
        url: "details.jsp",
        type: "GET",
        data: { code: code },
        success: function (response) {
            const data = JSON.parse(response);

            $('#productName').val(data.name).prop('disabled', true);
            $('#productPrice').val(data.mrp);
            $('#productDiscount').val(data.discount);

            $('#productCode').data('id', data.id)[0].dataset.id = data.id;
            $('#productCode').data('batchId', data.batchId)[0].dataset.batchId = data.batchId;

            setTimeout(() => document.getElementById("productQty").focus(), 10);
        },
        error: function () {
            console.error("Error sending data to detail.jsp");
        }
    });
}
$(function () {
    $("#productName").autocomplete({
      source: function (request, response) {
        $.ajax({
          url: "getProducts.jsp", // backend file returning product list
          data: { term: request.term },
          dataType: "json",
          success: function (data) {
            response(data); // expects an array like ["Pen","Pencil","Notebook"]
          }
        });
      },
      minLength: 2,   // start after 2 chars
      select: function (event, ui) {
        $("#productName").val(ui.item.label);
        return false;
      }
    });
  });
document.getElementById("productName").addEventListener("keydown", function (e) {
    if (e.key === "Tab" || e.key === "Enter") {   // when user presses Tab or Enter
        e.preventDefault();

        const name = this.value.trim();
        if (name === "") return;

        fetchProductDetailsByName(name);
    }
});
function fetchProductDetailsByName(name) {
    //alert(name);
    $.ajax({
        url: "productDetails.jsp",
        type: "GET",
        dataType: "json",      // important
        data: { productName: name },
        success: function (data) {   // data is already an object
            //alert(JSON.stringify(data));

            $('#productCode').val(data.code).prop('disabled', true);  
            $('#productPrice').val(data.mrp);
            $('#productDiscount').val(data.discount);

            $('#productCode').data('id', data.id)[0].dataset.id = data.id;
            $('#productCode').data('batchId', data.batchId)[0].dataset.batchId = data.batchId;

            setTimeout(() => document.getElementById("productQty").focus(), 10);
        },
        error: function () {
            console.error("Error getting product details by name");
        }
    });
}

function printBill() {
    // Get the current bill number from the span
    const billNoText = document.getElementById("billNoSpan").innerText; // e.g., "Bill No - 25-10"
    //alert(billNoText);
    // Extract only the number if needed
    const billNo = billNoText.split(" - ")[1] || ""; // "25-10"

    if (billNo === "") {
        alert("No Bill Number available to print!");
        return;
    }

    // Open print.jsp with bill number as a query parameter
    window.open(`print.jsp?billNo=${encodeURIComponent(billNo)}`, 'PrintWindow', 'width=800,height=600');
}
////////////////////////////////////////////////////////////
    const modeSelect = document.getElementById("mode");
    const typeSelect = document.getElementById("type");
    function toggleType() {
        if (modeSelect.value === "1") { 
            // Cash
            typeSelect.disabled = true;
            typeSelect.value = ""; 
        } else if (modeSelect.value === "2") { 
            // Bank
            typeSelect.disabled = false;
            typeSelect.value = "1"; // Auto-select UPI
        }
        else if (modeSelect.value === "3") { 
            // Mixed
            typeSelect.disabled = false;
            typeSelect.value = "1"; // Auto-select UPI
        } else { 
            // Mixed
            typeSelect.disabled = false;
            typeSelect.value = ""; // Let user choose
        }
    }

    // Run on page load
    toggleType();

    // Run on change
    modeSelect.addEventListener("change", toggleType);
/////////////////////////////////////////////

  
