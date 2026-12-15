<%@ page contentType="text/html; charset=UTF-8" pageEncoding="UTF-8" %>
<!DOCTYPE html>
<html lang="fr">
<head>
<meta charset="UTF-8">
<title>Chambres</title>
<link rel="stylesheet" href="${ctx}/resources/style.css">
</head>
<body>
	<c:set var="rubrique" value="chambre" />
	<%@ include file="/WEB-INF/menu.jsp" %>
	<main>
		<h1>Gestion des chambres</h1>
		<%@ include file="/WEB-INF/messages.jsp" %>

		<c:if test="${not empty laChambre}">
			<table class="detail">
				<tr><th>Numéro</th><td><c:out value="${laChambre.no}" /></td></tr>
				<tr><th>Prix</th><td><c:out value="${laChambre.prix}" /> &euro;</td></tr>
				<tr><th>Occupant</th>
					<td><c:out value="${empty laChambre.num ? 'libre' : laChambre.num}" /></td></tr>
			</table>
		</c:if>

		<div class="liens">
			<a class="bouton" href="${ctx}/ControleurPrincipal?idaction=allchambres">Liste de toutes les chambres</a>
		</div>

		<section class="grille">
			<div class="carte">
				<h2>Ajouter une chambre</h2>
				<form action="${ctx}/ControleurPrincipal" method="post">
					<input type="hidden" name="idaction" value="addchambre">
					<label for="a-no">Numéro</label>
					<input id="a-no" type="number" name="no" min="1" required>
					<label for="a-prix">Prix <span class="aide">(&gt; 0)</span></label>
					<input id="a-prix" type="text" name="prix" inputmode="decimal" required>
					<label for="a-num">Occupant <span class="aide">(facultatif, n° élève)</span></label>
					<input id="a-num" type="text" name="num" maxlength="100">
					<button type="submit">Ajouter</button>
				</form>
			</div>
			<div class="carte">
				<h2>Rechercher une chambre</h2>
				<form action="${ctx}/ControleurPrincipal" method="post">
					<input type="hidden" name="idaction" value="getchambrebyno">
					<label for="r-no">Numéro</label>
					<input id="r-no" type="number" name="no" min="1" required>
					<button type="submit">Rechercher</button>
				</form>
			</div>
			<div class="carte">
				<h2>Modifier le prix</h2>
				<form action="${ctx}/ControleurPrincipal" method="post">
					<input type="hidden" name="idaction" value="updatechambre">
					<label for="p-no">Numéro</label>
					<input id="p-no" type="number" name="no" min="1" required>
					<label for="p-prix">Nouveau prix</label>
					<input id="p-prix" type="text" name="prix" inputmode="decimal" required>
					<button type="submit">Modifier</button>
				</form>
			</div>
			<div class="carte">
				<h2>Affecter / libérer</h2>
				<p>Laisser le numéro d'élève vide pour libérer la chambre.</p>
				<form action="${ctx}/ControleurPrincipal" method="post">
					<input type="hidden" name="idaction" value="updatechambre">
					<label for="o-no">Numéro de chambre</label>
					<input id="o-no" type="number" name="no" min="1" required>
					<label for="o-num">Élève occupant</label>
					<input id="o-num" type="text" name="num" maxlength="100">
					<button type="submit">Enregistrer</button>
				</form>
			</div>
			<div class="carte">
				<h2>Supprimer une chambre</h2>
				<p>Refusé si la chambre est occupée ou rattachée à un élève.</p>
				<form action="${ctx}/ControleurPrincipal" method="post">
					<input type="hidden" name="idaction" value="deletechambrebyno">
					<label for="s-no">Numéro</label>
					<input id="s-no" type="number" name="no" min="1" required>
					<button type="submit" class="danger">Supprimer</button>
				</form>
			</div>
		</section>
	</main>
</body>
</html>
