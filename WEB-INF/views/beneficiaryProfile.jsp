<%@ include file="/WEB-INF/views/fragments/taglibs.jspf" %>
<c:set var="pageTitle" value="My Profile | JanSEVA"/>
<c:set var="pageSubtitle" value="Beneficiary Profile"/>
<%@ include file="/WEB-INF/views/fragments/htmlHead.jspf" %>
<%@ include file="/WEB-INF/views/fragments/header.jspf" %>
<%@ include file="/WEB-INF/views/fragments/beneficiarySidebar.jspf" %>

<div class="container">
    <h2>My Profile</h2>
    <%@ include file="/WEB-INF/views/fragments/messages.jspf" %>

    <div class="form-row">
        <div>
            <label>Full Name</label>
            <input type="text" value="<c:out value='${profile.fullName}'/>" readonly>
        </div>
        <div>
            <label>Email</label>
            <input type="email" value="<c:out value='${profile.email}'/>" readonly>
        </div>
        <div>
            <label>Mobile</label>
            <input type="text" value="<c:out value='${profile.mobile}'/>" readonly>
        </div>
    </div>

    <form action="${pageContext.request.contextPath}/beneficiary/profile" method="post">
        <label for="gender">Gender</label>
        <select id="gender" name="gender">
            <option value="">Select Gender</option>
            <option value="Male" ${profile.gender == 'Male' ? 'selected' : ''}>Male</option>
            <option value="Female" ${profile.gender == 'Female' ? 'selected' : ''}>Female</option>
            <option value="Other" ${profile.gender == 'Other' ? 'selected' : ''}>Other</option>
        </select>

        <label for="dob">Date of Birth</label>
        <input type="date" id="dob" name="dob" value="<c:out value='${profile.dob}'/>">

        <label for="address">Address</label>
        <textarea id="address" name="address" maxlength="500"><c:out value="${profile.address}"/></textarea>

        <label for="district">District</label>
        <input type="text" id="district" name="district" maxlength="50" value="<c:out value='${profile.district}'/>">

        <label for="pincode">Pincode</label>
        <input type="text" id="pincode" name="pincode" maxlength="10" value="<c:out value='${profile.pincode}'/>">

        <button type="submit">Update Profile</button>
    </form>
</div>

<%@ include file="/WEB-INF/views/fragments/closeMain.jspf" %>
<%@ include file="/WEB-INF/views/fragments/footer.jspf" %>
