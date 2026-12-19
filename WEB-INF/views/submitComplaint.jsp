<%@ include file="/WEB-INF/views/fragments/taglibs.jspf" %>
<c:set var="pageTitle" value="Raise Complaint | JanSEVA"/>
<c:set var="pageSubtitle" value="Beneficiary Grievance Management"/>
<%@ include file="/WEB-INF/views/fragments/htmlHead.jspf" %>
<%@ include file="/WEB-INF/views/fragments/header.jspf" %>
<%@ include file="/WEB-INF/views/fragments/beneficiarySidebar.jspf" %>

<div class="card">
    <h2>Raise Complaint</h2>
    <%@ include file="/WEB-INF/views/fragments/messages.jspf" %>
    <form action="${pageContext.request.contextPath}/beneficiary/complaints" method="post">
        <label for="subject">Subject</label>
        <input type="text" id="subject" name="subject" maxlength="200" required
               placeholder="Enter complaint subject">

        <label for="description">Description</label>
        <textarea id="description" name="description" maxlength="1000" required
                  placeholder="Describe your issue in detail"></textarea>

        <button type="submit">Submit Complaint</button>
    </form>

    <div class="card">
        <h3>Complaint Guidelines</h3>
        <p>&bull; Provide complete issue details</p>
        <p>&bull; Include ration and slot related information</p>
        <p>&bull; Track complaint status from Manage Grievances</p>
        <p>&bull; False complaints may be rejected</p>
    </div>
</div>

<%@ include file="/WEB-INF/views/fragments/closeMain.jspf" %>
<%@ include file="/WEB-INF/views/fragments/footer.jspf" %>
