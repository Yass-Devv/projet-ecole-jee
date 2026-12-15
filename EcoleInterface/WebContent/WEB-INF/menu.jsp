<%-- Barre de navigation commune : inclure avec <%@ include file="/WEB-INF/menu.jsp" %>
     apres avoir defini la rubrique courante : <c:set var="rubrique" value="chambre" /> --%>
<header class="bandeau">
	<a class="logo" href="${ctx}/index.jsp">École &middot; Gestion</a>
	<nav>
		<a href="${ctx}/index.jsp" class="${rubrique == 'accueil' ? 'actif' : ''}">Accueil</a>
		<a href="${ctx}/eleve.jsp" class="${rubrique == 'eleve' ? 'actif' : ''}">Élèves</a>
		<a href="${ctx}/chambre.jsp" class="${rubrique == 'chambre' ? 'actif' : ''}">Chambres</a>
		<a href="${ctx}/livre.jsp" class="${rubrique == 'livre' ? 'actif' : ''}">Livres</a>
		<a href="${ctx}/uv.jsp" class="${rubrique == 'uv' ? 'actif' : ''}">UV</a>
		<a href="${ctx}/inscrit.jsp" class="${rubrique == 'inscrit' ? 'actif' : ''}">Inscriptions</a>
	</nav>
</header>
