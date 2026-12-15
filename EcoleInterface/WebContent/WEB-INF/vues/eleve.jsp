<%@ page contentType="text/html; charset=UTF-8" pageEncoding="UTF-8" %>
<e:page titre="${lEleve.nom}" rubrique="eleve">
	<div class="actions">
		<e:lien action="alleleves" classe="bouton secondaire">Tous les élèves</e:lien>
		<c:if test="${admin}">
			<e:lien action="editeleve" nom="numelev" valeur="${lEleve.num}" classe="bouton">Modifier</e:lien>
			<e:formulaire action="deleteelevebynum"><input type="hidden" name="numelev" value="<c:out value="${lEleve.num}" />"><button class="danger">Supprimer</button></e:formulaire>
		</c:if>
	</div>
	<section class="grille large">
		<div class="carte"><h2>Informations</h2>
			<dl><dt>Numéro</dt><dd><c:out value="${lEleve.num}" /></dd><dt>Âge</dt><dd>${lEleve.age} ans</dd><dt>Adresse</dt><dd><c:out value="${empty lEleve.adresse ? 'Non renseignée' : lEleve.adresse}" /></dd></dl>
		</div>
		<div class="carte"><h2>Chambre</h2>
			<c:choose>
				<c:when test="${lEleve.no > 0}">
					<p>Loge dans la <e:lien action="getchambrebyno" nom="no" valeur="${lEleve.no}">chambre ${lEleve.no}</e:lien>.</p>
					<c:if test="${admin}"><e:formulaire action="libererchambre"><input type="hidden" name="num" value="<c:out value="${lEleve.num}" />"><input type="hidden" name="no" value="${lEleve.no}"><input type="hidden" name="retour" value="eleve"><button class="secondaire">Libérer sa place</button></e:formulaire></c:if>
				</c:when>
				<c:otherwise><p>Aucune chambre.</p></c:otherwise>
			</c:choose>
			<c:if test="${admin and not empty chambresLibres}">
				<e:formulaire action="affecterchambre">
					<input type="hidden" name="num" value="<c:out value="${lEleve.num}" />"><input type="hidden" name="retour" value="eleve"><input type="hidden" name="changement" value="oui">
					<label for="no">${lEleve.no > 0 ? 'Changer pour la' : 'Loger dans la'}</label>
					<select id="no" name="no" required><c:forEach var="ch" items="${chambresLibres}"><c:if test="${ch.no != lEleve.no}"><option value="${ch.no}">chambre ${ch.no} (${ch.capacite - ch.occupants} place(s))</option></c:if></c:forEach></select>
					<button>Valider</button>
				</e:formulaire>
			</c:if>
		</div>
		<div class="carte"><h2>UV suivies</h2>
			<c:choose><c:when test="${empty sesInscriptions}"><p class="vide">Aucune inscription.</p></c:when><c:otherwise>
				<ul><c:forEach var="i" items="${sesInscriptions}"><li><e:lien action="getinscrit" nom="code" valeur="${i.code}" nom2="num" valeur2="${i.num}"><c:out value="${empty i.intituleUv ? i.code : i.intituleUv}" /></e:lien> : ${empty i.note ? 'non noté' : i.note}${empty i.note ? '' : '/20'}</li></c:forEach></ul>
			</c:otherwise></c:choose>
			<c:if test="${admin}"><e:lien action="newinscrit" nom="num" valeur="${lEleve.num}" classe="bouton">Inscrire à une UV</e:lien></c:if>
		</div>
		<div class="carte"><h2>Livres empruntés</h2>
			<c:choose><c:when test="${empty sesLivres}"><p class="vide">Aucun livre en cours d'emprunt.</p></c:when><c:otherwise>
				<ul><c:forEach var="l" items="${sesLivres}"><li><e:lien action="getlivrebycote" nom="cote" valeur="${l.cote}"><c:out value="${l.titre}" /></e:lien> depuis le <fmt:formatDate value="${l.datepret}" pattern="dd/MM/yyyy" /></li></c:forEach></ul>
			</c:otherwise></c:choose>
		</div>
	</section>
	<h2>Historique des emprunts</h2>
	<c:choose><c:when test="${empty historique}"><p class="vide">Aucun emprunt enregistré.</p></c:when><c:otherwise>
		<div class="tableau"><table><thead><tr><th scope="col">Livre</th><th scope="col">Emprunté le</th><th scope="col">Rendu le</th></tr></thead>
			<tbody><c:forEach var="m" items="${historique}"><tr><td><c:out value="${m.titre}" /></td><td><fmt:formatDate value="${m.dateEmprunt}" pattern="dd/MM/yyyy" /></td><td><c:choose><c:when test="${empty m.dateRetour}"><span class="etat attente">En cours</span></c:when><c:otherwise><fmt:formatDate value="${m.dateRetour}" pattern="dd/MM/yyyy" /></c:otherwise></c:choose></td></tr></c:forEach></tbody></table></div>
	</c:otherwise></c:choose>
</e:page>
