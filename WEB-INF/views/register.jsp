<%@ include file="/WEB-INF/views/fragments/taglibs.jspf" %>
<c:set var="pageTitle" value="Register | JanSEVA Ration"/>
<c:set var="pageSubtitle" value="Create a JanSEVA Account"/>
<%@ include file="/WEB-INF/views/fragments/htmlHead.jspf" %>
<%@ include file="/WEB-INF/views/fragments/authNav.jspf" %>

<div class="auth-main">
    <div class="login-box">
        <h2>Create Account</h2>
        <c:if test="${not empty success}">
            <div class="alert alert-success"><c:out value="${success}"/></div>
        </c:if>
        <c:if test="${not empty message}">
            <div class="alert alert-error"><c:out value="${message}"/></div>
        </c:if>
        <form action="${pageContext.request.contextPath}/register" method="post" onsubmit="return validateForm()">
            <label for="name">Full Name</label>
            <input type="text" id="name" name="name" required maxlength="30" placeholder="Enter Full Name">
            <span class="form-hint" id="nameError"></span>

            <label for="email">Email</label>
            <input type="email" id="email" name="email" required placeholder="Enter Email">
            <span class="form-hint" id="emailError"></span>

            <label for="mobile">Mobile</label>
            <input type="text" id="mobile" name="mobile" maxlength="10" required placeholder="10 digit mobile number">
            <span class="form-hint" id="mobileError"></span>

            <label for="password">Password</label>
            <input type="password" id="password" name="password" required placeholder="Upper, lower, number, special (8+)">
            <span class="form-hint" id="passwordError"></span>

            <label for="role">Select Role</label>
            <select id="role" name="role">
                <option value="BENEFICIARY">Beneficiary</option>
                <option value="FPS">FPS Dealer</option>
                <option value="DELIVERY">Delivery Agent</option>
            </select>

            <button type="submit" class="btn-block">Register</button>
        </form>
        <div class="bottom">
            Already Registered?<br><br>
            <a href="${pageContext.request.contextPath}/login">Login Here</a>
        </div>
    </div>
</div>

<script>
function validateForm() {
    document.querySelectorAll(".form-hint").forEach(function (e) { e.innerHTML = ""; });
    var valid = true;
    var name = document.getElementById("name").value.trim();
    var email = document.getElementById("email").value.trim();
    var mobile = document.getElementById("mobile").value.trim();
    var password = document.getElementById("password").value;

    if (!/^[A-Za-z ]{3,30}$/.test(name)) {
        document.getElementById("nameError").innerHTML = "Enter valid name";
        valid = false;
    }
    if (!/^[^\s@]+@[^\s@]+\.[^\s@]+$/.test(email)) {
        document.getElementById("emailError").innerHTML = "Invalid email";
        valid = false;
    }
    if (!/^[6-9][0-9]{9}$/.test(mobile)) {
        document.getElementById("mobileError").innerHTML = "Enter valid 10 digit mobile";
        valid = false;
    }
    if (!/^(?=.*[a-z])(?=.*[A-Z])(?=.*\d)(?=.*[@$!%*?&]).{8,}$/.test(password)) {
        document.getElementById("passwordError").innerHTML =
            "Password must contain Upper, Lower, Number & Special Character";
        valid = false;
    }
    return valid;
}
</script>

<%@ include file="/WEB-INF/views/fragments/footer.jspf" %>
