
<%@ page language="java" contentType="text/html; charset=UTF-8" pageEncoding="UTF-8"%>
<%@ page language="java" import="java.util.*,java.sql.*,java.text.*"%>
<jsp:useBean id="prod" class="product.productBean" />

<%
   String fullName = request.getParameter("fullName");
    String userName = request.getParameter("userName");
    String password = request.getParameter("password");
    String[] modules = request.getParameterValues("modules");
 
    int check=prod.checkTheUserNameExist(userName);
    if (check > 0) {
    out.println("<script type='text/javascript'>");
    out.println("alert('Username already exists!');");
    out.println("window.location.href='page.jsp';");
    out.println("</script>");
    return;
}
    else{
        boolean success = prod.addUser(fullName, userName, password, modules);
        response.sendRedirect("page.jsp");
    }
    

    
%>
