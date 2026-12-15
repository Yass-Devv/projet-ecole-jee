<%@ page contentType="text/html; charset=UTF-8" pageEncoding="UTF-8" %>
<e:page titre="Connexion">
	<form class="carte etroit" action="${ctx}/Connexion" method="post">
		<input type="hidden" name="csrf" value="${sessionScope.csrf}">
		<e:champ nom="login" libelle="Identifiant" valeur="${cookie.ecole_identifiant.value}" longueur="50" auto="username" />
		<e:champ nom="motdepasse" libelle="Mot de passe" type="password" auto="current-password" />
		<p><label class="case"><input type="checkbox" name="retenir" ${not empty cookie.ecole_identifiant.value ? 'checked' : ''}> Retenir mon identifiant pendant 30 jours</label></p>
		<button>Se connecter</button>
	</form>
</e:page>
