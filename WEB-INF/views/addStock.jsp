<%@ include file="/WEB-INF/views/fragments/taglibs.jspf" %>
<c:set var="pageTitle" value="Add FPS Stock | JanSEVA"/>
<c:set var="pageSubtitle" value="FPS Stock Management Portal"/>
<%@ include file="/WEB-INF/views/fragments/htmlHead.jspf" %>
<%@ include file="/WEB-INF/views/fragments/header.jspf" %>
<%@ include file="/WEB-INF/views/fragments/fpsSidebar.jspf" %>

<div class="card">
    <h2>Add FPS Stock</h2>
    <%@ include file="/WEB-INF/views/fragments/messages.jspf" %>
    <form action="${pageContext.request.contextPath}/fps/stock" method="post">
        <label for="riceQty">Rice Quantity (kg)</label>
        <input type="number" id="riceQty" name="riceQty" step="0.01" min="0" required>

        <label for="wheatQty">Wheat Quantity (kg)</label>
        <input type="number" id="wheatQty" name="wheatQty" step="0.01" min="0" required>

        <label for="sugarQty">Sugar Quantity (kg)</label>
        <input type="number" id="sugarQty" name="sugarQty" step="0.01" min="0" required>

        <label for="keroseneQty">Kerosene Quantity (Liters)</label>
        <input type="number" id="keroseneQty" name="keroseneQty" step="0.01" min="0" required>

        <button type="submit">Save Stock</button>
    </form>

    <div class="card">
        <h3>Stock Guidelines</h3>
        <p>&bull; Update available stock regularly</p>
        <p>&bull; Verify quantities before submission</p>
        <p>&bull; Maintain accurate inventory records</p>
        <p>&bull; Stock is deducted automatically when ration is issued</p>
    </div>
</div>

<%@ include file="/WEB-INF/views/fragments/closeMain.jspf" %>
<%@ include file="/WEB-INF/views/fragments/footer.jspf" %>
