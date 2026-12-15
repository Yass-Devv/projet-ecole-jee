<%@ page contentType="text/html; charset=UTF-8" pageEncoding="UTF-8" %>
<e:page titre="Tableau de bord" rubrique="admin">
	<p><e:lien action="comptes" classe="bouton">Gérer les comptes</e:lien></p>
	<section class="grille">
		<div class="carte"><h2>Élèves</h2><p class="chiffre">${stats.eleves}</p><e:lien action="neweleve">Ajouter un élève</e:lien></div>
		<div class="carte"><h2>Internat</h2><p class="chiffre">${stats.tauxOccupation} %</p><meter min="0" max="100" value="${stats.tauxOccupation}">${stats.tauxOccupation} %</meter><p>${stats.loges} place(s) occupée(s) sur ${stats.places}</p><e:lien action="newchambre">Ajouter une chambre</e:lien></div>
		<div class="carte"><h2>Bibliothèque</h2><p class="chiffre">${stats.tauxEmprunt} %</p><meter min="0" max="100" value="${stats.tauxEmprunt}">${stats.tauxEmprunt} %</meter><p>${stats.empruntes} livre(s) emprunté(s) sur ${stats.livres}</p><e:lien action="newlivre">Ajouter un livre</e:lien></div>
		<div class="carte"><h2>Moyenne générale</h2><p class="chiffre"><c:choose><c:when test="${empty stats.moyenne}">Aucune note</c:when><c:otherwise><fmt:formatNumber value="${stats.moyenne}" maxFractionDigits="1" /> / 20</c:otherwise></c:choose></p><e:lien action="allinscrits" nom="etat" valeur="nonnote">${stats.nonNotees} inscription(s) à noter</e:lien></div>
	</section>
	<h2>Remplissage des UV</h2>
	<div class="tableau"><table><thead><tr><th scope="col">UV</th><th scope="col">Inscrits</th><th scope="col">Remplissage</th></tr></thead>
		<tbody><c:forEach var="u" items="${lesUvs}"><tr><td><e:lien action="getuvbycode" nom="code" valeur="${u.code}"><c:out value="${empty u.intitule ? u.code : u.intitule}" /></e:lien></td><td>${u.inscrits} / ${u.capacite}</td><td><meter min="0" max="${u.capacite}" value="${u.inscrits}">${u.inscrits}</meter></td></tr></c:forEach></tbody></table></div>
	<h2>Livres à récupérer</h2>
	<c:choose><c:when test="${empty livresEmpruntes}"><p class="vide">Tous les livres sont rendus.</p></c:when><c:otherwise>
		<div class="tableau"><table><thead><tr><th scope="col">Livre</th><th scope="col">Emprunteur</th><th scope="col">Depuis le</th></tr></thead>
			<tbody><c:forEach var="l" items="${livresEmpruntes}"><tr><td><e:lien action="getlivrebycote" nom="cote" valeur="${l.cote}"><c:out value="${l.titre}" /></e:lien></td><td><e:lien action="getelevebynum" nom="numelev" valeur="${l.num}"><c:out value="${l.num}" /></e:lien></td><td><fmt:formatDate value="${l.datepret}" pattern="dd/MM/yyyy" /></td></tr></c:forEach></tbody></table></div>
	</c:otherwise></c:choose>
</e:page>
