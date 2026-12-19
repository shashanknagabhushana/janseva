<%@ include file="/WEB-INF/views/fragments/taglibs.jspf" %>
<c:set var="pageTitle" value="Family Members | JanSEVA"/>
<c:set var="pageSubtitle" value="Beneficiary Family Members"/>
<%@ include file="/WEB-INF/views/fragments/htmlHead.jspf" %>
<%@ include file="/WEB-INF/views/fragments/header.jspf" %>
<%@ include file="/WEB-INF/views/fragments/beneficiarySidebar.jspf" %>

<div class="card">
    <h2>Family Members</h2>
    <%@ include file="/WEB-INF/views/fragments/messages.jspf" %>
    <p>Total family count (including the primary beneficiary): <strong><c:out value="${familyCount}"/></strong></p>
    <div class="form-actions">
        <a class="btn" href="${pageContext.request.contextPath}/beneficiary/family">Add Family Member</a>
    </div>

    <div class="table-wrap">
        <table class="data-table">
            <thead>
            <tr>
                <th>Name</th>
                <th>Age</th>
                <th>Relation</th>
                <th>Aadhaar</th>
                <th>Action</th>
            </tr>
            </thead>
            <tbody>
            <c:forEach var="member" items="${members}">
                <tr>
                    <td><c:out value="${member.memberName}"/></td>
                    <td><c:out value="${member.age}"/></td>
                    <td><c:out value="${member.relation}"/></td>
                    <td><c:out value="${member.aadhaarNo}"/></td>
                    <td>
                        <a class="btn btn-small btn-danger"
                           href="${pageContext.request.contextPath}/beneficiary/family/delete?id=${member.memberId}"
                           onclick="return confirm('Remove this family member?');">Delete</a>
                    </td>
                </tr>
            </c:forEach>
            <c:if test="${empty members}">
                <tr><td colspan="5" class="empty">No family members added yet.</td></tr>
            </c:if>
            </tbody>
        </table>
    </div>
</div>

<%@ include file="/WEB-INF/views/fragments/closeMain.jspf" %>
<%@ include file="/WEB-INF/views/fragments/footer.jspf" %>
