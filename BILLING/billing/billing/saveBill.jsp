<%@ page import="org.json.*, java.io.*, java.util.*, billing.ProductItem" %>
<jsp:useBean id="bill" class="billing.billingBean" />

<%
    request.setCharacterEncoding("UTF-8");
    Integer uid = (Integer) session.getAttribute("userId");

    String customerName = request.getParameter("customerName");
    String customerPhn = request.getParameter("customerPhn");
    double finalDiscount = Double.parseDouble(request.getParameter("finalDiscount"));
    double payableAmount = Double.parseDouble(request.getParameter("payableAmount"));
    double grandTotal = Double.parseDouble(request.getParameter("grandTotal"));
    double priceTotal = Double.parseDouble(request.getParameter("priceTotal"));
    double discountTotal = Double.parseDouble(request.getParameter("discountTotal"));
    
    double cashPaid = 0.0;
    double bankPaid = 0.0;
    int mode = 0;
    int type = 0;
    double balance = 0.0;

    try {
        String cashStr = request.getParameter("cashPaid");
        String bankStr = request.getParameter("bankPaid");
        String modeStr = request.getParameter("mode");
        String typeStr = request.getParameter("type");
        String balanceStr = request.getParameter("balance");

        if (cashStr != null && !cashStr.trim().isEmpty()) {
            cashPaid = Double.parseDouble(cashStr);
        }
        if (bankStr != null && !bankStr.trim().isEmpty()) {
            bankPaid = Double.parseDouble(bankStr);
        }
        if (modeStr != null && !modeStr.trim().isEmpty()) {
            mode = Integer.parseInt(modeStr);
        }
        if (typeStr != null && !typeStr.trim().isEmpty()) {
            type = Integer.parseInt(typeStr);
        }
        if (balanceStr != null && !balanceStr.trim().isEmpty()) {
            balance = Double.parseDouble(balanceStr);
        }

    } catch (NumberFormatException e) {
        e.printStackTrace(); // log error
    }

    double totalPaid = cashPaid + bankPaid;


    String productsJson = request.getParameter("products");
    JSONArray products = new JSONArray(productsJson);

    
    List<ProductItem> productList = new ArrayList<ProductItem>();

    for (int i = 0; i < products.length(); i++) {
        JSONObject p = products.getJSONObject(i);

        int productId = p.getInt("id");
        int qty = p.getInt("qty");
        double price = p.getDouble("price");
        double discount = p.getDouble("discount");
        double total = p.getDouble("total");
        int batchId = p.getInt("batchId");
        int gst = bill.getProductGST(productId);
        productList.add(new ProductItem(productId, qty, price, discount, total, gst));
    }

    String billDisplay = bill.saveBillItems(productList, customerName, finalDiscount, payableAmount, grandTotal, uid, priceTotal, discountTotal,customerPhn,totalPaid,cashPaid,bankPaid,mode,type,balance);
    int billId = bill.getBillId(billDisplay);
    for (int i = 0; i < products.length(); i++) {
        JSONObject p = products.getJSONObject(i);
        int productId = p.getInt("id");
        int qty = p.getInt("qty");
        int batchId = p.getInt("batchId");
        bill.updateStock(productId, qty, uid, batchId,billId);
    }
    out.print(billDisplay);
%>
