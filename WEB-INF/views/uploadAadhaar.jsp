<%@ include file="/WEB-INF/views/fragments/taglibs.jspf" %>
<c:set var="pageTitle" value="Upload Aadhaar | JanSEVA"/>
<c:set var="pageSubtitle" value="Aadhaar Verification Portal"/>
<%@ include file="/WEB-INF/views/fragments/htmlHead.jspf" %>
<%@ include file="/WEB-INF/views/fragments/header.jspf" %>
<%@ include file="/WEB-INF/views/fragments/beneficiarySidebar.jspf" %>

<div class="container">
    <h2>Upload Aadhaar Card</h2>
    <%@ include file="/WEB-INF/views/fragments/messages.jspf" %>
    <form action="${pageContext.request.contextPath}/beneficiary/aadhaar" method="post"
          enctype="multipart/form-data" onsubmit="return validateForm()">
        <label for="aadhaarNo">Aadhaar Number</label>
        <input type="text" id="aadhaarNo" name="aadhaarNo" maxlength="12"
               inputmode="numeric" pattern="[0-9]{12}" required
               placeholder="Enter 12 digit Aadhaar number">
        <div class="form-hint" id="aadhaarError"></div>

        <label for="aadhaarFile">Upload Aadhaar Card (PDF Only)</label>
        <input type="file" id="aadhaarFile" name="aadhaarFile" accept=".pdf" required>
        <div class="form-hint" id="fileError"></div>

        <button type="submit">Submit</button>
    </form>
    <p class="form-hint">
        The uploaded document is stored privately and is only visible to you and the administrator.
        Maximum file size: 5 MB.
    </p>
</div>

<script>
function validateForm() {
    var aadhaar = document.getElementById("aadhaarNo").value.trim();
    var fileInput = document.getElementById("aadhaarFile");
    document.getElementById("aadhaarError").innerHTML = "";
    document.getElementById("fileError").innerHTML = "";

    if (!/^[0-9]{12}$/.test(aadhaar)) {
        document.getElementById("aadhaarError").innerHTML =
            "Aadhaar number must contain exactly 12 digits";
        return false;
    }
    if (fileInput.files.length > 0) {
        var filename = fileInput.files[0].name.toLowerCase();
        if (!filename.endsWith(".pdf")) {
            document.getElementById("fileError").innerHTML = "Only PDF files are allowed";
            return false;
        }
        if (fileInput.files[0].size > 5 * 1024 * 1024) {
            document.getElementById("fileError").innerHTML = "PDF size must be below 5 MB";
            return false;
        }
    }
    return true;
}

document.getElementById("aadhaarNo").addEventListener("input", function () {
    this.value = this.value.replace(/[^0-9]/g, "");
});
</script>

<%@ include file="/WEB-INF/views/fragments/closeMain.jspf" %>
<%@ include file="/WEB-INF/views/fragments/footer.jspf" %>
