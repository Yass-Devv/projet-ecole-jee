<%-- Messages poses par la couche metier (toujours echappes par c:out) --%>
<c:if test="${not empty txtconfirmationadd}">
	<p class="msg succes"><c:out value="${txtconfirmationadd}" /></p>
</c:if>
<c:if test="${not empty txtresult}">
	<p class="msg info"><c:out value="${txtresult}" /></p>
</c:if>
<c:if test="${not empty txterro}">
	<p class="msg erreur"><c:out value="${txterro}" /></p>
</c:if>
