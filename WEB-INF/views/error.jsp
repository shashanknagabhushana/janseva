<%@ include file="/WEB-INF/views/fragments/taglibs.jspf" %>
<c:set var="pageTitle" value="Error | JanSEVA Ration"/>
<c:set var="pageSubtitle" value="Request could not be completed"/>
<%@ include file="/WEB-INF/views/fragments/htmlHead.jspf" %>
<body class="auth-page">
<div class="overlay">
    <header class="site-header">
        <h1>JanSEVA Ration: A Secure and Scalable Web Platform for Public Distribution System</h1>
        <p>Request could not be completed</p>
    </header>
    <div class="auth-main">
        <div class="login-box success-page">
            <h2><c:out value="${empty error ? 'Something went wrong' : error}"/></h2>
            <p><c:out value="${empty message ? 'Please try again or return to the home page.' : message}"/></p>
            <c:if test="${not empty status}">
                <p class="form-hint">Status: <c:out value="${status}"/> &mdash; <c:out value="${path}"/></p>
            </c:if>
            <a class="btn btn-block" href="${pageContext.request.contextPath}/">Back to Home</a>
        </div>
    </div>
    <footer class="site-footer">
        <h3>JanSEVA Ration</h3>
        <p>Developed Using Java &bull; JSP &bull; Servlets &bull; JDBC &bull; MySQL</p>
        <p>&copy; 2026 Major Project</p>
    </footer>
</div>
</body>
</html>
