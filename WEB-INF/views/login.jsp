<%@ include file="/WEB-INF/views/fragments/taglibs.jspf" %>
<c:set var="pageTitle" value="Beneficiary Login | JanSEVA Ration"/>
<c:set var="pageSubtitle" value="Citizen-Centric Smart Ration Distribution"/>
<%@ include file="/WEB-INF/views/fragments/htmlHead.jspf" %>
<%@ include file="/WEB-INF/views/fragments/authNav.jspf" %>

<div class="auth-main">
    <div class="login-box">
        <h2>Beneficiary Login</h2>
        <c:if test="${not empty msg}">
            <div class="alert alert-error"><c:out value="${msg}"/></div>
        </c:if>
        <form action="${pageContext.request.contextPath}/login" method="post">
            <input type="hidden" name="role" value="BENEFICIARY">
            <label for="email">Email</label>
            <input type="email" id="email" name="email" placeholder="Enter Email" required>
            <label for="password">Password</label>
            <input type="password" id="password" name="password" placeholder="Enter Password" required>
            <button type="submit" class="btn-block">Login</button>
        </form>
        <div class="bottom">
            Don't have an account?<br><br>
            <a href="${pageContext.request.contextPath}/register">Register Here</a>
        </div>
    </div>
</div>

<%@ include file="/WEB-INF/views/fragments/footer.jspf" %>
