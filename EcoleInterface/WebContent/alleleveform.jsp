<%@ page contentType="text/html; charset=UTF-8" pageEncoding="UTF-8" %>
<!DOCTYPE html>
<html lang="fr">
<head>
<meta charset="UTF-8">
<title>All Eleve</title>
<link rel="stylesheet" href="${ctx}/resources/style.css">
</head>
<body>
	<c:set var="rubrique" value="eleve" />
	<%@ include file="/WEB-INF/menu.jsp" %>
	<main>
		<h1>La liste de tous les élèves</h1>
		<form name="id" class="form" action="${ctx}/ControleurPrincipal?idaction=getallEleves" method="post">
			<button type="submit" class="submit">Afficher</button>
		</form>
	</main>
</body>
</html>
