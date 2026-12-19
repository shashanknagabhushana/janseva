<%@ include file="/WEB-INF/views/fragments/taglibs.jspf" %>
<c:set var="pageTitle" value="Submit Rating | JanSEVA"/>
<c:set var="pageSubtitle" value="Beneficiary Feedback &amp; Rating"/>
<%@ include file="/WEB-INF/views/fragments/htmlHead.jspf" %>
<%@ include file="/WEB-INF/views/fragments/header.jspf" %>
<%@ include file="/WEB-INF/views/fragments/beneficiarySidebar.jspf" %>

<div class="card">
    <h2>Rate Service</h2>

    <c:if test="${msg == 'success'}">
        <div class="alert alert-success">Rating Submitted Successfully</div>
    </c:if>
    <c:if test="${msg == 'already'}">
        <div class="alert alert-error">You Have Already Submitted Rating</div>
    </c:if>
    <c:if test="${msg == 'failed'}">
        <div class="alert alert-error">Rating Submission Failed</div>
    </c:if>
    <%@ include file="/WEB-INF/views/fragments/messages.jspf" %>

    <form action="${pageContext.request.contextPath}/beneficiary/ratings" method="post"
          onsubmit="return validateForm()">
        <label for="targetType">Service Type</label>
        <select id="targetType" name="targetType" onchange="loadUsers()" required>
            <option value="FPS">FPS Dealer</option>
            <option value="DELIVERY">Delivery Person</option>
        </select>

        <label for="targetId">Select User</label>
        <select id="targetId" name="targetId" required>
            <option value="">Select User</option>
            <c:forEach var="fps" items="${fpsOptions}">
                <option value="${fps.userId}" data-role="FPS">
                    <c:out value="${fps.userId}"/> - <c:out value="${fps.fullName}"/>
                </option>
            </c:forEach>
            <c:forEach var="agent" items="${deliveryOptions}">
                <option value="${agent.userId}" data-role="DELIVERY">
                    <c:out value="${agent.userId}"/> - <c:out value="${agent.fullName}"/>
                </option>
            </c:forEach>
        </select>

        <label for="rating">Rating</label>
        <select id="rating" name="rating" required>
            <option value="1">&#11088; 1</option>
            <option value="2">&#11088;&#11088; 2</option>
            <option value="3">&#11088;&#11088;&#11088; 3</option>
            <option value="4">&#11088;&#11088;&#11088;&#11088; 4</option>
            <option value="5" selected>&#11088;&#11088;&#11088;&#11088;&#11088; 5</option>
        </select>

        <label for="feedback">Feedback</label>
        <textarea id="feedback" name="feedback" maxlength="250"
                  placeholder="Write your feedback"></textarea>

        <button type="submit">Submit Rating</button>
    </form>

    <div class="card">
        <h3>Rating Guide</h3>
        <p>&#11088; 1&ndash;2 &rarr; Needs Improvement</p>
        <p>&#11088;&#11088;&#11088; &rarr; Average Service</p>
        <p>&#11088;&#11088;&#11088;&#11088;&ndash;&#11088;&#11088;&#11088;&#11088;&#11088; &rarr; Excellent Service</p>
    </div>
</div>

<script>
var targetOptions = [];
document.querySelectorAll("#targetId option[data-role]").forEach(function (option) {
    targetOptions.push({
        value: option.value,
        role: option.getAttribute("data-role"),
        label: option.textContent.trim()
    });
});

function loadUsers() {
    var role = document.getElementById("targetType").value;
    var target = document.getElementById("targetId");
    target.innerHTML = "";
    var placeholder = document.createElement("option");
    placeholder.value = "";
    placeholder.textContent = role === "FPS" ? "Select FPS Dealer" : "Select Delivery Person";
    target.appendChild(placeholder);
    targetOptions.forEach(function (item) {
        if (item.role === role) {
            var option = document.createElement("option");
            option.value = item.value;
            option.textContent = item.label;
            target.appendChild(option);
        }
    });
}

function validateForm() {
    var feedback = document.getElementById("feedback").value.trim();
    if (feedback.length > 0 && feedback.length < 5) {
        alert("Feedback must contain minimum 5 characters");
        return false;
    }
    return true;
}

window.onload = loadUsers;
</script>

<%@ include file="/WEB-INF/views/fragments/closeMain.jspf" %>
<%@ include file="/WEB-INF/views/fragments/footer.jspf" %>
