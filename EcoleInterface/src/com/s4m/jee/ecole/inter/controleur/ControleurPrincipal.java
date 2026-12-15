package com.s4m.jee.ecole.inter.controleur;

import static com.s4m.jee.ecole.inter.controleur.Route.ecriture;
import static com.s4m.jee.ecole.inter.controleur.Route.lecture;
import static com.s4m.jee.ecole.inter.controleur.Route.pageAdmin;

import java.io.IOException;
import java.util.Collections;
import java.util.LinkedHashMap;
import java.util.Locale;
import java.util.Map;
import java.util.Set;

import javax.servlet.ServletException;
import javax.servlet.annotation.WebServlet;
import javax.servlet.http.HttpServlet;
import javax.servlet.http.HttpServletRequest;
import javax.servlet.http.HttpServletResponse;

import com.s4m.jee.ecole.beans.Utilisateur;
import com.s4m.jee.ecole.inter.metier.AdminMetier;
import com.s4m.jee.ecole.inter.metier.ChambreMetier;
import com.s4m.jee.ecole.inter.metier.EleveMetier;
import com.s4m.jee.ecole.inter.metier.InscritMetier;
import com.s4m.jee.ecole.inter.metier.LivreMetier;
import com.s4m.jee.ecole.inter.metier.MetierSupport;
import com.s4m.jee.ecole.inter.metier.UvMetier;
import com.s4m.jee.ecole.inter.metier.Vues;
import com.s4m.jee.ecole.inter.securite.SessionUtil;

/**
 * Controleur unique de l'application (architecture MVC 2).
 *
 * <p>Chaque requete porte un parametre {@code idaction}, recherche sans tenir compte de la casse
 * dans la table {@link #ROUTES}. Le controleur verifie la methode HTTP et le role, execute le
 * traitement metier, puis :</p>
 * <ul>
 *   <li>transmet la requete (forward) a la vue retournee, pour un affichage ;</li>
 *   <li>redirige le navigateur si le resultat commence par {@value MetierSupport#REDIRECTION} :
 *       apres une modification, recharger la page ne renvoie donc pas le formulaire.</li>
 * </ul>
 * <p>Action absente : redirection vers l'accueil. Action inconnue, interdite ou en erreur :
 * page d'erreur avec le code HTTP correspondant.</p>
 */
@WebServlet(urlPatterns = { "/ControleurPrincipal", "/MainServlet" })
public class ControleurPrincipal extends HttpServlet {
	private static final long serialVersionUID = 1L;

	/** Page d'accueil (cible si {@code idaction} est absent). */
	public static final String PAGE_INDEX = "/index.jsp";

	/** Table de routage : action (en minuscules) vers traitement metier. */
	private static final Map<String, Route> ROUTES = new LinkedHashMap<>();

	static {
		ROUTES.put("accueil", lecture(AdminMetier::processAccueil));
		/* Eleve */
		ROUTES.put("alleleves", lecture(EleveMetier::processGetAllEleves));
		ROUTES.put("getalleleves", lecture(EleveMetier::processGetAllEleves));
		ROUTES.put("getelevebynum", lecture(EleveMetier::processGetEleveBynum));
		ROUTES.put("neweleve", pageAdmin(EleveMetier::processNewEleve));
		ROUTES.put("editeleve", pageAdmin(EleveMetier::processEditEleve));
		ROUTES.put("addeleve", ecriture(EleveMetier::processAddEleve));
		ROUTES.put("updateeleve", ecriture(EleveMetier::processUpdateEleve));
		ROUTES.put("deleteelevebynum", ecriture(EleveMetier::processDeleteEleve));
		/* Chambre */
		ROUTES.put("allchambres", lecture(ChambreMetier::processGetAllChambres));
		ROUTES.put("getchambrebyno", lecture(ChambreMetier::processGetChambreByNo));
		ROUTES.put("newchambre", pageAdmin(ChambreMetier::processNewChambre));
		ROUTES.put("editchambre", pageAdmin(ChambreMetier::processEditChambre));
		ROUTES.put("addchambre", ecriture(ChambreMetier::processAddChambre));
		ROUTES.put("updatechambre", ecriture(ChambreMetier::processUpdateChambre));
		ROUTES.put("deletechambrebyno", ecriture(ChambreMetier::processDeleteChambre));
		ROUTES.put("affecterchambre", ecriture(ChambreMetier::processAffecterChambre));
		ROUTES.put("libererchambre", ecriture(ChambreMetier::processLibererChambre));
		/* Livre */
		ROUTES.put("alllivres", lecture(LivreMetier::processGetAllLivres));
		ROUTES.put("livresdispo", lecture(LivreMetier::processGetLivresDisponibles));
		ROUTES.put("getlivrebycote", lecture(LivreMetier::processGetLivreByCote));
		ROUTES.put("newlivre", pageAdmin(LivreMetier::processNewLivre));
		ROUTES.put("editlivre", pageAdmin(LivreMetier::processEditLivre));
		ROUTES.put("addlivre", ecriture(LivreMetier::processAddLivre));
		ROUTES.put("updatelivre", ecriture(LivreMetier::processUpdateLivre));
		ROUTES.put("emprunterlivre", ecriture(LivreMetier::processEmprunterLivre));
		ROUTES.put("rendrelivre", ecriture(LivreMetier::processRendreLivre));
		ROUTES.put("deletelivrebycote", ecriture(LivreMetier::processDeleteLivre));
		/* Uv */
		ROUTES.put("alluvs", lecture(UvMetier::processGetAllUvs));
		ROUTES.put("getuvbycode", lecture(UvMetier::processGetUvByCode));
		ROUTES.put("newuv", pageAdmin(UvMetier::processNewUv));
		ROUTES.put("edituv", pageAdmin(UvMetier::processEditUv));
		ROUTES.put("adduv", ecriture(UvMetier::processAddUv));
		ROUTES.put("updateuv", ecriture(UvMetier::processUpdateUv));
		ROUTES.put("deleteuvbycode", ecriture(UvMetier::processDeleteUv));
		/* Inscrit */
		ROUTES.put("allinscrits", lecture(InscritMetier::processGetAllInscrits));
		ROUTES.put("inscritsbyeleve", lecture(InscritMetier::processGetInscritsByEleve));
		ROUTES.put("inscritsbyuv", lecture(InscritMetier::processGetInscritsByUv));
		ROUTES.put("getinscrit", lecture(InscritMetier::processGetInscrit));
		ROUTES.put("newinscrit", pageAdmin(InscritMetier::processNewInscrit));
		ROUTES.put("addinscrit", ecriture(InscritMetier::processAddInscrit));
		ROUTES.put("updatenote", ecriture(InscritMetier::processUpdateNote));
		ROUTES.put("deleteinscrit", ecriture(InscritMetier::processDeleteInscrit));
		/* Administration */
		ROUTES.put("tableaubord", pageAdmin(AdminMetier::processTableauBord));
		ROUTES.put("comptes", pageAdmin(AdminMetier::processComptes));
		ROUTES.put("addcompte", ecriture(AdminMetier::processAddCompte));
		ROUTES.put("changerrole", ecriture(AdminMetier::processChangerRole));
		ROUTES.put("resetmotdepasse", ecriture(AdminMetier::processResetMotDePasse));
		ROUTES.put("deletecompte", ecriture(AdminMetier::processDeleteCompte));
	}

