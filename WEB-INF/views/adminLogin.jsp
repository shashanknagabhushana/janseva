<%@ include file="/WEB-INF/views/fragments/taglibs.jspf" %>
<c:set var="pageTitle" value="Administrator Login | JanSEVA Ration"/>
<c:set var="pageSubtitle" value="System Administrator Login"/>
<%@ include file="/WEB-INF/views/fragments/htmlHead.jspf" %>
<%@ include file="/WEB-INF/views/fragments/authNav.jspf" %>

<div class="auth-main">
    <div class="login-box">
        <h2>Administrator Login</h2>
        <c:if test="${not empty msg}">
            <div class="alert alert-error"><c:out value="${msg}"/></div>
        </c:if>
        <form action="${pageContext.request.contextPath}/admin/login" method="post">
            <label for="email">Email</label>
            <input type="email" id="email" name="email" placeholder="Enter Admin Email" required>
            <label for="password">Password</label>
            <input type="password" id="password" name="password" placeholder="Enter Admin Password" required>
            <button type="submit" class="btn-block">Login</button>
        </form>
        <div class="bottom">
            <a href="${pageContext.request.contextPath}/">Back to Home</a>
        </div>
    </div>
</div>

<%@ include file="/WEB-INF/views/fragments/footer.jspf" %>
