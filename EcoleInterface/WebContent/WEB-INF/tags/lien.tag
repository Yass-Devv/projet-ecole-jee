<%@ tag pageEncoding="UTF-8" trimDirectiveWhitespaces="true" %>
<%@ taglib uri="http://java.sun.com/jsp/jstl/core" prefix="c" %>
<%@ taglib uri="http://java.sun.com/jsp/jstl/functions" prefix="fn" %>
<%-- Lien vers une action avec un ou deux parametres encodes --%>
<%@ attribute name="action" required="true" %>
<%@ attribute name="nom" required="false" %>
<%@ attribute name="valeur" required="false" type="java.lang.Object" %>
<%@ attribute name="nom2" required="false" %>
<%@ attribute name="valeur2" required="false" type="java.lang.Object" %>
<%@ attribute name="classe" required="false" %>
<c:url var="lien" value="/ControleurPrincipal">
	<c:param name="idaction" value="${action}" />
	<c:if test="${not empty nom}"><c:param name="${nom}" value="${valeur}" /></c:if>
	<c:if test="${not empty nom2}"><c:param name="${nom2}" value="${valeur2}" /></c:if>
</c:url>
<a${empty classe ? '' : ' class="'.concat(classe).concat('"')} href="<c:out value="${lien}" />"><jsp:doBody /></a>
