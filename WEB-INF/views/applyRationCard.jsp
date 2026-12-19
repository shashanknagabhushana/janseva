<%@ include file="/WEB-INF/views/fragments/taglibs.jspf" %>
<c:set var="pageTitle" value="Apply Ration Card | JanSEVA"/>
<c:set var="pageSubtitle" value="Eligibility Verification and Ration Card Application"/>
<%@ include file="/WEB-INF/views/fragments/htmlHead.jspf" %>
<%@ include file="/WEB-INF/views/fragments/header.jspf" %>
<%@ include file="/WEB-INF/views/fragments/beneficiarySidebar.jspf" %>

<div class="card">
    <h2>Ration Card Application - Eligibility Checklist</h2>
    <%@ include file="/WEB-INF/views/fragments/messages.jspf" %>
    <p>Beneficiaries cannot apply directly. Complete all the required steps below. The administrator must approve both Aadhaar and e-KYC before the application form becomes available.</p>

    <div class="table-wrap">
        <table class="data-table">
            <thead><tr><th>Requirement</th><th>Current Status</th><th>Action</th></tr></thead>
            <tbody>
            <tr>
                <td>Family member details and Aadhaar numbers</td>
                <td><c:choose><c:when test="${familyCount gt 1}"><span class="status-approved">ADDED</span></c:when><c:otherwise><span class="status-pending">INCOMPLETE</span></c:otherwise></c:choose></td>
                <td><a class="btn" href="${pageContext.request.contextPath}/beneficiary/family">Add Family Members</a> <a class="btn" href="${pageContext.request.contextPath}/beneficiary/family/list">View Family</a></td>
            </tr>
            <tr>
                <td>Primary beneficiary Aadhaar document</td>
                <td><strong><c:out value="${empty aadhaarStatus ? 'NOT SUBMITTED' : aadhaarStatus.verificationStatus}"/></strong></td>
                <td><a class="btn" href="${pageContext.request.contextPath}/beneficiary/aadhaar">Upload / View Aadhaar</a></td>
            </tr>
            <tr>
                <td>e-KYC photograph</td>
                <td><strong><c:out value="${empty ekycStatus ? 'NOT SUBMITTED' : ekycStatus.status}"/></strong></td>
                <td><a class="btn" href="${pageContext.request.contextPath}/beneficiary/ekyc">Upload / View e-KYC</a></td>
            </tr>
            </tbody>
        </table>
    </div>

    <c:choose>
        <c:when test="${not empty applicationBlockers}">
            <div class="alert alert-error" style="margin-top:18px">
                <strong>Ration card application is locked.</strong>
                <p>Please complete the following requirements:</p>
                <ul>
                    <c:forEach items="${applicationBlockers}" var="blocker"><li><c:out value="${blocker}"/></li></c:forEach>
                </ul>
            </div>
        </c:when>
        <c:otherwise>
            <div class="alert alert-success" style="margin-top:18px">
                <strong>All prerequisites are approved.</strong> You can now submit your ration card application.
            </div>
            <form action="${pageContext.request.contextPath}/beneficiary/ration-card" method="post">
                <label for="cardType">Card Type</label>
                <select id="cardType" name="cardType" required>
                    <option value="">Select card type</option>
                    <option value="APL">APL</option>
                    <option value="BPL">BPL</option>
                    <option value="AAY">AAY</option>
                </select>
                <label for="familyCount">Family Count (including beneficiary)</label>
                <input type="number" id="familyCount" value="${familyCount}" readonly>
                <label for="annualIncome">Annual Family Income (&#8377;)</label>
                <input type="number" id="annualIncome" name="annualIncome" step="0.01" min="0" required placeholder="Enter annual family income">
                <button type="submit">Submit Ration Card Application</button>
            </form>
        </c:otherwise>
    </c:choose>
</div>

<%@ include file="/WEB-INF/views/fragments/closeMain.jspf" %>
<%@ include file="/WEB-INF/views/fragments/footer.jspf" %>
