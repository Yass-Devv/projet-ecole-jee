<%@ page contentType="text/html; charset=UTF-8" pageEncoding="UTF-8" %>
<e:page titre="Nouvelle inscription" rubrique="inscrit">
	<e:formulaire action="addinscrit" classe="carte etroit">
		<p class="champ"><label for="num">Élève</label><select id="num" name="num" required><option value="">Choisir…</option><c:forEach var="el" items="${lesEleves}"><option value="<c:out value="${el.num}" />" ${el.num == param.num ? 'selected' : ''}><c:out value="${el.nom}" /></option></c:forEach></select></p>
		<p class="champ"><label for="code">UV</label><select id="code" name="code" required><option value="">Choisir…</option><c:forEach var="u" items="${lesUvs}"><option value="<c:out value="${u.code}" />" ${u.code == param.code ? 'selected' : ''} ${u.complete ? 'disabled' : ''}><c:out value="${empty u.intitule ? u.code : u.intitule}" /> (${u.inscrits}/${u.capacite})</option></c:forEach></select></p>
		<e:champ nom="note" libelle="Note sur 20" facultatif="true" />
		<div class="actions"><button>Inscrire</button><e:lien action="allinscrits" classe="bouton secondaire">Annuler</e:lien></div>
	</e:formulaire>
</e:page>
