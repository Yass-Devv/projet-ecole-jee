<%@ page contentType="text/html; charset=UTF-8" pageEncoding="UTF-8" %>
<!DOCTYPE html>
<html lang="fr">
<head>
<meta charset="UTF-8">
<title>Search Eleve</title>
<link rel="stylesheet" href="${ctx}/resources/style.css">
</head>
<body>
	<c:set var="rubrique" value="eleve" />
	<%@ include file="/WEB-INF/menu.jsp" %>
	<main>
		<h1>Rechercher un élève par son numéro</h1>
		<div class="carte detail">
			<form name="id" class="form" action="${ctx}/ControleurPrincipal?idaction=getelevebynum" method="post">
				<label for="numelev">Numéro élève</label>
				<input type="text" name="numelev" id="numelev" required>
				<button type="submit" class="submit">Valider</button>
			</form>
		</div>
	</main>
</body>
</html>
