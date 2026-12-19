<%@ include file="/WEB-INF/views/fragments/taglibs.jspf" %>
<c:set var="pageTitle" value="Beneficiary Verification | JanSEVA"/>
<c:set var="pageSubtitle" value="Beneficiary Verification Portal"/>
<%@ include file="/WEB-INF/views/fragments/htmlHead.jspf" %>
<%@ include file="/WEB-INF/views/fragments/header.jspf" %>
<%@ include file="/WEB-INF/views/fragments/fpsSidebar.jspf" %>

<div class="card">
    <h2>Beneficiary Verification</h2>
    <%@ include file="/WEB-INF/views/fragments/messages.jspf" %>
    <c:choose>
        <c:when test="${not empty beneficiary}">
            <div class="table-wrap">
                <table class="data-table">
                    <tr><th>Name</th><td><c:out value="${beneficiary.beneficiaryName}"/></td></tr>
                    <tr><th>Ration Card</th><td><c:out value="${beneficiary.rationCardNo}"/></td></tr>
                    <tr><th>Card Type</th><td><c:out value="${beneficiary.cardType}"/></td></tr>
                    <tr><th>Family Members</th><td><c:out value="${beneficiary.familyCount}"/></td></tr>
                    <tr>
                        <th>Aadhaar</th>
                        <td><span class="badge badge-${fn:toLowerCase(beneficiary.aadhaarStatus)}"><c:out value="${beneficiary.aadhaarStatus}"/></span></td>
                    </tr>
                    <tr>
                        <th>e-KYC</th>
                        <td><span class="badge badge-${fn:toLowerCase(beneficiary.ekycStatus)}"><c:out value="${beneficiary.ekycStatus}"/></span></td>
                    </tr>
                    <tr>
                        <th>Face Verification</th>
                        <td><span class="badge badge-${fn:toLowerCase(beneficiary.faceStatus)}"><c:out value="${beneficiary.faceStatus}"/></span></td>
                    </tr>
                    <tr>
                        <th>Ration Status</th>
                        <td><span class="badge badge-${fn:toLowerCase(beneficiary.rationStatus)}"><c:out value="${beneficiary.rationStatus}"/></span></td>
                    </tr>
                    <tr><th>Rice</th><td><c:out value="${beneficiary.riceQty}"/> KG</td></tr>
                    <tr><th>Wheat</th><td><c:out value="${beneficiary.wheatQty}"/> KG</td></tr>
                    <tr><th>Sugar</th><td><c:out value="${beneficiary.sugarQty}"/> KG</td></tr>
                    <tr><th>Kerosene</th><td><c:out value="${beneficiary.keroseneQty}"/> Ltr</td></tr>
                    <tr><th>Collection Month</th><td><c:out value="${beneficiary.collectionMonth}"/></td></tr>
                </table>
            </div>

            <c:choose>
                <c:when test="${beneficiary.alreadyCollected}">
                    <div class="alert alert-error">
                        Monthly ration has already been collected for this beneficiary in
                        <c:out value="${beneficiary.collectionMonth}"/>.
                    </div>
                </c:when>
                <c:when test="${beneficiary.eligible}">
                    <form action="${pageContext.request.contextPath}/fps/issue" method="get">
                        <input type="hidden" name="beneficiaryId" value="${beneficiary.beneficiaryId}">
                        <label for="deliveryMode">Delivery Mode</label>
                        <select id="deliveryMode" name="deliveryMode">
                            <option value="FPS">Collect At FPS</option>
                            <option value="HOME">Home Delivery</option>
                        </select>
                        <button type="submit"
                                onclick="return confirm('Issue this month\'s ration to the beneficiary?');">
                            Issue Ration
                        </button>
                    </form>
                </c:when>
                <c:otherwise>
                    <div class="alert alert-error">
                        Verification Pending / Not Eligible:
                        <c:out value="${empty beneficiary.denialReason ? 'Complete all verifications before issuing ration.' : beneficiary.denialReason}"/>
                    </div>
                </c:otherwise>
            </c:choose>
        </c:when>
        <c:otherwise>
            <div class="empty">No beneficiary selected. Open a slot booking to verify a beneficiary.</div>
        </c:otherwise>
    </c:choose>
</div>

<%@ include file="/WEB-INF/views/fragments/closeMain.jspf" %>
<%@ include file="/WEB-INF/views/fragments/footer.jspf" %>
