<%@ include file="/WEB-INF/views/fragments/taglibs.jspf" %>
<c:set var="pageTitle" value="Add Family Member | JanSEVA"/>
<c:set var="pageSubtitle" value="Beneficiary Family Management"/>
<%@ include file="/WEB-INF/views/fragments/htmlHead.jspf" %>
<%@ include file="/WEB-INF/views/fragments/header.jspf" %>
<%@ include file="/WEB-INF/views/fragments/beneficiarySidebar.jspf" %>

<div class="container">
    <h2>Add Family Member</h2>
    <%@ include file="/WEB-INF/views/fragments/messages.jspf" %>
    <form action="${pageContext.request.contextPath}/beneficiary/family" method="post" onsubmit="return validateForm()">
        <label for="memberName">Member Name</label>
        <input type="text" name="memberName" id="memberName" required maxlength="50" placeholder="Enter Member Name">

        <label for="age">Age</label>
        <input type="number" name="age" id="age" required min="1" max="120" placeholder="Enter Age">

        <label for="relation">Relation</label>
        <input type="text" name="relation" id="relation" required maxlength="30" placeholder="Father / Mother / Wife / Son">

        <label for="aadhaarNo">Aadhaar Number</label>
        <input type="text" name="aadhaarNo" id="aadhaarNo" maxlength="12" inputmode="numeric" pattern="[0-9]{12}" required placeholder="Enter 12 Digit Aadhaar">

        <p class="form-hint">A valid 12-digit Aadhaar number is mandatory for every family member. Ration card application remains locked until family details, beneficiary Aadhaar and e-KYC are approved.</p>
        <button type="submit">Save Member</button>
    </form>
</div>

<script>
function validateForm() {
    var memberName = document.getElementById("memberName").value.trim();
    var age = document.getElementById("age").value.trim();
    var relation = document.getElementById("relation").value.trim();
    var aadhaar = document.getElementById("aadhaarNo").value.trim();

    if (!/^[A-Za-z ]+$/.test(memberName)) {
        alert("Member Name should contain alphabets only");
        return false;
    }
    if (age < 1 || age > 120) {
        alert("Age must be between 1 and 120");
        return false;
    }
    if (!/^[A-Za-z ]+$/.test(relation)) {
        alert("Relation should contain alphabets only");
        return false;
    }
    if (!/^[0-9]{12}$/.test(aadhaar)) {
        alert("Aadhaar Number must contain exactly 12 digits");
        return false;
    }
    return true;
}
document.getElementById("memberName").addEventListener("input", function () {
    this.value = this.value.replace(/[^A-Za-z ]/g, "");
});
document.getElementById("relation").addEventListener("input", function () {
    this.value = this.value.replace(/[^A-Za-z ]/g, "");
});
document.getElementById("aadhaarNo").addEventListener("input", function () {
    this.value = this.value.replace(/[^0-9]/g, "");
});
</script>

<%@ include file="/WEB-INF/views/fragments/closeMain.jspf" %>
<%@ include file="/WEB-INF/views/fragments/footer.jspf" %>
