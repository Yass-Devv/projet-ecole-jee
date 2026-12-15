<%@ tag pageEncoding="UTF-8" trimDirectiveWhitespaces="true" %>
<%@ taglib uri="http://java.sun.com/jsp/jstl/core" prefix="c" %>
<%@ taglib uri="http://java.sun.com/jsp/jstl/functions" prefix="fn" %>
<%-- Mise en page commune : en-tete, navigation, messages, contenu --%>
<%@ attribute name="titre" required="true" %>
<%@ attribute name="rubrique" required="false" %>
<c:set var="ctx" value="${pageContext.request.contextPath}" />
<c:set var="u" value="${sessionScope.utilisateur}" />
<c:set var="sombre" value="${cookie.ecole_theme.value == 'sombre'}" />
<!DOCTYPE html>
<html lang="fr" class="${sombre ? 'sombre' : 'clair'}">
<head>
<meta charset="UTF-8">
<meta name="viewport" content="width=device-width, initial-scale=1">
<title><c:out value="${titre}" /> - École</title>
<link rel="stylesheet" href="${ctx}/resources/style.css">
</head>
<body>
<a class="evitement" href="#contenu">Aller au contenu</a>
<header class="bandeau">
	<a class="logo" href="${ctx}/index.jsp">École</a>
	<c:if test="${not empty u}">
		<nav aria-label="Navigation principale">
			<c:forTokens var="lien" delims=";" items="accueil,accueil,Accueil;eleve,alleleves,Élèves;chambre,allchambres,Chambres;livre,alllivres,Livres;uv,alluvs,UV;inscrit,allinscrits,Inscriptions">
				<c:set var="p" value="${fn:split(lien, ',')}" />
				<a href="${ctx}/ControleurPrincipal?idaction=${p[1]}"${rubrique == p[0] ? ' class="actif" aria-current="page"' : ''}>${p[2]}</a>
			</c:forTokens>
			<c:if test="${u.admin}">
				<a href="${ctx}/ControleurPrincipal?idaction=tableaubord"${rubrique == 'admin' ? ' class="actif" aria-current="page"' : ''}>Administration</a>
			</c:if>
		</nav>
		<div class="compte">
			<span><c:out value="${u.login}" /> <small>(${u.admin ? 'administrateur' : 'consultation'})</small></span>
			<form action="${ctx}/Theme" method="post">
				<input type="hidden" name="csrf" value="${sessionScope.csrf}">
				<input type="hidden" name="theme" value="${sombre ? 'clair' : 'sombre'}">
				<button class="discret">Thème ${sombre ? 'clair' : 'sombre'}</button>
			</form>
			<form action="${ctx}/Deconnexion" method="post">
				<input type="hidden" name="csrf" value="${sessionScope.csrf}">
				<button class="discret">Se déconnecter</button>
			</form>
		</div>
	</c:if>
</header>
<main id="contenu">
	<h1><c:out value="${titre}" /></h1>
	<c:if test="${not empty sessionScope.flashSucces}">
		<p class="msg succes" role="status"><c:out value="${sessionScope.flashSucces}" /></p>
		<c:remove var="flashSucces" scope="session" />
	</c:if>
	<c:if test="${not empty sessionScope.flashErreur}">
		<p class="msg erreur" role="alert"><c:out value="${sessionScope.flashErreur}" /></p>
		<c:remove var="flashErreur" scope="session" />
	</c:if>
	<c:if test="${not empty requestScope.txterro}">
		<p class="msg erreur" role="alert"><c:out value="${requestScope.txterro}" /></p>
	</c:if>
	<jsp:doBody />
</main>
</body>
</html>
