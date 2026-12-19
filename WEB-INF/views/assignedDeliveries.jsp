<%@ include file="/WEB-INF/views/fragments/taglibs.jspf" %>
<c:set var="pageTitle" value="Assigned Deliveries | JanSEVA"/>
<c:set var="pageSubtitle" value="Delivery Assignment Portal"/>
<%@ include file="/WEB-INF/views/fragments/htmlHead.jspf" %>
<%@ include file="/WEB-INF/views/fragments/header.jspf" %>
<%@ include file="/WEB-INF/views/fragments/deliverySidebar.jspf" %>

<div class="card">
    <h2>Assigned Deliveries</h2>
    <%@ include file="/WEB-INF/views/fragments/messages.jspf" %>
    <div class="table-wrap">
        <table class="data-table">
            <thead>
            <tr>
                <th>ID</th>
                <th>Beneficiary</th>
                <th>Ration Card</th>
                <th>Address</th>
                <th>Mobile</th>
                <th>Rice</th>
                <th>Wheat</th>
                <th>Sugar</th>
                <th>Kerosene</th>
                <th>Assigned Date</th>
                <th>Status</th>
                <th>Action</th>
            </tr>
            </thead>
            <tbody>
            <c:forEach var="delivery" items="${deliveryList}">
                <tr>
                    <td><c:out value="${delivery.deliveryId}"/></td>
                    <td><c:out value="${delivery.beneficiaryName}"/></td>
                    <td><c:out value="${delivery.rationCardNo}"/></td>
                    <td><c:out value="${delivery.deliveryAddress}"/></td>
                    <td><c:out value="${delivery.mobile}"/></td>
                    <td><c:out value="${delivery.riceQty}"/> KG</td>
                    <td><c:out value="${delivery.wheatQty}"/> KG</td>
                    <td><c:out value="${delivery.sugarQty}"/> KG</td>
                    <td><c:out value="${delivery.keroseneQty}"/> Ltr</td>
                    <td><c:out value="${delivery.assignedDate}"/></td>
                    <td>
                        <span class="badge badge-${fn:toLowerCase(delivery.status)}">
                            <c:out value="${delivery.status}"/>
                        </span>
                        <c:if test="${delivery.status == 'DELIVERY_ATTEMPTED' && not empty delivery.deliveryAttemptReason}">
                            <div class="form-hint">
                                Reason: <c:out value="${delivery.deliveryAttemptReason}"/>
                            </div>
                        </c:if>
                    </td>
                    <td>
                        <c:choose>
                            <c:when test="${delivery.status == 'ASSIGNED' || delivery.status == 'DELIVERY_ATTEMPTED'}">
                                <form method="post" action="${pageContext.request.contextPath}/delivery/assigned/request-otp" class="delivery-action-form">
                                    <input type="hidden" name="id" value="${delivery.deliveryId}"/>
                                    <button type="submit" class="btn btn-small">Request Delivery OTP</button>
                                </form>
                                <form method="post" action="${pageContext.request.contextPath}/delivery/assigned/attempt" class="delivery-action-form">
                                    <input type="hidden" name="id" value="${delivery.deliveryId}"/>
                                    <input type="text" name="reason" maxlength="500" required
                                           placeholder="Reason if not delivered" class="delivery-otp-input"/>
                                    <button type="submit" class="btn btn-small btn-secondary">Delivery Attempted</button>
                                </form>
                            </c:when>
                            <c:when test="${delivery.status == 'DELIVERY_CONFIRMATION_PENDING'}">
                                <form method="post" action="${pageContext.request.contextPath}/delivery/assigned/verify-otp" class="delivery-action-form">
                                    <input type="hidden" name="id" value="${delivery.deliveryId}"/>
                                    <input type="text" name="otp" maxlength="6" minlength="6"
                                           pattern="[0-9]{6}" inputmode="numeric" required
                                           placeholder="Enter 6-digit OTP" class="delivery-otp-input"/>
                                    <button type="submit" class="btn btn-small">Verify &amp; Complete</button>
                                </form>
                                <form method="post" action="${pageContext.request.contextPath}/delivery/assigned/request-otp" class="delivery-action-form">
                                    <input type="hidden" name="id" value="${delivery.deliveryId}"/>
                                    <button type="submit" class="btn btn-small btn-secondary">Resend OTP</button>
                                </form>
                                <form method="post" action="${pageContext.request.contextPath}/delivery/assigned/attempt" class="delivery-action-form">
                                    <input type="hidden" name="id" value="${delivery.deliveryId}"/>
                                    <input type="text" name="reason" maxlength="500" required
                                           placeholder="Reason if not delivered" class="delivery-otp-input"/>
                                    <button type="submit" class="btn btn-small btn-secondary">Delivery Attempted</button>
                                </form>
                            </c:when>
                            <c:when test="${delivery.status == 'DELIVERED'}">
                                <span class="badge badge-delivered">OTP Verified</span>
                            </c:when>
                            <c:otherwise>
                                <span class="form-hint">No action available</span>
                            </c:otherwise>
                        </c:choose>
                    </td>
                </tr>
            </c:forEach>
            <c:if test="${empty deliveryList}">
                <tr><td colspan="12" class="empty">No Assigned Deliveries</td></tr>
            </c:if>
            </tbody>
        </table>
    </div>
</div>

<%@ include file="/WEB-INF/views/fragments/closeMain.jspf" %>
<%@ include file="/WEB-INF/views/fragments/footer.jspf" %>
