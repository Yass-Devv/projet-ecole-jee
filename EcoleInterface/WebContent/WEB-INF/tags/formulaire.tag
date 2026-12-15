<%@ tag pageEncoding="UTF-8" trimDirectiveWhitespaces="true" %>
<%@ taglib uri="http://java.sun.com/jsp/jstl/core" prefix="c" %>
<%@ taglib uri="http://java.sun.com/jsp/jstl/functions" prefix="fn" %>
<%-- Formulaire POST vers le controleur, avec le jeton CSRF --%>
<%@ attribute name="action" required="true" %>
<%@ attribute name="classe" required="false" %>
<form class="${empty classe ? 'ligne' : classe}" action="${pageContext.request.contextPath}/ControleurPrincipal" method="post">
	<input type="hidden" name="idaction" value="${action}">
	<input type="hidden" name="csrf" value="${sessionScope.csrf}">
	<jsp:doBody />
</form>
