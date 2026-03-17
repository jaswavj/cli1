<%@ page language="java" contentType="text/html; charset=UTF-8" pageEncoding="UTF-8"%>
<%@ page language="java" import= "java.util.*"%>
<jsp:useBean id="user" class="user.userBean" />
<%
    Integer uids = (Integer) session.getAttribute("userId");

%>


<!DOCTYPE html>
<html lang="en">
<head>
    <meta charset="UTF-8">
    <meta name="viewport" content="width=device-width, initial-scale=1.0">
    <title>Menu</title>
</head>
<body>
    
    <!-------------Modal-------------->
<iframe 
    src="billing.jsp" 
    width="100%" 
    height="100%" 
    frameborder="0"
    style="margin:0; padding:0; display:block; height: calc(107vh - 60px);">
</iframe>
    <script>
        // This must be in the parent page!
        function closeMenuFrame() {
            const frame = document.getElementById("menuFrame");
            if (frame) {
                frame.style.display = "none";
            }
            // redirect main page to dashboard.jsp
            window.location.href = "/billing/index.jsp";
        }
    </script>
</body>
</html>