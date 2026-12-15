<%@ page contentType="text/html; charset=UTF-8" pageEncoding="UTF-8" isErrorPage="true" %>
<c:set var="statut" value="${requestScope['javax.servlet.error.status_code']}" />
<e:page titre="Action impossible">
	<p class="msg erreur" role="alert">
		<c:choose>
			<c:when test="${not empty txterreur}"><c:out value="${txterreur}" /></c:when>
			<c:when test="${statut == 404}">Page introuvable.</c:when>
			<c:when test="${statut == 403}">Formulaire expiré ou non autorisé. Rechargez la page et recommencez.</c:when>
			<c:otherwise>Une erreur inattendue est survenue.</c:otherwise>
		</c:choose>
	</p>
	<p><a class="bouton" href="${ctx}/index.jsp">Retour à l'accueil</a></p>
</e:page>
