<%-- Prelude inclus automatiquement en tete de chaque JSP (voir web.xml) --%>
<%@ taglib uri="http://java.sun.com/jsp/jstl/core" prefix="c" %>
<%@ taglib uri="http://java.sun.com/jsp/jstl/fmt" prefix="fmt" %>
<%@ taglib uri="http://java.sun.com/jsp/jstl/functions" prefix="fn" %>
<%@ taglib tagdir="/WEB-INF/tags" prefix="e" %>
<c:set var="ctx" value="${pageContext.request.contextPath}" />
<c:set var="ctrl" value="${ctx}/ControleurPrincipal" />
<c:set var="admin" value="${not empty sessionScope.utilisateur and sessionScope.utilisateur.admin}" />
