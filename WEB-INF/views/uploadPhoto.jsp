<%@ include file="/WEB-INF/views/fragments/taglibs.jspf" %>
<c:set var="pageTitle" value="e-KYC Verification | JanSEVA"/>
<c:set var="pageSubtitle" value="e-KYC Verification Portal"/>
<%@ include file="/WEB-INF/views/fragments/htmlHead.jspf" %>
<%@ include file="/WEB-INF/views/fragments/header.jspf" %>
<%@ include file="/WEB-INF/views/fragments/beneficiarySidebar.jspf" %>

<div class="card">
    <h2>Upload Beneficiary Photo</h2>
    <p>Upload your latest photograph for e-KYC verification.</p>
    <%@ include file="/WEB-INF/views/fragments/messages.jspf" %>
    <form action="${pageContext.request.contextPath}/beneficiary/ekyc" method="post"
          enctype="multipart/form-data" onsubmit="return validatePhoto()">
        <label for="photo">Select Photo (JPEG or PNG)</label>
        <input type="file" id="photo" name="photo" accept=".jpg,.jpeg,.png" required>
        <div class="form-hint" id="photoError"></div>
        <button type="submit">Upload Photo</button>
    </form>
    <p class="form-hint">
        The photograph is stored privately and is reviewed manually by the administrator.
        Maximum file size: 5 MB.
    </p>
</div>

<script>
function validatePhoto() {
    var input = document.getElementById("photo");
    var error = document.getElementById("photoError");
    error.innerHTML = "";
    if (!input.files.length) {
        return true;
    }
    var name = input.files[0].name.toLowerCase();
    if (!/\.(jpg|jpeg|png)$/.test(name)) {
        error.innerHTML = "Only JPEG or PNG images are allowed";
        return false;
    }
    if (input.files[0].size > 5 * 1024 * 1024) {
        error.innerHTML = "Image size must be below 5 MB";
        return false;
    }
    return true;
}
</script>

<%@ include file="/WEB-INF/views/fragments/closeMain.jspf" %>
<%@ include file="/WEB-INF/views/fragments/footer.jspf" %>
