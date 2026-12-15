<%@ page contentType="text/html; charset=UTF-8" pageEncoding="UTF-8" %>
<e:page titre="Chambre ${laChambre.no}" rubrique="chambre">
	<div class="actions">
		<e:lien action="allchambres" classe="bouton secondaire">Toutes les chambres</e:lien>
		<c:if test="${admin}">
			<e:lien action="editchambre" nom="no" valeur="${laChambre.no}" classe="bouton">Modifier</e:lien>
			<e:formulaire action="deletechambrebyno"><input type="hidden" name="no" value="${laChambre.no}"><button class="danger">Supprimer</button></e:formulaire>
		</c:if>
	</div>
	<section class="grille large">
		<div class="carte"><h2>Informations</h2>
			<dl><dt>Prix</dt><dd><fmt:formatNumber value="${laChambre.prix}" minFractionDigits="2" maxFractionDigits="2" /> €</dd><dt>Occupation</dt><dd>${laChambre.occupants} / ${laChambre.capacite} <meter min="0" max="${laChambre.capacite}" value="${laChambre.occupants}">${laChambre.occupants}</meter></dd><dt>Référent</dt><dd><c:out value="${empty laChambre.num ? 'Aucun' : laChambre.num}" /></dd></dl>
		</div>
		<div class="carte"><h2>Occupants</h2>
			<c:if test="${empty occupants}"><p class="vide">Chambre vide.</p></c:if>
			<c:forEach var="el" items="${occupants}">
				<div class="rangee"><e:lien action="getelevebynum" nom="numelev" valeur="${el.num}"><c:out value="${el.nom}" /></e:lien>
				<c:if test="${admin}"><e:formulaire action="libererchambre"><input type="hidden" name="num" value="<c:out value="${el.num}" />"><input type="hidden" name="no" value="${laChambre.no}"><button class="secondaire">Libérer</button></e:formulaire></c:if></div>
			</c:forEach>
		</div>
		<c:if test="${admin}">
			<div class="carte"><h2>Loger un élève</h2>
				<c:choose><c:when test="${laChambre.complete}"><p>La chambre est complète.</p></c:when><c:otherwise>
					<e:formulaire action="affecterchambre" classe="colonne">
						<input type="hidden" name="no" value="${laChambre.no}">
						<label for="num">Élève</label>
						<select id="num" name="num" required><option value="">Choisir…</option><c:forEach var="el" items="${lesEleves}"><c:if test="${el.no != laChambre.no}"><option value="<c:out value="${el.num}" />"><c:out value="${el.nom}" />${el.no > 0 ? ' (chambre '.concat(el.no).concat(')') : ''}</option></c:if></c:forEach></select>
						<label class="case"><input type="checkbox" name="changement" value="oui"> Changer de chambre s'il en a déjà une</label>
						<button>Loger</button>
					</e:formulaire>
				</c:otherwise></c:choose>
			</div>
		</c:if>
	</section>
</e:page>
