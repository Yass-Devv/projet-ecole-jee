<%@ page contentType="text/html; charset=UTF-8" pageEncoding="UTF-8" %>
<e:page titre="Comptes" rubrique="admin">
	<p><e:lien action="tableaubord" classe="bouton secondaire">Tableau de bord</e:lien></p>
	<div class="tableau"><table><thead><tr><th scope="col">Identifiant</th><th scope="col">Rôle</th><th scope="col">Créé le</th><th scope="col">Actions</th></tr></thead>
		<tbody><c:forEach var="cpt" items="${lesComptes}"><tr><td><c:out value="${cpt.login}" /></td><td>${cpt.admin ? 'Administrateur' : 'Consultation'}</td><td><fmt:formatDate value="${cpt.dateCreation}" pattern="dd/MM/yyyy" /></td>
			<td><c:choose><c:when test="${cpt.login == sessionScope.utilisateur.login}">Votre compte</c:when><c:otherwise><div class="actions">
				<e:formulaire action="changerrole"><input type="hidden" name="login" value="<c:out value="${cpt.login}" />"><input type="hidden" name="role" value="${cpt.admin ? 'USER' : 'ADMIN'}"><button class="secondaire">${cpt.admin ? 'Passer en consultation' : 'Rendre administrateur'}</button></e:formulaire>
				<e:formulaire action="deletecompte"><input type="hidden" name="login" value="<c:out value="${cpt.login}" />"><button class="danger">Supprimer</button></e:formulaire></div></c:otherwise></c:choose></td></tr></c:forEach></tbody></table></div>
	<section class="grille large">
		<div class="carte"><h2>Créer un compte</h2>
			<e:formulaire action="addcompte" classe="colonne"><e:champ nom="login" libelle="Identifiant" longueur="50" auto="off" /><e:champ nom="motdepasse" libelle="Mot de passe" type="password" auto="new-password" aide="8 caractères minimum, dont une lettre et un chiffre." />
				<p class="champ"><label for="role">Rôle</label><select id="role" name="role"><option value="USER">Consultation</option><option value="ADMIN">Administrateur</option></select></p><button>Créer</button></e:formulaire></div>
		<div class="carte"><h2>Changer un mot de passe</h2>
			<e:formulaire action="resetmotdepasse" classe="colonne"><p class="champ"><label for="login2">Compte</label><select id="login2" name="login"><c:forEach var="cpt" items="${lesComptes}"><option><c:out value="${cpt.login}" /></option></c:forEach></select></p>
				<p class="champ"><label for="mdp2">Nouveau mot de passe</label><input id="mdp2" type="password" name="motdepasse" required autocomplete="new-password"></p><button>Changer</button></e:formulaire></div>
	</section>
</e:page>
