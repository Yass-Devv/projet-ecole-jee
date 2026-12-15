<%@ page contentType="text/html; charset=UTF-8" pageEncoding="UTF-8" %>
<e:page titre="Confirmer la suppression">
	<div class="carte etroit">
		<p><strong><c:out value="${question}" /></strong></p>
		<c:if test="${not empty consequences}">
			<ul><c:forEach var="effet" items="${consequences}"><li><c:out value="${effet}" /></li></c:forEach></ul>
		</c:if>
		<p>Cette action est définitive.</p>
		<e:formulaire action="${action}">
			<c:forEach var="champ" items="${champs}"><input type="hidden" name="${champ.key}" value="<c:out value="${champ.value}" />"></c:forEach>
			<input type="hidden" name="confirmer" value="oui">
			<button class="danger">Supprimer</button>
			<a class="bouton secondaire" href="${ctx}<c:out value="${annuler}" />">Annuler</a>
		</e:formulaire>
	</div>
</e:page>
