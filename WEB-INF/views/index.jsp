<%@ include file="/WEB-INF/views/fragments/taglibs.jspf" %>
<c:set var="ctx" value="${pageContext.request.contextPath}"/>
<!DOCTYPE html>
<html lang="en">
<head>
    <meta charset="UTF-8">
    <meta name="viewport" content="width=device-width, initial-scale=1.0">
    <title>JanSEVA Smart Public Distribution System</title>
    <link rel="stylesheet" href="https://cdnjs.cloudflare.com/ajax/libs/font-awesome/6.5.0/css/all.min.css">
    <link rel="stylesheet" href="${ctx}/resources/css/janseva.css">
</head>
<body>
<div class="video-bg">
    <video autoplay muted loop>
        <source src="${ctx}/resources/videos/janseva_video.mp4" type="video/mp4">
    </video>
</div>
<div class="dark-overlay"></div>

<nav class="landing-nav">
    <div class="logo">JanSEVA</div>
    <ul>
        <li><a href="#home">Home</a></li>
        <li><a href="#about">About</a></li>
        <li><a href="#modules">Modules</a></li>
        <li><a href="#footer">Contact</a></li>
    </ul>
</nav>

<section id="home" class="hero">
    <div class="hero-content">
        <h1>JanSEVA Ration:<br>A Secure and Scalable Web Platform for Public Distribution System</h1>
        <p>Digital Transformation of Public Distribution Services with Transparency, Security and Efficient Citizen Delivery.</p>
    </div>
</section>

<section id="about">
    <div class="section-box">
        <h2>About Project</h2>
        <p class="about-text">
            JanSEVA Smart Public Distribution System is an intelligent web platform developed to modernize
            ration distribution through digital technologies.
            The system provides secure Beneficiary Registration, Aadhaar Authentication, e-KYC Verification,
            Slot Booking, Home Delivery Tracking, Complaint Management, Rating System and Email Notifications.
            This platform enables better governance, transparency and efficient service delivery among
            Beneficiaries, FPS Dealers, Delivery Agents and Administrators.
        </p>
    </div>
</section>

<section id="modules">
    <div class="section-box">
        <h2>System Modules</h2>
        <div class="cards">
            <div class="module-card">
                <i class="fa-solid fa-users"></i>
                <h3>Beneficiary</h3>
                <p>Register, verify identity, book ration slots, track delivery and submit feedback.</p>
                <a href="${ctx}/register" class="btn">Register</a>
                <a href="${ctx}/login" class="btn">Login</a>
            </div>
            <div class="module-card">
                <i class="fa-solid fa-shop"></i>
                <h3>FPS Dealer</h3>
                <p>Manage stock, verify beneficiaries, approve requests and distribute ration.</p>
                <a href="${ctx}/register" class="btn">Register</a>
                <a href="${ctx}/fps/login" class="btn">Login</a>
            </div>
            <div class="module-card">
                <i class="fa-solid fa-truck"></i>
                <h3>Delivery Agent</h3>
                <p>Handle home delivery, update delivery status and verify completion.</p>
                <a href="${ctx}/register" class="btn">Register</a>
                <a href="${ctx}/delivery/login" class="btn">Login</a>
            </div>
            <div class="module-card">
                <i class="fa-solid fa-user-shield"></i>
                <h3>Administrator</h3>
                <p>Monitor entire system, manage users, generate reports and ensure transparency.</p>
                <a href="${ctx}/admin/login" class="btn">Admin Login</a>
            </div>
        </div>
    </div>
</section>

<footer id="footer">
    <h3>JanSEVA Smart Public Distribution System</h3>
    <p>Developed Using Java &bull; JSP &bull; Servlets &bull; JDBC &bull; MySQL</p>
    <p>&copy; 2026 Major Project</p>
</footer>
</body>
</html>
