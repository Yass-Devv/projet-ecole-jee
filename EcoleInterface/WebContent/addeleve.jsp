<%@ page contentType="text/html; charset=UTF-8" pageEncoding="UTF-8" %>
<!DOCTYPE html>
<html lang="fr">
<head>
<meta charset="UTF-8">
<title>Ajout Eleve</title>
<link rel="stylesheet" href="${ctx}/resources/style.css">
</head>
<body>
	<c:set var="rubrique" value="eleve" />
	<%@ include file="/WEB-INF/menu.jsp" %>
	<main>
		<h1>Ajouter un élève</h1>
		<%@ include file="/WEB-INF/messages.jsp" %>
		<div class="carte detail">
			<form name="id" class="form" action="${ctx}/ControleurPrincipal?idaction=addEleve" method="post">
				<label for="numelev">Numéro élève</label>
				<input type="text" name="numelev" id="numelev" maxlength="100" required>
				<label for="nomelev">Nom élève</label>
				<input type="text" name="nomelev" id="nomelev" maxlength="50" required>
				<label for="agelev">Âge <span class="aide">(1 à 127)</span></label>
				<input type="number" name="agelev" id="agelev" min="1" max="127" required>
				<label for="adresselev">Adresse</label>
				<input type="text" name="adresselev" id="adresselev" maxlength="200">
				<button type="submit" class="submit">Valider</button>
			</form>
		</div>
	</main>
</body>
</html>
