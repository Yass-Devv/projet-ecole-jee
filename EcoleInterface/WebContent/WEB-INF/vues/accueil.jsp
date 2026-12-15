<%@ page contentType="text/html; charset=UTF-8" pageEncoding="UTF-8" %>
<e:page titre="Gestion de l'école" rubrique="accueil">
	<section class="grille">
		<div class="carte"><h2>Élèves</h2><p class="chiffre">${stats.eleves}</p><p>${stats.loges} logé(s) à l'internat</p><e:lien action="alleleves" classe="bouton">Voir les élèves</e:lien></div>
		<div class="carte"><h2>Chambres</h2><p class="chiffre">${stats.chambres}</p><p>${stats.places - stats.loges} place(s) libre(s) sur ${stats.places}</p><e:lien action="allchambres" classe="bouton">Voir les chambres</e:lien></div>
		<div class="carte"><h2>Livres</h2><p class="chiffre">${stats.livres}</p><p>${stats.livres - stats.empruntes} disponible(s)</p><e:lien action="alllivres" classe="bouton">Voir les livres</e:lien></div>
		<div class="carte"><h2>UV</h2><p class="chiffre">${stats.uvs}</p><p>Unités de valeur enseignées</p><e:lien action="alluvs" classe="bouton">Voir les UV</e:lien></div>
		<div class="carte"><h2>Inscriptions</h2><p class="chiffre">${stats.inscriptions}</p><p>${stats.nonNotees} sans note</p><e:lien action="allinscrits" classe="bouton">Voir les inscriptions</e:lien></div>
	</section>
</e:page>
