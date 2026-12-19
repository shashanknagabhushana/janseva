<%@ include file="/WEB-INF/views/fragments/taglibs.jspf" %>
<c:set var="pageTitle" value="Current Stock | JanSEVA"/>
<c:set var="pageSubtitle" value="FPS Stock Monitoring Portal"/>
<%@ include file="/WEB-INF/views/fragments/htmlHead.jspf" %>
<%@ include file="/WEB-INF/views/fragments/header.jspf" %>
<%@ include file="/WEB-INF/views/fragments/fpsSidebar.jspf" %>

<div class="card">
    <h2>Current FPS Stock</h2>
    <%@ include file="/WEB-INF/views/fragments/messages.jspf" %>
    <c:choose>
        <c:when test="${not empty stock}">
            <div class="table-wrap">
                <table class="data-table">
                    <tr><th>Rice</th><td><c:out value="${stock.riceQty}"/> KG</td></tr>
                    <tr><th>Wheat</th><td><c:out value="${stock.wheatQty}"/> KG</td></tr>
                    <tr><th>Sugar</th><td><c:out value="${stock.sugarQty}"/> KG</td></tr>
                    <tr><th>Kerosene</th><td><c:out value="${stock.keroseneQty}"/> Ltr</td></tr>
                    <tr><th>Last Updated</th><td><c:out value="${stock.lastUpdated}"/></td></tr>
                </table>
            </div>
            <div class="form-actions">
                <a class="btn" href="${pageContext.request.contextPath}/fps/stock/add">Update Stock</a>
            </div>
            <div class="card">
                <h3>Stock Information</h3>
                <p>Maintain updated stock quantities regularly to support smooth ration distribution.</p>
            </div>
        </c:when>
        <c:otherwise>
            <div class="empty">No Stock Available</div>
            <div class="form-actions">
                <a class="btn" href="${pageContext.request.contextPath}/fps/stock/add">Add Stock</a>
            </div>
        </c:otherwise>
    </c:choose>
</div>

<%@ include file="/WEB-INF/views/fragments/closeMain.jspf" %>
<%@ include file="/WEB-INF/views/fragments/footer.jspf" %>
