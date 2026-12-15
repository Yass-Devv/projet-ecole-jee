<%@ page contentType="text/html; charset=UTF-8" pageEncoding="UTF-8" %>
<c:set var="ancien" value="${empty lEleve ? param.ancien : lEleve.num}" />
<e:page titre="${empty ancien ? 'Ajouter un élève' : 'Modifier un élève'}" rubrique="eleve">
	<e:formulaire action="${empty ancien ? 'addeleve' : 'updateeleve'}" classe="carte etroit">
		<c:if test="${not empty ancien}"><input type="hidden" name="ancien" value="<c:out value="${ancien}" />"></c:if>
		<e:champ nom="numelev" libelle="Numéro" valeur="${lEleve.num}" longueur="100" aide="Identifiant unique. Le changer met aussi à jour sa chambre, ses livres et ses inscriptions." />
		<e:champ nom="nomelev" libelle="Nom" valeur="${lEleve.nom}" longueur="50" />
		<e:champ nom="agelev" libelle="Âge" type="number" valeur="${lEleve.age}" min="1" max="127" />
		<e:champ nom="adresselev" libelle="Adresse" valeur="${lEleve.adresse}" longueur="200" facultatif="true" />
		<div class="actions"><button>Enregistrer</button><e:lien action="alleleves" classe="bouton secondaire">Annuler</e:lien></div>
	</e:formulaire>
</e:page>
