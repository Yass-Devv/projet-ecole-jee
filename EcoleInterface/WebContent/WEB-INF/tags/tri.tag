<%@ tag pageEncoding="UTF-8" trimDirectiveWhitespaces="true" %>
<%@ taglib uri="http://java.sun.com/jsp/jstl/core" prefix="c" %>
<%@ taglib uri="http://java.sun.com/jsp/jstl/functions" prefix="fn" %>
<%-- En-tete de colonne triable : un second clic inverse l'ordre, la recherche est conservee --%>
<%@ attribute name="action" required="true" %>
<%@ attribute name="colonne" required="true" %>
<%@ attribute name="libelle" required="true" %>
<%@ attribute name="defaut" required="false" type="java.lang.Boolean" %>
<c:set var="courante" value="${param.tri == colonne or (empty param.tri and defaut)}" />
<c:set var="desc" value="${param.ordre == 'desc'}" />
<c:url var="lien" value="/ControleurPrincipal">
	<c:param name="idaction" value="${action}" />
	<c:param name="tri" value="${colonne}" />
	<c:param name="ordre" value="${courante and not desc ? 'desc' : 'asc'}" />
	<c:if test="${not empty param.q}"><c:param name="q" value="${param.q}" /></c:if>
	<c:if test="${not empty param.etat}"><c:param name="etat" value="${param.etat}" /></c:if>
</c:url>
<th scope="col"${courante ? (desc ? ' aria-sort="descending"' : ' aria-sort="ascending"') : ''}><a href="<c:out value="${lien}" />">${libelle}${courante ? (desc ? ' ▼' : ' ▲') : ''}</a></th>
