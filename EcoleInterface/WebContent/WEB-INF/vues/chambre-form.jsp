<%@ page contentType="text/html; charset=UTF-8" pageEncoding="UTF-8" %>
<c:set var="ancien" value="${empty laChambre ? param.ancien : laChambre.no}" />
<e:page titre="${empty ancien ? 'Ajouter une chambre' : 'Modifier une chambre'}" rubrique="chambre">
	<e:formulaire action="${empty ancien ? 'addchambre' : 'updatechambre'}" classe="carte etroit">
		<c:if test="${not empty ancien}"><input type="hidden" name="ancien" value="<c:out value="${ancien}" />"></c:if>
		<e:champ nom="no" libelle="Numéro" type="number" valeur="${laChambre.no}" min="1" />
		<e:champ nom="prix" libelle="Prix mensuel en euros" valeur="${laChambre.prix}" aide="Exemple : 350,50" />
		<e:champ nom="capacite" libelle="Nombre de places" type="number" valeur="${empty laChambre ? 1 : laChambre.capacite}" min="1" max="20" />
		<div class="actions"><button>Enregistrer</button><e:lien action="allchambres" classe="bouton secondaire">Annuler</e:lien></div>
	</e:formulaire>
</e:page>
