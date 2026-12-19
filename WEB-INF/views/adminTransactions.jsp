<%@ include file="/WEB-INF/views/fragments/taglibs.jspf" %>
<c:set var="pageTitle" value="Ration Transactions | JanSEVA"/>
<c:set var="pageSubtitle" value="Monthly Ration Distribution Ledger"/>
<%@ include file="/WEB-INF/views/fragments/htmlHead.jspf" %>
<%@ include file="/WEB-INF/views/fragments/header.jspf" %>
<%@ include file="/WEB-INF/views/fragments/adminSidebar.jspf" %>

<div class="card">
    <h2>Ration Transactions</h2>
    <%@ include file="/WEB-INF/views/fragments/messages.jspf" %>
    <div class="table-wrap">
        <table class="data-table">
            <thead>
            <tr>
                <th>Transaction ID</th>
                <th>Ration Card</th>
                <th>Collection Month</th>
                <th>Issued Date</th>
                <th>Rice (kg)</th>
                <th>Wheat (kg)</th>
                <th>Sugar (kg)</th>
                <th>Kerosene (L)</th>
            </tr>
            </thead>
            <tbody>
            <c:forEach var="tx" items="${transactions}">
                <tr>
                    <td><c:out value="${tx.transactionId}"/></td>
                    <td><c:out value="${tx.rationCardNo}"/></td>
                    <td><c:out value="${tx.collectionMonth}"/></td>
                    <td><c:out value="${tx.issuedDate}"/></td>
                    <td><c:out value="${tx.riceQty}"/></td>
                    <td><c:out value="${tx.wheatQty}"/></td>
                    <td><c:out value="${tx.sugarQty}"/></td>
                    <td><c:out value="${tx.keroseneQty}"/></td>
                </tr>
            </c:forEach>
            <c:if test="${empty transactions}">
                <tr><td colspan="8" class="empty">No ration transactions recorded yet.</td></tr>
            </c:if>
            </tbody>
        </table>
    </div>
</div>

<%@ include file="/WEB-INF/views/fragments/closeMain.jspf" %>
<%@ include file="/WEB-INF/views/fragments/footer.jspf" %>
