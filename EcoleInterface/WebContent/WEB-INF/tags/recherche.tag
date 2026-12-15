<%@ tag pageEncoding="UTF-8" trimDirectiveWhitespaces="true" %>
<%@ taglib uri="http://java.sun.com/jsp/jstl/core" prefix="c" %>
<%@ taglib uri="http://java.sun.com/jsp/jstl/functions" prefix="fn" %>
<%-- Barre de recherche d'une liste ; le corps peut contenir un filtre supplementaire --%>
<%@ attribute name="action" required="true" %>
<%@ attribute name="indication" required="true" %>
<%@ attribute name="nombre" required="true" type="java.lang.Integer" %>
<form class="recherche" action="${pageContext.request.contextPath}/ControleurPrincipal" method="get" role="search">
	<input type="hidden" name="idaction" value="${action}">
	<label for="q">Rechercher</label>
	<input id="q" type="search" name="q" value="<c:out value="${param.q}" />" placeholder="${indication}">
	<jsp:doBody />
	<button>Filtrer</button>
	<c:if test="${not empty param.q or not empty param.etat}"><a href="${pageContext.request.contextPath}/ControleurPrincipal?idaction=${action}">Effacer</a></c:if>
	<span class="nombre">${nombre} résultat${nombre > 1 ? 's' : ''}</span>
</form>
