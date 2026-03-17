<div class="sidebar">
    <!-- <a href="/billing/dashboard.jsp">Dashboard</a> -->
    <a href="#productsSubmenu" data-bs-toggle="collapse" class="main-menu">Products <i class="fa fa-caret-down"></i></a>
        <div class="collapse" id="productsSubmenu">
            <a href="/billing/product/master/category/category.jsp" class="sub-menu">&nbsp;&nbsp;&nbsp;Categories</a>
            <a href="/billing/product/master/brands/brands.jsp" class="sub-menu">&nbsp;&nbsp;&nbsp;Brands</a>
            <a href="/billing/product/master/product/product.jsp" class="sub-menu">&nbsp;&nbsp;&nbsp;Add Product</a>
            <!--a href="/billing/product/master/batch/batch.jsp" class="sub-menu"> Add Batch</a-->
            <a href="/billing/product/master/stock/stock.jsp" class="sub-menu">&nbsp;&nbsp;&nbsp;Stock Management</a>
        </div>
        <a href="#purchaseSubmenu" data-bs-toggle="collapse" class="main-menu">Purchase <i class="fa fa-caret-down"></i></a>
        <div class="collapse" id="purchaseSubmenu">
            <a href="/billing/product/master/supplier/page.jsp" class="sub-menu">&nbsp;&nbsp;&nbsp;Supplier</a>
            <a href="/billing/product/purchase/page.jsp" class="sub-menu">&nbsp;&nbsp;&nbsp;Purchase</a>
        </div>   
    <!-- <% if (permissions.contains(1)) { %><a href="/billing/billing/billing.jsp">Billing</a><%}%>
    <% if (permissions.contains(3)) { %><a href="/billing/reports/menu/reportMenu.jsp">Reports</a><%}%>-->
</div>