<%@ page contentType="text/html; charset=UTF-8" pageEncoding="UTF-8" %>
<!DOCTYPE html>
<html lang="fr">
<head>
<meta charset="UTF-8">
<title>Inscriptions</title>
<link rel="stylesheet" href="${ctx}/resources/style.css">
</head>
<body>
	<c:set var="rubrique" value="inscrit" />
	<%@ include file="/WEB-INF/menu.jsp" %>
	<main>
		<h1>Inscriptions aux UV</h1>
		<%@ include file="/WEB-INF/messages.jsp" %>

		<c:if test="${not empty lInscrit}">
			<table class="detail">
				<tr><th>UV</th><td><c:out value="${lInscrit.code}" /></td></tr>
				<tr><th>Élève</th><td><c:out value="${lInscrit.num}" /></td></tr>
				<tr><th>Note</th>
					<td><c:out value="${empty lInscrit.note ? 'non noté' : lInscrit.note}" /></td></tr>
			</table>
		</c:if>

		<div class="liens">
			<a class="bouton" href="${ctx}/ControleurPrincipal?idaction=allinscrits">Toutes les inscriptions</a>
		</div>

		<section class="grille">
			<div class="carte">
				<h2>Inscrire un élève</h2>
				<form action="${ctx}/ControleurPrincipal" method="post">
					<input type="hidden" name="idaction" value="addinscrit">
					<label for="a-code">Code UV</label>
					<input id="a-code" type="text" name="code" required>
					<label for="a-num">Numéro élève</label>
					<input id="a-num" type="text" name="num" required>
					<label for="a-note">Note <span class="aide">(facultative, 0 à 20)</span></label>
					<input id="a-note" type="text" name="note" inputmode="decimal">
					<button type="submit">Inscrire</button>
				</form>
			</div>
			<div class="carte">
				<h2>Rechercher une inscription</h2>
				<form action="${ctx}/ControleurPrincipal" method="post">
					<input type="hidden" name="idaction" value="getinscrit">
					<label for="r-code">Code UV</label>
					<input id="r-code" type="text" name="code" required>
					<label for="r-num">Numéro élève</label>
					<input id="r-num" type="text" name="num" required>
					<button type="submit">Rechercher</button>
				</form>
			</div>
			<div class="carte">
				<h2>Attribuer une note</h2>
				<p>Laisser vide pour « non noté ».</p>
				<form action="${ctx}/ControleurPrincipal" method="post">
					<input type="hidden" name="idaction" value="updatenote">
					<label for="n-code">Code UV</label>
					<input id="n-code" type="text" name="code" required>
					<label for="n-num">Numéro élève</label>
					<input id="n-num" type="text" name="num" required>
					<label for="n-note">Note <span class="aide">(0 à 20)</span></label>
					<input id="n-note" type="text" name="note" inputmode="decimal">
					<button type="submit">Enregistrer</button>
				</form>
			</div>
			<div class="carte">
				<h2>Désinscrire</h2>
				<form action="${ctx}/ControleurPrincipal" method="post">
					<input type="hidden" name="idaction" value="deleteinscrit">
					<label for="s-code">Code UV</label>
					<input id="s-code" type="text" name="code" required>
					<label for="s-num">Numéro élève</label>
					<input id="s-num" type="text" name="num" required>
					<button type="submit" class="danger">Désinscrire</button>
				</form>
			</div>
			<div class="carte">
				<h2>Inscriptions d'un élève</h2>
				<form action="${ctx}/ControleurPrincipal" method="post">
					<input type="hidden" name="idaction" value="inscritsbyeleve">
					<label for="le-num">Numéro élève</label>
					<input id="le-num" type="text" name="num" required>
					<button type="submit">Afficher</button>
				</form>
			</div>
			<div class="carte">
				<h2>Inscrits à une UV</h2>
				<form action="${ctx}/ControleurPrincipal" method="post">
					<input type="hidden" name="idaction" value="inscritsbyuv">
					<label for="lu-code">Code UV</label>
					<input id="lu-code" type="text" name="code" required>
					<button type="submit">Afficher</button>
				</form>
			</div>
		</section>
	</main>
</body>
</html>