	/** Constructeur par defaut (instancie par le conteneur de servlets). */
	public ControleurPrincipal() {
		super();
	}

	/**
	 * Normalise une valeur d'{@code idaction} : espaces supprimes, minuscules.
	 *
	 * @param idaction valeur brute (peut etre {@code null})
	 * @return l'action normalisee, chaine vide si absente
	 */
	public static String normaliser(String idaction) {
		return idaction == null ? "" : idaction.trim().toLowerCase(Locale.ROOT);
	}

	/**
	 * Recherche une action.
	 *
	 * @param idaction valeur du parametre {@code idaction} (casse indifferente)
	 * @return la route, ou {@code null} si l'action est absente ou inconnue
	 */
	public static Route trouverRoute(String idaction) {
		return ROUTES.get(normaliser(idaction));
	}

	/**
	 * Liste des actions reconnues par le controleur.
	 *
	 * @return ensemble non modifiable des actions (en minuscules)
	 */
	public static Set<String> actionsDisponibles() {
		return Collections.unmodifiableSet(ROUTES.keySet());
	}

	@Override
	protected void doGet(HttpServletRequest request, HttpServletResponse response)
			throws ServletException, IOException {
		traiter(request, response, false);
	}

	@Override
	protected void doPost(HttpServletRequest request, HttpServletResponse response)
			throws ServletException, IOException {
		traiter(request, response, true);
	}

	private void traiter(HttpServletRequest request, HttpServletResponse response, boolean post)
			throws ServletException, IOException {
		String idaction = request.getParameter("idaction");
		if (normaliser(idaction).isEmpty()) {
			response.sendRedirect(request.getContextPath() + PAGE_INDEX);
			return;
		}
		Route route = trouverRoute(idaction);
		if (route == null) {
			refuser(request, response, HttpServletResponse.SC_NOT_FOUND, "Action inconnue : " + idaction);
			return;
		}
		Utilisateur utilisateur = SessionUtil.utilisateur(request);
		if (route.admin() && (utilisateur == null || !utilisateur.isAdmin())) {
			refuser(request, response, HttpServletResponse.SC_FORBIDDEN,
					"Cette action est réservée aux administrateurs.");
			return;
		}
		if (route.ecriture() && !post) {
			refuser(request, response, HttpServletResponse.SC_METHOD_NOT_ALLOWED,
					"Cette action doit être envoyée par un formulaire.");
			return;
		}
		String resultat;
		try {
			resultat = route.traitement().apply(request);
		} catch (RuntimeException e) {
			log("Erreur inattendue pour l'action " + normaliser(idaction), e);
			refuser(request, response, HttpServletResponse.SC_INTERNAL_SERVER_ERROR,
					"Une erreur inattendue est survenue.");
			return;
		}
		if (resultat.startsWith(MetierSupport.REDIRECTION)) {
			response.sendRedirect(
					request.getContextPath() + resultat.substring(MetierSupport.REDIRECTION.length()));
			return;
		}
		if (Vues.ERREUR.equals(resultat)) { // base injoignable, erreur SQL
			response.setStatus(HttpServletResponse.SC_SERVICE_UNAVAILABLE);
		}
		afficher(request, response, resultat);
	}

	private void refuser(HttpServletRequest request, HttpServletResponse response, int statut, String message)
			throws ServletException, IOException {
		response.setStatus(statut);
		request.setAttribute(MetierSupport.ATTR_ERREUR_TECHNIQUE, message);
		afficher(request, response, Vues.ERREUR);
	}

	private void afficher(HttpServletRequest request, HttpServletResponse response, String vue)
			throws ServletException, IOException {
		getServletContext().getRequestDispatcher(vue).forward(request, response);
	}
}
