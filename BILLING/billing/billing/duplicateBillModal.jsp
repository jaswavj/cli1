<%@ page language="java" contentType="text/html; charset=UTF-8" pageEncoding="UTF-8"%>
<%@ page import="java.util.*, javax.servlet.http.*" %>
<jsp:useBean id="bill" class="billing.billingBean" />
<%
Vector billList = bill.getBillsForPrint();
%>

<div
  class="modal fade"
  id="duplicateBillModal"
  tabindex="-1"
  aria-labelledby="duplicateBillModalLabel"
  aria-hidden="true"
>
  <div class="modal-dialog modal-lg">
    <div class="modal-content">
      <div class="modal-header">
        <h5 class="modal-title" id="duplicateBillModalLabel">
          Duplicate Bill
        </h5>
        <button class="btn btn-primary btn-sm" onclick="printSelectedBill()" >
                  <i class="fa fa-print"></i> Print
        </button>
        <button
          type="button"
          class="btn-close"
          data-bs-dismiss="modal"
          aria-label="Close"
        ></button>
      </div>
        
      <div class="modal-body">
        <!-- Table inside modal -->
        <table class="table table-bordered table-sm align-middle">
          <thead class="table-light">
            <tr>
              <th>Bill No</th>
              <th>Name</th>
              <th>Total</th>
              <th>Paid</th>
              <th>Date</th>
              <th>Time</th>
              <!--th>Action</th-->
            </tr>
          </thead>
          <tbody>
            <%
            for (int i = 0; i < billList.size(); i++) {
                Vector row = (Vector) billList.get(i);
                
                
                String billId  = row.get(0).toString();
                String billNo  = row.get(1).toString();
                String total   = row.get(2).toString();
                String paid   = row.get(3).toString();
                String date   = row.get(4).toString();
                String time   = row.get(5).toString();
                String name   = row.get(6).toString();
            %>
                <tr>
              <td>
                <input
                type="radio"
                name="billSelect"
                value="<%=billNo%>"
                class="form-check-input"
                /><%=billNo%>
              </td>
              <td><%=name%></td>
              <td><%=total%></td>
              <td><%=paid%></td>
              <td><%=date%></td>
              <td><%=time%></td>
              <!--td>
                <button class="btn btn-primary btn-sm" onclick="printSelectedBill()">
                  <i class="fa fa-print"></i> Print
                </button>
              </td-->
            </tr>
            <%
            }
            %>
            
            <!-- More rows can be appended dynamically -->
          </tbody>
        </table>
      </div>

      <div class="modal-footer">
        <button class="btn btn-primary btn-sm" onclick="printSelectedBill()">
                  <i class="fa fa-print"></i> Print
        </button>
        <button
          type="button"
          class="btn btn-secondary"
          data-bs-dismiss="modal"
        >
          Close
        </button>
      </div>
    </div>
  </div>
</div>
<script>
  function printSelectedBill() {
  const selected = document.querySelector('input[name="billSelect"]:checked');
  if (!selected) {
    alert('Please select a bill first.');
    return;
  }
  const billNo = selected.value;

  // Open in a new popup window
  window.open(
    'print.jsp?billNo=' + encodeURIComponent(billNo),
    '_blank',
    'width=800,height=600'
  );
}

</script>

