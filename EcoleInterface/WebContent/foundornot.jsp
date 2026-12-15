<%@ page contentType="text/html; charset=UTF-8" pageEncoding="UTF-8" %>
<!DOCTYPE html>
<html lang="fr">
<head>
<meta charset="UTF-8">
<title>Research result</title>
<link rel="stylesheet" href="${ctx}/resources/style.css">
</head>
<body>
	<c:set var="rubrique" value="eleve" />
	<%@ include file="/WEB-INF/menu.jsp" %>
	<main>
		<h1>Résultat</h1>
		<%@ include file="/WEB-INF/messages.jsp" %>
		<div class="liens">
			<a class="bouton" href="${ctx}/eleve.jsp">Gérer les élèves</a>
			<a class="bouton" href="${ctx}/ControleurPrincipal?idaction=alleleves">Liste des élèves</a>
		</div>
	</main>
</body>
</html>
