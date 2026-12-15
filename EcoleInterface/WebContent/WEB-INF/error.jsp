<%@ page contentType="text/html; charset=UTF-8" pageEncoding="UTF-8" isErrorPage="true" %>
<!DOCTYPE html>
<html lang="fr">
<head>
<meta charset="UTF-8">
<title>Erreur</title>
<link rel="stylesheet" href="${ctx}/resources/style.css">
</head>
<body>
	<c:set var="rubrique" value="" />
	<%@ include file="/WEB-INF/menu.jsp" %>
	<main>
		<h1>Une erreur est survenue</h1>
		<c:set var="statut" value="${requestScope['javax.servlet.error.status_code']}" />
		<p class="msg erreur">
			<c:choose>
				<c:when test="${not empty txterreur}"><c:out value="${txterreur}" /></c:when>
				<c:when test="${statut == 404}">Page introuvable.</c:when>
				<c:when test="${not empty statut}">Erreur serveur (code <c:out value="${statut}" />).</c:when>
				<c:otherwise>Erreur inconnue.</c:otherwise>
			</c:choose>
		</p>
		<p><a class="bouton" href="${ctx}/index.jsp">Retour à l'accueil</a></p>
	</main>
</body>
</html>
